import json, sys, time, urllib.request
from concurrent.futures import ThreadPoolExecutor
def get(n):
    for i in range(5):
        try:
            with urllib.request.urlopen(f'https://equran.id/api/v2/surat/{n}', timeout=30) as r:
                return json.loads(r.read().decode('utf-8'))['data']
        except Exception:
            time.sleep(1.5*(i+1))
out = {}
with ThreadPoolExecutor(5) as ex:
    for d in ex.map(get, range(1, 115)):
        out[d['nomor']] = {'latin': d['namaLatin'], 'ayat': {a['nomorAyat']: {'ar': a['teksArab'], 'id': a['teksIndonesia'], 'lat': a['teksLatin']} for a in d['ayat']}}
json.dump(out, open(sys.argv[1], 'w', encoding='utf-8'), ensure_ascii=False)
print(len(out), sum(len(v['ayat']) for v in out.values()))
