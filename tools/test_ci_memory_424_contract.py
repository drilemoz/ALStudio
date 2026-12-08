#!/usr/bin/env python3
"""Exercita a política de RAM e a execução de todas as tarefas, sem Android SDK."""
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory

root = Path(__file__).resolve().parents[1]
workflow = (root/'.github/workflows/android-apk.yml').read_text()
props = (root/'gradle.properties').read_text()
assert 'run: bash tools/ci_android_build.sh' in workflow
assert 'timeout-minutes: 90' in workflow
assert 'kotlin.compiler.execution.strategy=in-process' in props
assert 'org.gradle.parallel=false' in props and 'org.gradle.workers.max=1' in props
script = (root/'tools/ci_android_build.sh').read_text()
with TemporaryDirectory() as temp:
    d = Path(temp)
    mock = d/'gradle'
    mock.write_text('#!/bin/bash\nprintf "%s\\n" "$*" >> "$MOCK_LOG"\nexit "${MOCK_EXIT:-0}"\n')
    mock.chmod(0o755)
    mem, cgroup, cgroup_v1 = (d/name for name in ['meminfo','memory.max','memory.limit_in_bytes'])
    test_script = d/'ci.sh'
    test_script.write_text(script.replace('/proc/meminfo',str(mem)).replace('/sys/fs/cgroup/memory.max',str(cgroup)).replace('/sys/fs/cgroup/memory/memory.limit_in_bytes',str(cgroup_v1)))
    log = d/'calls'
    def run(gib, limit, fail=False):
        mem.write_text(f'MemTotal: {gib*1024*1024} kB\n')
        cgroup.write_text(str(limit*1024**3) if limit else 'max')
        log.write_text('')
        result = subprocess.run(['bash',str(test_script)], env={**os.environ, 'PATH':f'{d}:{os.environ["PATH"]}', 'MOCK_LOG':str(log), 'MOCK_EXIT':'1' if fail else '0'}, capture_output=True,text=True)
        return result,log.read_text().splitlines()
    for gib,limit,heap in [(7,None,'5g'),(16,None,'8g'),(32,7,'5g')]:
        r,calls=run(gib,limit)
        assert r.returncode == 0, r.stderr
        assert len(calls)==2
        assert all(f'-Xmx{heap}' in c and '--max-workers=1' in c and '--no-daemon' in c and '-Pkotlin.compiler.execution.strategy=in-process' in c for c in calls)
        assert all(task in calls[0] for task in [':subtitle-core:test', ':app:testDebugUnitTest', ':app:compileDebugAndroidTestKotlin', ':app:lintDebug'])
        assert ':app:assembleRelease' in calls[1] and ':app:assembleRelease' not in calls[0]
    r,calls=run(5,None)
    assert r.returncode!=0 and not calls
    r,calls=run(16,None,True)
    assert r.returncode!=0 and len(calls)==1
print('OK CI424: política 5/8 GiB, cgroup, runner insuficiente, tarefas preservadas e fail-fast')
