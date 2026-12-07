# Validação 0.1.396 (versionCode 397)

- Base exclusiva: ALStudio-v0.1.395-source.zip.
- Kotlin/JVM: `narration_long_video_smoke.kt` aprovado (120 capítulos em uma hora, uma sequência; 100 lotes aleatórios com número mínimo de sequências e preservação integral dos intervalos; 10.001 consultas de envelope comparadas com a versão linear). `narration_ducking_smoke.kt` aprovado.
- 16 contratos selecionados aprovados, incluindo as 12 etapas 385–396, exportação, música, prévia e legendas. Contratos 391/393 atualizados para conferir cache de duração/metadados; não removem a validação do recorte ou da duração.
- `validate_source.py`, `check_version_sync.py` e `test_version_sync.py` aprovados (incluindo sete divergências artificiais).
- JUnit `NarrationExportLanesTest.kt` adicionado, não executado pelo Gradle. Android/Gradle indisponíveis no ambiente; testes físicos, exportação real (inclusive sequência com vários WAVs e gaps), medição RAM/tempo/bateria e suíte integral não executados.
- Agrupamento limitado a WAVs marcados como narração com roteiro vinculado; outros áudios permanecem independentes. Não altera volume, duração ou arquivos no projeto. O planejamento não comprova que Media3 renderizará os timestamps sem desvios: conferir MP4 com capítulos separados, contíguos, sobrepostos, diferentes volumes e recortes, além de vídeo longo no Moto G60, antes de declarar validado em produção.
- Próximo: Modo Narração exclusivo, começando pela centralização da navegação e reaproveitando os componentes existentes.
