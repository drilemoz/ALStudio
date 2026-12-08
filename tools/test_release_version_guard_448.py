import unittest
from pathlib import Path
from unittest.mock import Mock, patch
from check_release_version import guard, github_check, version_tuple

SHA = 'a' * 40
OTHER = 'b' * 40

def release(version, draft=False, prerelease=True):
    return {'tag_name': 'v' + version, 'draft': draft, 'prerelease': prerelease}

class ReleaseGuardTest(unittest.TestCase):
    def check(self, version='0.1.448', code=449, rows=None, old_code=446, sha=SHA, old_sha=SHA):
        guard(version, code, sha, rows if rows is not None else [release('0.1.445')], lambda tag: old_sha, lambda tag: old_code)
    def test_next(self): self.check()
    def test_old_series(self):
        with self.assertRaises(ValueError): self.check('0.1.441',442)
    def test_low_code(self):
        with self.assertRaises(ValueError): self.check('0.1.448',442)
    def test_future_release(self):
        with self.assertRaises(ValueError): self.check(rows=[release('0.1.449')],old_code=450)
    def test_numeric_not_lexical(self):
        self.assertLess(version_tuple('0.1.99'),version_tuple('0.1.100'))
    def test_code_must_increase(self):
        with self.assertRaises(ValueError): self.check('0.1.449',449,rows=[release('0.1.448')],old_code=449)
    def test_same_commit_retry(self): self.check(rows=[release('0.1.448')],old_code=449)
    def test_same_version_other_commit(self):
        with self.assertRaises(ValueError): self.check(rows=[release('0.1.448')],old_code=449,old_sha=OTHER)
    def test_same_commit_wrong_code(self):
        with self.assertRaises(ValueError): self.check(rows=[release('0.1.448')],old_code=450)
    def test_drafts_ignored(self): self.check(rows=[release('0.1.999',draft=True),release('0.1.445')])
    def test_all_prereleases_checked(self):
        with self.assertRaises(ValueError): self.check(rows=[release('0.1.445',prerelease=False),release('0.1.449')],old_code=450)
    def test_no_releases(self): self.check(rows=[])
    def test_invalid_version(self):
        with self.assertRaises(ValueError): version_tuple('0.1.0448')
    def test_api_failure_closed(self):
        with patch('check_release_version.subprocess.check_output',side_effect=RuntimeError('network')):
            with self.assertRaises(RuntimeError): github_check('drilemoz/ALStudio',SHA,'0.1.448',449)
    def test_unpublished_tag_collision(self):
        with patch('check_release_version.subprocess.check_output',side_effect=['[[]]','[[{"name":"v0.1.448"}]]','{"sha":"'+OTHER+'"}']):
            with self.assertRaises(ValueError): github_check('drilemoz/ALStudio',SHA,'0.1.448',449)
    def test_ci_checks_before_compile_and_publish(self):
        root=Path(__file__).resolve().parents[1]
        ci=(root/'.github/workflows/android-apk.yml').read_text()
        cmd='python3 tools/check_release_version.py --repo "$GITHUB_REPOSITORY" --sha "$GITHUB_SHA"'
        self.assertEqual(ci.count(cmd),2)
        self.assertLess(ci.index(cmd),ci.index('Testes, Lint e compilar Release'))
        self.assertLess(ci.rindex(cmd),ci.index('gh release upload'))
        self.assertIn('group: alstudio-release-',ci)
        self.assertIn('cancel-in-progress: false',ci)

if __name__ == '__main__': unittest.main()
