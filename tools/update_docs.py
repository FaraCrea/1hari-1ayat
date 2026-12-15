"""Perbarui README repo dan badan rilis di GitHub (token dari tools/.github_token).

Pakai: python update_docs.py <versi rilis, mis. 3.2>
README diambil dari tools/README_github.md; badan rilis = catatan-<versi>.txt + panduan pasang + baris SHA256 lama.
"""
import base64
import json
import os
import re
import sys
import urllib.error
import urllib.request

REPO = 'FaraCrea/1hari-1ayat_Release'
HERE = os.path.dirname(os.path.abspath(__file__))
TOKEN = open(os.path.join(HERE, '.github_token'), encoding='utf-8').read().strip()
version = sys.argv[1]
CERT_HEX = '387dc18a2414d781d203d9c7d39ebd875695aa88a1ed5ffcc7c4560c9cd6720f'
CERT = ':'.join(CERT_HEX[i:i + 2].upper() for i in range(0, len(CERT_HEX), 2))


def call(method, url, data=None):
    req = urllib.request.Request(url, method=method, data=json.dumps(data).encode('utf-8') if data is not None else None,
                                 headers={'Authorization': 'Bearer ' + TOKEN, 'Accept': 'application/vnd.github+json',
                                          'User-Agent': 'update-docs'})
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return r.status, json.loads(r.read().decode('utf-8') or '{}')
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode('utf-8') or '{}')


readme = open(os.path.join(HERE, 'README_github.md'), encoding='utf-8').read()
readme = re.sub(r'`[0-9A-F]{2}(:[0-9A-F]{2}){31}`', '`' + CERT + '`', readme)
st, cur = call('GET', f'https://api.github.com/repos/{REPO}/contents/README.md')
payload = {'message': 'README: panduan pasang, sumber data, pembuat', 'content': base64.b64encode(readme.encode('utf-8')).decode()}
if st == 200:
    payload['sha'] = cur['sha']
st, res = call('PUT', f'https://api.github.com/repos/{REPO}/contents/README.md', payload)
print('README', st)

st, rel = call('GET', f'https://api.github.com/repos/{REPO}/releases/tags/v{version}')
old = rel['body']
sha_line = re.search(r'(?im)^.*sha-?256.*$', old).group(0).strip()
notes = open(os.path.join(HERE, '..', 'release', f'catatan-{version}.txt'), encoding='utf-8').read().strip()
guide = (
    '**Cara memasang (aplikasi di luar Play Store):** unduh APK, buka, lalu izinkan "pasang dari sumber ini" untuk Chrome/File Saya. '
    'Bila Google Play Protect menampilkan "Blokir aplikasi tidak dikenal" atau "Aplikasi belum diperiksa", ketuk Detail lalu '
    '"Tetap instal". Peringatan ini muncul untuk semua aplikasi di luar Play Store dan tidak berarti aplikasinya berbahaya. '
    'Di Samsung, matikan sementara Auto Blocker. Panduan lengkap ada di README repositori ini.\n\n'
    '**Pembuat:** Fara Creative. Instagram dan Threads: walau.hanya1ayat '
    '(https://www.instagram.com/walau.hanya1ayat/ , https://www.threads.com/@walau.hanya1ayat)\n\n'
    '**Sumber data:** terjemah Kemenag RI, HadeethEnc.com, hadith-api (Unlicense). Rincian hak cipta ada di README.\n\n'
    f'Sertifikat penandatangan (SHA-256): {CERT}')
body = notes + '\n\n' + guide + '\n\n' + sha_line + '\n'
st, res = call('PATCH', f'https://api.github.com/repos/{REPO}/releases/{rel["id"]}', {'body': body})
print('release body', st, len(body))
