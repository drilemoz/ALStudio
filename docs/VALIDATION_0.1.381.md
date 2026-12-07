# Validação 0.1.381 — versionCode 382

## Implementação

- `OverlayLibraryOrganization` centraliza normalização de busca (acentos e caixa), categoria única opcional, favoritos e ordenações. Recentes inclui mídias com seleção registrada e ordena pela última seleção, sem prazo de expiração; a seleção é registrada antes de fechar o diálogo, não comprova a conclusão da inserção no editor.
- `overlay_library_organization` guarda favorito, categoria e último uso por nome físico SHA-256/extensão. Mídias antigas recebem valores padrão sem migração. As referências, arquivos privados, nomes de exibição e deduplicação permanecem intactos. A exclusão limpa os metadados somente após a verificação de referências e remoção bem-sucedida.
- Opções de importação recolhíveis, três seletores compactos, contador, limpar filtros e indicação de favoritos/categoria. Categorias são derivadas das mídias, não existe cadastro separado de categorias vazias. Filtros e ordenação da sessão não são persistidos entre aberturas.
- Alteração de favorito/categoria atualiza apenas metadados, sem novo índice de projetos. Busca e ordenação reutilizam dados em memória, miniaturas continuam sob demanda. Sem novos serviços ou dependências.

## Validação

- Smoke Kotlin independente de Android: 14 verificações de busca, ordenação, filtros e categorias concluídas com sucesso.
- Teste JUnit e ampliação do teste instrumentado de persistência, proteção e limpeza de metadados adicionados ao projeto.
- Tentativa de `bash gradlew :app:testDebugUnitTest :app:lintDebug` bloqueada por ausência do Gradle 8.11.1. Android SDK e wrapper JAR indisponíveis; compilação Android, Lint, testes JUnit e instrumentados não executados. Validar no GitHub Actions e Moto G60.
- Identidade, SDK 36, workflow de cinco APKs, assinatura e atualização preservados.

## Continuidade

0.1.382: posicionamento preciso de PiPs (encaixe, margens e escala). 0.1.383: modelos reutilizáveis; 0.1.384: presets de legendas; 0.1.385: transcrição longa; 0.1.386: auditoria.
