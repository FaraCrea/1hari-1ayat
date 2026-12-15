import json, re, sys, io, collections
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
SP = sys.argv[1]; EXT = f'{SP}/data/ext'
DIAC = re.compile('[\u0610-\u061a\u064b-\u065f\u0670\u06d6-\u06ed\u0640\u200c-\u200f]')
def norm(s):
    s = DIAC.sub('', s)
    s = re.sub('[\u0622\u0623\u0625\u0671]', '\u0627', s).replace('\u0649', '\u064a').replace('\u0629', '\u0647')
    s = re.sub('[^\u0621-\u064a ]', ' ', s)
    return s.split()
BOOKMAP = {'Ṣaḥīḥ Bukhari': 'bukhari', 'Ṣaḥīḥ Muslim': 'muslim', 'Sunan At-Tirmiżī': 'tirmidhi', 'Sunan Abī Dāwūd': 'abudawud', 'Sunan Ibnu Mājah': 'ibnmajah', 'Sunan An-Nasā`īy': 'nasai'}
BOOKS = ['bukhari', 'muslim', 'tirmidhi', 'abudawud', 'nasai', 'ibnmajah']
corp = {}
NUMIDX = {}
for b in BOOKS:
    ara = json.load(open(f'{EXT}/ara-{b}.json', encoding='utf-8'))['hadiths']
    eng = {h['hadithnumber']: h for h in json.load(open(f'{EXT}/eng-{b}.json', encoding='utf-8'))['hadiths']}
    docs = []; inv = collections.defaultdict(list)
    for i, h in enumerate(ara):
        toks = set(t for t in norm(h['text']) if len(t) > 1)
        try:
            num = int(float(h['arabicnumber'])) if b == 'muslim' else int(float(h['hadithnumber']))
        except Exception:
            num = -1
        grades = {g['name']: g['grade'] for g in eng.get(h['hadithnumber'], {}).get('grades', [])}
        docs.append((num, toks, grades, h['hadithnumber']))
        for t in toks: inv[t].append(i)
    corp[b] = (docs, inv)
    numidx = collections.defaultdict(list)
    for i, d in enumerate(docs): numidx[d[0]].append(i)
    NUMIDX[b] = numidx
    print(b, len(docs), flush=True)
def matn(ar):
    parts = re.findall('\u00ab(.*?)\u00bb', ar, flags=re.S)
    return ' '.join(parts) if parts else ar
def find(b, qtoks, k=8):
    docs, inv = corp[b]
    qset = [t for t in set(qtoks) if t in inv]
    if not qset: return None
    rare = sorted(qset, key=lambda t: len(inv[t]))[:k]
    votes = collections.Counter()
    for t in rare:
        if len(inv[t]) > 400: continue
        for i in inv[t]: votes[i] += 1
    best = None
    for i, _ in votes.most_common(12):
        toks = docs[i][1]
        r = sum(1 for t in set(qtoks) if t in toks) / max(1, len(set(qtoks)))
        if best is None or r > best[0]: best = (r, i)
    if not best: return None
    r, i = best
    return {'book': b, 'number': docs[i][0], 'ratio': round(r, 3), 'grades': docs[i][2], 'hn': docs[i][3]}
rows = [json.loads(l) for f in ('hadith_new.jsonl', 'hadith_new2.jsonl') for l in open(f'{SP}/data/{f}', encoding='utf-8')]
seen = set(); out = []
for r in rows:
    if r['id'] in seen: continue
    seen.add(r['id'])
    q = [t for t in norm(matn(r['ar'])) if len(t) > 1]
    if len(set(q)) < 4: out.append({'id': r['id'], 'matches': [], 'reason': 'short'}); continue
    ms = []
    for b in BOOKS:
        m = find(b, q)
        if m and m['ratio'] >= 0.80: ms.append(m)
    claimed = None
    bk, _, num = r['ref'].partition(' - ')
    cb = BOOKMAP.get(bk.strip())
    if cb and num.split() and num.split()[0].isdigit():
        n = int(num.split()[0]); best = 0
        qs = set(q)
        for i in NUMIDX[cb].get(n, []):
            toks = corp[cb][0][i][1]
            best = max(best, sum(1 for t in qs if t in toks) / max(1, len(qs)))
        claimed = {'book': cb, 'number': n, 'ratio': round(best, 3), 'ok': best >= 0.8}
    out.append({'id': r['id'], 'matches': ms, 'claimed': claimed})
json.dump(out, open(f'{SP}/data/verified.json', 'w', encoding='utf-8'), ensure_ascii=False)
c = collections.Counter(len(o['matches']) > 0 for o in out); print(c)
# agreement of numbers with HadeethEnc ref
agree = dis = 0; ex = []
rm = {r['id']: r for r in rows}
for o in out:
    r = rm[o['id']]; bk, _, num = r['ref'].partition(' - ')
    b = BOOKMAP.get(bk.strip())
    if not b or not num.strip(): continue
    n = int(num.split()[0]) if num.split()[0].isdigit() else None
    mm = [m for m in o['matches'] if m['book'] == b]
    if mm:
        if mm[0]['number'] == n: agree += 1
        else: dis += 1; ex.append((r['id'], b, n, mm[0]['number'], mm[0]['ratio']))
print('agree', agree, 'disagree', dis, ex[:12])
