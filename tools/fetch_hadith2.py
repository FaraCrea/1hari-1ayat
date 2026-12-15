import json, re, sys, time, html, urllib.request
from concurrent.futures import ThreadPoolExecutor
OUT = sys.argv[1]
KEEP = [295,291,292,289,310,326,81,206,204]
FILT = [59,85,133,138,191,201,325,165,63,60,62,66,269,267,268,265,266]
def get(url, tries=5):
    for i in range(tries):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent':'WidgetAyat-data-build'}), timeout=30) as r:
                return r.read().decode('utf-8')
        except Exception as e:
            time.sleep(1.5*(i+1))
    return None
import os
have = set()
for l in open(sys.argv[2], encoding='utf-8'):
    have.add(json.loads(l)['id'])
ids = {}
for c in KEEP + FILT:
    t = get(f'https://hadeethenc.com/api/v1/hadeeths/list/?language=id&category_id={c}&page=1&per_page=1000')
    for h in json.loads(t)['data']:
        e = ids.setdefault(h['id'], {'cats': [], 'filt': True})
        e['cats'].append(c)
        if c in KEEP: e['filt'] = False
print('ids', len(ids), flush=True)
for h in list(ids):
    if h in have: del ids[h]
print('new ids', len(ids), flush=True)
def one(hid):
    t = get(f'https://hadeethenc.com/api/v1/hadeeths/one/?language=id&id={hid}')
    if not t: return None
    d = json.loads(t)
    if d.get('grade') != 'Sahih': return None
    p = get(f'https://hadeethenc.com/id/browse/hadith/{hid}')
    ref = ''
    if p:
        p = re.sub(r'<script.*?</script>|<style.*?</style>', '', p, flags=re.S)
        p = re.sub(r'\s+', ' ', html.unescape(re.sub(r'<[^>]+>', ' ', p)))
        m = re.search(r'\[Sahih\] - \[[^\]]*\] - \[([^\]]+)\]', p)
        ref = m.group(1) if m else ''
    return {'id': hid, 'cats': ids[hid]['cats'], 'filt': ids[hid]['filt'], 'title': d['title'], 'hadeeth': d['hadeeth'],
            'ar': d.get('hadeeth_ar',''), 'grade': d['grade'], 'attr': d['attribution'], 'expl': d.get('explanation',''), 'ref': ref}
n = 0
with ThreadPoolExecutor(10) as ex, open(OUT, 'w', encoding='utf-8') as f:
    for r in ex.map(one, list(ids)):
        n += 1
        if r: f.write(json.dumps(r, ensure_ascii=False) + '\n')
        if n % 100 == 0: print(n, flush=True)
print('done', flush=True)
