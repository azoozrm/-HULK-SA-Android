from pathlib import Path
import hashlib,re,sys,zipfile,json
root=Path(__file__).resolve().parent
doc=(root/'Astra-V6-layout.html').read_bytes()
assert hashlib.sha256(doc).hexdigest()=='a83a5576c5e3a1db9d6f8fe097eab5846d3a50ce23ae193ba6e5214d7548e167'
data=json.JSONDecoder().raw_decode(doc.decode().split('const inventory=',1)[1])[0]
keys=re.findall(r'`#([A-Za-z0-9_-]+)`', (root/'states.md').read_text(encoding='utf8'))
assert len(keys)==len(set(keys))==319 and keys==[r['key'] for r in data]
print('Verified layout hash and 319 ordered fragments')
if len(sys.argv)==2:
    archive=Path(sys.argv[1])
    assert hashlib.sha256(archive.read_bytes()).hexdigest()=='b200e17b389d6a6d889122e597db189ee5802a6d6a1feb2849a539771cc3ef36'
    with zipfile.ZipFile(archive) as z:
        source=z.read('NEO4K-Horizon-Gold-V6.html')
    def split(buf, mime):
        parts=re.split(rb'data:image/'+mime+rb'\;base64,[A-Za-z0-9+/=]+',buf)
        assert len(parts)==6
        return parts
    assert split(source,b'webp')==split(doc,rb'svg\+xml')
    print('Verified byte parity outside the five substituted images')
