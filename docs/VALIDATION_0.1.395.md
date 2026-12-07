# Validação 0.1.395 (versionCode 396)

- Base exclusiva: ALStudio-v0.1.394-source.zip.
- Teste Kotlin/JVM `narration_recovery_smoke.kt`: aprovado (checkpoint antes/depois, conflito, corrupção, isolamento, seleção econômica e limites).
- Contratos 385–395: 11 aprovados; contrato 388 atualizado para conferir a nova vinculação através do checkpoint.
- `validate_source.py` e `check_version_sync.py`: aprovados.
- Android/Gradle, JUnit Android, dispositivo, exportação real, falha de rede real e chamada Gemini: não executados. Suíte completa não executada.
- A recuperação é manual por restauração de plano; não é retomada da conexão ou do pedido remoto. Falha física entre WAV e associação pode deixar WAV desvinculado na biblioteca. Alterações fora da geração continuam com salvamento explícito. A reutilização usa configuração anterior.
- Modo econômico optativo por abertura da análise: máximo três JPEG de 60 KiB, sem garantia de representar todas as cenas. Modo normal preservado.
