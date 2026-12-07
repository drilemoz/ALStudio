# Validação 0.1.400 (versionCode 401)

- Base exclusiva: ALStudio-v0.1.399-source.zip. SDK 36, assinatura, dependências, cinco variantes e fluxo de publicação preservados.
- Organização visual: checklist em diálogo rolável, ajuda no cabeçalho, cursor recolhível, linhas compactas com descrições e altura mínima de 48 dp. A barra agora usa etapas conferidas + dispensadas, não posição. As regras de navegação, confirmação, recuperação e salvamento permanecem.
- `narration_guide_smoke.kt` e `narration_progress_smoke.kt`: compilação e execução Kotlin/JVM aprovadas.
- 17 contratos selecionados aprovados, incluindo o novo contrato 400 e os contratos 398/399 adaptados para a nova apresentação. `validate_source.py`, `check_version_sync.py` e `test_version_sync.py` aprovados.
- `NarrationCompact400AndroidTest.kt` incluído para verificar navegação no diálogo; ainda não executado. Sem Gradle/SDK Android disponíveis neste ambiente, compilação Android, teste de layout em diferentes tamanhos/fontes, suíte integral e exportação real permanecem pendentes.
- Estado visual de expansão e diálogos temporário; checklist persistente por projeto permanece. Sem novos motores de voz, API ou alteração de mídia.
- Próxima etapa: planejamento inteligente da narração (0.1.401).
