"""Bangun app/src/main/res/raw/quotes.txt (format v3, 9 kolom).

Pakai: python build_data.py <folder-kerja> <keluaran>
Folder kerja berisi data/hadith_new.jsonl, data/hadith_new2.jsonl, data/verified.json, data/ayat_final.json
(dibuat oleh fetch_hadith*.py, verify_hadith.py, final_ayat.py). renungan.txt ada di folder skrip ini.
"""
import collections
import io
import json
import os
import re
import sys

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
SP, OUT = sys.argv[1], sys.argv[2]
TOOLS = os.path.dirname(os.path.abspath(__file__))

LABEL = {270: 'Keutamaan Ilmu', 271: 'Keutamaan Tauhid', 272: "Keutamaan Al-Qur'an", 273: 'Berbakti kepada Orang Tua',
         274: 'Silaturahmi', 277: 'Amal Saleh', 278: 'Keutamaan Zikir', 279: 'Keutamaan Doa', 280: 'Amalan Hati',
         281: 'Amalan Anggota Badan', 282: 'Akhlak Terpuji', 283: 'Akhlak Tercela', 284: 'Adab Menuntut Ilmu',
         286: 'Adab Salam', 287: 'Adab Berbicara dan Diam', 290: 'Adab Makan dan Minum', 293: 'Adab Tidur dan Bangun Tidur',
         297: 'Menjenguk Orang Sakit', 299: 'Petunjuk Nabi dalam Berzikir', 300: 'Faedah Berzikir',
         301: 'Zikir Pagi dan Sore', 302: 'Zikir Umum', 303: 'Doa Keluar dan Masuk Rumah', 305: 'Doa Masuk dan Keluar WC',
         306: 'Doa Masuk dan Keluar Masjid', 307: 'Zikir Saat Genting', 308: 'Zikir Urusan Mendadak', 311: 'Adab Berdoa',
         312: 'Terkabulnya Doa', 313: "Doa Ma'tsur", 314: 'Amalan Hati', 315: 'Penyakit Hati', 316: "Zuhud dan Wara'",
         317: 'Kondisi Orang Saleh', 319: 'Celaan Cinta Dunia', 320: 'Hawa Nafsu', 321: 'Taubat', 322: 'Mensucikan Jiwa',
         39: "Keutamaan Al-Qur'an", 40: 'Keutamaan Surah dan Ayat', 73: 'Tauhid', 94: 'Cabang Keimanan', 92: 'Iman',
         134: 'Salat', 136: 'Sedekah dan Zakat', 137: 'Puasa', 318: 'Celaan Maksiat', 285: "Adab Membaca Al-Qur'an",
         288: 'Adab Berbeda Pendapat', 296: 'Adab Bersin dan Menguap', 298: 'Adab Berbusana', 59: 'Iman kepada Allah',
         85: 'Kehidupan Akhirat', 133: 'Bersuci', 138: 'Haji dan Umrah', 191: 'Pernikahan', 201: 'Nafkah Keluarga',
         325: 'Dakwah', 165: 'Hibah dan Hadiah', 63: 'Hari Akhir', 60: 'Malaikat', 62: 'Para Rasul', 66: 'Para Sahabat',
         295: 'Adab Bertamu', 291: 'Adab di Jalan', 292: 'Adab Safar', 289: 'Adab Berdebat', 310: 'Doa', 326: 'Amar Makruf',
         81: 'Sifat Nabi', 206: 'Anak', 204: 'Masyarakat Muslim', 269: 'Renungan Hati', 267: 'Adab', 268: 'Doa dan Zikir',
         265: 'Keutamaan Amal', 266: 'Akhlak'}
BLACK = ['bunuh', 'membunuh', 'perang', 'rajam', 'cambuk', 'potong tangan', 'haid', 'nifas', 'junub', 'jimak', 'bersetubuh',
         'kemaluan', 'mani ', 'najis', 'kencing', 'air besar', 'istinja', 'zina', 'hudud', 'yahudi', 'nasrani', 'kafir',
         'dibakar', 'membakar', 'dipenggal', 'berhubungan suami', 'telanjang', 'aurat', 'syiah', 'khawarij', 'murtad',
         'jihad', 'tawanan', 'rampasan', 'dukun']
# Hadis yang kena kata kunci larangan tetapi sudah ditinjau manual dan layak (kata kunci cocok karena substring/konteks).
WHITE = set('3267 3365 3135 65114 65107 66521 4319 3331 66214 66271 66234 5508 5485 3127 6203 5863 3044 5359 66534 6337 '
            '65015 10095 6255 3071 4242 3475 10011 4193 3409 3138'.split())
FILTKW = ['keutamaan', 'pahala', 'ganjaran', 'diampuni', 'ampun', 'surga', 'lebih baik', 'dicintai', 'disukai', 'dikasihi',
          'rahmat']
# Hadis yang sengaja dikeluarkan: teknis fikih, kontroversial, atau butuh konteks panjang untuk dipahami.
EXCL_H = ['Bukhari no. 206 & Muslim no. 274', 'Muslim no. 1339', 'Muslim no. 2613', 'Bukhari no. 5921 & Muslim no. 1177',
          'Bukhari no. 5707', 'Bukhari no. 394 & Muslim no. 264', 'Bukhari no. 164 & Muslim no. 226', 'Bukhari no. 6593',
          'Muslim no. 2742', 'Bukhari no. 4772 & Muslim no. 24', 'Bukhari no. 3338 & Muslim no. 2936',
          'Bukhari no. 1379 & Muslim no. 2866', 'Muslim no. 2300', 'Bukhari no. 4730', 'Bukhari no. 7454',
          'Muslim no. 2643', 'Bukhari no. 5096 & Muslim no. 2740', 'Bukhari no. 6921 & Muslim no. 120',
          'Bukhari no. 3783 & Muslim no. 75', 'Ibnu Majah no. 4290', 'Bukhari no. 510 & Muslim no. 507',
          'Bukhari no. 3851', 'Bukhari no. 2731', 'Bukhari no. 4981 & Muslim no. 152', 'Muslim no. 1646',
          'Muslim no. 532', 'Bukhari no. 5756 & Muslim no. 2224', 'Tirmidzi no. 2180', 'Muslim no. 969',
          'Bukhari no. 3005 & Muslim no. 2115', 'Muslim no. 23', 'Bukhari no. 6557', 'Bukhari no. 3322 & Muslim no. 2106',
          'Muslim no. 1648', 'Muslim no. 972', 'Bukhari no. 434 & Muslim no. 528', 'Bukhari no. 4210 & Muslim no. 2406',
          'Muslim no. 809', 'Bukhari no. 7115', 'Muslim no. 145', 'Bukhari no. 3613', 'Bukhari no. 4547 & Muslim no. 2665',
          'Bukhari no. 1360 & Muslim no. 25', 'Ibnu Majah no. 95', 'Muslim no. 2838']

DIAC = re.compile('[ً-ٰٟ‌-‏‪-‮⁦-⁩]')
INV = re.compile('[‌-‏‪-‮⁦-⁩]')
NL = chr(92) + 'n'  # backslash + n: penanda baris baru di berkas data


def clean(s):
    return re.sub(r'\s+', ' ', DIAC.sub('', s.replace('\r', ' '))).strip()


def esc(s):
    return s.replace('|', '/').replace('\r', '').replace('\n', NL).strip()


rows = [json.loads(l) for l in open(f'{SP}/data/hadith_new.jsonl', encoding='utf-8')]
if os.path.exists(f'{SP}/data/hadith_new2.jsonl'):
    rows += [json.loads(l) for l in open(f'{SP}/data/hadith_new2.jsonl', encoding='utf-8')]
VER = {o['id']: o for o in json.load(open(f'{SP}/data/verified.json', encoding='utf-8'))}
BN = {'bukhari': 'Bukhari', 'muslim': 'Muslim', 'tirmidhi': 'Tirmidzi', 'abudawud': 'Abu Daud', 'nasai': "Nasa'i",
      'ibnmajah': 'Ibnu Majah'}
FULL = {'bukhari': 'Sahih al-Bukhari', 'muslim': 'Sahih Muslim', 'tirmidhi': 'Sunan at-Tirmidzi',
        'abudawud': 'Sunan Abu Daud', 'nasai': "Sunan an-Nasa'i", 'ibnmajah': 'Sunan Ibnu Majah'}

REN = {}
for ln in open(os.path.join(TOOLS, 'renungan.txt'), encoding='utf-8'):
    if ln.startswith('#') or not ln.strip():
        continue
    sr, t60, tx = ln.rstrip('\n').split('\t', 2)
    REN[(sr, t60)] = tx


def rkey(src, text):
    return (src, text[:60])


def resolve(v):
    cl = v.get('claimed')
    ent = {}
    for m in v['matches']:
        b = m['book']
        if cl and cl['book'] == b and cl['ok']:
            n = cl['number']
        elif m['number'] > 0:
            n = m['number']
        else:
            continue
        ent[b] = n
    return ent


seen = set()
out = []
drop = collections.Counter()
for r in rows:
    t = clean(r['hadeeth'])
    title = clean(r['title'])
    low = (t + ' ' + title).lower()
    v = VER.get(r['id'])
    if not v or not v['matches']:
        drop['unverified'] += 1
        continue
    ent = resolve(v)
    sah = [(b, ent[b]) for b in ('bukhari', 'muslim') if b in ent]
    if sah:
        names = [f'{BN[b]} no. {n}' for b, n in sah]
        grade = 'Muttafaq ‘alaih' if len(sah) == 2 else 'Sahih'
        src = 'HR. ' + ' & '.join(names) + ' · ' + grade
        basis = ('Dasar: teks Arab hadis ini cocok dengan ' + ' dan '.join(f'{FULL[b]} no. {n}' for b, n in sah)
                 + ' (diperiksa terhadap korpus teks Arab independen). Derajat Sahih menurut HadeethEnc.')
    else:
        sun = []
        for m in v['matches']:
            if m['book'] in ent and m['grades'].get('Al-Albani') == 'Sahih' and r['grade'] == 'Sahih':
                sun.append((m['book'], ent[m['book']]))
        if not sun:
            drop['sunan-bukan-sahih'] += 1
            continue
        b, n = sun[0]
        src = f'HR. {BN[b]} no. {n} · Sahih (Al-Albani)'
        basis = (f'Dasar: teks Arab hadis ini cocok dengan {FULL[b]} no. {n}. Derajat Sahih menurut Al-Albani '
                 '(korpus hadith-api) dan HadeethEnc.')
    basis += f" Terjemah Indonesia: HadeethEnc.com (id {r['id']})."
    if len(t) > 1500 or len(t) < 30:
        drop['len'] += 1
        continue
    if r['id'] not in WHITE and any(w in low for w in BLACK):
        drop['black'] += 1
        continue
    if r['filt'] and not any(k in low for k in FILTKW):
        drop['filt'] += 1
        continue
    key = re.sub(r'\W+', '', t.lower())[:90]
    if key in seen:
        drop['dup'] += 1
        continue
    seen.add(key)
    cats = [c for c in r['cats'] if c in LABEL]
    if not cats:
        drop['cat'] += 1
        continue
    tag = LABEL[cats[0]]
    ar = re.sub(r'\s+', ' ', INV.sub('', r['ar'])).strip()
    ex = clean(r['expl'])
    if len(ex) > 2400:
        ex = ''
    out.append(('H', tag, t, src, ar, ex, int(r['id']), basis))

kept = []
for h in out:
    if any(e in h[3] for e in EXCL_H):
        drop['excl-manual'] += 1
        continue
    kept.append(h)
# Sumber yang sama = hadis yang sama (riwayat berbeda dari HadeethEnc): pertahankan satu, utamakan yang punya renungan
bysrc = {}
for h in kept:
    bysrc.setdefault(h[3], []).append(h)
out = []
for src_, hs in bysrc.items():
    out.append(next((h for h in hs if rkey(h[3], h[2]) in REN), hs[0]))
    drop['dup-sumber'] += len(hs) - 1

ay = json.load(open(f'{SP}/data/ayat_final.json', encoding='utf-8'))
EXCL_A = ["QS. Al-Isra' [17]: 7", 'QS. Al-Qamar [54]: 22', 'QS. Al-Qamar [54]: 32', 'QS. Al-Qamar [54]: 40']
ay = [a for a in ay if a['src'] not in EXCL_A]

lines = ['# jenis|tema|terjemah|sumber|arab|penjelasan|latin|dasar|renungan  (A = ayat, H = hadis). Baris # diabaikan; '
         'baris baru ditulis dengan backslash-n.',
         '# Ayat: terjemah Kemenag RI (equran.id), teks Arab Uthmani. Hadis: HadeethEnc.com (derajat Sahih), diverifikasi ke '
         'korpus teks Arab. Renungan = catatan penulis, bukan teks dalil.']
miss = []
for a in sorted(ay, key=lambda x: (x['s'], x['a'])):
    ren = REN.get(rkey(a['src'], a['id']), '')
    if not ren:
        miss.append(a['src'])
    arab = re.sub('[ࣖ۞۩]', '', a['ar']).replace('  ', ' ').strip()
    lines.append('|'.join(['A', esc(a['tag']), esc(a['id']), esc(a['src']), esc(arab), '', esc(a['lat']),
                           'Dasar: terjemah Kemenag RI dan teks Arab Uthmani (equran.id).', ren.replace('|', '/')]))
for h in sorted(out, key=lambda x: (x[1], x[6])):
    ren = REN.get(rkey(h[3], h[2]), '')
    if not ren:
        miss.append(h[3])
    lines.append('|'.join(['H', esc(h[1]), esc(h[2]), esc(h[3]), esc(h[4]), esc(h[5]), '', esc(h[7]),
                           ren.replace('|', '/')]))
open(OUT, 'w', encoding='utf-8', newline='\n').write('\n'.join(lines) + '\n')
print('ayat', len(ay), 'hadis', len(out), 'KB', sum(len(l.encode('utf-8')) for l in lines) // 1024, dict(drop))
print('tanpa renungan', len(miss), miss[:60])
