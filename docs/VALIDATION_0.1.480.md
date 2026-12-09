# ALStudio 0.1.480 — validação

- Base: ALStudio-v0.1.479-source.zip.
- Central de áudio acessível pela Home e catálogo; edição, extração e biblioteca reutilizam callbacks existentes.
- Remoção do atalho Extrair e sanitização de preferências antigas; Músicas continua opcional. Mais e a configuração de linhas são preservados até a revisão do catálogo.
- 31/31 scripts de contrato selecionados (nomes contendo audio, music, home, compil, narration_mode, standalone ou version), incluindo o novo contrato test_audio_center_480_contract.py.
- 15 cenários do smoke Kotlin/JVM da política de atalhos aprovados.
- tools/validate_source.py e tools/check_version_sync.py aprovados.
- Compilação Android e testes físicos não executados (SDK indisponível neste ambiente); regressão global não executada.
