# Validação 0.1.401 (versionCode 402)

- Base exclusiva: ALStudio-v0.1.400-source.zip. Android SDK 36, dependências, assinatura, cinco variantes e workflow preservados (apenas versão incrementada).
- Planejamento consultivo por clipe com estimativa existente, preferência por finais de frases, metas de ocupação, horários sugeridos, avisos e cópia manual. Até 160 clipes e 120.000 caracteres. Roteiro ou capítulos já carregados; não altera o projeto, não chama API, não verifica conteúdo visual/acústico nem ocupação da timeline. Meta não redistribui nem corta automaticamente o texto. Plano temporário.
- `narration_scene_planner_smoke.kt`: compilação e execução Kotlin/JVM aprovadas, incluindo texto longo, Unicode, 160 clipes, excesso de duração, casos inválidos e 200 conjuntos aleatórios.
- `NarrationScenePlannerTest.kt` incluído para execução JUnit no CI; não executado neste ambiente.
- Contratos selecionados das ferramentas de narração, validação estrutural, sincronização da versão e sete casos negativos da sincronização aprovados.
- Compilação Android, testes físicos, validação visual, suíte integral e exportação real permanecem pendentes; não foram executadas chamadas ao Gemini.
- Próxima etapa: prévia integrada do vídeo narrado (0.1.402).
