# Validação 0.1.380 — versionCode 381

## Implementação

- O nome de exibição continua na preferência `overlay_library_names`, indexada pelo nome físico SHA-256/extensão. Renomear nunca move a mídia. O formato e a pasta `filesDir/overlay_library_v1` existentes permanecem inalterados.
- Índice de referências por URI, em IO, sem abrir ou decodificar mídia: catálogo atual e anterior, projeto em edição, rascunho recuperável (inclusive baseline desatualizada) e snapshots locais sem limite artificial de listagem. Cadastro ou backup inválido bloqueia exclusão. A cópia do catálogo anterior e snapshots históricos podem continuar protegendo arquivos depois da remoção de um projeto; não são apagados automaticamente para liberar uma mídia.
- Exclusão exige confirmação e revalidação dentro do mutex de importação. Não toca na galeria nem em pastas externas. Backups exportados manualmente fora do app não são indexados. Atualizações com mesma assinatura preservam arquivos e preferências; desinstalar ou limpar os dados do aplicativo não é uma atualização.
- Menu compacto com renomear, consultar referências e excluir; total da biblioteca, tamanho individual e busca preservados. Sem novos serviços ou chamadas Gemini.
- `diagnosticPlayer` movido para `PreviewMediaUtils.kt` sem alteração funcional, para preservar limite de modularização de `MainActivity.kt` (<800 linhas).

## Testes

- Contratos de biblioteca 373, 374, 379 e 380, recuperação, sincronização de versão, validação estrutural e empacotamento testados localmente.
- A tentativa de Gradle falhou antes de iniciar por ausência de Gradle 8.11.1 e wrapper JAR no ambiente. Android SDK também indisponível. Testes JUnit, instrumentação, Lint e assembleRelease não executados. Novo teste de instrumentação cobre renomear, referências ativas e salvas, backups, rascunho, cadastro corrompido e exclusão.
- CI, assinatura, cinco ABIs, seleção de atualização, SHA-256 e controles de download preservados. Validar no GitHub e no Moto G60 antes de usar em projetos importantes.

## Continuidade

0.1.381: favoritos, categorias, ordenação, filtros, busca e recentes; manter IDs físicos. 0.1.382: posicionamento de PiPs. 0.1.383: modelos de edição. 0.1.384: presets de legendas. 0.1.385: transcrição segmentada. 0.1.386: auditoria e refatoração.
