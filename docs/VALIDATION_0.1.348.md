# Validação 0.1.348 (versionCode 349)

Base: ALStudio 0.1.347. Janela horizontal em blocos de uma tela, com margem antes e depois; mantém o bloco selecionado e o de extensão. Não altera a escala, os índices de transições ou as mídias originais. Cache de galeria limitado a 12 MiB de alocação de bitmap; duas decodificações simultâneas, redução de quadros legados. Na API 26 a decodificação ainda produz um quadro integral temporário.

Executados: Kotlin/JVM com 6001 posições de rolagem, limites, interseção e estabilidade da janela; check_version_sync.py; contratos estruturais 342–346. Testes JUnit adicionados à suíte. Não executados: Gradle Android, testes de interface/arraste e medição de RAM no dispositivo. O filtro ainda percorre as listas de metadados; a otimização reduz composição, não implica garantia de consumo total de RAM. Não modifica o motor de exportação.
