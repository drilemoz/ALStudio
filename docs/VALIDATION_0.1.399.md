# Validação 0.1.399 (versionCode 400)

- Base exclusiva: ALStudio-v0.1.398-source.zip. Sem mudanças nas dependências, SDK, formato de projeto, assinatura e variantes.
- `narration_progress_smoke.kt` e `narration_guide_smoke.kt`: Kotlin/JVM compilado e executado; confirmação, dispensa, bloqueios, codec, isolamento e invalidação aprovados.
- 16 contratos selecionados: aprovação, incluindo fluxo guiado anterior atualizado para a nova persistência, central, perfis, capítulos, mixagem, legendas, diário, Home e salvamento.
- `validate_source.py`, `check_version_sync.py` e `test_version_sync.py` aprovados.
- Teste instrumentado `NarrationGuideStoreAndroidTest.kt` incluído, ainda não executado. Gradle/SDK Android indisponíveis; compilação, testes físicos, suíte integral e exportação não executados nesta versão.
- Checklist independente do projeto; confirmações manuais não comprovam conteúdo ou exportação. Ausência de mídia/narração invalida etapas dependentes pelos metadados. Não recupera alterações de mídia/roteiro não salvas; reconfira após editar/descartar. Não integra backups, Save As ou limpeza de projetos excluídos.
- Próximo: organização visual e simplificação, 0.1.400.
