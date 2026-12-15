import json, re, sys, io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
SP = sys.argv[1]
Q = {int(k): v for k, v in json.load(open(f'{SP}/data/quran.json', encoding='utf-8')).items()}
EXCL = set('''3:146 2:249 65:2-3 65:4 65:4-5 2:38 48:4 8:49 7:126 17:80-81 2:250 25:65-66 60:5 24:31 25:70 12:64 34:13 29:17 3:133
4:146 5:2 2:197 9:123 6:151 19:32 5:1 49:9 57:25 6:152 8:45 2:216 87:16-17 76:2 29:43 12:76 39:9 35:28 16:43 73:4 70:22-23 70:24-25
73:20 94:5-8 23:3 65:3 2:62 22:40 30:47 4:19 7:189 16:89 25:32 2:212 3:191 64:16-17 12:18 32:9 23:111 2:184 28:54 27:62 58:10 90:17 3:193 28:5 28:7 5:74 4:64 16:119 102:8 76:12 51:17-18 25:64 25:67 25:72 8:53 3:147 76:8-9 17:85 2:83 19:55 19:14 13:23-24 53:32 3:135-136 24:36-37 67:3-4 12:90 12:67'''.split())
TAGKW = [('sabar','Sabar'),('bersyukur','Syukur'),('nikmat','Syukur'),('bertawakal','Tawakal'),('ampun','Taubat dan Ampunan'),('tobat','Taubat dan Ampunan'),
 ('Tuhan kami','Doa'),('berdoa','Doa'),('orang tua','Berbakti kepada Orang Tua'),('salat','Salat dan Zikir'),('infak','Sedekah'),('sedekah','Sedekah'),
 ('rezeki','Rezeki'),('takwa','Takwa'),('adil','Keadilan'),('surga','Dunia dan Akhirat'),('akhirat','Dunia dan Akhirat'),('Al-Qur','Al-Qur\'an'),
 ('rahmat','Rahmat Allah'),('tenteram','Ketenangan Hati'),('hati','Hati dan Nafsu')]
def text(s, a, b):
    parts = []
    for i in range(a, b + 1):
        t = Q[s]['ayat'][str(i)]['id'].strip()
        t = re.sub(r'^\d+\.\s*', '', t); t = t.lstrip('. ').strip()
        parts.append(t)
    return ' '.join(parts)
def latin(s, a, b):
    return ' '.join(Q[s]['ayat'][str(i)]['lat'].strip() for i in range(a, b + 1))
def arab(s, a, b):
    return ' '.join(Q[s]['ayat'][str(i)]['ar'].strip() for i in range(a, b + 1))
out = []; used = []
def add(s, a, b, tag):
    for (s2, a2, b2) in used:
        if s == s2 and not (b < a2 or a > b2): return
    t = text(s, a, b)
    if len(t) > 1500: return
    if t[0].islower() or t.startswith('Kecuali') or t.startswith('Adapun'): return
    used.append((s, a, b))
    ref = f"QS. {Q[s]['latin']} [{s}]: {a}" + (f"–{b}" if b != a else '')
    out.append({'k': 'A', 'tag': tag, 'id': t, 'ar': arab(s, a, b), 'lat': latin(s, a, b), 'src': ref, 'expl': '', 's': s, 'a': a})
cur = []
for line in open(f'{SP}/ayat_curated.txt', encoding='utf-8'):
    if ':' not in line: continue
    tag, rest = line.split(':', 1)
    for tok in rest.split():
        m = re.fullmatch(r'(\d+):(\d+)(?:-(\d+))?', tok)
        s_, a, b = int(m[1]), int(m[2]), int(m[3] or m[2])
        key = f'{s_}:{a}' + (f'-{b}' if m[3] else '')
        if key in EXCL: continue
        long_ = len(text(s_, a, b)) > 700
        cur.append((long_, -(b - a), len(cur), s_, a, b, tag.strip()))
cur.sort()
for _, _, _, s_, a, b, tag in cur:
    add(s_, a, b, tag)
n_new = len(out)
for line in open('D:/Claude/ADBTV/cleanyourtv/launcher/app/src/main/res/raw/quotes.txt', encoding='utf-8'):
    if line.startswith('A|'):
        p = line.rstrip('\n').split('|', 3)
        m = re.search(r'\[(\d+)\]:\s*(\d+)(?:[–-](\d+))?', p[3])
        s, a, b = int(m[1]), int(m[2]), int(m[3] or m[2])
        if f'{s}:{a}' + (f'-{b}' if m[3] else '') in EXCL: continue
        tag = next((t for kw, t in TAGKW if kw in text(s, a, b)), 'Renungan')
        add(s, a, b, tag)
print('curated', n_new, 'total', len(out), 'old-added', len(out) - n_new)
json.dump(out, open(f'{SP}/data/ayat_final.json', 'w', encoding='utf-8'), ensure_ascii=False)
for o in out[n_new:][:40]: print(o['src'], '|', o['tag'], '|', o['id'][:60])
