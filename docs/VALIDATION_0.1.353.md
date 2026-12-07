# ALStudio · versão 0.1.353 — Atualização por arquitetura

O atualizador identifica as ABIs do APK instalado e do processo Android, prefere a variante específica arm32, arm64, x86 ou x86_64 e usa universal como alternativa. Para instalações universais, prioriza a ABI do processo. Exibe a variante real; mantém SHA-256, validação de pacote e versão e instalação consentida. Workflow já gera e verifica cinco APKs; sem alteração da assinatura. SDK 36, versionCode 354. Capítulos automáticos adiados para a próxima etapa. Build e publicação ainda não verificados nesta versão.

Testes de política de ABI e seleção de assets adicionados à suíte JUnit. Validação real de instalação depende do Android e GitHub Actions.
