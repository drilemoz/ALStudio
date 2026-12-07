# Validação 0.1.405

- Base: ZIP 0.1.404. Sem alteração de editor, assinatura ou dependências.
- Testes executados: `check_version_sync.py`, contratos `test_statistics_404_contract.py`, `test_statistics_405_contract.py` e smoke Kotlin/JVM `statistics_profiles_smoke.kt` com `StatisticsProfiles.kt` (domínios, HTTPS, parâmetros e ID de marca).
- Teste de instrumentação adicionado: `StatisticsBrandAndroidTest` (legado, isolamento, persistência, proteção contra troca e duplicação literal de link), pendente de execução Android.
- A marca padrão Meus canais conserva registros sem ID. Até 50 marcas e um perfil por plataforma por marca, 60 registros por plataforma/marca. Links são validados localmente; URLs equivalentes com grafias distintas não são necessariamente reconhecidas como duplicadas. Não há exclusão, backup ou coleta online nesta etapa.
- Verificar em dispositivo: troca de marcas, rotação, teclado, fontes grandes, cadastro e retorno ao painel, preservação dos registros existentes. Compilação Gradle/APK pendente (ambiente sem SDK Android/Gradle disponível).
