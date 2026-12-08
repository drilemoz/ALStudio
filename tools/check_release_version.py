#!/usr/bin/env python3
"""Fail closed on downgrades or reuse of a published version by a different commit."""
from __future__ import annotations
import argparse
import base64
import json
import re
import subprocess
from urllib.parse import quote
from pathlib import Path
from check_version_sync import check

ROOT = Path(__file__).resolve().parents[1]
# Highest source version already generated before the two series were unified.
MIN_VERSION = (0, 1, 448)
MIN_CODE = 449


def version_tuple(value: str) -> tuple[int, int, int]:
    if not re.fullmatch(r'(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)', value):
        raise ValueError(f'Versão inválida: {value!r}')
    return tuple(map(int, value.split('.')))


def guard(version, code, sha, releases, read_commit, read_code):
    current = version_tuple(version)
    if current < MIN_VERSION or code < MIN_CODE:
        raise ValueError('Versão inferior à base unificada 0.1.448 / 449.')
    tags = []
    for row in releases:
        if row.get('draft'):
            continue
        tag = row.get('tag_name')
        if isinstance(tag, str) and re.fullmatch(r'v\d+\.\d+\.\d+', tag):
            tags.append((version_tuple(tag[1:]), tag))
    if not tags:
        return
    latest, tag = max(tags)
    if current < latest:
        raise ValueError(f'Versão {version} inferior à release {tag}; não compilar nem publicar.')
    previous_code = read_code(tag)
    if not isinstance(previous_code, int) or previous_code <= 0:
        raise ValueError(f'versionCode da release {tag} inválido.')
    if current == latest:
        if read_commit(tag) != sha or code != previous_code:
            raise ValueError(f'{tag} já publicada por outro commit ou versionCode; incremente a versão.')
    elif code <= previous_code:
        raise ValueError(f'versionCode {code} precisa superar {previous_code} da release {tag}.')


def github_check(repo, sha, version, code):
    if not re.fullmatch(r'[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+', repo) or not re.fullmatch(r'[a-f0-9]{40}', sha):
        raise ValueError('Repositório ou SHA inválido.')
    def api(path, *flags):
        return json.loads(subprocess.check_output(['gh', 'api', *flags, f'repos/{repo}/{path}'], text=True))
    pages = api('releases?per_page=100', '--paginate', '--slurp')
    if not isinstance(pages, list) or not all(isinstance(page, list) for page in pages):
        raise ValueError('Resposta inesperada ao consultar releases.')
    def read_commit(tag):
        return api(f'commits/{quote(tag, safe="")}')['sha']
    def read_code(tag):
        result = api(f'contents/app/build.gradle.kts?ref={quote(tag, safe="")}')
        source = base64.b64decode(result['content']).decode('utf-8')
        version_name = re.search(r'versionName\s*=\s*"([^"\n]+)"', source)
        code_match = re.search(r'versionCode\s*=\s*(\d+)', source)
        if not version_name or version_name.group(1) != tag[1:] or not code_match:
            raise ValueError(f'Metadados do código da release {tag} inconsistentes.')
        return int(code_match.group(1))
    guard(version, code, sha, [row for page in pages for row in page], read_commit, read_code)
    # A pre-existing unpublished tag must also point to this very commit. Query all tags;
    # never treat a network/API failure as absence of the tag.
    tag_pages = api('tags?per_page=100', '--paginate', '--slurp')
    if not isinstance(tag_pages, list) or not all(isinstance(page, list) for page in tag_pages):
        raise ValueError('Resposta inesperada ao consultar tags.')
    for page in tag_pages:
        for item in page:
            if item.get('name') == 'v' + version and read_commit(item['name']) != sha:
                raise ValueError('Tag já pertence a outro commit; incremente a versão.')


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--repo', required=True)
    parser.add_argument('--sha', required=True)
    args = parser.parse_args()
    version, code = check(ROOT)
    github_check(args.repo, args.sha, version, code)
    print(f'OK: v{version} / {code} não regride releases nem reutiliza tag de outro commit.')


if __name__ == '__main__':
    main()
