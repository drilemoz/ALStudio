# Validação 0.1.385 — Estúdio de Narração

- Origem: ALStudio-v0.1.384-source.zip; versionCode 385 → 386.
- Teste Kotlin/JVM `tools/narration_center_smoke.kt`: passou (ordem, divisão em 12 falas, limite de 4.000 caracteres, fala excessiva sem truncamento, exclusão de intervalos inválidos, deduplicação e rotas).
- `tools/test_narration_center_385_contract.py`, `tools/validate_source.py` e `tools/check_version_sync.py`: passaram.
- Compilação Android, lint, testes instrumentados e chamadas Gemini reais: não executados. Ambiente sem Gradle/SDK Android; o workflow Gerar APK permanece intacto, salvo atualização de versão.
- Teste manual recomendado: abrir Legendas → ícone de voz no cabeçalho → central; alternar lotes; confirmar/cancelar importação; editar roteiro, visitar configurações Gemini e retornar; conferir que as legendas e áudio já salvo permanecem intactos. Testar em projeto vazio de legendas, textos longos e vídeos horizontais/verticais.
- Limites: roteiro de projeto em memória; salvamento explícito em disco utiliza armazenamento compartilhado existente do Estúdio de Voz. Os limites dos motores permanecem. Roteiro livre não preserva tempos individuais; a importação usa cursor (ou zero para o modo Projeto existente). Revisão documental dedicada, análise visual e mixagem dinâmica ficam para versões posteriores.
