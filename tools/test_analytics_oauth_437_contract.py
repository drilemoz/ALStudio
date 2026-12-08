from pathlib import Path
p = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/alstudio/YouTubeAnalyticsDialog.kt'
s = p.read_text(encoding='utf-8')
start = s.index('Text("1. No mesmo projeto,')
end = s.index('", style = MaterialTheme.typography.bodySmall)', start)
text = s[start:end]
assert '\n' not in text, 'O tutorial OAuth não pode ter quebras literais numa string comum Kotlin'
assert text.count(r'\n') == 5
for i in range(2, 7):
    assert rf'\n{i}. ' in text
print('OK: tutorial OAuth com seis etapas e quebras de linha Kotlin escapadas')
