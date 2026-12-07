#!/usr/bin/env python3
"""Run every source regression and report all failures before failing CI."""
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]


def run(scripts, root=ROOT, annotations=True):
    failures = []
    for script in scripts:
        print(f'::group::{script.name}' if annotations else script.name, flush=True)
        try:
            result = subprocess.run([sys.executable, str(script)], cwd=root)
            if result.returncode:
                failures.append((script.name, result.returncode))
        except OSError as exc:
            print(str(exc), file=sys.stderr)
            failures.append((script.name, 1))
        finally:
            if annotations:
                print('::endgroup::', flush=True)
    print(f'Regressões: {len(scripts)-len(failures)}/{len(scripts)} concluídas sem erro de saída', flush=True)
    for name, code in failures:
        print(f'{"::error::" if annotations else "Falha esperada: "}{name}: código de saída {code}', flush=True)
    return 1 if failures else 0


if __name__ == '__main__':
    tools = ROOT / 'tools'
    scripts = [tools / 'validate_source.py', *sorted(tools.glob('test_*.py')),
               tools / 'ci70_kotlin_visibility_test.py', tools / 'ci72_media3_optin_test.py']
    sys.exit(run(scripts))
