# ALStudio · versão 0.1.444 — Analytics compacto e calendário

Base exclusiva 0.1.443. Etapa 7/10: Analytics com período inicial de 90 dias, seletor no cabeçalho (7/28/90 dias ou datas personalizadas de 1 a 90 dias inclusivos, até ontem no Pacífico), consulta automática ao mudar período/tipo, ajuda contextual e atualização por ícone. Resumo em três colunas quando houver largura, horas estimadas e saldo de inscritos calculado somente com ganhos e perdas disponíveis; lista diária e por vídeo compactas. Horário da consulta separado do intervalo solicitado e do último dia retornado na consulta diária do canal. Resumo e vídeos usam uma consulta diária adicional para verificar cobertura; falha preserva o relatório e indica cobertura não confirmada. Cobertura do canal não garante cobertura por vídeo; dias ausentes não são zeros. Autorização silenciosa e central compartilhada preservadas; sem gravação de tokens ou relatórios, alterações de assinatura ou dependências novas. SDK 36, versionCode 445. Compilação Android, teste visual e APIs reais pendentes. Próxima etapa: sincronização automática unificada.

# ALStudio · versão 0.1.443 — Respostas e moderação compactas

Base exclusiva 0.1.442. Etapa 6/10: janela compacta com foto do autor, data e miniatura/título do vídeo de origem, reutilizando cache e metadados; campo de resposta acima das respostas públicas, Revisar resposta e Rejeitar lado a lado, informações técnicas no ?. Consulta pública automática ao abrir, independente do OAuth, atualização após envio confirmado e tentativa manual apenas em caso de falha; até cinco páginas de 50 respostas. Indicação Você baseada no ID oficial do autor retornado pela API. Permissões somente na central de configurações, recuperação silenciosa e verificações de proprietário/alvo preservadas; ações de escrita exigem revisão e confirmação, tentativa única e sem banimento. Rejeição confirmada fecha a janela e remove o comentário local. Sem novas dependências ou alteração de assinatura. SDK 36, versionCode 444. Compilação Android, teste visual e APIs reais pendentes. Próxima etapa: Analytics com calendário e padrão de 90 dias.

# ALStudio · versão 0.1.396 — Otimização para vídeos longos

Exportação: valida as janelas reais das faixas extras e agrupa WAVs marcados como narração com roteiro vinculado em sequências Media3 não sobrepostas, preservando recortes, lacunas, volume e efeitos por item. Faixas comuns e narrações sem roteiro ou sem extensão WAV reconhecível mantêm sequências independentes. Intervalos sobrepostos recebem sequências distintas. Busca binária dos intervalos de atenuação; lista virtualizada na normalização, duração do projeto calculada uma vez na filtragem e reaproveitamento da leitura de metadados de uma mesma URI nas legendas finais, com verificação prévia de limites e cancelamento entre leituras. Sem mudança de formato dos projetos, limite de geração, API, mídias originais ou fluxo de edição. A redução de sequências é comprovada no planejamento JVM; consumo de memória, comportamento de gaps e timestamps do Media3 e exportação longa no Android ainda precisam ser medidos. SDK 36, versionCode 397, cinco variantes e assinatura preservados. Última etapa da lista inicial; próximo desenvolvimento: Modo Narração exclusivo (0.1.397).

# ALStudio · versão 0.1.394 — Diário de viagem

Legendas → Narração → Diário de viagem. Até 200 registros privados por projeto, associados à posição do cursor, com data opcional, local, distância informada, condições da estrada e observações. Cadastro, edição e exclusão confirmada, persistência explícita em arquivo privado, proteção contra sobrescrever catálogo ilegível ou desatualizado. Sem GPS ou API. Selecione registros para prévia e importação como texto de referência no Estúdio de Voz; a revisão documental pode transformá-los em roteiro, sem narrar rótulos editoriais. Narrar pelas imagens → Adicionar contexto do diário: pré-seleciona os registros do intervalo, permite mudar seleção e acrescenta contexto sem sobrescrever notas existentes. Limite total de 4.000 caracteres por importação, sem truncamento; envio à IA apenas no fluxo existente mediante ação do usuário. Posições são referências editoriais e não acompanham cortes; data e distância são preenchidas manualmente. Diário não incluído no backup/exportação do projeto nesta etapa. SDK 36, versionCode 395, cinco variantes e assinatura preservados. Próximas etapas: recuperação e economia de internet (0.1.395), otimização de vídeos longos (0.1.396), depois organização em modo exclusivo de narração. Compilação Android pendente.

# ALStudio · versão 0.1.389 — Sincronização por cenas

No projeto, Legendas → Narração → Abrir roteiro livre → Capítulos → Sincronizar capítulos nas cenas. Exige todos os WAVs disponíveis e edição do capítulo registrada. Mede as durações reais, parte do cursor, prefere inícios de clipes e reserva intervalos das faixas extras existentes. Intervalo mínimo de 500 ms entre capítulos; se a preferência por cenas impedir o encaixe, tenta posicionamento contínuo nos espaços livres. Permite atravessar clipes, sem corte ou aceleração. Prévia com horários e cenas, inserção explícita e conjunta via cópias privadas e proteção contra projeto alterado e duplicação de URI. Não interpreta imagens, não reserva legendas nem música de fundo, não altera clipes ou WAVs, não chama IA. Cópias privadas podem permanecer se uma importação falhar; nenhuma faixa é confirmada antes do conjunto estar pronto. SDK 36, versionCode 390, cinco variantes e assinatura preservados. Próxima etapa: redução dinâmica do áudio ambiente (0.1.390). Compilação Android pendente.

# ALStudio · versão 0.1.385 — Estúdio de Narração

Atalho de narração no cabeçalho de Legendas. Central reúne gerador Gemini sincronizado, Vozes IA por legenda e Estúdio de Voz para roteiro livre. Lotes locais em ordem temporal, até 12 falas e 4.000 caracteres, com prévia e confirmação; falas maiores ficam isoladas e bloqueadas, sem truncamento. Roteiro de projeto em memória, separado do roteiro da Home; gravação em disco e biblioteca de WAV continuam usando os recursos explícitos existentes e compartilhados. A importação posiciona o cursor no primeiro trecho e não chama IA nem altera as legendas. SDK 36, versionCode 386, assinatura e cinco APKs preservados. Próxima etapa: revisão documental de roteiro (0.1.386). Compilação Android pendente.

## v0.1.47 (versionCode 48) · 28/10/2026
- **Galeria interna:** corrigida a falha `The coroutine scope left the composition`. Corrotinas canceladas por troca de tela/permissão são propagadas e deixam de aparecer como erro de carregamento da mídia.
- Indicador de carregamento não é encerrado por consulta antiga cancelada; troca de permissões limpa o estado de erro. Em falhas reais, exibe **Tentar novamente** e **Procurar no Android**, sem mostrar caminhos de mídia ou detalhes internos.
- Falhas reais de consulta e permissão registradas no Diagnóstico (quando ativado), com mensagens genéricas na interface. O cabeçalho TXT passa a ler a versão real instalada, em vez de exibir sempre 0.1.41. Preservados filtros, miniaturas, seleção múltipla, SAF e projetos existentes.
- Diagnóstico TXT (cujo cabeçalho era fixo em 0.1.41, independentemente da versão instalada) também mostrou `SecurityException` no player do editor; esse incidente é distinto da falha de ciclo de vida da galeria. Pode exigir nova seleção da mídia e autorização no Android.
- Testes unitários de mensagens de erro, regressão estrutural de cancelamento, versionamento sequencial. Build Android e teste real de concessão/revogação de permissões permanecem pendentes.

## v0.1.46 (versionCode 47) · 27/10/2026
- Transições: nove opções, mantendo Corte direto, Fade preto e Fade branco e adicionando Flash branco, Flash preto, Fade azul, Fade dourado, Preto e branco e Sépia. Usam RgbMatrix do Media3 por quadro, sem sobrepor sequências de vídeo.
- Nova seleção de efeitos em faixa horizontal, mini prévia animada a partir de quadros dos dois clipes e duração ajustável para efeitos ativos.
- Escolhas são rascunhos até **Aplicar**. Botão inferior **Aplicar** persiste e retorna ao editor; **Aplicar a todas as junções** replica o efeito/duração nos pares adjacentes, sem alterar clipes ou mídia original.
- Sem migração do schemaVersion 4; testes de matrizes e aplicação em lote adicionados. Exportação e aparência física ainda exigem build CI e teste Android.

## v0.1.45 (versionCode 46)
- **Exportação:** tela modal fullscreen com progresso Media3 real/indeterminado, tempo decorrido, etapas de renderização e cópia MediaStore, cancelamento com confirmação e sucesso fullscreen existente.
- **Pendente:** serviço foreground para exportação contínua em background e teste físico de Media3.

## v0.1.44 (versionCode 45) · 27/10/2026
- Galeria interna MediaStore integrada às entradas de mídia visual: Novo projeto, Adicionar vídeo, PiP (adicionar/substituir) e vídeo externo para Extração de áudio.
- Filtros Recentes/Vídeos/Imagens conforme finalidade, busca por nome/pasta, pastas, miniaturas sob demanda, seleção múltipla ordenada para clipes e atualização da biblioteca.
- Permissões específicas por tipo, suporte ao acesso parcial do Android 14+, reavaliação ao retomar e seletor do Android preservado para fontes não indexadas. Sem cópia automática de arquivos grandes.
- Projetos continuam em schemaVersion 4; testes unitários de busca/filtros e validação das rotas de importação.

## v0.1.43 (versionCode 44) · 27/10/2026
- Corrigido erro de compilação do workflow **Gerar APK ALStudio 37**: `MainActivity.kt` referenciava `savedName` e `savedVideo` na confirmação de exportação sem declarar o estado no escopo de `ExportScreen`.
- Estados `remember(p.id)` adicionados antes do callback `onSuccess`, com `savedVideo` explicitamente tipado como `Uri?`; a confirmação em tela cheia, Abrir, Compartilhar, Voltar ao editor e Fechar permanecem.
- Validação estrutural ganhou regressão específica para essas declarações e sua ordem; sem mudanças nos projetos, legendas, motor Media3 ou formato do MP4. Compilação Android e teste físico continuam pendentes.

## v0.1.42 (versionCode 43) · 27/10/2026
- Legendas exportadas: layout com largura até 90% do quadro e quebra de linha automática, em vez de uma textura longa que é cortada nas bordas.
- Tamanho exportado ajustado proporcionalmente à largura efetiva do vídeo; posição, estilo, tempos e texto salvos são preservados.
- Após salvar MP4 na galeria: confirmação em tela cheia, com ações Abrir, Compartilhar, Voltar ao editor e Fechar.
- Requer validação real com vídeos verticais/horizontais, fontes longas e efeitos animados.

## v0.1.41 (versionCode 42) · 21/10/2026
- Nova seção **Configurações > Diagnóstico**, desligada inicialmente e ativada manualmente, para capturar data e hora, tela ativa, toques aproximados (grade de 5%) e ações de navegação/salvamento.
- Captura falhas não tratadas, erros Media3 dos players, código/causa categorizada da exportação, extração de áudio e falhas ao salvar o relatório; logs internos limitados a 512 KiB com rotação.
- Visualização local, exportação TXT pelo seletor SAF, compartilhamento explícito pelo Android Sharesheet com FileProvider e exclusão com confirmação. Nenhum upload automático.
- Relatórios omitem textos digitados, legenda, nomes e URIs de mídia, IDs de projetos e conteúdo de arquivos; incluem modelo do aparelho/Android quando exportados. Modo não substitui o Logcat integral ou testes reais no dispositivo.
- Sem mudanças no schemaVersion 4, algoritmos de corte e codificação, projetos salvos e segredos. Build Android e testes físicos pendentes.

## v0.1.40 (versionCode 41) · 21/10/2026
- Corrigida provável causa do erro de exportação Media3 `ERROR_CODE_VIDEO_FRAME_PROCESSING_FAILED` com `width and height must be > 0`: `TimedSubtitleOverlay.getText()` retornava string vazia nos intervalos sem legenda e no primeiro frame de `Letra por letra`. O `TextOverlay` do Media3 tenta criar bitmap com largura zero nesse caso.
- A exportação usa caractere NBSP transparente de largura positiva quando nenhum texto deve aparecer, e define alpha 0 no overlay inativo; nenhum caractere adicional é gravado nos textos ou arquivos SRT.
- Acrescentados testes de regressão para legendas vazias, espaços/quebras de linha e texto visível. Mensagem de erro específica para falha de composição de quadro.
- Preservados corte, áudio, PiP, efeitos, projeto JSON schemaVersion 4 e o comportamento das telas. Compilação Android e exportação em aparelho ainda pendentes.

## v0.1.39 (versionCode 40) · 21/10/2026
- Exportação: preview de legendas/PiPs/fades e checagens de URI/recortes; erros Media3 com código e causa.

## Melhorias de interface v0.1.38 (versionCode 39)
- Tela Legendas: Salvar projeto e retornar à Home (sem exportar), junto de Nova e SRT.
- Efeitos em LazyRow circular; scroll nos dois sentidos e seleção apenas visual no rascunho do pop-up.
- Áudio: volumes de clipes recolhidos por padrão, faixa adicional compacta e confirmação de exclusão.
- Teste de layout em telas estreitas e reprodução/exportação ainda pendente no Android.

## Correção v0.1.36 (versionCode 37)
- Corrigida falha de escopo Kotlin no importador SRT da tela Legendas (`searchQuery`), que impedia Debug e Release no workflow 31.
- Adicionada checagem de regressão para a ordem do estado Compose. Build Android completo ainda pendente.

## Novidade v0.1.35 (versionCode 36)
- Prévia do vídeo ajustada à orientação/proporção real no editor, Corte, PiP, Legendas e Exportar. Videos mistos mudam a geometria conforme o clipe ativo.
- Legenda longa se adapta ao espaço disponível na prévia, sem alterar seu tamanho salvo nem renderização na exportação.
- Testar visualmente em retrato, paisagem, quadrado, orientação rotacionada e projetos com clipes mistos; build Android pendente.

## Novidade v0.1.34 (versionCode 35)
| Tela Legendas | Situação |
|---|---|
| Busca sem acentos/maiúsculas, resultado filtrado e numeração original | Implementado em código, pendente Android |
| Navegação anterior/próxima diretamente na prévia | Implementado em código, pendente Android |
| Exclusão confirmada e seleção de legenda sobrevivente | Implementado em código, pendente Android |
| Rejeição explícita de SRT acima do limite, sem importar parcial | Implementado em código, pendente Android |
| Nova legenda limitada à duração real do projeto | Implementado em código, pendente Android |

## Novidade v0.1.33 (versionCode 34)
| Tela Legendas | Situação |
|---|---|
| Prévia fixa no topo com ExoPlayer e arrasto da legenda | Implementado no código, pendente Android |
| Timeline horizontal geral virtualizada em janelas de 10s | Implementado no código, pendente Android |
| Lista compacta LazyColumn com editor ativo expansível | Implementado no código, pendente Android |
| Estilos/posição avançada recolhidos | Implementado no código, pendente Android |
| Importar SRT, compatibilidade de horários e schema 4 | Preservados, pendente regressão física |

# Escopo por recurso

| Recurso | No código desta entrega | Validação física |
|---|---|---|
| Tela inicial, Projetos, Ajustes/Geral/Tela/Sobre | Implementado | Pendente |
| Importação vídeos locais e persistência de URI | Implementado | Pendente |
| Adicionar e unir sequencialmente vídeos | Implementado no modelo/Transformer | Pendente |
| Definir início e fim e dividir clipes | Implementado no modelo/Transformer | Pendente |
| Mudar ordem e remover clipes | Implementado | Pendente |
| Prévia dos vídeos com ExoPlayer | Implementado | Pendente |
| Até 4 PiPs, Bottom Sheet inferior com 4 botões na mesma linha, posicionamento anticolisão e áudio individual | Implementado em código, sem build Android confirmado | Pendente |
| Controle de volume e música | Implementado no modelo e processo de composição | Pendente |
| Silenciar primeiro clipe | Implementado | Pendente |
| Corte de faixas adicionais por entrada/saída e posição no projeto | Implementado na v0.1.23, requer teste Android | Pendente |
| Transição corte direto | Implementado | Pendente |
| Fade preto/branco por clipe | Implementado no código, aguardando teste real | Pendente |
| Dissolvência real | Não disponível | Pendente |
| Exportação MP4 720p/1080p e MediaStore | Implementado no motor | Pendente |
| Progresso e cancelamento | Implementado | Pendente |
| Exportação em serviço de primeiro plano | Não | Pendente |

Os recursos novos da versão 0.1.11 ainda **não foram validados por compilação Gradle ou testes físicos**. A execução #3 comprovou compilação Kotlin na versão 0.1.2, que não abrange estas alterações. Manter classificação **alpha de desenvolvimento**.

| Painel PiP compacto, sem alça superior | Implementado no código 0.1.11 | Pendente Android |
| Horários editáveis (busca, início/fim) | Implementado no código 0.1.11 | Pendente Android |
| Sequência de PiPs + confirmação ao faltar tempo | Implementado no código 0.1.11 | Pendente Android |
| Confirmação de sobreposição com persistência por par | Implementado no código 0.1.11 | Pendente Android |

| Cortar e unir: prévia local, miniaturas, RangeSlider e cursor | Implementado no código 0.1.11 | Pendente Android |
| Marcar início/fim e Aplicar corte, desfazer da última aplicação | Implementado no código 0.1.11 | Pendente Android |
| Máscara de horário numérico compartilhada com PiP | Testes Kotlin/JVM locais | Pendente UI Android |

## Atualização de interface v0.1.12 (versionCode 13)
- Editor Cortar e unir simplificado com miniaturas clicáveis sob a prévia, barra de cursor independente e campo Tempo com busca automática por dígitos.
- Marcar fim apresenta aviso claro se o cursor não satisfaz início + 250ms.
- Ações Dividir, Desfazer, Antes, Depois, Excluir na mesma linha; desfazer da última operação de clipes nesta sessão.
- **Estado:** implementado no código; aguarda compilação Android e verificação física.

## Atualização v0.1.13 (versionCode 14)
- Loop infinito nas prévias Cortar e unir (clipe) e editor principal (playlist), até o usuário pausar.
- Seletor de velocidade de prévia em ambas as telas (0,25× a 2×). Velocidade não faz parte da exportação.
- Tutorial rápido logo abaixo dos controles de corte.
- **Pendente:** Gradle, Lint, teste visual, loop de playlist e sincronismo de PiPs em aparelho real.

## Novidades v0.1.14 (versionCode 15)
| Recurso | Código-fonte | Validação em APK |
|---|---|---|
| Alinhamento e retângulos nas faixas | Implementado | Pendente |
| Menu rápido de clipe, excluir, duplicar e volume individual | Implementado | Pendente |
| Legendas manuais e importação SRT | Implementado | Pendente |
| Fade preto/branco por par | Implementado (sem crossfade) | Pendente |
| Extrair áudio M4A/MP4 AAC | Implementado | Pendente |
| WAV/MP3 e dissolvência | Não implementados | Não aplicável |


## v0.1.15 (versionCode 16)
- Correção técnica de compilação: opt-in Material3 nas telas Editor/PiP e captura de largura da timeline. Funcionalidades da v0.1.14 preservadas.

## v0.1.22 (versionCode 23)
| Recurso | Código-fonte | Validação no Android |
|---|---|---|
| Lint Media3: helper com opt-in AndroidX | Implementado | CI pendente |
| APK ARM32, ARM64, x86, x86_64, universal | Gradle/CI configurados | CI pendente |
| Publicar somente APKs Release em GitHub Releases | Workflow configurado | CI pendente |
| Sem novo build em tag v* e sem duplicata em Actions Artifacts | Workflow configurado | Conferir ao publicar |

## v0.1.23: faixas adicionais de áudio

| Recurso | Código | Validação Android |
|---|---|---|
| Entrada/saída em arquivo AAC/MP4 e áudio importado, com posição na timeline | Implementado | Pendente |
| Pré-escuta específica do trecho e cancelar/salvar edição | Implementado | Pendente |
| Persistência de `sourceStartMs` e compatibilidade com JSON antigo | Implementado e testes de unidade | Pendente |
| Aplicar deslocamento de origem na exportação e prévia do editor | Implementado | Pendente |

## v0.1.24: interação visual no áudio

| Recurso | Implementação | Validação |
|---|---|---|
| Arrasto de faixa extra diretamente no editor (ao soltar salva posição) | Código | Teste Android pendente |
| Toque na faixa para editar o áudio selecionado | Código | Teste Android pendente |
| Alças esquerda, central, direita para entrada, posição e saída | Código com lógica isolada e testes | Teste Android pendente |
| Manter mínimo de 250 ms e limites de fonte/projeto | Lógica pura Kotlin | Unitários em CI pendentes |

## v0.1.25: legenda visual e posição temporal
| Recurso | Implementação | Validação |
|---|---|---|
| Posição de legenda relativa à área de vídeo sem dp fixos | Código, âncora Media3 equivalente | Fidelidade com exportação pendente |
| Arrastar legenda sobre quadro de referência | Código, grava ao soltar | Teste Android pendente |
| Ajuste de posição X/Y por 1% | Código e teste puro | Teste de UI pendente |
| Navegar no projeto em passos ±0,1 s/±1 s | Código e teste puro | Teste Android pendente |

## v0.1.26: edição temporal das legendas
| Recurso | Implementação | Validação |
|---|---|---|
| Seleção de legenda por ID na timeline do editor | Código | UI Android pendente |
| Arrastar início, centro e fim em pistas individuais | Código e lógica Kotlin testável | UI Android pendente |
| Persistência de início/fim ao soltar | Código, compatível com JSON v4 | Persistência em aparelho pendente |
| Proteger limites e trechos SRT curtos | Lógica pura Kotlin | Testes JUnit em CI pendentes |

## v0.1.27: personalização visual de legendas
| Recurso | Implementação | Validação |
|---|---|---|
| Cinco estilos rápidos e aparência individual | Código Compose + JSON | UI Android pendente |
| Fundo transparente/escuro/claro e negrito | Prévia Compose e Media3 TextOverlay | Renderização MP4 pendente |
| Copiar estilo para todas com confirmação | Código + lógica isolada | Teste Android pendente |
| Projetos antigos sem campos de estilo | Defaults e testes JUnit | CI e reabertura no aparelho pendentes |

## v0.1.28: fontes e contornos de legendas
| Recurso | Implementação | Validação |
|---|---|---|
| Três fontes locais em cada legenda | Compose + JSON e Media3 TypefaceSpan | Testar renderização Android |
| Intensidade e cor de contorno | Stroke Compose + LineBackgroundSpan no MP4 | Comparar prévia/exportação em 16:9, 9:16 e multilinha |
| Cópia de aparência e projetos antigos | Defaults e testes JUnit novos | Rodar no CI e reabrir projetos antigos |

## v0.1.29: apresentação avançada das legendas
- Sombra diagonal deslocada em 0–6 dp, preta ou branca, sem blur artificial; o valor zero mantém o estilo antigo.
- Espaçamento vertical entre linhas (100–160%) e alinhamento esquerdo/central/direito para textos com múltiplas linhas.
- A prévia usa Compose `Shadow`/`TextStyle`; a exportação usa spans de desenho/alinhamento e exige confirmação de fidelidade em aparelho.
- Leitura segura de campos opcionais e propagação para a ação de copiar aparência em massa.
