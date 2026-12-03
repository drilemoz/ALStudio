#!/usr/bin/env python3
"""Run the actual workflow shell with missing, invalid and valid signing inputs."""
import base64
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile

ROOT=Path(__file__).resolve().parents[1]
w=(ROOT/'.github/workflows/android-apk.yml').read_text()
assert w.index('name: Preparar assinatura persistente') < w.index('name: SDK Android API 36')
step=w.split('      - name: Preparar assinatura persistente\n',1)[1].split('\n      - name:',1)[0]
script='\n'.join(line[10:] for line in step.split('        run: |\n',1)[1].splitlines())
assert 'java tools/ValidateSigningKey.java' in script
names=('KEYSTORE_BASE64','KEYSTORE_PASSWORD','KEY_ALIAS','KEY_PASSWORD')
with tempfile.TemporaryDirectory() as directory:
    d=Path(directory)
    env={**os.environ,'RUNNER_TEMP':str(d),'GITHUB_ENV':str(d/'env'),'GITHUB_STEP_SUMMARY':str(d/'summary'),'GITHUB_REPOSITORY':'drilemoz/ALStudio',**dict.fromkeys(names,'')}
    def run(**values):
        return subprocess.run(['bash','-c',script],env={**env,**values},capture_output=True,text=True,cwd=ROOT)
    result=run()
    assert result.returncode and all(n in result.stdout for n in names),result
    assert not (d/'env').exists()
    result=run(KEY_ALIAS='test',KEY_PASSWORD='test')
    assert result.returncode and 'Secrets ausentes: KEYSTORE_BASE64 KEYSTORE_PASSWORD' in result.stdout,result
    creds=dict(KEYSTORE_PASSWORD='test-only-password',KEY_ALIAS='test',KEY_PASSWORD='test-only-password')
    result=run(KEYSTORE_BASE64='invalid!!',**creds)
    assert result.returncode and 'KEYSTORE_BASE64 inválido' in result.stdout,result
    assert not (d/'alstudio-release.p12').exists()
    if shutil.which('keytool') and shutil.which('java'):
        store=d/'test-only.p12'
        subprocess.run(['keytool','-genkeypair','-storetype','PKCS12','-keystore',str(store),'-alias','test','-keyalg','RSA','-keysize','2048','-validity','1','-dname','CN=Test only','-storepass',creds['KEYSTORE_PASSWORD'],'-keypass',creds['KEY_PASSWORD']],check=True,capture_output=True)
        encoded=base64.b64encode(store.read_bytes()).decode()
        result=run(KEYSTORE_BASE64=encoded,**{**creds,'KEY_PASSWORD':'wrong-password'})
        assert result.returncode and 'Keystore, alias ou senhas inválidos' in result.stdout,result
        result=run(KEYSTORE_BASE64=encoded,**creds)
        assert not result.returncode,result
        assert 'ANDROID_KEYSTORE_FILE=' in (d/'env').read_text()
        assert (d/'alstudio-release.p12').stat().st_mode & 0o777 == 0o600
        assert not (d/'alstudio-signing-check.csr').exists()
        assert creds['KEYSTORE_PASSWORD'] not in result.stdout+result.stderr
print('OK: assinatura antecipada, ausente, parcial, Base64 inválido e chave válida (com Java).')
