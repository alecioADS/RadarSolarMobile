#!/usr/bin/env python3
"""Empacota exclusivamente os arquivos portáveis do Radar Solar."""
from pathlib import Path
import hashlib
import json
import shutil
import zipfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'entrega-professor'
TOP = ['.run', 'app/src', 'app/build.gradle.kts', 'gradle', 'tools', 'docs',
       'README.md', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties',
       'gradlew', 'gradlew.bat', '.gitignore']

def project_files():
    files=[]
    for name in TOP:
        p=ROOT/name
        files.extend([p] if p.is_file() else (f for f in p.rglob('*') if f.is_file()))
    return sorted({p for p in files if '__pycache__' not in p.parts and '.DS_Store' != p.name and not p.name.endswith(('.pyc','.jks','.keystore'))})

def code_digest():
    h=hashlib.sha256()
    for p in project_files():
        rel=p.relative_to(ROOT).as_posix()
        if rel.startswith(('docs/','tools/','.run/')) or rel=='README.md':continue
        h.update(rel.encode()+b'\0'+p.read_bytes()+b'\0')
    return h.hexdigest()

if __name__=='__main__':
    OUT.mkdir(exist_ok=True)
    apk=ROOT/'app/build/outputs/apk/debug/app-debug.apk'
    pdf=ROOT/'docs/Radar_Solar_Relatorio_Tecnico.pdf'
    assert apk.exists() and pdf.exists(), 'Gere o APK e o relatório antes de empacotar.'
    shutil.copy2(apk,OUT/'Radar_Solar.apk')
    shutil.copy2(pdf,OUT/pdf.name)
    archive=OUT/'Radar_Solar_Projeto_Android_Studio.zip'
    with zipfile.ZipFile(archive,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        for p in project_files():
            info=zipfile.ZipInfo('RadarSolar/'+p.relative_to(ROOT).as_posix(),(2026,11,30,12,0,0))
            info.compress_type=zipfile.ZIP_DEFLATED
            info.external_attr=((0o100755 if p.name=='gradlew' else 0o100644)<<16)
            z.writestr(info,p.read_bytes())
    manifest={'applicationId':'br.com.radarsolar','version':'1.0','variant':'debug',
              'source_sha256':code_digest(),'artifacts':{}}
    for p in (OUT/'Radar_Solar.apk',OUT/pdf.name,archive):
        manifest['artifacts'][p.name]={'size':p.stat().st_size,'sha256':hashlib.sha256(p.read_bytes()).hexdigest()}
    (OUT/'CONFERENCIA.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2))
    print(json.dumps(manifest,ensure_ascii=False,indent=2))
