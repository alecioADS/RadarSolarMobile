from pathlib import Path, PurePosixPath
import base64, hashlib, io, zipfile, sys
root=Path.cwd()
parts=sorted((root/'.delivery/parts').glob('part-*.b64'))
assert len(parts)==48, f'Esperadas 48 partes; recebidas {len(parts)}'
raw=base64.b64decode(''.join(p.read_text().strip() for p in parts))
assert hashlib.sha256(raw).hexdigest()=='ffee01bb495e2ab53c5e82dc1956b9409993ee10c656e68d6bf4c02de9248ad5'
with zipfile.ZipFile(io.BytesIO(raw)) as archive:
    assert archive.testzip() is None
    for info in archive.infolist():
        path=PurePosixPath(info.filename)
        assert path.parts[0]=='RadarSolar' and '..' not in path.parts and not path.is_absolute()
        target=root.joinpath(*path.parts[1:])
        if info.is_dir():
            target.mkdir(parents=True,exist_ok=True)
        else:
            target.parent.mkdir(parents=True,exist_ok=True)
            target.write_bytes(archive.read(info))
(root/'gradlew').chmod(0o755)
sys.path.insert(0,str(root/'tools'))
from package_delivery import code_digest
assert code_digest()=='7b1a017aa581c1c2ec721f75a7e645622a533e824e0a8653c7a7b3b1b6134983'
print('Arquivos restaurados e hash de fonte confirmado.')
