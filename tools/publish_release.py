"""Publikasi rilis ke GitHub (repo publik FaraCrea/1hari-1ayat_Release).

Pakai: python publish_release.py <versi, mis. 3.0> <berkas.apk> <berkas-catatan.txt>
Token dibaca dari tools/.github_token (di-gitignore, tidak pernah dicetak). Menambahkan baris "SHA256: ..." ke catatan;
aplikasi memverifikasi hash itu sebelum memasang pembaruan.
"""
import base64
import hashlib
import json
import os
import sys
import urllib.error
import urllib.request

REPO = 'FaraCrea/1hari-1ayat_Release'
HERE = os.path.dirname(os.path.abspath(__file__))
TOKEN = open(os.path.join(HERE, '.github_token'), encoding='utf-8').read().strip()
version, apk, notes_file = sys.argv[1], sys.argv[2], sys.argv[3]
tag = 'v' + version


def call(method, url, data=None, headers=None, raw=False):
    h = {'Authorization': 'Bearer ' + TOKEN, 'Accept': 'application/vnd.github+json', 'User-Agent': 'publish-release'}
    if headers:
        h.update(headers)
    body = data if raw else (json.dumps(data).encode('utf-8') if data is not None else None)
    req = urllib.request.Request(url, data=body, method=method, headers=h)
    try:
        with urllib.request.urlopen(req, timeout=300) as r:
            txt = r.read().decode('utf-8')
            return r.status, json.loads(txt) if txt else {}
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode('utf-8') or '{}')


# repo kosong belum punya commit: buat README awal supaya tag bisa dibuat
st, repo = call('GET', f'https://api.github.com/repos/{REPO}')
st, _ = call('GET', f'https://api.github.com/repos/{REPO}/commits?per_page=1')
if st == 409 or (isinstance(_, dict) and _.get('message') == 'Git Repository is empty.'):
    readme = ('# Widgets 1 Hari 1 Ayat & Hadis\n\nWidget layar utama Android: satu ayat atau hadis sahih, berganti otomatis.\n'
              'Dibuat oleh Fara Creative. Berkas APK ada di halaman Releases.\n')
    st, res = call('PUT', f'https://api.github.com/repos/{REPO}/contents/README.md',
                   {'message': 'README awal', 'content': base64.b64encode(readme.encode('utf-8')).decode()})
    print('README', st)

sha = hashlib.sha256(open(apk, 'rb').read()).hexdigest()
notes = open(notes_file, encoding='utf-8').read().strip() + '\n\nSHA256: ' + sha + '\n'
st, rel = call('POST', f'https://api.github.com/repos/{REPO}/releases',
               {'tag_name': tag, 'name': f'Versi {version}', 'body': notes, 'draft': False, 'prerelease': False})
print('release', st, rel.get('html_url', rel.get('message')))
if st not in (200, 201):
    sys.exit(1)
name = os.path.basename(apk)
up = rel['upload_url'].split('{')[0] + '?name=' + name
st, asset = call('POST', up, open(apk, 'rb').read(), {'Content-Type': 'application/vnd.android.package-archive'}, raw=True)
print('asset', st, asset.get('browser_download_url', asset.get('message')))
print('sha256', sha)
