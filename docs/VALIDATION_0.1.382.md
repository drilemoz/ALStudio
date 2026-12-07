# Validação 0.1.382 — versionCode 383

- Controles de posição extraídos para `PipPrecisionControls`: nove pontos, margens de 0 a 10% do lado curto, alinhamento ao ponto mais próximo sob comando, setas com passos de 0,5%, 1% e 5%, coordenadas do centro e opção de sair do quadro pelas setas. Arraste existente continua livre; margem e passo são parâmetros temporários, não propriedades persistentes. Posição e escala são gravadas nos campos existentes. Margens podem ser menores que o pedido se a camada não couber; reavalie após mudar tamanho ou formato. Em formato automático com clipes de proporções diferentes, não há garantia de margem igual em todos os clipes.
- Escala fina de 1%, limite do slider por modo e maior tamanho sem corte (Ajustar, 100%, centralizado). Corrige recorte arredondado de conteúdo na prévia, preservando a borda de seleção.
- Colisões consideram o formato fixo de saída e centros efetivos. Confirmação existente permanece. A geometria de exportação continua compartilhando `OverlayEditorLogic`.
- Kotlin independente: 142 verificações aprovadas em três formatos, margens, passo, encaixe e colisões. JUnit adicional incluído. Contratos 280 e 281 atualizados para verificar o novo componente e conservar a margem padrão histórica de 4%.
- Tentativa de `bash gradlew :app:testDebugUnitTest :app:lintDebug` bloqueada pela falta de Gradle. Compilação Android, JUnit via Gradle, Lint, testes instrumentados e validação visual no Moto G60 pendentes.
- SDK 36, assinatura, pacote, cinco APKs, biblioteca privada e atualizador preservados. Sem migração ou novas dependências.

Próxima etapa: 0.1.383 — modelos reutilizáveis de edição.
