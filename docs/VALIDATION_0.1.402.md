# Validação 0.1.402 (versionCode 403)

- Base exclusiva: ALStudio-v0.1.401-source.zip. SDK 36, dependências, assinatura, cinco variantes e workflow preservados; apenas versão incrementada.
- Prévia rápida dedicada nas etapas de mixagem, legendas e exportação (ou ferramentas livres). Reutiliza player, camadas e mixagem de prévia do editor, com volume temporário, velocidade normal e navegação no cursor. Não conclui checklist, não altera projeto ou originais, não chama API nem exporta.
- Faixas extras preparadas sob demanda na prévia dedicada: intervalo ativo ou início nos próximos dois segundos. Editor tradicional e exportação conservam seus comportamentos. Indicador de narração baseado em metadados, não em nível acústico. A precisão e os efeitos são os da prévia rápida; confira trecho renderizado pela exportação.
- `narration_preview_smoke.kt`: compilação e execução Kotlin/JVM aprovadas; rotas, limites, janela de áudio, salto sem overflow e simulação de 120 capítulos em uma hora com no máximo duas faixas simultaneamente elegíveis (no cenário sem sobreposição significativa). Não é benchmark do Android.
- 28 contratos selecionados aprovados; validação estrutural e sincronização de versão aprovadas. `NarrationPreviewPolicyTest.kt` incluído para JUnit no CI, não executado aqui.
- Compilação Android, suíte integral, reprodução em dispositivo, precisão da mixagem e desempenho real permanecem pendentes; ambiente sem SDK/Gradle. Próxima etapa: otimização e estabilização (0.1.403).
