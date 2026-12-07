# Validação 0.1.407

- Base: ZIP 0.1.406, versionCode 408, SDK 36. Nenhuma dependência nova.
- Executados: contratos estáticos 404–407, sincronização de versão e sete casos negativos, smoke Kotlin/JVM de URLs e marcas (incluindo comparação de perfil, domínio e ID Facebook).
- Teste de instrumentação ampliado: resposta URL Context em camelCase e snake_case, sucesso, erro, perfil divergente, credenciais na URL e metadados ausentes. Ainda não executado.
- Gradle indisponível e wrapper sem JAR; compilação e teste Android pendentes. Nenhuma chamada real ao Gemini efetuada.
- O modo URL é padrão; Google Search é alternativa explícita. Uma chamada por confirmação, consumo separado, sem fallback automático. Apenas leitura confirmada da URL cadastrada é aceita (barra final e caixa do domínio toleradas). Redirecionamentos e normalizações diferentes podem ser rejeitados. A confirmação da leitura não prova a identidade, atualidade ou precisão de cada métrica. Resultado temporário, sem salvar automaticamente.
- Referência: https://ai.google.dev/gemini-api/docs/generate-content/url-context e https://ai.google.dev/gemini-api/docs/pricing.
