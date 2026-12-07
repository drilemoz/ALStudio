from pathlib import Path
from tempfile import TemporaryDirectory
from run_source_regressions import run

with TemporaryDirectory() as temp:
    root = Path(temp)
    failed = root / 'failed.py'
    passed = root / 'passed.py'
    failed.write_text('raise SystemExit(7)\n')
    passed.write_text('from pathlib import Path\nPath("ran.txt").touch()\n')
    assert run([failed, passed], root, annotations=False) == 1
    assert (root / 'ran.txt').exists(), 'runner stopped after first failure'
    assert run([passed], root, annotations=False) == 0
    assert run([root / 'missing.py'], root, annotations=False) == 1
print('OK: runner reports failures and continues subsequent checks')
