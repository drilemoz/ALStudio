# Validação 0.1.386 — Revisão documental

- Base exclusiva: ALStudio-v0.1.385-source.zip; versionCode 386 → 387.
- Kotlin/JVM `tools/documentary_narration_smoke.kt`: aprovado (seis combinações, padrão, limites, conteúdo das instruções e proteção contra aplicar sugestão obsoleta).
- `tools/test_documentary_narration_386_contract.py`, `tools/test_voice_studio_286_contract.py`, `tools/test_narration_center_385_contract.py`, `tools/validate_source.py` e `tools/check_version_sync.py`: aprovados.
- Suíte completa `tools/run_source_regressions.py`: interrompida pelo limite de execução, após 26 grupos concluídos sem erro visível; não considerada aprovada.
- Gradle, SDK Android, lint, testes instrumentados e chamadas reais Gemini: não executados neste ambiente. A validação de fatos é humana: o prompt não garante fidelidade factual.
- Teste manual: Legendas → Narração → Usar lote no roteiro → confirmar → IA do roteiro → Revisão documental. Selecionar estilo/pessoa, confirmar consulta, alternar Original/Revisado, cancelar e reaplicar. Conferir legenda e tempos inalterados, seleção de áudio anterior limpa somente ao aplicar texto diferente, arquivo WAV preservado. Verificar ausência de chave, resposta inválida, cancelamento, conexão instável e saída acima de 4.000 caracteres.
- Padrão escolhido: Cicloviagem e primeira pessoa, alterável a cada consulta. Ainda não há perfil persistente. Revisão trabalha sobre o texto atual, sem vídeo ou identificação automática de locutores; lotes e limite de caracteres existentes permanecem.
