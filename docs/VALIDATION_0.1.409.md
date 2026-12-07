# Validação 0.1.409

Base: 0.1.408, versionCode 409.

- Smoke JVM: formato de URL e filtros, números ausentes/inválidos, limites de expiração.
- Contratos estáticos 404–409 e sincronização de versão.
- Testes instrumentados adicionados: parsing de JSON, inscritos ocultos, separação e expiração de cache. Não executados.
- Gradle/SDK Android e credencial real indisponíveis neste ambiente: não houve compilação nem consulta online.
- Dados públicos têm retenção limitada; expiração aplicada quando o app volta ao primeiro plano ou acessa o cache. Nenhuma garantia de limpeza enquanto fechado.
- Vinculação e armazenamento são operações locais distintas: se a gravação de métricas falhar, o vínculo confirmado permanece, e a consulta pode ser repetida.
