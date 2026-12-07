# Validação 0.1.397 (versionCode 398)

- Base exclusiva: ALStudio-v0.1.396-source.zip. Sem remoção de arquivos ou alterações em formato de projeto, dependências, assinatura e variantes.
- `narration_mode_smoke.kt` compilado e executado com `kotlinc`: retorno ao painel, rotas normais preservadas, galeria, restauração sem projeto, configuração Gemini e ferramentas filhas aprovados.
- 19 contratos selecionados aprovados (12 etapas anteriores de narração, Home, salvamento, galeria, retorno de áudio/voz, proteção de mídia e novo Modo Narração). Contratos históricos de retorno/salvamento ajustados para conferir os dois destinos condicionais, sem remover as verificações de proteção do rascunho.
- `validate_source.py`, `check_version_sync.py` e `test_version_sync.py` aprovados, incluindo sete divergências artificiais de versão.
- Teste JUnit de restauração do modo acrescentado ao EditorWorkspaceStateTest; não executado no Gradle. O ambiente não dispõe de Gradle/SDK Android configurados. Compilação Android, testes Compose/físicos, importação real, geração Gemini, exportação MP4 e suíte integral de testes não executados.
- A central é uma camada de navegação sobre o editor comum. Não marca etapas como concluídas automaticamente, nem persiste um progresso documental separado; a restauração de rascunho continua usando o editor existente. O cursor do painel é aproximado; use o editor para ajuste fino. Os limites e confirmações dos motores anteriores permanecem.
- Próxima fase sugerida: sequência de produção guiada, estado das etapas e retomada de trabalho sem duplicar os motores.
