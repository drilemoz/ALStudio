# Validação 0.1.383 — versionCode 384

Base: ZIP 0.1.382. As mudanças de interface foram priorizadas após capturas do Moto G60; os modelos reutilizáveis serão a etapa 0.1.384, seguidos de presets de legendas, transcrição longa e auditoria.

- `AutoSubtitlePanel`: lista lazy, cartão com texto editável e horários, reprodução individual em ícone, menu de edição/divisão/união com as mesmas condições e callbacks anteriores. Prévia continua única e abaixo do cartão. Aviso de karaokê em linha separada. Sem mudanças nas requisições Gemini, horários ou exportação.
- `AutoSubtitleScreen`: espaço ponderado para a lista de revisão e botão Aplicar fora da área de rolagem.
- `PipScreen`: estado único da janela ativa. Posição, tamanho, duração, opacidade ou som exibidos exclusivamente; cabeçalho e confirmação fora da rolagem. Reutiliza controles e callbacks, incluindo precisão, colisões, duração e volume. Concluído fecha o painel; as alterações continuam aplicadas ao projeto pelo mecanismo existente.
- `LayersTabs`: altura mínima em vez de altura fixa nos atalhos compartilhados, rótulos adaptáveis e valores de tamanho, duração e opacidade na barra de PiP.
- Contratos 199 e 281 e validação estrutural atualizados para refletir a interface sem acordeão e altura variável. Novo contrato 383 e teste instrumentado `CompactSubtitleReview383AndroidTest` para união/divisão. Teste instrumentado ainda não executado.
- Tentativa de `bash gradlew :app:testDebugUnitTest :app:lintDebug` bloqueada: Gradle 8.11.1 não instalado. Compilação Android, Lint, testes instrumentados e validação visual no dispositivo pendentes.
- SDK 36, identidade, assinatura, cinco APKs, projetos e biblioteca privada preservados. Sem dependências novas.
