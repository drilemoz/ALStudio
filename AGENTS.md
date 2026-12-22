# ALStudio · versão 0.1.515 — Controle musical por QR Code

Base 0.1.514. Músicas → Início ou Player → Controle remoto abre um diálogo compacto e rolável sobre a tela atual. “Neste celular” gera QR após autorização explícita; “Outro celular” lê QR pela câmera integrada, com código manual como alternativa. Somente códigos ALM1 válidos da rede privada são encaminhados ao protocolo AES-GCM existente. Mantém os comandos de reprodução e revogação/expiração do acesso (até uma hora), sem servidor externo. Fechar a janela libera a câmera e interrompe consultas periódicas, preservando o vínculo do controlador em memória enquanto a atividade existir e a sessão autorizada do serviço. O QR é protegido contra captura de tela e não é persistido. Permissão de câmera solicitada apenas ao ler, câmera opcional no manifesto. CameraX 1.4.2 e ZXing core 3.5.3. SDK 36, versionCode 516. Compilação e teste entre dois aparelhos pendentes; teste unitário de ida e volta QR/padding incluído.

# ALStudio · versão 0.1.514 — Compartilhamento integrado ao editor

Base 0.1.513. A tela de compartilhamento do Android utiliza o tema e os cartões compactos do app, mostra miniatura (API 27+), nome, duração e resolução disponível; permite criar projeto com o lote de vídeos válidos (até 32), ou selecionar um projeto salvo e posicionar na timeline usando a importação existente. Reutiliza cópias privadas, diálogo de nome/encerramento, PiP padrão e captura automática conforme ajustes. Preserva ferramentas por faixa de mídia: dividir, extrair, ouvir e cortar áudio; ação explícita para capturar último quadro mesmo com automação desligada. Encaminhamento em memória por ClipData com leitura, sem comandos externos de projeto; alterações pendentes em outro projeto exigem a decisão de saída existente. Não grava automaticamente projetos nem altera originais. O encaminhamento não é retomado após encerramento do processo; selecione novamente se necessário. SDK 36, versionCode 515. Compilação e testes no Android pendentes.

# ALStudio · versão 0.1.513 — Último quadro desde o primeiro vídeo

Base 0.1.512. Novos projetos capturam os quadros dos vídeos selecionados em fila serial antes de abrir o player, evitando concorrência inicial de decodificadores. O progresso de importação informa “Capturando o último quadro…”. Após publicar os PNGs, aviso discreto de sucesso, falha ou resultado parcial; sem confirmação adicional, inclusive para adições posteriores. Preserva o ajuste de ativação, captura limpa, exclusão de aberturas/encerramentos automáticos e pasta de imagens. Uma captura já publicada é mantida mesmo se a importação for cancelada depois. SDK 36, versionCode 514. Compilação e teste no Android pendentes.

# ALStudio · versão 0.1.512 — Último quadro automático

Base 0.1.511. Ajustes → Modelos automáticos → Salvar último quadro, ligado por padrão. Após aceitar vídeos na timeline, processa uma imagem por clipe de origem em fila serial no processo, mesmo antes de salvar o rascunho. Não inclui fotos, PiP, legendas, filtros, abertura ou encerramento automáticos. Usa índice do quadro final quando disponível e, como alternativa, o quadro decodificável mais próximo do fim. Galeria em Android 10 ou superior, pasta do app em Android 8/9. Sem diálogo de captura. Reabrir, reordenar e duplicar não iniciam tarefas. Importar novamente cria outro take. Encerrar o processo pode interromper a fila. SDK 36, versionCode 513. Compilação e teste físico pendentes.

# ALStudio · versão 0.1.511 — Exportação de vídeos

Base 0.1.510. A prévia de enquadramento libera a mídia quando recolhida, durante o teste de trecho ou a exportação, e recupera a posição ao reabrir. Mantém MP4, H.264, AAC e os três perfis. Conferência de fontes e leitura de duração de áudios extras em IO. Exibe FPS nominais disponíveis e sinaliza taxas diferentes. Testar trecho oferece início, meio e final com tempo e tamanho do MP4 de teste. Confere amostras, duração do contêiner e da faixa de vídeo quando disponível. Em caso de saída sem áudio, verifica se havia áudio original ativo. Não comprova sincronismo ou conteúdo audível. SDK 36, versionCode 512. Compilação e execução Android pendentes.

# ALStudio · versão 0.1.510 — Desfoque localizado

Base 0.1.509. Editor → Mais ações ou menu do clipe → Desfoque localizado: arraste para escolher região fixa no quadro original, ajuste a intensidade, compare Antes/Depois e aplique ao clipe ou aos vídeos existentes do projeto. Remoção reversível e histórico de edição. O efeito normalizado pertence ao clipe, acompanha cortes/duplicação, é processado em GPU antes de enquadramento e camadas; não altera arquivo fonte, legenda, áudio nem PiP. Uma região por vídeo, sem rastreamento; prévia aproximada de quadro estático no diálogo (não no player principal). A captura limpa ignora o efeito; a captura composta o mantém. SDK 36, versionCode 511, sem novas dependências. 327/327 verificações locais concluídas sem erro de saída (inclui reexecução pontual de contrato atualizado; Kotlin CLI indisponível). Testes JUnit e Android acrescentados, ainda não executados. Compilação Android e teste de exportação pendentes.

# ALStudio · versão 0.1.509 — Marca d’água e área segura

Base 0.1.508. Na tela de marca d’água, novo rascunho sugerido “Cena fictícia criada com IA”, tamanho 10 (antes 14), branco, opacidade 85%, contorno preto nível 1, inferior esquerdo. Botão de aviso recomendado preserva vínculo de clipe; alternativas de texto editáveis, tamanho 8–36. Nenhuma marca inserida automaticamente: exige Aplicar. Preserva texto, estilo, duração e presets existentes, enquadrando a marca renderizada dentro da zona segura (4% laterais, 6% superior, 15% inferior). Guia ativa apenas na prévia, referência aproximada, não garante cobertura de todos os controles das redes sociais. Novo bitmap de marca renderizado pela mesma classe no editor, prévia de exportação e Media3; preserva quebras manuais, fonte e opacidade, ajusta largura/altura e ancora a textura alinhada. Legendas comuns e arquivos já exportados não são modificados. SDK 36, versionCode 510, sem dependências novas. 326/326 verificações locais concluídas sem erro de saída (inclui reexecução pontual dos contratos atualizados; Kotlin CLI indisponível). Testes JUnit de geometria e Android de bitmap acrescentados, ainda não executados; teste físico de exportação e compilação Android pendentes.

# ALStudio · versão 0.1.508 — Visualizador de imagens interno

Base 0.1.507. Ao salvar o quadro, o URI do PNG publicado abre diretamente em janela interna, sem botão Abrir imagem ou aplicativo externo. Barra de título arrastável dentro dos limites da tela, maximizar/restaurar, fechar, zoom de pinça (1–5×), deslocamento limitado à imagem e ajuste à janela. Rodapé com resolução do arquivo e pasta de gravação. Home → Ferramentas → Ver todas → Arquivos → Visualizar imagem usa o seletor de documentos Android e reutiliza a janela; quatro atalhos principais mantidos. Leitura somente, em IO, com amostragem limitada a 2048 pixels por lado para conter memória; não modifica/regrava o arquivo original, nem a captura, projeto ou exportação. ImageDecoder desde API 28; BitmapFactory em API 26/27 (orientação EXIF legada não corrigida). Imagens animadas exibem somente quadro estático. Teste JUnit de amostragem/limites e teste Android de PNG, ampliação, restauração, fechamento e integridade do arquivo adicionados. SDK 36, versionCode 509, sem novas dependências. 325/325 verificações locais concluídas sem erro de saída (Kotlin CLI indisponível). Compilação Android, JUnit e testes no aparelho pendentes.

# ALStudio · versão 0.1.507 — Player de revisão e idiomas

Base 0.1.506. Revisão de legendas automática com um único player fixo acima da lista rolável, toque na frase para abrir a prévia pelo ícone, navegação anterior/próxima com rolagem para o trecho e fechamento independente. Vídeo respeita proporção de origem, com altura adaptativa e modo ampliado que reutiliza o mesmo ExoPlayer; cabeçalho, barra temporal e transporte ficam acessíveis, opções rolam horizontalmente e o texto verticalmente. Reouvir, reproduzir/pausar, repetir o trecho, busca entre clipes, velocidades 1×/0,75×/0,5× com pitch 1, contexto opcional de um segundo antes/depois limitado ao projeto. Usa os recortes locais, som dos clipes, ou escuta separada da narração selecionada. Pausa ao sair do primeiro plano e libera o player ao fechar. Apresenta original/tradução/ambas/ocultas, com rótulo de idioma quando identificado e pareamento somente por ID e intervalo exato; após divisão/união da tradução sem correspondência exata, informa a indisponibilidade do original. Apresentação bilíngue só para revisão, não altera texto, horários ou aparência de exportação; revisão individual/editável existente permanece. Ações Editar, Dividir e Unir compactas, preservadas as validações. Nenhuma chamada adicional ao Gemini na reprodução. SDK 36, versionCode 508, sem novas dependências. Testes JVM de janela, navegação, velocidade e pareamento adicionados; teste Android com vídeo de fixture para reouvir, navegar, ampliar e fechar. 324/324 verificações locais concluídas sem erro de saída (Kotlin CLI indisponível). Compilação Android, JUnit e testes no aparelho pendentes.

# ALStudio · versão 0.1.506 — Correção do diagnóstico Gemini

Base 0.1.505. A execução 84 do GitHub Actions compilou o aplicativo, mas falhou em dois dos 1.237 testes JUnit de GeminiRequestHint. A classificação consultava o campo opcional details sem proteger o retorno nulo de optJSONArray; agora aceita ausência, null, lista vazia e valor de tipo incorreto, mantendo a detecção de violações de campo para idiomas e a privacidade dos diagnósticos. Preservados os testes existentes; adicionado teste para esses formatos. Nenhuma mudança de interface, SDK 36, versionCode 507, sem novas dependências. 323/323 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Nova execução do GitHub Actions e teste real no aparelho ainda necessários.

# ALStudio · versão 0.1.505 — Estabilidade na captura e no Gemini

Base 0.1.504. Diagnóstico Moto G60 API 31: falha de quadro antes da gravação, HTTP 400 na transcrição e encerramentos históricos por baixa memória. Captura: pausa e libera os itens do player, preserva o instante, tenta leitura primária, MediaExtractor/MediaCodec YUV SDR e descritor. O codec alternativo busca quadro real próximo (até 250 ms), sem redimensionar, com rotação e cor SDR; HDR/BT.2020 e imagens acima de 12 MP não são tratados pelo fallback. O laço tem prazo de 12 segundos após iniciar e checa cancelamento; chamadas nativas bloqueantes do retriever/configuração não podem ser interrompidas imediatamente. Filtros checam cancelamento por linha, PNG parcial é descartado e arquivos temporários de prévia são isolados. PNG original já preparado é copiado sem recodificação. Modos limpo/sem PiP/completo e recuperação explícita por quadro-chave preservados. Gemini: idioma automático na transcrição normal, português apenas na amostra; arquivo remoto enviado como áudio com URI e MIME conforme exemplo oficial de Interactions, Flash-Lite mantém o formato generateContent. Diagnóstico HTTP lê no máximo 32 KiB e retém apenas categorias predefinidas, sem resposta bruta, texto de usuário, chaves ou URIs. Não repete HTTP 400 automaticamente. Essas mudanças tratam causas plausíveis, não provam a origem exata do erro anterior. SDK 36, versionCode 506, sem novas dependências. 323/323 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível); adicionados teste Android do codec com vídeo H.264 e teste JUnit do diagnóstico. Compilação, testes Android/JUnit e execução no aparelho/Gemini pendentes.

# ALStudio · versão 0.1.504 — Novo projeto e legendas compactos

Base 0.1.503. Novo projeto: vídeo final e risadas lado a lado, estados claros e atalho para Encerramento padrão; voltar reabre o diálogo com o nome e seleções válidas preservados. Legendas automáticas: projeto inteiro/trecho, identificação de vozes, tradução automática e destino em cartões com ícones e legendas; preservados limites, seleção de fonte e estado dos motores. Revisão: transcrição, intervalo, aparência, identificação, tradução e destino em fileiras compactas; tocar no cartão ou seta mostra as ações Ver trecho, Editar, Dividir legenda e Unir à próxima somente naquela legenda, sem menu de três pontos. A prévia individual, confirmação de divisão, regras de união, restauração de tradução e botão Aplicar fixo permanecem. Controles com estado semântico e área mínima de toque, respeitando escala de fonte e tema. SDK 36, versionCode 505, sem novas dependências. 322/322 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Compilação Android e testes no aparelho pendentes.

# ALStudio · versão 0.1.503 — Correção da compilação Android

Base 0.1.502. O log do GitHub Actions (execução 82) confirma que a compilação do aplicativo passou, mas a tarefa compileDebugAndroidTestKotlin falhou em HomeAboutPreviewAndroidTest.kt por import inexistente de androidx.compose.ui.test.onNode. onNode é um método do provedor de interações semânticas, acessado diretamente pela regra Compose. Removido apenas o import indevido, preservando os testes da lista completa e do catálogo. Regressão estática ampliada para impedir imports indevidos de onNode e onAllNodes. Todas as mudanças de interface da 0.1.502 continuam intactas. SDK 36, versionCode 504, sem novas dependências. 321/321 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Nova execução do GitHub Actions ainda necessária; Gradle/SDK ausentes no ambiente local.

# ALStudio · versão 0.1.502 — Início e menus simplificados

Base 0.1.501. A Home mostra a quantidade total de projetos e rola até o último, sem o limite anterior de cinco; as miniaturas são carregadas sob demanda pela lista lazy. Atalhos Editar áudio, Dividir vídeo, Vozes e Músicas abrem as ferramentas diretamente; ordem e visibilidade salvas são preservadas. Ver todas reúne ações diretas por categoria, incluindo Extrair áudio e Compartilhar arquivos. Voltar de uma ferramenta aberta pelo catálogo retorna ao catálogo; as centrais antigas de áudio e vídeo não são mais necessárias. Ajustes reorganizados em cinco grupos na mesma tela, preservando todas as rotas. Salvar quadro começa com Imagem limpa e Tratamento recolhido, amplia a prévia e mostra Antes/Depois apenas quando há tratamento ativo; os filtros, intensidade, salvamento fixo e modos de captura continuam disponíveis. Nenhuma migração ou exclusão de projetos/mídias. SDK 36, versionCode 503, sem novas dependências. 321/321 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Compilação Android, JUnit e teste no aparelho pendentes (Gradle/SDK ausentes).

# ALStudio · versão 0.1.501 — Captura limpa e pastas de mídia

Base 0.1.500. Câmera → Salvar quadro abre com Imagem limpa por padrão. Modos Imagem limpa (extração direta da fonte, inclusive em transição, sem camadas), Sem PiP (mantém legendas e marca-d’água) e Imagem completa (mantém camadas). Trocar o modo regenera a prévia do mesmo instante congelado. Filtros continuam disponíveis; a indicação Antes/Depois compara o tratamento, não os modos de captura. A captura não modifica o projeto nem o PiP automático da exportação. Camadas já gravadas na mídia de origem não podem ser removidas. O compositor ainda limita captura composta a 1080p no lado menor e não garante quadro fiel durante transições; a extração direta preserva a resolução original. Após salvar, é possível abrir o PNG em um visualizador. Android 10+ publica imagens em Pictures/ALStudio Imagens, MP4 em Movies/ALStudio Vídeos e áudios de divisão em Music/ALStudio Áudios, mantendo a subpasta Divididos da ferramenta de divisão. Exportações de áudio com seletor de documento continuam respeitando o destino escolhido. Android 8/9 mantém imagens na pasta externa privada do aplicativo. Não move nem apaga mídias anteriores; mantém PiP e demais modelos privados. SDK 36, versionCode 502. 320/320 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Testes Android, JUnit e geração do APK pendentes.

# ALStudio · versão 0.1.500 — Encerramento padrão

Base 0.1.499. Em Ajustes → Encerramento padrão, importe e confira vídeo e risada, ajuste duração e volume. Cópias privadas reutilizáveis, com salvamento automático das preferências. Novo projeto começa com duas opções desmarcadas. A risada ocupa o fim do conteúdo antes do encerramento, limitada à duração disponível. O vídeo final substitui o encerramento de compilação quando marcado. O PiP automático inclui o vídeo final. O posicionamento acontece ao criar o projeto. Após alterações na linha do tempo, confira a posição das faixas editáveis. Desvincular mantém as cópias para projetos anteriores. SDK 36, versionCode 501. Compilação e teste físico pendentes.

# ALStudio · versão 0.1.499 — Identificação e tradução de legendas

Base 0.1.498. Legendas automáticas → Online · Gemini: identifica o idioma original pelo conjunto do texto reconhecido (inclusive russo, ucraniano e bielorrusso; idiomas mistos ou incertos são sinalizados). Tradução automática ligada por padrão para português brasileiro; permite escolher o destino ou desligar a tradução mantendo a identificação. Revisão mostra idioma original, destino e ações Identificar idioma, Traduzir legendas e Restaurar original. Processamento adicional envia somente texto ao Gemini, pode consumir cota e não é garantido para frases ambíguas. Tradução contextual por lotes, válida somente com todos os índices de legenda, sem alterar tempos de frases, IDs nem locutores; não reutiliza marcações por palavra traduzida. Restauração durante a revisão recupera o original e descarta alterações feitas na tradução mediante confirmação. Refazer intervalos e sincronizar pelo áudio exigem restaurar a transcrição original. Recuperação após sair do aplicativo mantém o checkpoint da transcrição original, não a tradução não aplicada; é possível traduzir novamente. O motor offline Vosk não envia texto nem se apresenta como detector de idiomas. Corrige o prompt de revisão ortográfica para manter idioma original. SDK 36, versionCode 500, sem novas dependências. 318/318 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Testes JUnit adicionados, ainda não executados; compilação Android e teste real do Gemini pendentes.

# ALStudio · versão 0.1.498 — PiP automático permanente

Base 0.1.497. Configurações → PiP padrão permite importar imagem local ou selecionar imagem da biblioteca privada, ativar automatismo, escolher opacidade, posição, tamanho e margem, e visualizar a imagem real. Ao criar um projeto de edição/compilação/narração por importação de vídeos, a logo é incluída desde o início até o fim. A camada guarda um vínculo de duração independente do padrão global; após edição dos clipes, o rascunho atualiza sua duração. Desative o vínculo em Camadas → Duração para editar manualmente, ou remova a camada para aquele projeto. A imagem vinculada é protegida contra exclusão na biblioteca; referências de projetos antigos continuam protegidas após mudar a preferência. Não insere automaticamente vídeo PiP (logo permanente é imagem estática); vídeos manuais seguem regras anteriores. Outros PiPs podem ser adicionados sem considera-la na fila temporal, mantendo verificações espaciais. A configuração não altera projetos existentes. SDK 36, versionCode 499, sem novas dependências. 317/317 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível). Testes JUnit e Android de duração, persistência e proteção adicionados, ainda não executados. Compilação Android e testes no aparelho pendentes (Gradle/SDK ausentes).

# ALStudio · versão 0.1.497 — PiP padrão global

Base exclusiva 0.1.496. Configurações → PiP padrão: nove posições, tamanho de 5–100%, margem de 0–10% do lado curto do vídeo e prévia ilustrativa 9:16/16:9. Valores iniciais: 20%, canto superior direito e margem de 1%. Salvar padrão grava a preferência privada global; Restaurar padrão recupera os valores iniciais no formulário, com confirmação ao salvar. A escolha é aplicada a todas as novas camadas de imagem ou vídeo, inclusive da biblioteca, usando a proporção real da fonte e do projeto. Não insere mídias automaticamente, não altera projetos ou camadas existentes, e não redefine a posição/tamanho ao substituir um PiP. Ajustes individuais e regras de colisão continuam disponíveis. Em tamanhos grandes, a margem é limitada ao espaço disponível. SDK 36, versionCode 498, sem novas dependências. 316/316 verificações de regressão concluídas sem erro de saída; Kotlin CLI indisponível. Incluídos testes JUnit de geometria e navegação e teste instrumentado de persistência, ainda não executados. Compilação Android e testes em aparelho pendentes (Gradle/SDK ausentes).

# ALStudio · versão 0.1.496 — Captura de quadro visual

Base exclusiva 0.1.495. Ao abrir Salvar quadro, a reprodução pausa e congela o instante e projeto. A tela ocupa o espaço disponível, com prévia real da captura original/composta (inclui PiP, legendas e marca d'água quando ativos), comparação Antes/Depois, sete filtros em botões compactos, descrição do efeito, ajuste 0–100% com barra e passos de 5%, restauração, dimensões reais do PNG e rodapé Salvar/Cancelar fixo. Em telas altas, o quadro permanece visível durante a rolagem dos ajustes; em telas baixas o conteúdo inteiro pode rolar. Prévia local reduzida, até 960 px no lado maior usando amostragem por potência de dois, com filtro cancelável por linha e pequena espera para mudanças rápidas. O efeito visual da prévia reduzida pode diferir do PNG em resolução cheia.

A captura completa fica em PNG temporário privado; o arquivo da galeria é criado somente ao confirmar, usando exatamente a captura congelada e os filtros existentes na resolução integral (a captura composta mantém sua política de resolução Media3). O cache é limpo ao cancelar/salvar/sair e temporários órfãos são removidos no próximo processo. Se a prévia falhar, o usuário pode tentar novamente ou usar a gravação existente, inclusive alternativas explícitas de renderização ou quadro-chave conforme os erros. Sem screenshot da tela, sem novas dependências, sem alteração do vídeo original, dos projetos, do PiP de 20% ou do serviço de exportação em segundo plano. SDK 36, versionCode 497. 315/315 verificações de regressão concluídas sem erro de saída (Kotlin CLI indisponível); compilação Android e testes JUnit/instrumentados pendentes, Gradle/SDK não instalados neste ambiente.

# ALStudio · versão 0.1.495 — Exportar em segundo plano e PiP de 20%

Base exclusiva 0.1.494. Exportação final MP4 (incluindo projetos com PiP, risadas, legendas, compilação e narração), divisão de vídeo, extração rápida e no editor de áudio e recorte de áudio usam serviço Android em primeiro plano durante o processamento. Botão Continuar em segundo plano minimiza a atividade sem sair da tela de trabalho, solicita notificações no Android 13+ quando necessário e mantém o resultado na tela ao retornar. As notificações informam etapa e progresso real quando disponível, com toque para retornar. Serviço não exportado, iniciado por ação do usuário, tipo mediaProcessing no Android 15+ e dataSync no Android 10–14, compatível com API 26+, wake lock temporário de até seis horas, interrupção explícita e liberação ao concluir, falhar ou cancelar. Motores iniciam após promoção do serviço e o MP4 continua com salvamento indivisível. O aplicativo não promete retomar operações após fechamento forçado, morte do processo ou perda de permissão de mídia; sair/cancelar da ferramenta continua cancelando. Prévias e amostras não acionam serviço; operações de biblioteca musical já têm serviço próprio. Geração de IA, download de modelos e compartilhamento Wi-Fi têm ciclo próprio e não foram migrados nesta versão.

Novos PiPs (imagem e vídeo, inclusive biblioteca) começam com escala 20%, ajustados no canto superior direito e margem de 1% do lado curto calculada com a proporção real da fonte e do vídeo. Atalhos de posição começam em 1% (0% encosta na borda). Sobreposições, posições e tamanhos salvos, substituições e regras de colisão existentes são preservados. SDK 36, versionCode 496. Sem novas dependências. 314/314 verificações estáticas concluídas sem erro de saída (Kotlin CLI indisponível); Gradle e SDK Android ausentes no ambiente, compilação e teste físico pendentes. Incluídos teste JUnit de geometria e teste Android de promoção/minimização/conclusão do serviço, ainda não executados.

# ALStudio · versão 0.1.494 — Recuperação da captura de quadros

Base 0.1.493. O diagnóstico real do Moto G60 (Android 12, v0.1.492) registrou retorno nulo em VideoFrameSaver.save:23. A captura tenta o quadro mais próximo no instante solicitado com BitmapParams ARGB_8888, assinatura padrão e descritor de arquivo (cada tentativa libera o retriever). O instante permanece limitado à duração conhecida. O mesmo leitor atende ao MP4 composto. Se as tentativas diretas falharem, oferece duas alternativas explícitas: renderização compatível pelo Media3 no instante escolhido (recodificação e resolução podem mudar) ou quadro-chave aproximado, com alerta de que pode ficar fora do trecho cortado. PNG do original sem redimensionamento; o quadro composto mantém as regras anteriores de resolução. Filtros preservados na alternativa, e o nome identifica quadro-chave. Diagnóstico distingue abertura, decodificação, filtro, codificação, armazenamento e memória, sem registrar caminhos. Limpeza de saída parcial e liberação de bitmap. SDK 36, versionCode 495. Compilação Android e teste no aparelho pendentes.

# ALStudio · versão 0.1.493 — Corte de vídeo

Base 0.1.492. Arraste as alças amarelas para manter a seleção ou use Remover antes e Remover depois no cursor. Um dedo busca o quadro. Dois dedos ampliam e deslocam a régua até 16×, com janela mínima de 500 ms ou duração do clipe se menor. Ver tudo restaura a régua. A onda usa picos do áudio de origem, com processamento em segundo plano limitado a fontes de até 30 minutos e 40 segundos de análise. Sem onda disponível o corte continua. Os horários do clipe aceitam segundos ou minutos e segundos com até três casas decimais. Passos por quadro aproximados pelo FPS nominal. Prévia com velocidade e repetição opcional, sem efeito no arquivo exportado. Excluir trecho abre seleção laranja com confirmação. Histórico de marcações, divisões e remoções. SDK 36, versionCode 494. Build e testes físicos pendentes.

# ALStudio · versão 0.1.492 — Extração e player de áudio

Base 0.1.491. A extração rápida mostra as etapas de processamento e gravação do M4A, com percentual do Media3 quando disponível e avanço por bytes na gravação. O resultado permite ouvir no player de Músicas ou abrir em outro aplicativo. O editor de áudio também oferece ouvir após salvar. O Android pode oferecer o ALStudio em Abrir com para content:// com MIME audio/* e leitura concedida. Compartilhar continua aceitando áudio e vídeo, com opção de ouvir arquivos de áudio. A reprodução usa a fila do serviço existente e reaproveita a faixa por URI. Abertura externa não importa o arquivo para a biblioteca. Acesso temporário sujeito ao provedor de origem. SDK 36, versionCode 493. Compilação e validação em aparelho pendentes.

# ALStudio · versão 0.1.491 — Altura dos cards de Músicas

Base 0.1.490. Na tela inicial de Músicas, os cards de ação têm altura mínima de 72 dp, os atalhos de Player e Playlists de 108 dp e os indicadores da biblioteca de 88 dp. Os itens de uma mesma linha acompanham o mais alto. Espaçamento ampliado e textos com quebra de linha. Mantida a rolagem. SDK 36, versionCode 492. Compilação e validação visual em aparelho pendentes.

# ALStudio · versão 0.1.490 — Risadas no final do vídeo

Base exclusiva 0.1.489. Editor → Áudio → Risadas no final → Adicionar risada. Importe um arquivo de áudio local pelo seletor Android para a biblioteca privada reutilizável, selecione, ouça e ajuste duração e volume. Padrões: até 3 segundos e 55% de volume, ajustáveis. O trecho começa no zero do áudio e é alinhado automaticamente ao fim da timeline no momento de salvar, sem estender o vídeo. Salvar no vídeo registra uma faixa de áudio adicional e retorna ao editor; exporte normalmente em MP4. A mixagem original, clipes e mídia de origem são preservados. Não inclui risadas de fábrica, não requer internet nem dependências novas. Edição posterior da duração da timeline usa as regras existentes de faixas de áudio. SDK 36, versionCode 491, assinatura e etapas do workflow preservadas. Compilação Android, testes unitários Kotlin e teste físico pendentes.

# ALStudio · versão 0.1.489 — Correção CI 71

Base exclusiva 0.1.488. O log do workflow 71 de 15/12/2026 registrou 307/308 regressões aprovadas; test_music_integration_336.py falhou na contagem antiga de Activities com intent-filter. O teste passa a validar exatamente MainActivity (MAIN/LAUNCHER) e SharedMediaActivity (SEND/SEND_MULTIPLE, DEFAULT, audio/* e video/*), incluindo cinco casos negativos. Manifesto, código funcional, filtros PNG, controle musical remoto, dependências, assinatura e etapas do workflow preservados. SDK 36, versionCode 490. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.488 — Tratamento de quadros PNG

Base exclusiva 0.1.487. A câmera no editor abre seleção de filtro e intensidade, com Original como padrão. Melhoria automática, redução de ruído, nitidez, suavização, contraste e saturação; processamento local por linhas depois da decodificação do quadro direto ou composto. Mantém dimensões e PNG; vídeo e projeto intactos. Sem prévia comparativa, reconstrução generativa, recuperação de detalhes ausentes ou alterações de dependências. Se composição falhar, a confirmação existente salva somente o original sem tratamento. SDK 36, versionCode 489. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.487 — Compartilhamento nativo de áudio e vídeo

Base exclusiva 0.1.486. O ALStudio aparece no menu Compartilhar do Android para audio/* e video/* (SEND e SEND_MULTIPLE). Recebe URIs content com concessão explícita de leitura, inspeciona as faixas e oferece as ferramentas existentes: ouvir e recortar áudio, dividir vídeo, extrair áudio M4A. Vídeos sem faixa de áudio oferecem somente divisão. Até 32 itens de mídia compartilhados com seleção individual na sessão, sem processamento em lote. Não recebe links, imagens, documentos ou arquivos genéricos. Sem cópia automática, envio externo ou alteração de projetos/originais. As permissões de compartilhamento são temporárias; formatos e limites dos motores atuais permanecem. A central de transferência Wi-Fi da versão anterior permanece separada. SDK 36, versionCode 488, pacote, assinatura, dependências e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.486 — Compartilhar arquivos

Base exclusiva 0.1.485. Home → Ver todas → Compartilhar arquivos. Envio individual pelo seletor Android, até 512 MiB, Wi-Fi privado, código independente de 256 bits, sessão de um envio, espera de até dois minutos, blocos autenticados AES-GCM, SHA-256 e confirmação de recepção. Recebimento temporário no cache; salvar pelo seletor Android ou descartar. Sem acesso remoto a pastas, sincronização automática, internet, retomada ou transferência em segundo plano garantida. Mantenha as telas abertas. SDK 36, versionCode 487, pacote, assinatura, dependências e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.485 — Controle musical remoto

Base exclusiva 0.1.484. Músicas → Controle remoto na Home e no Player. O aparelho receptor autoriza sessão temporária (até uma hora), vinculada ao IPv4 privado Wi-Fi, com código aleatório de 256 bits e comandos/respostas autenticados e cifrados AES-GCM. O controlador consulta título e artista, toca/pausa e avança/retrocede na fila existente. Não envia áudio nem controla outros apps, não funciona pela internet; não persistimos o código. Revogação encerra a autorização, e o serviço de mídia precisa permanecer ativo. Operações de arquivos bloqueiam comandos de reprodução. SDK 36, versionCode 486, pacote, assinatura, dependências e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.484 — Revisão da unificação

Base exclusiva 0.1.483. Preserva o estado da Home com SaveableStateProvider, incluindo o menu de origem ao voltar das ferramentas de áudio, vídeo e voz; mantém a central aberta ao voltar da biblioteca musical. Reinicia o scroll ao trocar de painel e acrescenta descrições às ações. Atualiza os contratos de regressão e o teste Android da Home para a navegação unificada, incluindo retorno à origem. Preferências, projetos, motores, pacote, assinatura, SDK 36 e dependências preservados. VersionCode 485. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.483 — Catálogo por categorias

Base exclusiva 0.1.482. Home com até quatro atalhos em uma linha (Áudio, Vozes, Vídeo, Músicas), sem Mais redundante. Ver todas permanece disponível mesmo com todos os atalhos ocultos. Catálogo apresenta as três centrais com descrições e acesso à personalização; biblioteca musical fica na Central de áudio e no atalho opcional. Personalização mantém ordem e visibilidade, retorna ao catálogo ao fechar; a preferência antiga de linhas não é mais usada nem removida. Novo projeto mantém os três modos de criação. Rotas, motores, projetos, pacote, assinatura, SDK 36 e dependências preservados. VersionCode 484. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.482 — Central de voz unificada

Base exclusiva 0.1.481. A Home e o catálogo abrem a mesma Central de voz com abas Gerar áudio, Minhas vozes e Catálogo. Selecione explicitamente Gemini (internet/API) ou o laboratório Pocket TTS/Sherpa (offline). A engrenagem reúne os acessos aos modelos e configurações offline e Gemini. A biblioteca, laboratório e ajustes offline abrem diretamente na página correspondente, com retorno à central; o catálogo e estúdio Gemini permanecem intactos. Retorno dos ajustes Gemini ao estúdio ou central preservado; a aba permanece selecionada. Não há síntese automática, motor comum de geração, fallback entre motores ou envio novo; cadastro PT ainda manual. Atalhos, projetos, SDK 36, assinatura, pacote e dependências preservados. VersionCode 483. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.481 — Central de vídeo

Base exclusiva 0.1.480. A Home e o catálogo abrem a mesma Central de vídeo, com divisão de vídeo e extração de áudio. A extração reaproveita a mesma ação da Central de áudio, sem duplicar rota, motor ou processamento. Fechar/Voltar retorna à origem do menu. Edição, compilação e narração continuam em Novo projeto. Atalhos, preferências, projetos, SDK 36, assinatura, pacote e dependências preservados. VersionCode 482. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.480 — Central de áudio

Base exclusiva 0.1.479. A Home abre a Central de áudio com edição, extração de áudio de vídeo e biblioteca musical, reutilizando as rotas existentes. O catálogo direciona à mesma central e Voltar retorna ao catálogo quando aberto por ele. O atalho Extrair é removido da grade e das preferências; ocultá-lo anteriormente não oculta a central. Músicas permanece atalho opcional. Preserva a ordem/visibilidade dos demais atalhos, quantidade de linhas, projetos, SDK 36, assinatura, pacote e dependências. VersionCode 481. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.479 — Criação de projetos unificada

Base exclusiva 0.1.478. Novo projeto abre seletor de edição, compilação e vídeo narrado; reutiliza os fluxos originais de nome, mídia, abertura do editor, introdução/encerramento e seleção de projetos narrados. Remove atalhos duplicados de compilação e narração na grade, catálogo e personalização; preferências antigas são sanitizadas, mantendo ordem, visibilidade e número de linhas dos demais atalhos. Mais/Ver todas permanece nesta etapa; centrais de áudio, vídeo e voz ainda pendentes. SDK 36, versionCode 480, pacote, assinatura e dependências preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.478 — Tela inicial compacta

Base exclusiva 0.1.477. Home com Novo projeto em destaque, grade de até duas linhas, menu Mais/Ver todas, agrupamento das três funções de voz, personalização persistida (ordem, visibilidade, linhas e restaurar padrão), projetos recentes compactos e menu de ações. Duplicação cria novo ID de projeto e compartilha referências de mídia existentes, sem copiar arquivos físicos. Exclusão individual e global mantêm confirmação; ajustes apenas na navegação inferior. Preserva rotas, SDK 36, assinatura, pacote e dependências; versionCode 479. Compilação e teste visual Android pendentes.

# ALStudio · versão 0.1.477 — Revisão do assistente de voz

Base exclusiva 0.1.476. Bloqueia a navegação durante seleção do destino de referência Pocket TTS até receber o resultado; cancelamento libera o assistente. Reutiliza cópia WAV validada e cancelável na exportação da referência e no cadastro guiado. Recolhe ajustes técnicos do motor e esclarece que a seleção da voz PT não confirma vínculo com o WAV original. Preserva pacote, assinatura, SDK 36 e dependências; versionCode 478. Cadastro PT ainda manual. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.476 — Exportação dos testes de voz

Base exclusiva 0.1.475. Exportação explícita de cópias WAV do teste offline no assistente compartilhado e no laboratório; referência original disponível no assistente pode ser salva separadamente. Seletor Android, consentimento, nome sugerido aleatório, validação PCM16 anterior à escrita, cópia em blocos, cancelamento e preservação dos arquivos de origem. Bloqueia troca de texto, voz e saída pela navegação existente enquanto exporta. Não envia automaticamente, mas o provedor selecionado pode sincronizar; falhas podem deixar arquivo parcial no destino, com aviso. Sem alteração de timeline, dependências, pacote, assinatura ou workflow de compilação. Cadastro português ainda manual no auxiliar. SDK 36, versionCode 477. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.475 — Comparação original e clone

Base exclusiva 0.1.474. Na etapa Teste do assistente compartilhado, compare o WAV original e o teste offline em cartões lado a lado, com duração e taxa de amostragem validadas, reprodução alternada (sem sobreposição), estados de preparação, parada, conclusão e erro. Original inglês usa referência da biblioteca; PT usa WAV temporário da sessão, quando disponível. O player não apaga referências emprestadas; o clone temporário continua descartado ao editar texto ou sair. Reprodução interrompida ao minimizar. Nenhuma nota automática de similaridade, transcrição ou exportação nova; vozes PT cadastradas sem WAV local não têm original disponível. Cadastro PT ainda manual no auxiliar. SDK 36, versionCode 476, pacote, assinatura e workflow preservados, sem dependências novas. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.474 — Cadastro guiado Pocket TTS

Base exclusiva 0.1.473. No assistente PT, após gravar/importar/extrair, autorize explicitamente a exportação, prepare o motor e modo avião sem redes, toque Salvar WAV e abrir Pocket TTS, selecione pasta local pelo Android, importe o WAV no auxiliar e salve a voz. Volte ao assistente, busque vozes e confirme a seleção; novos IDs aparecem primeiro e são apenas sugestões, não prova de associação com o WAV. Referência privada e fluxo anterior preservados; cópia exportada permanece no destino até exclusão pelo usuário. Em caso de falha de escrita, confira e remova eventual arquivo parcial. Sem API pública de cadastro automático confirmada no Pocket TTS 0.5.7 (manifesto upstream expõe SEND apenas para texto); não há clonagem PT nativa nem importação automática. Nenhuma dependência nova; SDK 36, versionCode 475, assinatura, pacote e workflow preservados. Compilação e teste físico pendentes. Etapa 5 parcial.

# ALStudio · versão 0.1.473 — Extração de referência de vídeo

Base exclusiva 0.1.472. Assistente compartilhado ganha seletor de vídeo, ao lado de importar áudio, e extrai localmente somente a primeira faixa de áudio (sem decodificar imagens). Reutiliza conversão WAV PCM16 mono 16 kHz, pré-escuta, exportação, consentimento, cancelamento e preservação da referência em falhas. Vídeo com faixa de áudio decodificada de 3–30 s, até 128 MiB e prazo cooperativo de 45 s; áudio continua limitado a 32 MiB e rejeita vídeos no seletor de áudio. Rejeita vídeo sem áudio, arquivo sem faixa de vídeo e silêncio. Não há separação de falantes, remoção de música ou recorte automático; use trecho autorizado. Cadastro PT ainda manual no auxiliar. SDK 36, versionCode 474, pacote, assinatura e workflow preservados; compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.472 — Importação e conversão de referência

Base exclusiva 0.1.471. Assistente compartilhado importa áudio pelo seletor existente (WAV, MP3, M4A/AAC e demais codecs Android compatíveis), converte localmente para PCM16 mono 16 kHz, permite ouvir/parar e salvar WAV. Limites: 3–30 segundos decodificados, 32 MiB de entrada, prazo cooperativo de 45 s, até 96 kHz e 8 canais; rejeita silêncio e vídeo. Não recorta áudio longo automaticamente. Cancelamento, limpeza de temporários, referência anterior preservada se falhar e consentimento renovado em substituições. Sem dependências novas, envio automático, extração de vídeo ou integração direta do cadastro PT. SDK 36, versionCode 473, pacote, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.471 — Gravador integrado de voz

Base efetivamente fornecida 0.1.469; reconstrução das decisões da 0.1.470 (ZIP não fornecido), central compacta em duas colunas, ajustes e diagnóstico, mais gravador PCM16 mono 16 kHz, 3–30 s, permissão sob demanda, cronômetro, cancelamento e pré-escuta, WAV temporário e exportação explícita. O fluxo local inglês/servidor usa o WAV na biblioteca; português ainda exige importação manual e seleção da voz no auxiliar. Sem clonagem direta PT nova, sem dependências novas ou envio automático de áudio. SDK 36, versionCode 472, pacote, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.469 — Diagnóstico final de voz

Base exclusiva 0.1.468. Diagnóstico local compartilhado entre ajustes da central e editor: arquitetura, assinatura do auxiliar, presença do ZIP (não confirma importação), estado estrutural do Sherpa, alerta de memória e busca explícita de vozes PT offline com cancelamento. Mostra perfis ainda disponíveis no motor sem sintetizar ou alterar projetos. Retorno aos ajustes preservado. Português nativo, compilação e teste físico pendentes. SDK 36, versionCode 470, pacote, assinatura e workflow preservados.

# ALStudio · versão 0.1.468 — Revisão de usabilidade de voz

Base exclusiva 0.1.467. Menus compactos compartilhados pela central e pelos ajustes do editor, ícones e cabeçalho adaptável. O laboratório retorna à origem (menu, ajustes ou biblioteca); ajustes do editor retornam ao menu anterior; voltar no assistente respeita a etapa. Rascunho do assistente mantido em memória durante a ida aos modelos, com reinício ao começar outro cadastro ou sair. Referência e consentimento continuam validados antes de salvar; não persiste rascunho após encerramento do processo. Nenhuma alteração de síntese, pesos, dependências, timeline ou assinatura. Português exige auxiliar. SDK 36, versionCode 469 e workflow preservados. Compilação e teste visual no Android pendentes.

# ALStudio · versão 0.1.467 — Geração individual e em lote organizada

Base exclusiva 0.1.466. Editor com abas Esta fala e Lote, seleção de voz em catálogo separado, configuração técnica recolhida em Ajustes, teste local opcional, aviso de substituição de faixa, limite de texto validado na interface e cancelamento da geração offline. Lote mostra as próximas dez falas e vozes, quantidade restante, confirmação do snapshot revisado e progresso/cancelamento fixos. Preserva síntese, vínculo, transação, volume e proteções existentes; não adiciona fallback online nem dependências. Português ainda exige motor auxiliar. SDK 36, versionCode 468, pacote, assinatura e workflow preservados. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.466 — Laboratório de voz compacto

Base exclusiva 0.1.465. Seletor pesquisável de vozes offline com lista de altura limitada, contador de texto, consentimento e indicadores de prontidão preservados. Player temporário com posição real do MediaPlayer, controle de ouvir/parar, exclusão e estados de preparação/conclusão/erro. Mostra duração, tempo de síntese medido, segundos de áudio por segundo de geração, taxa de amostragem, canais e tamanho WAV. Alterações no texto, voz ou revogação do consentimento descartam o resultado anterior; validação WAV cancelável. Não mede RAM, não exporta WAV e não modifica projetos. Sem dependências novas ou fallback online. Português ainda exige auxiliar. SDK 36, versionCode 467, pacote, assinatura e workflow preservados. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.465 — Biblioteca visual de vozes

Base exclusiva 0.1.464. Catálogo compartilhado pela Home e editor: busca por nome/motor sem distinção de acentos, filtros Todas/PT/Local/Servidor, ordenação por nome, cartões e menu de ações. Renomear preserva ID, motor, referência e vínculos dos projetos. Exclusão exige confirmação e preserva WAVs já gerados e a voz auxiliar; vínculos antigos podem ficar indisponíveis para nova geração. A biblioteca independente abre o laboratório com a voz offline selecionada, mantendo consentimento e geração local; o editor conserva o teste existente e indica a voz vinculada à fala/personagem atual. Sem novos pesos, APIs ou dependências. SDK 36, versionCode 466, pacote, assinatura e workflow preservados. Compilação Android e testes físicos pendentes; português ainda exige motor auxiliar.

# ALStudio · versão 0.1.464 — Assistente de clonagem de voz

Base exclusiva 0.1.463. Assistente compartilhado na Home/central e editor, com quatro etapas: motor, referência, nome e autorização, teste opcional após salvar. Português usa referência cadastrada no auxiliar, busca offline e revalidação na gravação do perfil; inglês e servidores opcionais do editor usam importação WAV existente. Testes offline com pré-escuta temporária, duração, tempo e cancelamento, sem alterar projetos. Modelos continuam nos ajustes; voltar da preparação reabre o assistente sem preservar rascunho. Sem gravação de microfone ou extração de vídeo no wizard nesta versão. SDK 36, versionCode 465, assinatura e workflow preservados. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.463 — Downloads de voz independentes

Base exclusiva 0.1.462. Coordenador único por processo com escopo de aplicação, estado observável, um download por vez, progresso e cancelamento. APK auxiliar, ZIP português e modelo Sherpa inglês reutilizam os validadores e instalação existentes; a navegação não é bloqueada durante download. Home e central mostram progresso; retorno atualiza o estado dos arquivos. Importação, exportação e instalação manual continuam vinculadas à tela. Não há serviço em primeiro plano, persistência de fila ou retomada após encerramento do processo. Português continua exigindo motor auxiliar. SDK 36, versionCode 464, assinatura e workflow preservados. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.462 — Configurações de voz separadas

Base exclusiva 0.1.461. Cria ajustes independentes para português, Sherpa e servidor HTTPS, disponíveis pela Home e pelos ajustes existentes. Reutiliza o mesmo painel Sherpa no editor e na central sem duplicar modelos; download, importação de pasta/ZIP, remoção e cancelamento. Editor separa páginas de modelos, cadastro PT e servidor, com cabeçalho fixo e retorno. Endereço HTTPS pode ser salvo explicitamente; token apenas na sessão do editor. Mantém biblioteca, geração offline, timeline e laboratório. Downloads continuam vinculados à tela nesta etapa; wizard e gerenciador em segundo plano ainda pendentes. Português ainda exige auxiliar. SDK 36, versionCode 463, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.461 — Central independente de Vozes IA

Base exclusiva 0.1.460. Adiciona cartão Vozes IA na Home sem alterar os seis atalhos existentes e entrada Vozes IA offline nos ajustes. Rota sem projeto, com retorno à origem e páginas separadas para modelos portugueses, cadastro/teste PT e biblioteca compartilhada. Laboratório usa apenas perfis Pocket offline existentes, autorização explícita, texto até 400 caracteres, pré-escuta temporária, tempo de geração e duração WAV, cancelamento e limpeza. Reutiliza motores e biblioteca, sem fallback online nem alteração de projeto. O editor não mostra servidor sem voz selecionada nem rótulo Gerando durante download. Português ainda exige auxiliar; a instalação do modelo Sherpa inglês continua no editor nesta etapa. Downloads continuam vinculados à tela e não rodam em segundo plano; wizard e migração completa dos ajustes são etapas futuras. SDK 36, versionCode 462, pacote, assinatura e workflow preservados. Compilação e teste físico pendentes.

# ALStudio · versão 0.1.460 — Correção do CI 63

Base exclusiva 0.1.459. Corrige o contrato estático test_voice_mix_subtitle_pages_304_contract.py: verifica o snapshot latestProject após preparação assíncrona, a igualdade com current antes da revisão, redução do volume usando latest.clips e salvamento da revisão com as faixas do mesmo snapshot. Não altera a implementação da clonagem nem desativa regressões. Log CI 63: 284/285 verificações passaram, a compilação não iniciou. SDK 36, versionCode 461, pacote, assinatura e workflow preservados. Português nativo, compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.459 — Validação WAV dos motores offline

Base exclusiva 0.1.458. Valida WAV PCM16 gerado pelos motores Sherpa e português auxiliar antes de retornar o arquivo, incluindo RIFF, tamanho, formato, quadros completos e sinal audível, com leitura de 16 KiB e cancelamento cooperativo; validação do auxiliar em dispatcher IO. Em falha mantém limpeza e preserva timeline. Sem pesos, dependências novas ou fallback online. Investigação do runtime multilíngue: o motor auxiliar usa PocketTTS.cpp com JNI e ONNX Runtime; o código remoto não pôde ser obtido neste ambiente para compilação, e o português nativo permanece pendente. SDK 36, versionCode 460, pacote, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.458 — Diagnóstico de compatibilidade neural

Base exclusiva 0.1.457. Acrescenta ferramenta local `tools/probe_pocket_model.py` para testar um pacote Sherpa confiável com o executável de desktop fornecido pelo usuário, validação dos sete arquivos, tokenizadores, referência consentida e WAV de saída, timeout, dois threads, relatório de tempo e fator de tempo real, sem sobrescrever áudio existente. Não certifica idioma, timbre ou compatibilidade Android. O motor interno rejeita amostras não finitas ou silenciosas antes de salvar o WAV. Sem pesos novos, alteração de dependências ou fallback online. Português nativo ainda pendente: o runtime Sherpa e pesos portugueses não estão disponíveis para inferência neste ambiente. SDK 36, versionCode 459, pacote, assinatura e workflow preservados. Compilação e teste físico pendentes.

# ALStudio · versão 0.1.457 — Importação de modelos Sherpa ZIP

Base exclusiva 0.1.456. Importa ZIP local com os sete arquivos Sherpa de uma única pasta, sem descompactar manualmente. Limita a 512 MiB descompactados, 256 entradas e 2 MiB por tokenizador; rejeita caminhos inseguros, grafos extras, duplicatas e decodificadores ambíguos. Valida JSON antes de substituir o modelo e preserva o anterior em falhas de importação; cancelamento cooperativo e limpeza temporária. Aplica validação JSON também à importação por pasta. A estrutura não certifica a compatibilidade neural: modelos portugueses de Sonata e do motor auxiliar ainda não são comprovados no Sherpa Android. Não há suporte nativo PT confirmado, pesos novos, alteração de dependências ou fallback online. SDK 36, versionCode 458, pacote, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.456 — Estabilidade offline

Base exclusiva 0.1.455. Leitura PCM16 em blocos de 16 KiB alinhados a quadros, sem cópia integral adicional e com detecção de silêncio na mesma passagem. Consulta sinal de memória baixa do Android antes da inferência e a cada fala em lote; mantém dois threads Sherpa e libera o motor após cada fala. Serializa gerações do auxiliar PT e remove WAV completo se o retorno de dispatcher for cancelado. Sem alteração de pesos, dependências ou fallback online. Português nativo ainda não implementado: há exportações comunitárias de seis camadas, mas o contrato de tensores e o runtime Android precisam ser validados. SDK 36, versionCode 457, pacote, assinatura e workflow preservados. Desempenho, compilação e teste físico pendentes.

# ALStudio · versão 0.1.455 — Lote de vozes offline

Base exclusiva 0.1.454. Geração de até dez falas pendentes por rodada, em ordem de tempo, com vínculos explícitos ao personagem ou à legenda. Preserva faixas existentes e opções de voz original; exclui perfis online, referências ausentes, textos acima de 400 caracteres e legendas inválidas. Processamento sequencial, progresso e cancelamento, sem fallback online. Valida WAV, duração, sobreposição e projeto; salva o lote somente após sucesso completo e descarta WAVs novos se falhar ou cancelar. Corrige descarte de WAV Sherpa ao cancelar no retorno da thread IO. Português permanece experimental com motor auxiliar assinado e modo avião. SDK 36, versionCode 456, pacote, assinatura e workflow preservados. Compilação e teste físico pendentes.

# ALStudio · versão 0.1.454 — Voz portuguesa na timeline

Base exclusiva 0.1.453. Registra na biblioteca existente o identificador da voz portuguesa local selecionada e autorizada no motor auxiliar, sem copiar WAV nem duplicar perfis. Permite vincular voz ao personagem ou fala e gerar diretamente o texto da legenda selecionada (até 400 caracteres), com cancelamento e validação de WAV/duração/projeto, substituindo apenas a faixa da legenda e mantendo a redução existente do áudio original. Nenhum fallback para APIs no fluxo PT; exige motor auxiliar assinado, preferencial e desconexão. Excluir perfil PT não apaga voz no auxiliar nem WAVs existentes. Geração individual; lote e integração do runtime dentro do ALStudio não implementados. SDK 36, versionCode 455, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.453 — Central de modelos offline

Base exclusiva 0.1.452. Central na janela Clonar voz: download explícito do APK auxiliar 0.5.7 (23,6 MB) e ZIP português FP32 da release 0.5.5 (198 MB), HTTPS com hosts autorizados, hashes SHA-256 fixados, limite de bytes, progresso, cancelamento e cache privado. APK verificado também por pacote e certificado antes de abrir instalador Android; requer autorização do usuário. Exporta ZIP via seletor de documentos para importação manual no auxiliar; não transfere referências nem afirma que o modelo está instalado. Permite apagar downloads, abrir auxiliar e remover modelo Sherpa interno sob mutex, preservando referências. Modelo inglês e importação manual existentes mantidos. Português continua experimental, teste em modo avião sem timeline; não há importação automática no auxiliar. SDK 36, versionCode 454, pacote, assinatura e workflow preservados. Sem novas dependências; compilação, downloads e teste físico pendentes.

# ALStudio · versão 0.1.452 — Pocket TTS português experimental

Base exclusiva 0.1.451. Adiciona painel opcional de teste português com Pocket TTS Android Engine (APK auxiliar independente, pacote português importado nele). Confere assinatura publicada, requer motor preferencial, modo avião e ausência de redes, filtra vozes locais portuguesas com identificador pack-id::voice-id, exige autorização e seleção explícita. Gera WAV temporário com timeout, cancelamento e pré-escuta; não envia referências ao motor, não altera timeline nem biblioteca interna e não substitui Sherpa. Android pode recorrer a outro motor em falha de vinculação, por isso o teste exige desconexão e formato de voz específico; não é certificação de isolamento do terceiro. Não inclui APK auxiliar, pesos ou dependências novas. SDK 36, versionCode 453, assinatura e cinco APKs preservados. Compilação e teste físico pendentes.

# ALStudio · versão 0.1.451 — Correção CI 59 e teste de voz offline

Base exclusiva 0.1.450. Corrige a fixture de APK simulado do teste musical 336, que não incluía a biblioteca Pocket TTS exigida para arm64-v8a e x86_64. Mantém validação de APK real e acrescenta cenários negativos. Adiciona teste com texto livre, tempo de geração, pré-escuta e descarte de WAV temporário sem modificar a timeline. Modelo português ainda não validado: pacotes portugueses de outros runtimes não são intercambiáveis. SDK 36, versionCode 452, pacote, assinatura e cinco APKs preservados. Compilação Android e inferência real pendentes.

# ALStudio · versão 0.1.450 — Instalação do Pocket TTS pelo aplicativo

Base exclusiva 0.1.449. Download explícito dos sete arquivos do modelo Sherpa oficial inglês INT8 (cerca de 198 MB), revisão fixada, HTTPS sem downgrade, verificação SHA-256 dos cinco ONNX, validação estrutural dos dois JSON, limite de tamanho, progresso e cancelamento cooperativo. Instala em pasta privada temporária e só substitui o modelo anterior ao concluir; importação manual mantida e identificada como idioma não verificado. Não envia voz nem texto. Português ainda não validado: os modelos recentes usam condicionamento diferente; não basta renomear arquivos ONNX. SDK 36, versionCode 451, pacote, assinatura e workflow preservados, sem novas dependências. Compilação Android, download real e geração pendentes.

# ALStudio · versão 0.1.449 — Pocket TTS offline experimental

Base exclusiva 0.1.448. Adiciona Pocket TTS via Sherpa ONNX 2.0.1 (AAR oficial com SHA-256 fixado no CI). Biblioteca existente de referências consentidas, seleção de pasta de modelo compatível, cópia privada limitada a 512 MiB e geração local serializada em CPU com dois threads, WAV PCM16 mono/estéreo de 3–30 s e texto de até 400 caracteres. Insere a fala na timeline usando o fluxo existente; sem token, API, servidor ou fallback online para perfis Pocket. Motor habilitado apenas em processos de 64 bits. Pesos não incluídos no APK: o modelo oficial documentado para Sherpa é inglês; pacotes portugueses de outros runtimes não são intercambiáveis, e português ainda não foi validado. Importação manual de pasta extraída, sem downloader automático. SDK 36, versionCode 450, pacote e assinatura preservados. AAR adicionará tamanho ao APK. Compilação Android e inferência real em aparelho pendentes. Instruções e fontes: docs/POCKET_TTS.md.

# ALStudio · versão 0.1.448 — Unificação das séries de Canais e proteção de versões

Fusão real de três vias: base comum 0.1.437 (arquivos idênticos nas duas séries), série 0.1.441 deste projeto e série 0.1.447 recuperada da Biblioteca, incluindo as mudanças da 0.1.445 que compilou no GitHub (execução 54). O número 0.1.448 / versionCode 449 evita colisão com os ZIPs 0.1.446 e 0.1.447 já existentes. Preserva a central OAuth, Analytics de 90 dias e calendário personalizado, respostas compactas, paginação cancelável, miniaturas compartilhadas, cache negativo e sincronização de totais e vídeos em segundo plano para a conta selecionada; acrescenta fila, agendamento no servidor YouTube, evolução compacta, cartões compartilhados e alertas opt-in da outra série. Um único coordenador e mutex de vídeos atende histórico manual, primeiro e segundo plano, com revisão de vínculo/credencial antes de salvar a prévia; a exclusão invalida coletas e pausa vídeos. O cache de miniaturas permanece o compartilhado de 12 MiB da série 0.1.447, três downloads simultâneos e fallback de resolução, sem persistência. Sem novas dependências, alteração da assinatura ou upload automático. SDK 36. Os guardas de CI conferem metadados locais e releases existentes antes do build e antes de publicar, rejeitam versões inferiores e reuso de tag de outro commit; o workflow usa grupo de concorrência único. O teste não impede que um importador sobrescreva o próprio workflow com ZIP antigo: proteção permanente requer validação pré-importação no GitHub Manager ou regra externa ao workflow. Não foi feita alteração direta do GitHub. Compilação Android e validação em aparelho/API ainda dependem de CI.

# ALStudio · versão 0.1.447 — Revisão final de Canais

Base exclusiva 0.1.446. Etapa 10/10. Corrige a retomada automática da paginação após cancelamento, mantém comentários respondidos nesta sessão fora do filtro sem respostas públicas mesmo se a API devolver contagem atrasada, e preserva a indicação de escopos verificados individualmente durante a mesma sessão da central (sem armazenar tokens ou substituir a verificação do proprietário). Mantém cabeçalho, miniaturas, vídeos, comentários, OAuth, Analytics de 90 dias e sincronização das etapas anteriores. SDK 36, versionCode 448; sem novas dependências ou alterações de assinatura. Compilação Android e testes reais no dispositivo pendentes.

# ALStudio · versão 0.1.446 — Otimização de Canais

Base exclusiva 0.1.445. Etapa 9/10. Miniaturas e avatares mantêm cache LRU de 12 MiB e três downloads simultâneos; chave inclui resolução para evitar reutilização incorreta. Cache negativo limitado a 256 entradas, com espera de 60 segundos para falhas e tentativa manual de miniatura que ignora a espera. Analytics reutiliza apenas a última consulta diária da mesma faixa por até 120 segundos, dentro da composição e após verificação do proprietário; atualização manual invalida o cache. Nenhum token ou relatório privado gravado. A sincronização verifica a tentativa anterior antes de ler o histórico, mantendo os limites e validações anteriores. SDK 36, versionCode 447; sem novas dependências ou mudança de assinatura. Compilação Android e validação real pendentes. Próxima etapa: revisão final e testes.

# ALStudio · versão 0.1.445 — Sincronização automática de Canais

Base exclusiva 0.1.444. Etapa 8/10. O coordenador existente atualiza totais e vídeos públicos, com intervalos configurados, tentativas independentes, cache local e validação do canal e da credencial antes de salvar. O JobScheduler existente também coleta vídeos para a conta explicitamente selecionada; respeita rede, intervalo e restrições Android. A aba de vídeos usa cache atualizado e permite coleta manual direta; o histórico separado conserva prévia e confirmação. Apagar histórico pausa a coleta de vídeos até atualização manual na aba ou novo salvamento da configuração. Comentários e Analytics mantêm consulta automática ao abrir e recebem o sinal de atualização do cabeçalho, sem autorização interativa automática nem consultas privadas em segundo plano. Não há novo serviço, dependência ou alteração de assinatura. Correção do CI 53: dois contratos antigos (425 e 410) passam a verificar o limite de 640 pixels e seu encaminhamento ao decodificador compartilhado, em vez de exigir argumento literal de implementação anterior. A revisão local corrige ainda o contrato 411, que exigia o texto antigo do botão de autorização, mantendo a verificação da abertura da central. SDK 36, versionCode 446. Compilação Android e testes reais de API/aparelho pendentes. Próxima etapa: otimização de memória, cache e consultas.

# ALStudio · versão 0.1.444 — Analytics compacto e calendário

Base exclusiva 0.1.443. Etapa 7/10: Analytics com período inicial de 90 dias, seletor no cabeçalho (7/28/90 dias ou datas personalizadas de 1 a 90 dias inclusivos, até ontem no Pacífico), consulta automática ao mudar período/tipo, ajuda contextual e atualização por ícone. Resumo em três colunas quando houver largura, horas estimadas e saldo de inscritos calculado somente com ganhos e perdas disponíveis; lista diária e por vídeo compactas. Horário da consulta separado do intervalo solicitado e do último dia retornado na consulta diária do canal. Resumo e vídeos usam uma consulta diária adicional para verificar cobertura; falha preserva o relatório e indica cobertura não confirmada. Cobertura do canal não garante cobertura por vídeo; dias ausentes não são zeros. Autorização silenciosa e central compartilhada preservadas; sem gravação de tokens ou relatórios, alterações de assinatura ou dependências novas. SDK 36, versionCode 445. Compilação Android, teste visual e APIs reais pendentes. Próxima etapa: sincronização automática unificada.

# ALStudio · versão 0.1.443 — Respostas e moderação compactas

Base exclusiva 0.1.442. Etapa 6/10: janela compacta com foto do autor, data e miniatura/título do vídeo de origem, reutilizando cache e metadados; campo de resposta acima das respostas públicas, Revisar resposta e Rejeitar lado a lado, informações técnicas no ?. Consulta pública automática ao abrir, independente do OAuth, atualização após envio confirmado e tentativa manual apenas em caso de falha; até cinco páginas de 50 respostas. Indicação Você baseada no ID oficial do autor retornado pela API. Permissões somente na central de configurações, recuperação silenciosa e verificações de proprietário/alvo preservadas; ações de escrita exigem revisão e confirmação, tentativa única e sem banimento. Rejeição confirmada fecha a janela e remove o comentário local. Sem novas dependências ou alteração de assinatura. SDK 36, versionCode 444. Compilação Android, teste visual e APIs reais pendentes. Próxima etapa: Analytics com calendário e padrão de 90 dias.

# ALStudio · versão 0.1.442 — Permissões centralizadas

Base exclusiva 0.1.441. Etapa 5/10: central de permissões do YouTube nas configurações de Canais, solicitação conjunta ou individual, teste silencioso, estado verificado após confirmação do canal proprietário, indicação da chave Data API e link para revogar no Google. Comentários, Analytics e publicação usam solicitador OAuth compartilhado e recuperam as permissões silenciosamente ao abrir; consentimento interativo somente na central após ação explícita. Tokens permanecem temporários, não são gravados; recuperação depende do Google Play Services, conta, validade e escopos. Preserva verificações de proprietário e alvo, revisão e confirmação individual e ausência de retry automático de escrita. Sem novas dependências ou alteração de assinatura. SDK 36, versionCode 443. Compilação Android e teste de OAuth real pendentes. Próxima etapa: janela compacta de respostas e moderação.

# ALStudio · versão 0.1.441 — Comentários compactos

Base exclusiva 0.1.440. Etapa 4/10: pesquisa compacta e filtros por ícones, ajuda contextual, autor com foto pública ou inicial, vídeo de origem com miniatura e título sem hashtags, botões Responder e Ver comentários lado a lado, métricas e horário de consulta compactos. Carregamento lazy de até cinco páginas de 50 comentários, automático ao atingir o rodapé sem pesquisa/filtro, com consulta manual disponível; preserva cancelamento, erros, limites, validação de canal e confirmação de ações. Reutiliza cache em memória de 12 MiB e limite de três downloads para avatares HTTPS validados; miniatura depende de metadados coletados. Marca respostas confirmadas nesta sessão, sem inferir autoria das respostas anteriores; filtro continua sem respostas públicas. Autorização centralizada e janela de moderação serão as próximas etapas. SDK 36, versionCode 442; sem novas dependências ou alterações de assinatura. Compilação Android e validação em aparelho pendentes.

# ALStudio · versão 0.1.440 — Lista de vídeos compacta

Base exclusiva 0.1.439. Etapa 3/10: pesquisa compacta com ordenação e filtros por ícones na mesma linha, estado dos filtros e contagem visíveis, ajuda contextual para informações técnicas, miniaturas automáticas sem interruptor, títulos sem hashtags na apresentação (originais mantidos em pesquisa e detalhes), visualizações/curtidas/comentários na mesma linha com números abreviados e descrição de acessibilidade exata. LazyColumn exibe todos os vídeos coletados sob demanda, sem paginação manual ou consultas extras durante a rolagem. Preserva avisos de lista parcial, horário da coleta, cancelamento, confirmação de coleta, cache e detalhes. Limite atual de 500 vídeos por coleta; atualização automática da lista e autorização compartilhada ficam para as etapas previstas. Sem novas dependências, alterações de APIs, assinatura ou permissões. SDK 36, versionCode 441. Próxima etapa: comentários compactos. Compilação Android e validação visual em aparelho pendentes.

# ALStudio · versão 0.1.439 — Miniaturas compartilhadas de Canais

Base exclusiva 0.1.438. Etapa 2/10: cache LRU de miniaturas públicas em memória (12 MiB, validade 6 horas por entrada, sem disco), até três downloads simultâneos, sincronização por URL, HTTPS com hosts validados, limites de bytes e dimensões preservados. API solicita medium e default e guarda fallback opcional no cache de metadados existente; leitura compatível com coletas antigas. Componente único para lista, recentes, detalhes, comentários e Analytics; usa metadados disponíveis, sem consulta adicional para vídeos desconhecidos. Lista lazy carrega conforme composição; Analytics aguarda limites visíveis. Falha permite tentativa manual, sem retry automático ilimitado. Sem novas dependências, credenciais ou alterações de assinatura. SDK 36, versionCode 440. Próxima etapa: compactação da lista de vídeos. Compilação Android e validação em aparelho pendentes.

# ALStudio · versão 0.1.438 — Cabeçalho compacto de Canais

Base exclusiva 0.1.437. Etapa 1/10 da rodada de compactação: cabeçalho em duas linhas, atualização dos totais na linha superior, identidade e horário dos totais na linha da conta, quatro abas com indicador de seleção no lugar dos chips contornados. Horários das listas e consultas permanecem independentes; não confundir coleta geral com dados recentes de cada aba. Preserva troca de conta, publicação, configurações, aviso de sincronização e notificações desabilitadas. Sem alterações de APIs, autorizações, cache, intervalos, assinatura ou dependências. SDK 36, versionCode 439. Próxima etapa: carregador compartilhado de miniaturas. Compilação Android e validação visual em aparelho pendentes.

## Histórico da série paralela (mesma numeração, anterior à unificação)

# ALStudio · versão 0.1.441 — Estabilização de Canais

Base exclusiva 0.1.440. Cabeçalho reduzido a duas linhas de controles, horário dos totais junto à conta e atualização no topo. Miniaturas públicas reutilizadas em memória LRU limitada a 4 MiB, por URL HTTPS validada e tamanho, com validade de reutilização de 10 minutos, sem persistência. A coleta manual do histórico de vídeos usa o mesmo mutex e pausa mínima de um minuto da atualização automática, continua exigindo confirmação para salvar, e verifica vínculo, revisão e chave após a consulta. A exclusão explícita do histórico invalida coletas em andamento, registra pausa e limpa alerta de vídeos. Falhas de releitura não descartam a última coleta em memória; falhas de totais só são registradas se vínculo e chave ainda corresponderem. Coleta automática de totais e vídeos suspensa durante revisão de publicação, fila, relatórios, alertas ou detalhes recentes. SDK 36, versionCode 442, assinatura, dependências e cinco APKs preservados. Rodada 16/16 etapas trabalhadas, não equivale a validação em produção: Gemini contextual, publicação Facebook experimental, fila/agendamento parcial, notificações em segundo plano de rascunhos e envio real continuam pendentes. Compilação Android, testes em aparelho e API real dependem do CI e validação operacional.

# ALStudio · versão 0.1.440 — Notificações e alertas de Canais

Base exclusiva 0.1.439. Sino ativo para conta YouTube vinculada e entrada na engrenagem; contador de alertas locais por conta e canal, atualização ao abrir Canais, retornar da fila ou concluir coleta, e leitura local a cada 30 segundos em primeiro plano. Central compacta com falhas dos coordenadores de totais e vídeos, rascunhos pendentes com publicação nas próximas 24 horas, antecedência insuficiente, horário inválido e resultado de envio não confirmado. Reutiliza a fila existente, não armazena títulos adicionais nem respostas de API. Notificações Android de falhas opcionais por conta, desativadas por padrão; permissão Android 13+ solicitada apenas ao ativar, respeitando bloqueio do sistema; uma notificação por episódio e tipo de coleta, cancelada no sucesso ou ao desativar. Usa o trabalho de sincronização existente, sem novo agendamento, polling remoto, OAuth, Gemini ou publicação automática. Avisos de rascunho apenas em Canais; não há lembretes de horário em segundo plano, notificações remotas, alertas de comentários ou metas automáticas. SDK 36, versionCode 441, assinatura, dependências e cinco APKs preservados. Rodada 15/16 trabalhadas; próxima 0.1.441: refinamento e estabilização. Compilação Android e validação em aparelho pendentes.

# ALStudio · versão 0.1.439 — Evolução compacta e cache compartilhado

Base exclusiva 0.1.438. Visão geral: gráfico recolhível de 32 dp quando os números se repetem e 56 dp quando variam, seleção de origem por menu, número exato, indicação de coletas repetidas e última mudança observada na janela de até 14 registros (não é o horário real da atualização do YouTube). Ajuda explica a diferença entre channels.list e videos.list; totais públicos não são substituídos pela soma dos vídeos. Publicações recentes reutilizam o mesmo cartão compacto, métricas exatas e toque direto da aba Vídeos. As duas abas compartilham a última coleta salva por conta/canal, carregada primeiro do cache; atualização pública automática em primeiro plano conforme intervalo de sincronização configurado (padrão 60 min), Wi-Fi e cota de até 21 chamadas por lista. Tentativas registradas separadamente dos totais, pausa manual de um minuto, cache antigo mantido em falha; sem atualização de vídeos em segundo plano, sem publicação ou alteração de credenciais. O histórico legado continua com consulta/revisão manual e remoção explícita. SDK 36, versionCode 440, sem novas dependências. Refinamento solicitado antes das etapas de notificações e estabilização: rodada 14/16 trabalhadas, notificações deslocadas para 0.1.440. Gradle Android e validação em aparelho/API real pendentes.

# ALStudio · versão 0.1.438 — Fila e agendamento YouTube

Base exclusiva 0.1.437. Canais → engrenagem → Fila de publicações e tela de envio YouTube: até 30 rascunhos locais por conta e canal, título, descrição, hashtags, declarações, visibilidade, horário opcional e nome do arquivo como referência; ao reabrir, selecione o arquivo novamente. Nenhuma URI, credencial, sessão de rede ou resposta da API persistida. O rascunho pode ser salvo sem OAuth; o envio exige autorização e revisão individual. Estado local pendente, resultado não confirmado (registrado antes do envio) e aceito; sem repetição automática. Remover registro não cancela publicação remota. Agendamento oficial YouTube via status.publishAt em ISO 8601, vídeo privado, validação estrita de horário local e antecedência mínima de uma hora no início da sessão. O usuário deve reservar tempo suficiente para transferência; o servidor controla a publicação, não o Android. Confirmação do horário apenas quando a API retorna a mesma data; validar no Studio. Não há upload em segundo plano, retomada automática, agendamento Facebook ou garantia de visibilidade. Referência: https://developers.google.com/youtube/data/reference/rest/v3/videos . SDK 36, versionCode 439, assinatura e dependências preservadas. Rodada 14/16 trabalhadas, fila/agendamento parcial; próxima etapa notificações e alertas. Compilação Android e envio real pendentes.


# ALStudio · versão 0.1.437 — Correção de compilação Analytics

Base exclusiva 0.1.436. Workflow 51: 257/257 regressões de fonte aprovadas; :app:compileDebugKotlin falhou em YouTubeAnalyticsDialog.kt, linhas 180–185, por quebras de linha literais em string comum do guia OAuth. Substituídas por escapes \n, mantendo o conteúdo exibido e as consultas automáticas de leitura. Novo teste de regressão do texto do tutorial; sem alterações de API, credenciais, assinatura, dependências ou publicação. SDK 36, versionCode 438. Compilação Android completa e validação real pendentes. Agendamento/fila e atualização automática da lista de vídeos continuam pendentes.

# ALStudio · versão 0.1.436 — Correção do workflow 50 e leitura automática

Base exclusiva 0.1.435, restaurando o workflow original da 0.1.434 omitido no ZIP anterior. Log da execução 50: 245/257 regressões aprovadas; 11 falhas por divergência de versão do workflow (0.1.434 versus 0.1.435) e uma por contrato antigo de miniatura manual. Compilação Android não iniciada. Novo ZIP gerado pelo empacotador oficial tools/package_source.py, que exige .github/workflows/android-apk.yml, verifica CRC e valida a fonte extraída. Contrato de miniatura agora exige carregamento automático e tentativa manual em caso de falha. Corrige também a interpretação da solicitação anterior: Comentários consulta a primeira página automaticamente ao abrir ou selecionar vídeo, usando a chave já configurada; Analytics tenta autorização de leitura sem abrir consentimento automaticamente, consulta ao abrir ou mudar período/tipo; se Google exigir interação, usuário autoriza explicitamente. Sem persistir tokens ou relatórios privados, sem Gemini ou ações de escrita automáticas. Vídeos mantém coleta manual confirmada nesta correção; miniaturas continuam automáticas. SDK 36, versionCode 437, dependências, assinatura e cinco APKs preservados. Agendamento/fila e sincronização automática das listas de vídeos permanecem pendentes.

# ALStudio · versão 0.1.434 — Correção CI Gemini

Base exclusiva 0.1.433. GitHub Actions execução 48 (48072495164), job 147498752007: 256/257 regressões passaram; `test_gemini_caption_models_contract.py` falhou na linha 25 porque a palavra `retry` constava apenas no comentário de `generateChannelStrategy`. A etapa de compilação Android não iniciou. Comentário esclarecido em português, sem alterar o comportamento executável. Demais verificações do contrato preservadas; a busca textual indiscriminada foi substituída por verificações de uma chamada direta de estratégia, sem recuperação, espera ou troca de credenciais, e transporte HTTP de tentativa única. A recuperação controlada de outros fluxos continua coberta pelo contrato 311. SDK 36, versionCode 435, sem dependências novas ou alteração das proteções de publicação. Rodada permanece 13/16 etapas trabalhadas (Gemini e Facebook parciais); agendamento e fila passam para 0.1.435. Compilação Android e validações reais das APIs ainda pendentes.

# ALStudio · versão 0.1.433 — Reels Facebook experimental

Base exclusiva 0.1.432. Canais → envio Facebook ou configurações, e Vídeo salvo → Publicar em Canais: seleciona Página cadastrada, usa ID numérico da URL ou vínculo salvo em Insights, sem substituir credencial de leitura. Token de Página de publicação informado por sessão, não armazenado; verificação /me antes de criar sessão e antes de finalizar; revalida perfil e vínculo. MP4 local até 1 GiB (limite conservador do app), título, descrição, hashtags e declaração de IA, revisão de Reel público e confirmação explícita. POST start /{page_id}/video_reels, upload binário HTTPS no host oficial rupload com URL e ID validados, POST finish PUBLISHED; progresso em bytes, cancelamento cooperativo, tentativa única, ID para conferir no painel. Sem retry automático, sem garantia de processamento/visibilidade, sem fila, sem Client Secret ou Gemini. Insights e verificação de identidade preservam API v26.0 existente; cliente novo de Reels usa v27.0 conforme referência oficial atual e coleção Meta: https://developers.facebook.com/docs/graph-api/reference/page/video_reels/ e https://www.postman.com/meta/facebook/documentation/r56bjfd/facebook-api . Requer permissões de publicação e acesso da Página; App Review pode ser necessário; integração experimental não validada em produção, compatibilidade e permissões reais ainda devem ser confirmadas. Não contempla perfil pessoal, outros formatos de publicação ou token persistente. SDK 36, versionCode 434; sem novas dependências. Rodada 13/16 trabalhadas, Gemini e Facebook parciais. Próxima 0.1.434: agendamento e fila de envios. Compilação Android e API real pendentes.

# ALStudio · versão 0.1.432 — Exportação integrada à publicação

Base exclusiva 0.1.431. Após exportação verificada no MediaStore, Vídeo salvo → Publicar em Canais: salva o rascunho atual, seleciona explicitamente uma conta YouTube vinculada por marca, valida novamente o vínculo e lê MIME/tamanho do URI já exportado em IO. Reutiliza a janela de publicação e o cliente existentes, com título do projeto (ou nome de exportação quando genérico), descrição e hashtags editáveis. A pré-seleção do arquivo não inicia rede, OAuth, Gemini ou upload. Privado padrão, declarações explícitas, verificação do proprietário e confirmação individual preservadas. Uma tentativa por diálogo de exportação; após tentativa, consultar Studio antes de reenviar. Sem cópia de mídia, novas dependências, alteração de credenciais ou esquema de projetos. SDK 36, versionCode 433. Rodada 12/16 trabalhadas, Gemini parcial. Próxima 0.1.433: publicação Facebook, sujeita a autorização e requisitos externos. Compilação e validação real pendentes.

# ALStudio · versão 0.1.431 — Envio direto ao YouTube

Base exclusiva 0.1.430. Canais → envio ou engrenagem → Publicação YouTube: seleção por Android OpenDocument, tamanho conhecido e MIME vídeo, prévia em visualizador externo, título até 100 caracteres, descrição com hashtags até 5.000 bytes, visibilidade solicitada (privado padrão), declarações explícitas infantil e conteúdo sintético realista. Categoria inicial fixa Pessoas e blogs (22), exibida na revisão. OAuth existente (upload + readonly) com token temporário apenas em memória; revalida proprietário imediatamente antes de iniciar sessão HTTPS recuperável videos.insert. Confirmação explícita e revisão integral, tentativa única por janela, sem retry automático. Transmissão streaming com buffer 256 KiB, progresso de bytes escritos, cancelamento cooperativo (pode aguardar I/O), URL de sessão restrita aos hosts/caminho Google, redirecionamentos desabilitados, resposta validada por ID e canal. Resultado não confirmado exige conferir Studio para evitar duplicatas. Não garante processamento/visibilidade. Sem persistência de sessão, retomada, fila, publicação agendada, integração pós-exportação, miniatura personalizada ou Gemini nesta etapa. Sem dependências novas ou Client Secret. SDK 36, versionCode 432. Rodada 11/16 trabalhadas, Gemini parcial. Próxima 0.1.432: integração com exportação. Compilação Android e upload real pendentes. Documentação: https://developers.google.com/youtube/data/guides/using_resumable_upload_protocol e https://developers.google.com/youtube/data/reference/rest/v3/videos/insert.

# ALStudio · versão 0.1.430 — Autorização de publicação

Base exclusiva 0.1.429. Canais → botão de envio ou engrenagem → Autorização de publicação: disponível apenas no YouTube vinculado. Consentimento explícito com escopos youtube.upload e youtube.readonly, verifica concessão de ambos e canal proprietário por channels.list mine=true reutilizando verificador existente. Sem upload, persistência de token, Client Secret ou reutilização automática; resultado temporário por janela/conta, não é garantia de autorização futura. Orientações para cliente OAuth Android, usuários de teste, escopos e revogação Google. A etapa de envio deverá revalidar o proprietário e exigir confirmação individual, respeitar cotas e requisitos oficiais. SDK 36, versionCode 431, nenhuma dependência adicional. Relatórios Gemini permanecem parciais: estratégias genéricas e cálculos locais de registros independentes; análise personalizada pendente. Rodada 10/16 trabalhadas; próxima 0.1.431: envio direto YouTube. Compilação Android e OAuth real pendentes.

# ALStudio · versão 0.1.429 — Relatórios inteligentes

Base exclusiva 0.1.428. Canais → Visão geral → Relatórios inteligentes: análise local dos registros manuais da conta/plataforma selecionada, com períodos 7/28/90 dias, confirmação explícita de origem independente, precisão e caráter cumulativo; capturas e API excluídas. Reutiliza StatisticsHistoryRules para comparação dos dois últimos valores válidos por métrica, sem tratar ausentes como zero, com base zero e conflitos tratados. Meta temporária de inscritos/seguidores, sem projeção. Gemini opcional com quatro objetivos genéricos, prévia exata e confirmação de uma chamada, modelo escolhido, chave protegida e contabilização/pacing existentes; reutiliza transporte GeminiVideoCaptionClient sem ferramentas, fallback ou nova tentativa automática. Nenhum dado de canal, métrica, comentário, URL ou identificador enviado; não se trata de diagnóstico personalizado por IA. Dados de API continuam apresentados nos painéis oficiais, sem novos derivados ou transferência. Aprovação de métricas derivadas do YouTube e avaliação das demais políticas permanecem pendentes: https://developers.google.com/youtube/terms/derived-metrics-policy e https://developers.google.com/youtube/terms/developer-policies-guide. Sem persistência nova, dependências ou permissão adicional. SDK 36, versionCode 430. Rodada 9/16 parcialmente implementada; próxima 0.1.430: autorização para publicação. Compilação e consultas reais pendentes.

# ALStudio · versão 0.1.428 — Analytics integrado

Base exclusiva 0.1.427. Canais → Analytics incorpora o relatório privado diretamente na aba, isolado por marca/plataforma e canal vinculado; entradas legadas reutilizam o mesmo conteúdo. Seletor de 7, 28 ou 90 dias (datas Pacífico, até ontem), três tipos de consulta explícita: resumo oficial sem dimensão (sem somar médias diárias), diário com gráfico de visualizações/minutos e lacunas para dias ausentes, e até 50 vídeos ordenados por visualizações no período, com títulos do cache da conta quando disponíveis. Exibe visualizações, minutos estimados, duração média em segundos, percentual médio, inscritos ganhos e perdidos; não confunde percentual médio com curva de retenção ou inscritos atribuídos ao vídeo com totais do canal. Cada ação usa uma consulta GET com ID explícito do canal e escopos de leitura existentes; valida colunas, limites e IDs duplicados, sem novas permissões, persistência, Gemini ou consultas automáticas. Guia OAuth e cópia individual de pacote/certificados preservados. Relatórios de receitas, curva por trecho, demais plataformas e consulta real pendentes. SDK 36, versionCode 429; sem dependências novas, workflow de memória preservado. Rodada 8/16; próxima 0.1.429: relatórios inteligentes Gemini, respeitando políticas de dados. Referências oficiais: https://developers.google.com/youtube/analytics/channel_reports e https://developers.google.com/youtube/analytics/reference/reports/query.

# ALStudio · versão 0.1.427 — Respostas e moderação autorizadas

Base exclusiva 0.1.426. Canais → Comentários → Respostas e moderação: consulta manual de respostas públicas via comments.list por parentId, até 5 páginas de 50, verifica canal e comentário pai, identifica autor proprietário por ID, sem inferir ausência de resposta em toda a plataforma. OAuth explícito separado do Analytics (youtube.force-ssl), apenas em memória por janela, verifica canal autorizado por channels.list mine=true; antes de cada escrita reconfirma proprietário e comentário principal por ID e canal. Permite resposta manual via comments.insert e rejeição individual de comentário público via comments.setModerationStatus, sem banir autor, sem exclusão, sem publicação de vídeo. Prévia integral rolável e confirmação obrigatória antes de cada alteração; uma tentativa por janela, sem repetição automática mesmo após falha incerta. Após sucesso, rejeição remove item local; resposta invalida contagem local até nova consulta. Sem envio ao Gemini, sem Client Secret, sem dependências novas, SDK 36, versionCode 428. OAuth pode exigir consentimento, configuração de escopo e usuários de teste. Consulta real, compilação Android e testes de UI pendentes. Moderação de fila retida/aprovação e filtro global sem resposta do proprietário ficam pendentes. Rodada 7/16; próxima versão 0.1.428: Analytics integrado. Referências oficiais: https://developers.google.com/youtube/v3/docs/comments/list, https://developers.google.com/youtube/v3/docs/comments/insert, https://developers.google.com/youtube/v3/docs/comments/setModerationStatus.

# ALStudio · versão 0.1.426 — Central de comentários

Base exclusiva 0.1.425. Canais → Comentários: consulta explícita de comentários públicos principais do YouTube por canal vinculado ou vídeo, usando a chave protegida existente e GET commentThreads.list com moderationStatus=published, ordem time e textFormat=plainText. Escopo de conta/canal preservado, valida canal e vídeo da resposta, descarta entradas inválidas e duplicadas. Uma chamada por ação, até cinco páginas de 50 itens (250 comentários por sessão de consulta); busca local por autor, texto, ID e título de vídeo salvo; ordenação local por data, curtidas e respostas, filtro sem nenhuma resposta informada (não equivale a verificar resposta do proprietário), ausência não é zero. Seletor de vídeos do cache, opção de selecionar a publicação a partir de um comentário e fallback de ID quando título não está salvo. Mostra autor, texto (até 10.000 caracteres), horário, curtidas e contagem de respostas, cobertura e horário da última página, erro específico de comentários desativados, cancelamento e retenção de resultados anteriores em falha. Dados apenas em memória enquanto aba/conta permanece aberta, sem consultas automáticas, armazenamento, OAuth adicional, Gemini, leitura do conteúdo das respostas, posts ou moderação. Documentação oficial: https://developers.google.com/youtube/v3/docs/commentThreads/list. SDK 36, versionCode 427, sem dependências novas; preserva workflow 0.1.424. Próxima etapa 0.1.427: respostas e moderação autorizadas, com confirmação explícita e autorização separada. Rodada 6/16. Compilação Android e API real pendentes.

# ALStudio · versão 0.1.425 — Detalhes individuais das publicações

Base exclusiva 0.1.424. Canais → Vídeos ou Visão geral → Detalhes abre tela dedicada, também reutilizada pelo histórico legado. Miniatura ampliada sob demanda (HTTPS e limites existentes, até 640 px de decodificação), descrição selecionável (trecho de até 1.000 caracteres), título, data, duração, visibilidade pública na coleta, cartões de totais cumulativos, horário da coleta e indicação explícita de prévia não salva. Link canônico validado para abrir no YouTube, cópia independente de link e ID. Histórico exclusivamente do mesmo canal e vídeo, lido localmente no escopo da conta, em ordem decrescente, até 10 coletas e 30 dias, ignorando registros expirados, futuros, duplicados conflitantes e vídeos ausentes; não transforma ausentes em zero, não calcula diferenças ou métricas derivadas. Revalida validade enquanto a tela está aberta. Não altera o formato do cache, não adiciona chamadas à API nem usa Gemini; mantém confirmação de gravação, armazenamento e correção de CI 0.1.424. SDK 36, versionCode 426, sem dependências novas. Apenas vídeos públicos YouTube; descrição completa, métricas privadas, edição e comentários ficam fora desta etapa. Próxima versão 0.1.426: central de comentários. Rodada 5/16. Compilação Android e testes no aparelho pendentes.

# ALStudio · versão 0.1.424 — Correção de memória na compilação

Hotfix do workflow 43 (log da versão 0.1.420): `:app:compileDebugKotlin` falhou durante IR lowering de `MusicActivity.kt`, com `OutOfMemoryError: Java heap space`. Base desta entrega: 0.1.423, preservando todas as funcionalidades. Kotlin passa a compilar no processo Gradle, com heap de 5 GiB por padrão e 8 GiB em CI quando houver pelo menos 12 GiB de RAM disponível como limite total do runner. Uma tarefa Gradle por vez, sem paralelismo entre projetos. O workflow registra RAM e heap selecionado, executa testes/Lint e montagem Release em invocações independentes sem daemon persistente, mantém todas as tarefas e a assinatura/publicação dos cinco APKs. Timeout de 90 minutos. SDK 36, versionCode 425; nenhuma dependência nova. A alteração não modifica a lógica do aplicativo nem o consumo de memória no celular. Compilação real ainda precisa ser validada no GitHub Actions. A etapa de detalhes individuais é adiada para 0.1.425, e as etapas posteriores deslocadas uma versão (rodada continua 4/16).

# ALStudio · versão 0.1.423 — Painel de vídeos

Canais → Vídeos apresenta a lista pública do YouTube dentro da própria aba, isolada por marca e ID oficial. Reutiliza o mesmo painel na entrada de histórico das configurações; a exclusão de histórico permanece ali. Cache carregado antes de novas consultas; atualização manual confirmada, prévia e confirmação de gravação preservadas. Pesquisa local por título, ID e trecho da descrição (insensível a caixa e acentos), ordenação por data, visualizações, curtidas, comentários ou duração (ausentes no fim), filtros por data de publicação e disponibilidade de comentários, páginas locais de 20 itens. Até 500 vídeos por coleta, até 21 chamadas, lista parcial identificada. Miniaturas opcionais por página, sequenciais, HTTPS limitado e somente em memória; sem Gemini ou consulta automática de vídeos. A consulta existente passou a incluir duração oficial e descrição, com trecho local limitado a 1000 caracteres para controlar memória de até 10 coletas/30 dias. Cache antigo compatível: campos novos opcionais, ausentes não viram zero. Métricas são cumulativas, não relatórios por período. Detalhes e históricos anteriores preservados; sem edição, vídeos privados ou publicação. TikTok mantém consulta temporária existente; demais plataformas ainda não têm lista integrada. SDK 36, versionCode 424, sem dependências novas. Próxima etapa 0.1.424: detalhes individuais. Compilação e testes reais no aparelho pendentes.

# ALStudio · versão 0.1.422 — Sincronização automática e cache

Canais → engrenagem → Sincronização: configurações locais por marca/ID confirmado do YouTube, intervalos de 15/30/60/360 minutos ou manual; padrão 60 min em primeiro plano. Cache existente primeiro, atualização em IO somente quando vencido e com internet validada, checagem local a cada 30 s enquanto Canais está visível e Activity RESUMED. O botão Atualizar coleta diretamente quando o canal já está vinculado, com pausa mínima de um minuto, e conserva confirmação inicial para novos vínculos. Wi-Fi opcional para sincronização automática; requisições automáticas usam a rede validada selecionada sem fallback de transporte. JobScheduler periódico opcional para uma conta escolhida, persistido após reinicialização (permissão normal RECEIVE_BOOT_COMPLETED); com Wi-Fi, também exige rede não tarifada no agendador. Android pode adiar ou interromper; após parada forçada, trabalho não é garantido. Sem serviço em primeiro plano ou wake lock adicional. Revalida vínculo, política, credencial e cancelamento antes de persistir, serializa coletas de totais e limita tentativas pelo intervalo mesmo após falha. Histórico de API existente (até 60 coletas e 30 dias) e identidade oficial atualizados em cache; apagar histórico pausa sincronização dessa conta. Preferências excluídas de backup e transferência. Sem chamadas automáticas ao Gemini, vídeos, Analytics privado ou outras redes; dados manuais e tokens existentes preservados. SDK 36, versionCode 423, sem dependências novas. Compilação Android, JobScheduler no dispositivo e APIs reais pendentes. Próxima etapa 0.1.423: painel de vídeos.

# ALStudio · versão 0.1.421 — Contas e identidade dos canais

Seletor de contas agrupado por marca, com nomes, plataforma e indicação da seleção. Em Canais → engrenagem → Adicionar conta, cadastre outro perfil da mesma marca com histórico independente. Compatibilidade: os IDs das marcas e perfis anteriores permanecem intactos; contas adicionais usam um UUID como escopo de armazenamento e `parentId` opcional para o agrupamento visual, com apenas uma plataforma por escopo adicional. Não move históricos, não muda o armazenamento das credenciais e não mistura os totais. A chave YouTube permanece compartilhada por projeto; credenciais Facebook continuam isoladas pelo escopo e perfil, OAuth Analytics verifica o canal, TikTok mantém token temporário. O cadastro adicional do YouTube pode ser iniciado pela API oficial, recuperando nome e ID sem preencher o perfil manualmente. Nome e foto do YouTube vêm do `snippet` na mesma consulta oficial; identidade vinculada após confirmação, cache separado no armazenamento oficial excluído de backup, expiração de 30 dias e limpeza junto ao histórico. Carregamento HTTPS limitado, sem redirecionamentos, com símbolo alternativo. Nome cadastrado permanece como apelido no seletor; painel mostra nome oficial quando disponível. Outras plataformas ainda não têm foto oficial persistida. Alguns parâmetros de compartilhamento conhecidos são removidos sem descartar ID de Página Facebook ou aceitar parâmetros arbitrários. SDK 36, versionCode 422, sem dependências novas. Não adiciona sincronização automática ou publicação. Próxima etapa 0.1.422: cache e sincronização. Compilação e testes reais no aparelho pendentes.

# ALStudio · versão 0.1.420 — Central de canais

Canais substitui o rótulo Estatísticas na navegação (rota interna preservada). Cabeçalho com nome do perfil/canal, símbolo da rede, seletor marca/plataforma, atualização manual, última coleta oficial ou registro local e engrenagem. Visão geral, Vídeos, Comentários e Analytics são áreas independentes. A visão geral isola a plataforma e marca selecionadas, exibe dados públicos YouTube e manuais separadamente, gráficos por origem e até três vídeos recentes do cache existente, com miniaturas HTTPS sob demanda. Vídeos e Analytics reutilizam consultas existentes; comentários, envio e notificações ainda não estão implementados e não executam ações. A engrenagem abre tela dedicada para marcas, perfis, APIs, histórico, registros, capturas, Gemini, identificação e ajuda. Os totais agregados manuais continuam acessíveis nas configurações. Sem alteração de armazenamento, credenciais, escopos OAuth ou clientes de API; sem dependências novas, SDK 36, versionCode 421. Próxima etapa 0.1.421: seletor de contas refinado, nomes e fotos oficiais, suporte a múltiplas contas com migração segura. Sincronização automática fica para 0.1.422. Compilação Android e teste visual dependem de ambiente com Gradle/SDK.

# ALStudio · versão 0.1.419 — Conexões YouTube e orientação OAuth

A configuração YouTube esconde a entrada de credencial já salva; Reconfigurar abre a edição e Remover exige confirmação, preservando históricos. O teste oficial mostra identidade e permite confirmar o vínculo do canal sem repetir o cadastro; mantém perfis existentes e evita substituir contas com histórico. Aceita links HTTPS de canal com parâmetros conhecidos de compartilhamento (`si`, `feature`, `utm_*` selecionados), removendo-os na normalização; rejeita links de vídeos, credenciais e hosts alheios. Detalhes distinguem números públicos, vídeos e Analytics privado. Diálogos de atualização e Analytics usam layout compacto; ajuda e configuração OAuth recolhíveis, links para Público/usuários de teste, escopos e cliente Android; erro de autorização orienta sobre 403 sem presumir a causa de todo cancelamento. O bloqueio do Google exige ajuste externo no mesmo projeto, não pode ser removido pelo APK. Sem novas dependências; SDK 36, versionCode 420. Compilação Android e testes reais pendentes. Foto de perfil, análise inteligente Gemini e outros refinamentos permanecem pendentes.

# ALStudio · versão 0.1.418 — Editor compacto e renomeação de clipes

A área principal usa safeDrawingPadding para evitar barras do sistema e recortes; diálogos independentes mantêm o comportamento próprio. Paleta de personagens com oito cores mais distintas, escolha inicial não usada, dois grupos de quatro e indicação por personagem na linha de Vozes IA; cores salvas permanecem intactas até edição manual, e aplicação às legendas continua explícita. Navegador de clipes à esquerda do tempo, inclusive com um único clipe; setas anterior/próximo junto da reprodução, velocidade compacta e rolagem horizontal em larguras menores. Renomeação pelo lápis na lista de clipes ou no menu do clipe: altera somente Clip.title, preserva URI, ID, duração e vínculos, usa confirmação e desfazer/refazer. Não renomeia arquivos físicos. SDK 36, versionCode 419, sem novas dependências. Compilação Android e validação visual no aparelho pendentes. A análise Gemini de estatísticas fica para a próxima etapa.

# ALStudio · versão 0.1.417 — Identificação do aplicativo

Ajustes → Identificação do aplicativo; atalhos também na central de Conexões de APIs, YouTube Data API e YouTube Analytics. Exibe pacote real da instalação, SHA-1 e SHA-256 dos certificados atuais do APK, versão e versionCode. Cada campo possui botão de cópia próprio, sem copiar tudo. Reaproveita StatsCopyValue e usa o mesmo cálculo SHA-1 para o cabeçalho Android do cliente YouTube. Compatível com API 26/27 (GET_SIGNATURES) e 28+ (GET_SIGNING_CERTIFICATES); em caso de vários signatários, exibe cada par de hashes separadamente. Não lê chaves privadas nem envia dados à IA; sem novas dependências. SDK 36, versionCode 418. Compilação Android e teste de cópia no aparelho pendentes. Análise inteligente Gemini permanece como próxima etapa (0.1.418).

# ALStudio · versão 0.1.416 — Histórico centralizado

Estatísticas → Histórico de estatísticas ou detalhes da plataforma: filtros por marca, rede, origem (manual, captura revisada, API YouTube) e janela de 7/28 dias ou todos os registros disponíveis. Compara os dois últimos totais válidos da mesma origem e métrica, com diferença absoluta, percentual quando a base não é zero e horários reais; ignora valores ausentes e não compara horários conflitantes. Dados oficiais do YouTube exibidos sem cálculos derivados, respeitando vínculo e cache de 30 dias; não copia dados de APIs para o histórico manual. Regras: https://developers.google.com/youtube/terms/developer-policies. Mantém os limites e armazenamento existentes; Facebook/TikTok/Analytics privados permanecem temporários nas respectivas telas. Sem novas dependências, SDK 36, versionCode 417. Compilação Android e testes físicos pendentes. Próxima etapa: análise Gemini de dados independentes, observando as permissões de cada fonte.

# ALStudio · versão 0.1.415 — Capturas de estatísticas

Estatísticas → Gemini → Importar captura, seletor Atualizar estatísticas ou detalhes da plataforma: selecione perfil cadastrado e uma imagem PNG/JPEG/WebP até 6 MB pelo seletor do Android. Consentimento explícito antes de uma chamada Gemini multimodal, sem pesquisa externa, sem fallback, com cancelamento, controle de ritmo e registro de consumo statistics_capture. Relatório temporário com conta visível, valores literais, períodos, curtidas, publicações e métricas por vídeo quando legíveis; sugestões de seguidores e views cumulativos somente como inteiros exatos. Revise/edite os dois campos, confirme a identidade e informe a data e hora do print; grava apenas esses totais no histórico manual com fonte capture, preservando registros antigos e separação das APIs oficiais. Nenhuma imagem ou relatório completo é persistido pelo módulo; não há importação em lote ou armazenamento de métricas adicionais nesta versão. Tutorial atualizado. SDK 36, versionCode 416, sem novas dependências. Compilação Android e consulta real pendentes. Próxima etapa: histórico centralizado.

# ALStudio · versão 0.1.414 — TikTok Display API

Estatísticas → TikTok, engrenagem ou Atualizar estatísticas: cadastro por @usuário/link canônico, consulta oficial do perfil autorizado com confirmação de username e open_id, seguidores, seguindo, curtidas recebidas e vídeos públicos. Após testar, lista paginada de até 200 vídeos (20 por chamada, 10 páginas), deduplicação por ID, visualizações, curtidas, comentários e compartilhamentos; soma somente dos vídeos consultados e cobertura explícita, lista parcial identificada. Token OAuth de usuário fornecido manualmente, mantido apenas em memória durante a janela, sem Client Secret/refresh token no APK, sem armazenamento de métricas ou envio ao Gemini. Requer app aprovado, Login Kit/Display API, escopos user.info.basic, user.info.profile, user.info.stats e video.list, e autorização/troca de código realizada externamente no backend do desenvolvedor; não inclui login automático nem renovação. Consultas GET user/info e POST video/list estritamente de leitura, sem publicação. Interface compacta, botão colar, mostrar/ocultar e tutorial com links oficiais. SDK 36, versionCode 415, sem novas dependências. Compilação Android e token real pendentes. Próxima etapa: importação de capturas de tela.

# ALStudio · versão 0.1.413 — Refinamento de Estatísticas

Painel com margens de 12 dp e espaçamento de 8 dp; seleção de coleta por plataforma, cartões manuais e oficiais separados, engrenagem geral e por rede, detalhes com atalhos para vídeos, Analytics, coleta, gráficos e registro manual. Central de conexões independente; janelas compactas com largura de 94%, conteúdo rolável, ajuda recolhida e tutorial no rodapé. YouTube e Meta: colar, mostrar/ocultar credenciais, ações de criação/ativação e teste/salvamento lado a lado; copiar pacote/SHA-1 do YouTube; ID numérico da Página Facebook aceito no cadastro sem exigir link copiado (gera URL canônica e confere ID na consulta). Mantém armazenamento criptografado, confirmação de identidade, histórico e separação de fontes; não altera clientes HTTP, não inclui atualização em lote nem novas métricas. Relatórios Facebook continuam em memória. SDK 36, versionCode 414, sem novas dependências. Compilação Android, teste visual e APIs reais pendentes. Próxima etapa: TikTok Display API (0.1.414).

# ALStudio · versão 0.1.412 — Facebook Insights

Estatísticas → Facebook • estatísticas pela API ou Conexões de APIs: configure ID numérico e token de Página da Meta (permissões pages_show_list, pages_read_engagement e read_insights), teste identidade via /me, confira e confirme o salvamento criptografado por marca/perfil (Android Keystore, exclusão de backup e transferência). Consulta explícita GET via Graph API v26.0: seguidores, visualizações de conteúdo e visualizadores únicos na última janela disponível de 7/28 dias, com fim do período e hora da coleta; métricas indisponíveis não são zeros. Se Insights falhar, exibe seguidores e aviso. Não mistura com totais cumulativos; relatórios somente em memória, sem Gemini, sem publicação, sem atualização automática. Tutorial com links oficiais e Graph API Explorer. Token pode expirar, remoção local não revoga acesso. Requer Página administrada, app Meta e permissões, possivelmente revisão. SDK 36, versionCode 413, sem novas dependências. Compilação Android e API real pendentes. Próxima etapa: TikTok.

# ALStudio · versão 0.1.411 — YouTube Analytics e correção do CI

Corrige as cinco reprovações do log Gerar APK 36: extrai definições compartilhadas da MainActivity (796 linhas) e adapta o contrato de retirada das integrações sociais para permitir apenas os novos componentes de estatísticas somente leitura, preservando o bloqueio de publicação e os testes anteriores. Estatísticas → YouTube Analytics: após vincular o canal oficial, autorize a conta proprietária via Google Identity Services (play-services-auth 22.0.0); escopos youtube.readonly e yt-analytics.readonly; consulta GET por ID explícito do canal, sem Gemini. Relatórios diários de 7/28/90 dias até ontem no fuso Pacífico: views, minutos assistidos, duração e percentual médios, inscritos ganhos/perdidos; dias ausentes não são zeros. Tokens e relatórios somente em memória; nenhuma receita, curva por vídeo, persistência ou atualização automática. Tutorial para ativar Analytics API, configurar consentimento, usuário de teste e cliente OAuth Android com SHA-1/pacote. Revogação via conta Google. Requer Google Play Services, configuração OAuth e conta com acesso ao canal. SDK 36, versionCode 412. Compilação Android e autorização real pendentes. Próxima etapa: Meta Graph API.

# ALStudio · versão 0.1.410 — Vídeos individuais do YouTube

Estatísticas → Vídeos do YouTube: requer uma primeira coleta oficial confirmada para vincular o ID estável do canal. Consulta channels.list (playlist de envios), playlistItems.list paginada e videos.list em lotes de 50, até 500 IDs/21 chamadas por ação explícita. Verifica ID e canal de cada vídeo, inclui somente públicos; sinaliza lista parcial e resultados ausentes. Exibe título, publicação, visualizações, curtidas e comentários (ausentes = —); pesquisa local e ordenação por data ou contador, detalhes, miniatura sob demanda e link oficial. Confirmação antes de salvar; até dez coletas por marca/canal em cache noBackupFilesDir, expiração em 30 dias, exclusão manual e limpeza ao retorno ao app e leitura/escrita (sem execução garantida com app fechado). Sem Gemini, OAuth, métricas privadas, classificação Shorts ou atualização automática. Miniaturas não são armazenadas; consulta pode ser cancelada entre chamadas. Tutorial atualizado, SDK 36, versionCode 411, sem novas dependências. Compilação e teste real pendentes. Próxima etapa: 0.1.411, autorização e integração YouTube Analytics.

# ALStudio · versão 0.1.409 — Métricas oficiais do YouTube

Estatísticas → Atualizar YouTube pela API: usa a chave protegida da versão anterior e consulta channels.list com snippet,statistics, em uma única chamada explícita. Exibe nome, ID, inscritos públicos (arredondados; ocultos quando indisponíveis), visualizações cumulativas e quantidade de vídeos públicos. Aceita @canal, ID UC ou URL compatível no cadastro; confirmação vincula o ID estável à marca e salva o resultado separado dos dados manuais. Consultas posteriores usam o ID vinculado. Painel oficial, indicação de fonte e horário da consulta, gráfico YouTube alternável entre API e manual, até 60 registros por marca, expiração de 30 dias e limpeza no retorno ao app e nas operações de histórico; não há execução garantida enquanto o app estiver fechado. Cache excluído de backup/transferência, exclusão manual disponível. Não agrega números da API com métricas manuais de outras redes. Nenhum envio ao Gemini; nenhuma coleta automática, OAuth, vídeo individual ou métricas privadas. Política de armazenamento: https://developers.google.com/youtube/terms/developer-policies. Tutorial atualizado. SDK 36, versionCode 410, sem novas dependências. Testes de regras JVM e contratos estáticos executados; testes instrumentados adicionados, compilação Android e chave real pendentes. Próxima etapa: 0.1.410, coleta individual de vídeos pela Data API.

# ALStudio · versão 0.1.408 — Conexões de APIs oficiais

Estatísticas → engrenagem ou Configurar APIs oficiais: central com configuração da YouTube Data API v3, link para ativar API e criar chave no Google Cloud, pacote e SHA-1 da instalação, campo mascarado, salvamento e remoção confirmada. Uma chave local compartilhada entre marcas, isolada da chave Gemini, protegida com AES-GCM/Android Keystore e excluída de backup/transferência. Ação explícita Testar conexão consulta channels.list (part=snippet, id/forHandle/forUsername) com chave no cabeçalho x-goog-api-key, sem redirecionamento, sem retry e sem enviar dados ao Gemini. Aceita @canal, ID UC ou link compatível; mostra nome e ID retornados, não modifica perfis nem salva métricas. Chave digitada pode ser testada antes de salvar; chave existente pode ser testada sem ser exibida. Teste usa uma chamada e cota do projeto. Restrições Android podem exigir compatibilidade do serviço e assinatura correta; não confirmadas online. Tutoriais preservados e atualizados; Analytics, Meta, TikTok ainda planejados. Pesquisa Gemini permanece complementar. Próxima etapa revisada: 0.1.409 coleta de métricas públicas pela Data API e associação segura ao canal cadastrado. SDK 36, versionCode 409, sem novas dependências. Compilação Android e teste real com credencial pendentes.

# ALStudio · versão 0.1.407 — Consulta por URL

Estatísticas → Pesquisar canais: novo método Consulta pelo link (padrão), usando URL Context no REST generateContent com a chave e modelos existentes; Google Search continua disponível mediante seleção explícita. Uma tentativa por confirmação, sem fallback automático. Exige resposta STOP, texto e metadados de leitura bem-sucedida da URL cadastrada; compara domínio, caminho e consulta, tolerando apenas caixa do domínio e barra final. Redirecionamentos diferentes são rejeitados por precaução. Exibe fonte, horário e tokens; contabiliza o consumo em statistics_url_context. A leitura pode usar cache, falhar em páginas bloqueadas ou exigir login; não confirma exatidão de métricas. Registro manual e histórico preservados; sem gravação automática de respostas. Tutorial atualizado. SDK 36, versionCode 408, sem novas dependências. Próxima etapa: importação de capturas de tela. Compilação Android e teste real da API pendentes.

# ALStudio · versão 0.1.406 — Pesquisa pública Gemini

Estatísticas → Pesquisar canais: escolha um perfil cadastrado e um modelo compatível com Google Search (Flash-Lite 3.5 por padrão; opções 3.6 Flash e 2.5 Flash-Lite, disponibilidade depende do projeto). Uma chamada REST generateContent por confirmação, com chave ativa já criptografada, controle de ritmo local configurado, registro de consumo e cancelamento; sem fallback, sem tarefas em segundo plano. A resposta temporária solicita seguidores, views cumulativas, publicações, curtidas, período, data e fontes; exige metadados de grounding e conclusão STOP. Exibe texto, links de fontes, sugestões HTML fornecidas pelo Google quando disponíveis em WebView isolada sem JavaScript/acesso local, horário da consulta e tokens informados. A pesquisa não comprova identidade nem atualidade, não acessa métricas privadas; pode custar tokens e buscas, inclusive exigir faturamento. A resposta não é persistida, nem alimenta automaticamente os gráficos; após conferir os dados, abra o registro manual de totais exatos. O tutorial contém os passos e links para configuração e preços. Relatório inteligente e atualização em lote continuam pendentes. Sem dependências novas, SDK 36, versionCode 407. Próxima etapa: URL Context. Compilação Android e teste real com credencial pendentes.

# ALStudio · versão 0.1.405 — Marcas e canais

Estatísticas: seletor de marcas, criação e renomeação, cadastro de um perfil por plataforma em cada marca (nome e URL pública HTTPS). Até 50 marcas; dados manuais e gráfico filtrados pelo ID da marca, até 60 registros por rede e marca. Registros 0.1.404 sem ID pertencem à marca inicial Meus canais; renomear não altera o histórico. Ao vincular o primeiro perfil a registros anteriores, confirme que pertencem à mesma conta. Uma vez cadastrado, o link fica bloqueado quando há registros para evitar misturar contas. Não há exclusão nesta etapa. A validação local de URL verifica domínio, formato e ausência de credenciais/parâmetros, exceto ID numérico do Facebook; não confirma se o endereço existe ou é do perfil. Não são enviados dados nem chamadas online. Tutorial anterior preservado. SDK 36, versionCode 406, sem dependências novas. Próxima etapa: pesquisa online Gemini. Compilação e testes físicos pendentes.

# ALStudio · versão 0.1.404 — Central de Estatísticas

Nova aba Estatísticas entre Projetos e Ajustes, independente de projetos. Painel com cartões de seguidores/inscritos e visualizações, cobertura explícita, gráfico por plataforma, cinco redes (YouTube, Facebook, Kwai, Clapper, TikTok) e área Análise Gemini. Toque em uma rede para registrar manualmente números cumulativos inteiros ou deixar métricas desconhecidas vazias. Horário do registro local, até 60 entradas por plataforma em preferências privadas; gráfico dos últimos 14 registros com views. Um perfil por rede nesta fase; não use números de períodos diferentes nem perfis diferentes. Totais parciais não representam pessoas únicas e podem ter datas diferentes. Nenhum número de demonstração. Tutorial de APIs com links oficiais e atalho para a configuração Gemini existente, sem copiar chaves. Atualização automática e relatório Gemini explicitamente desabilitados enquanto não houver integração. Próxima etapa: cadastro persistente de marcas/canais e migração dos registros manuais. Sem novas dependências, SDK 36, versionCode 405, assinatura e cinco variantes preservados. Compilação Android e teste visual pendentes.

# ALStudio · versão 0.1.403 — Estabilização do Modo Narração

Final da segunda rodada. Etapas → Reiniciar checklist: confirmação explícita, preserva projeto, arquivos, roteiro e modo guiado/livre. Conferir e exportar → Verificação antes de exportar (também nas ferramentas livres): diagnóstico local dos metadados resolvidos das faixas narradas, cobertura temporal sem dupla contagem de sobreposições, faixas inativas e faixas que excedem o fim do projeto, presença de legendas. Não verifica arquivos nem conteúdo acústico, não bloqueia exportação e não altera o projeto. A mesma política passa a fundamentar a evidência de narração no guia. Prévia dedicada deixa de consultar FPS para avanço de quadros, abrir diálogo restaurado de edição de áudio ou preparar faixas extras silenciadas. Editor comum preservado. SDK 36, versionCode 404, assinatura, workflow e cinco variantes preservados. A próxima rodada proposta é avaliar clonagem de voz offline; não implementada nesta versão. Compilação Android e reprodução física pendentes.

# ALStudio · versão 0.1.402 — Prévia integrada do vídeo narrado

Modo Narração → Mixagem, Legendas finais ou Conferir e exportar → Prévia do vídeo narrado (também nas ferramentas livres). Tela somente de revisão, reutiliza a composição rápida e o player do editor: vídeo, faixas extras, música, PiP, legendas, marca textual e redução de som ambiente. Reproduz a partir do cursor, em velocidade normal, sem autoplay; busca pela barra, saltos de 10 segundos limitados ao projeto, pausa e volume temporário. Retorna ao mesmo checklist com cursor atualizado, sem concluir a etapa. Indicador de faixa narrada é baseado nos metadados, não em detecção acústica. Na prévia dedicada, prepara apenas faixas extras atuais ou com início nos próximos 2 segundos; a mixagem de exportação e o editor comum são preservados. A revisão é aproximada (não renderiza MP4, não assegura sincronismo/efeitos exatos; utilize o teste de trecho da exportação). Sem API, novas dependências, alteração de projeto ou de mídias. SDK 36, versionCode 403, assinatura e cinco variantes preservados. Próxima etapa: otimização e estabilização (0.1.403). Compilação Android pendente.

# ALStudio · versão 0.1.401 — Planejamento da narração por cenas

Modo Narração → Preparar roteiro / Gerar e inserir voz → Planejar narração (também disponível nas ferramentas livres). Usa o estimador do Estúdio de Voz e o roteiro atual ou capítulos carregados, com distribuição proporcional à duração dos clipes e preferência por finais de frases próximos da divisão. Exibe tempo estimado, meta de ocupação (30%, 50%, 75%, 100%; padrão 50%), alertas de excesso global e por cena, sugestão de início centralizado e opção de copiar cada trecho completo. O percentual é uma meta de avaliação, não modifica a divisão ou força a redução do texto. Até 160 clipes e 120.000 caracteres; lista virtualizada e cálculo em dispatcher de processamento. Nenhuma API, inserção automática, mudança de mídias ou de formato. Não analisa conteúdo visual/acústico, sobreposições, transições ou disponibilidade real de faixa; WAV gerado continua sendo a referência de duração. Plano consultivo temporário; para aplicar, use as ferramentas existentes. SDK 36, versionCode 402, assinatura e cinco variantes preservados. Próxima etapa: prévia integrada do vídeo narrado (0.1.402). Compilação Android pendente.

# ALStudio · versão 0.1.400 — Modo Narração compacto

O Modo Narração agora exibe um resumo curto do projeto, barra baseada nas etapas conferidas ou dispensadas (não na posição), atalhos Ferramentas livres/Modo guiado e Etapas. Checklist completo em diálogo rolável com os mesmos bloqueios de navegação e estados persistentes. Ajuda pelo ícone no cabeçalho; cursor recolhido inicialmente, com tempo atual sempre visível quando disponível. Linhas de ferramentas com ícones, descrições, estado desabilitado e altura mínima de 48 dp; sem altura fixa para acomodar fontes maiores. Mantém confirmações, salvamento, bloqueios, ferramentas livres e editor tradicional. Não altera formato, motores de áudio ou API; não modifica mídia ao abrir. Visibilidade dos diálogos e expansão do cursor são temporárias. SDK 36, versionCode 401, assinatura e cinco variantes preservados. Próxima etapa: 0.1.401 — planejamento inteligente da narração. Compilação e validação visual Android pendentes.

# ALStudio · versão 0.1.399 — Progresso e recuperação do Modo Narração

O guia salva automaticamente a posição, o modo guiado/livre e as etapas conferidas ou dispensadas, em preferências privadas por ID de projeto. A confirmação é manual; abrir uma ferramenta não conclui a etapa. Contexto, roteiro, mixagem e legendas podem ser dispensados explicitamente. É possível retornar às etapas já visitadas; reconfirmar uma anterior remove as confirmações seguintes. Ao perder mídia ou narração ativa, invalida os estados dependentes e retorna à etapa necessária. A revisão final pode ser marcada manualmente, mas não comprova exportação. O progresso é um checklist separado do salvamento do projeto: não restaura roteiro não salvo, não acompanha toda alteração de conteúdo, não é copiado em Save As nem incluído em backups; registros de projetos excluídos podem permanecer localmente. Reconfira depois de editar ou descartar alterações. Falhas de leitura/escrita são sinalizadas; o usuário pode salvar novamente o checklist sem modificar mídia. Sem API, novas dependências ou mudança de formato de projeto. SDK 36, versionCode 400, workflow e cinco variantes preservados. Próxima etapa: 0.1.400 — organização visual e simplificação. Compilação Android pendente.

# ALStudio · versão 0.1.398 — Produção narrada guiada

Modo Narração: sete etapas manuais (vídeos, contexto, roteiro, voz, mixagem, legendas finais e exportação). Abra as ferramentas existentes, confira o resultado e avance; voltar preserva a etapa durante a sessão. Contexto, roteiro separado (para quem narra por legendas), ajustes de mixagem e legendas finais são opcionais. O fluxo guiado verifica mídia e uma faixa marcada como narração, com volume positivo, duração e posição válidas pelos metadados (não verifica conteúdo acústico ou existência do arquivo). A falta de narração ou mídia bloqueia avanço quando necessário e oferece retorno. Alternância para todas as ferramentas mantém a posição da sequência e o editor tradicional não muda. Indicador representa posição, não conclusão. Estado temporário por projeto, sem persistência após sair/encerrar; recuperação de progresso será a próxima etapa (0.1.399). Sem geração, edição ou envio automático; reutiliza as confirmações e o salvamento atuais. SDK 36, versionCode 399, assinatura e cinco variantes preservados. Compilação Android pendente.

# ALStudio · versão 0.1.397 — Modo Narração

Home → Modo Narração → Novo vídeo narrado ou projeto existente; também acessível pela central Legendas → Narração. Usa a importação, catálogo, rascunho, salvamento e exportação atuais, sem criar outro formato de projeto. Painel organizado em preparação, roteiro/voz e finalização, com cursor de referência, atalho ao editor completo, análise visual, diário, roteiro, perfis e capítulos (abertura direta dos respectivos diálogos no Estúdio de Voz), narração por legenda, mixagem, legendas finais e exportação. Retorno das principais ferramentas à central; sair usa a confirmação de alterações existente. Abertura não chama Gemini nem modifica mídia; cada ferramenta conserva suas confirmações. Estado de navegação opcional salvo pelo Android, compatível com snapshots anteriores; recuperação de rascunho continua pelo editor existente. Não automatiza a geração, não cria um novo motor e ainda não é um assistente linear com progresso persistente. SDK 36, versionCode 398, assinatura e cinco variantes preservados. Próxima etapa sugerida: modo guiado com acompanhamento das etapas e atalhos de continuação. Compilação e testes Android pendentes.

# ALStudio · versão 0.1.396 — Otimização para vídeos longos

Exportação: valida as janelas reais das faixas extras e agrupa WAVs marcados como narração com roteiro vinculado em sequências Media3 não sobrepostas, preservando recortes, lacunas, volume e efeitos por item. Faixas comuns e narrações sem roteiro ou sem extensão WAV reconhecível mantêm sequências independentes. Intervalos sobrepostos recebem sequências distintas. Busca binária dos intervalos de atenuação; lista virtualizada na normalização, duração do projeto calculada uma vez na filtragem e reaproveitamento da leitura de metadados de uma mesma URI nas legendas finais, com verificação prévia de limites e cancelamento entre leituras. Sem mudança de formato dos projetos, limite de geração, API, mídias originais ou fluxo de edição. A redução de sequências é comprovada no planejamento JVM; consumo de memória, comportamento de gaps e timestamps do Media3 e exportação longa no Android ainda precisam ser medidos. SDK 36, versionCode 397, cinco variantes e assinatura preservados. Última etapa da lista inicial; próximo desenvolvimento: Modo Narração exclusivo (0.1.397).

# ALStudio · versão 0.1.395 — Recuperação e economia de dados

Estúdio de Voz → Capítulos: ao confirmar a geração contínua de um capítulo, salva o plano e o texto atualizado antes de enviar ao Gemini. Bloqueia o envio quando existe plano diferente ou ilegível; confira/restaure ou salve explicitamente o plano atual. Depois da resposta, grava WAV e associação em bloco não cancelável, sem apagar áudio anterior; se o vínculo falhar, WAV permanece na biblioteca. Restauração manual por projeto/Home e atalho Ir ao primeiro pendente. Ouvir WAV salvo funciona offline; a confirmação de geração oferece Usar WAV salvo para texto idêntico, sem nova solicitação, com as configurações da geração anterior. Não há retomada automática de chamadas, nem garantia de recuperação de uma resposta perdida antes da gravação; alterações fora da geração ainda exigem salvamento explícito. Narrar pelas imagens: opção econômica, até três quadros de 60 KiB (180 KiB JPEG, até 240 KiB em base64, sem contar texto/conexão), mantém autorização, seleção e modo normal de até oito quadros. Menos amostras podem omitir acontecimentos. SDK 36, versionCode 396, cinco variantes e assinatura preservados. Próxima etapa: otimização e validação para vídeos longos (0.1.396), depois modo exclusivo de narração. Compilação Android pendente.

# ALStudio · versão 0.1.394 — Diário de viagem

Legendas → Narração → Diário de viagem. Até 200 registros privados por projeto, associados à posição do cursor, com data opcional, local, distância informada, condições da estrada e observações. Cadastro, edição e exclusão confirmada, persistência explícita em arquivo privado, proteção contra sobrescrever catálogo ilegível ou desatualizado. Sem GPS ou API. Selecione registros para prévia e importação como texto de referência no Estúdio de Voz; a revisão documental pode transformá-los em roteiro, sem narrar rótulos editoriais. Narrar pelas imagens → Adicionar contexto do diário: pré-seleciona os registros do intervalo, permite mudar seleção e acrescenta contexto sem sobrescrever notas existentes. Limite total de 4.000 caracteres por importação, sem truncamento; envio à IA apenas no fluxo existente mediante ação do usuário. Posições são referências editoriais e não acompanham cortes; data e distância são preenchidas manualmente. Diário não incluído no backup/exportação do projeto nesta etapa. SDK 36, versionCode 395, cinco variantes e assinatura preservados. Próximas etapas: recuperação e economia de internet (0.1.395), otimização de vídeos longos (0.1.396), depois organização em modo exclusivo de narração. Compilação Android pendente.

# ALStudio · versão 0.1.393 — Legendas da narração final

Legendas → Narração → Legendas da narração final. Novas faixas de capítulos e narração contínua/sincronizada Gemini guardam roteiro e duração da fonte; WAV contínuo do Estúdio de Voz guarda texto integral nos metadados privados (montagens por cenas ficam sem texto automático). Faixas antigas aceitam texto integral manual. Selecione uma faixa ou todas com texto vinculado; verifica duração da mídia, exige faixa inteira, não muda áudio, ignora faixas mudas e rejeita sobreposição entre narrações. Tempos estimados por quantidade de caracteres, não reconhecimento ou alinhamento de palavras; blocos preferencialmente até 64 caracteres, mínimo 250 ms, máximo 120 faixas, 120 mil caracteres e 5.000 legendas. Prévia e exportação SRT separado em Download/ALStudio; inserção explícita apenas sem sobreposição às legendas existentes (não substitui originais). Sem API. Legendas inseridas permanecem independentes e não acompanham edição posterior do áudio; gere novamente se necessário. SDK 36, versionCode 394, cinco variantes e assinatura preservados. Próxima etapa: diário de viagem (0.1.394). Compilação Android pendente.

# ALStudio · versão 0.1.392 — Narração pelas imagens

Legendas → Narração → Narrar pelas imagens. Escolha 30, 60 (padrão) ou 180 segundos a partir do cursor; prepare localmente até oito quadros JPEG de até 60 KiB cada, lado maior de até 432 px, respeitando cortes do vídeo principal. Amostragem temporal, não detecção semântica de cenas; fotos, PiPs, efeitos e áudio não são enviados. Confira miniaturas, desmarque quadros e escreva até 4.000 caracteres de contexto ou copie explicitamente as legendas do intervalo. Escolha estilo, pessoa e instruções documentais; usa modelo de texto salvo no Estúdio de Voz ou padrão existente. Envio somente por autorização explícita; Gemini recebe quadros selecionados, horários no projeto, contexto e preferências, sem URIs ou nomes de arquivos. Reutiliza transporte, credenciais, failover, recuperação e registro de uso. Resultado JSON de até 4.000 caracteres, conferência e aplicação manual ao roteiro, preservando legendas, planos e WAVs. Sem geração automática de voz ou análise de vídeo integral; amostras podem omitir eventos e IA pode errar. SDK 36, versionCode 393, cinco variantes e assinatura preservados. Próxima etapa: legendas da narração final (0.1.393). Compilação Android pendente.

# ALStudio · versão 0.1.391 — Normalização da narração

Áudio → Mixagem → Normalizar volume da narração → Analisar e comparar. Analisa localmente faixas ativas marcadas como narração (WAV PCM 16 bits, mono/estéreo, 8–96 kHz), respeitando recortes e duração do projeto. RMS de blocos ativos de 20 ms, alvo aproximado −20 dBFS e margem de pico próxima de −1 dBFS. Prévia dos volumes antes/depois, confirmação explícita, cancelamento e proteção contra projeto alterado. Ajusta apenas o volume existente (0–100%), não amplifica além do sinal original, não altera arquivos, não usa API. Sinal muito baixo, pico limitante, silêncio, formato não suportado e erro de leitura são indicados; faixas mudas e comuns permanecem intactas. Limites de 30 min por faixa e 120 min acumulados por análise. Não é normalização LUFS nem compressor/limitador em tempo real. SDK 36, versionCode 392, assinatura e cinco variantes preservados. Próxima etapa: análise visual dos vídeos com IA (0.1.392). Compilação Android pendente.

# ALStudio · versão 0.1.390 — Som ambiente durante narração

Áudio → Mixagem: escolha 10%, 25% (padrão), 40% ou Off (100%) do volume original do vídeo principal durante as faixas marcadas como narração. Novas inserções Gemini contínuas, sincronizadas, da biblioteca do Estúdio de Voz e por capítulos recebem a marca automaticamente. Faixas antigas e importadas comuns não são reclassificadas; abra o botão de volume da faixa e ative Tratar como narração. Envelope local com entrada de 200 ms, recuperação de 300 ms, união de intervalos sobrepostos e desconsideração de faixas silenciadas. Prévia do editor, escuta da mixagem e exportação usam o mesmo cálculo temporal; prévias amostram a cada 40 ms, exportação processa PCM. Dublagem de legendas com preDubVolume mantém o limite legado de 10% absoluto, agora com rampas; Off desativa somente a redução configurável de narração. Música, PiPs e outras faixas não recebem atenuação. Configuração salva no projeto, mídias intactas, sem API. SDK 36, versionCode 391, cinco variantes e assinatura preservados. Próxima etapa: normalização do volume da narração (0.1.391). Compilação Android pendente.

# ALStudio · versão 0.1.389 — Sincronização por cenas

No projeto, Legendas → Narração → Abrir roteiro livre → Capítulos → Sincronizar capítulos nas cenas. Exige todos os WAVs disponíveis e edição do capítulo registrada. Mede as durações reais, parte do cursor, prefere inícios de clipes e reserva intervalos das faixas extras existentes. Intervalo mínimo de 500 ms entre capítulos; se a preferência por cenas impedir o encaixe, tenta posicionamento contínuo nos espaços livres. Permite atravessar clipes, sem corte ou aceleração. Prévia com horários e cenas, inserção explícita e conjunta via cópias privadas e proteção contra projeto alterado e duplicação de URI. Não interpreta imagens, não reserva legendas nem música de fundo, não altera clipes ou WAVs, não chama IA. Cópias privadas podem permanecer se uma importação falhar; nenhuma faixa é confirmada antes do conjunto estar pronto. SDK 36, versionCode 390, cinco variantes e assinatura preservados. Próxima etapa: redução dinâmica do áudio ambiente (0.1.390). Compilação Android pendente.

# ALStudio · versão 0.1.388 — Narração por capítulos

No Estúdio de Voz, abra Narração por capítulos, cole até 120.000 caracteres ou copie as legendas válidas do projeto. Divisão local em trechos de até 2.000 caracteres, preferindo parágrafos, frases e espaços, com edição individual até 4.000 caracteres. Gere cada capítulo em Áudio contínuo pelo motor existente; o WAV salvo fica vinculado ao texto gerado e pode ser ouvido novamente. Registre edições e salve explicitamente o plano privado (um por projeto e outro na Home), restaure mediante confirmação. Os WAVs continuam na biblioteca, sem cópias novas ou exclusão ao substituir plano. O perfil de narração continua manual; o plano não salva configurações TTS nem horários. Sem montagem automática ou sincronização por capítulos nesta etapa. SDK 36, versionCode 389, cinco variantes e assinatura preservados. Próxima etapa: sincronização inteligente por cenas (0.1.389). Compilação Android pendente.

# ALStudio · versão 0.1.387 — Perfis de narração

No Estúdio de Voz, salve até 20 perfis locais nomeados, com voz Gemini, modelo TTS, interpretação, idioma, estilo documental, pessoa narrativa e até 500 caracteres de instruções de redação. Aplicação manual entre projetos, atualização e exclusão confirmadas; nomes únicos sem distinção de maiúsculas. Catálogo privado com gravação por arquivo temporário e proteção contra sobrescrever dados ilegíveis. Aplicar limpa seleção de áudio e amostra temporária, preserva roteiro, legendas, modo de divisão, janelas e WAVs salvos. Instruções personalizadas são enviadas somente ao confirmar revisão documental; não mudam diretamente a síntese de voz. Nenhum perfil automático, nenhuma chave ou roteiro salvo no catálogo. SDK 36, versionCode 388, cinco APKs e assinatura preservados. Próxima etapa: narração extensa por capítulos (0.1.388). Compilação Android pendente.

# ALStudio · versão 0.1.386 — Revisão documental

Revisão documental no menu IA do roteiro do Estúdio de Voz (acessível pela central de Legendas). Escolha documentário, vlog ou cicloviagem e primeira ou terceira pessoa; instruções para preservar fatos, atribuições e incertezas. Comparação alternável entre fonte e sugestão, com confirmação e verificação de rascunho inalterado. Aplicar texto diferente limpa seleção de áudio, tom e janelas congeladas sem excluir arquivos; legendas e horários originais permanecem intactos. Usa transporte, credenciais, cota e recuperação Gemini existentes; limite de 4.000 caracteres mantido. A IA pode errar e exige revisão humana. SDK 36, versionCode 387, assinatura e cinco APKs preservados. Próxima etapa: perfis reutilizáveis (0.1.387). Compilação Android pendente.

# ALStudio · versão 0.1.385 — Estúdio de Narração

Atalho de narração no cabeçalho de Legendas. Central reúne gerador Gemini sincronizado, Vozes IA por legenda e Estúdio de Voz para roteiro livre. Lotes locais em ordem temporal, até 12 falas e 4.000 caracteres, com prévia e confirmação; falas maiores ficam isoladas e bloqueadas, sem truncamento. Roteiro de projeto em memória, separado do roteiro da Home; gravação em disco e biblioteca de WAV continuam usando os recursos explícitos existentes e compartilhados. A importação posiciona o cursor no primeiro trecho e não chama IA nem altera as legendas. SDK 36, versionCode 386, assinatura e cinco APKs preservados. Próxima etapa: revisão documental de roteiro (0.1.386). Compilação Android pendente.

# ALStudio · versão 0.1.384 — Modelos de edição

Modelos locais de PiPs, marca de texto global, formato e transição padrão; aplicação confirmada e proteção de referências da biblioteca. Introduções e encerramentos continuam no seletor existente, não integram os novos modelos. SDK 36, versionCode 385. Compilação Android pendente.

# ALStudio · versão 0.1.383 — Revisão visual de legendas e PiPs

Revisão de legendas com prévia por ícone, menu de edição/divisão/união, texto e horários com espaço próprio e rodapé fixo. PiP abre apenas a ferramenta escolhida (posição, tamanho, duração, opacidade ou som), com cabeçalho e botão Concluído fora da rolagem. Cartões de ferramentas adaptam altura ao conteúdo. Preserva lógica, SDK 36, versionCode 384, cinco APKs e assinatura. Modelos reutilizáveis ficam para a próxima etapa (0.1.384), antes dos presets de legendas.

# ALStudio · versão 0.1.382 — Posicionamento preciso de PiPs

Nove pontos com margem de 0, 2, 4, 6 ou 10% do lado curto, alinhamento ao ponto mais próximo, setas com passos de 0,5%, 1% ou 5%, coordenadas do centro e controle de deslocamento livre por setas. Escala fina de 1% e maior tamanho sem corte (centralizado). Prévia sem recorte arredondado do conteúdo; validação de colisões usa o formato fixo do projeto e centros efetivos. Margens e passos são escolhas temporárias do painel; a posição resultante é salva nos campos existentes. Não altera caminhos, mídias, esquema ou dependências. SDK 36, versionCode 383, cinco APKs e assinatura preservados. Próxima etapa: modelos reutilizáveis (0.1.383).

# ALStudio · versão 0.1.381 — Favoritos e organização

Favoritos e categoria por mídia, pesquisa por nome/categoria/ID sem distinção de acentos, filtros combináveis e ordenação por importação, nome, tamanho e última seleção. Histórico persistido quando uma mídia é escolhida na biblioteca, não após confirmação da edição. Metadados privados vinculados ao ID existente; nenhuma cópia ou migração. Exclusão protegida remove metadados somente após excluir a mídia. SDK 36, versionCode 382, cinco APKs e assinatura preservados. Próxima etapa: posicionamento preciso de PiPs (0.1.382).

# ALStudio · versão 0.1.380 — Gerenciamento da biblioteca privada

Renomeação por nome de exibição (URI e SHA-256 intactos), tamanho total das mídias, detalhes de projetos, rascunhos e backups locais, e exclusão confirmada com nova verificação de referências. Catálogo ou backup ilegível bloqueia exclusão. Mídias e nomes permanecem no armazenamento privado; atualizações não migram nem apagam arquivos. Backups externos exportados manualmente não são indexados. SDK 36, versionCode 381, cinco APKs e assinatura preservados. Próxima etapa: favoritos e organização (0.1.381).

# ALStudio · versão 0.1.379 — Auditoria da biblioteca

Limpeza de importações parciais órfãs sob mutex, reserva de espaço antes de criar temporários, exclusão de arquivos vazios da listagem e mensagens de abertura de mídia. SDK 36, versionCode 380, cinco APKs preservados. Compilação Android pendente.

# ALStudio · versão 0.1.378 — Gemini e correção de compilação

Corrige a montagem do JSON de revisão ortográfica (workflow 18, compileDebugKotlin). Ignora legendas sem letras ou acima do limite de lote na revisão automática, preservando-as no resultado. Mantém horários, fallback, SDK 36, versionCode 379 e cinco APKs. Compilação Android pendente.

# ALStudio · versão 0.1.377 — Prévia na revisão de legendas

Prévia individual na lista de revisão, com apenas um trecho selecionado, usando o reprodutor existente e o áudio dos clipes. Fecha ao sair da composição; sem novas chamadas Gemini. SDK 36, versionCode 378. Compilação Android pendente.

# ALStudio · versão 0.1.376 — Sincronização de legendas

Refinamento limita o deslocamento global sem comprimir palavras nas bordas do vídeo e rejeita ajustes locais com sobreposição de palavras. SDK 36, versionCode 377, cinco APKs preservados. Compilação Android pendente.

# ALStudio · versão 0.1.375 — Revisão de locutores e CI

Corrige contrato de diarização do workflow 17 sem alterar a separação por locutor. Rótulo de voz em cada legenda de revisão, acompanha decisões de nome e associação; navegação por índice evita buscas repetidas. SDK 36, versionCode 376, cinco APKs preservados. Compilação Android pendente.

# ALStudio · versão 0.1.374 — Divisão de legendas e biblioteca

Divisão manual por palavra com horários medidos preservados quando válidos; caso contrário, corte estimado sinalizado para revisão. Biblioteca privada com busca, tamanho, formato e miniaturas carregadas sob demanda. Miniatura de vídeo em API 29+. SDK 36, versionCode 375, cinco APKs preservados. Compilação Android pendente.

# ALStudio · versão 0.1.373 — Biblioteca privada e união de legendas

Biblioteca privada de imagens e vídeos com deduplicação SHA-256, recorte de transparência e fundo branco opcionais, tamanhos em lista. União manual de legendas adjacentes do mesmo locutor; revisão de karaokê necessária. SDK 36, versionCode 374. Compilação Android pendente.

# ALStudio · versão 0.1.372 — Auditoria de legendas

Seleção preguiçosa dos lotes de revisão, aplicação conjunta das correções após todas as respostas válidas, preservando fallback integral e horários. SDK 36, versionCode 373, cinco APKs preservados. Build Android pendente.

# ALStudio · versão 0.1.371 — Segmentação de legendas

Transcribe permite completar a frase com a última palavra quando não há mudança de locutor, pausa longa ou pontuação terminal anterior; máximo de oito palavras, 4,2 segundos e 170 caracteres para essa exceção. Flash-Lite recebe instrução de agrupamento sem alterar validação. Tempos originais preservados. SDK 36, versionCode 372, cinco APKs mantidos. Teste JUnit acrescentado; compilação Android pendente.

# ALStudio · versão 0.1.370 — Revisão ortográfica Gemini

Transcribe conserva horários por palavra; Flash-Lite revisa texto em lotes adicionais após ASR, sem mudar contagem de palavras na revisão automática. Falhas mantêm a transcrição original. Flash-Lite de contingência recebe instrução de revisão na própria transcrição. Alinhamento puro permanece inalterado. Chamadas adicionais podem consumir cota. SDK 36, versionCode 371 e cinco APKs preservados. Build Android pendente. Próxima etapa: segmentação inteligente.

# ALStudio · versão 0.1.369 — Metadados na galeria

Consulta tamanho e dimensões no MediaStore junto aos dados existentes, sem decodificação adicional. Exibe resolução e tamanho por vídeo e soma dos tamanhos conhecidos da seleção; valores ausentes são sinalizados. Mantém ordem, filtros, miniaturas e seletor externo. SDK 36, versionCode 370 e cinco APKs preservados. Compilação Android pendente. Próxima etapa: correção ortográfica Gemini.

# ALStudio · versão 0.1.368 — Exportação prolongada

Validação abre cada URI uma vez por exportação, mantendo a validação de todos os cortes. Quadros JPEG de apoio de transições limitados a duas vezes o lado curto solicitado (máximo 4096 pixels), preservando a proporção e a resolução final. API 26 reduz após decodificar o quadro. SDK 36, versionCode 369 e cinco APKs mantidos. Build Android pendente. Próximas etapas: metadados de tamanho/resolução na galeria e correção ortográfica Gemini preservando falas e horários.

# ALStudio · versão 0.1.367 — Capítulos editáveis

Edição manual de títulos e horários em texto, validação de ordem, início zero, três capítulos e intervalos mínimos de dez segundos. Rascunho persistido por projeto, preservado no diálogo de exportação; restauração dos capítulos automáticos. Limite de 32 mil caracteres; horários manuais não são recalculados após alterações de montagem. SDK 36, versionCode 368, cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.366 — Identidade nas laterais

Atalhos de posição para marca de texto e imagem PiP nas margens de clipes estreitos em 16:9 sem recorte. Prévia das camadas acompanha o formato fixo do projeto. A escala do logo é limitada à margem do clipe atual; textos longos e clipes de outras proporções exigem revisão. Reutiliza camadas e persistência existentes. SDK 36, versionCode 367. Compilação Android pendente.

# ALStudio · versão 0.1.365 — Equilíbrio adaptativo de áudio

O equilíbrio de exportação calcula a mediana RMS dos clipes elegíveis e limita o alvo entre 0,08 e 0,14; reduz somente clipes altos, com ganho mínimo 0,25. Mantém ajustes manuais, dublagem, silêncio e análise local. Não mede LUFS nem picos reais. SDK 36, versionCode 366 e cinco APKs preservados. Compilação Android pendente.

# ALStudio · versão 0.1.364 — Reorganização de clipes

Navegador de clipes permite mover diretamente para uma posição final numerada, inclusive com pesquisa ativa. Reutiliza a edição não destrutiva e histórico de desfazer; elementos que cruzam cortes mantêm seus horários e exigem revisão. SDK 36, versionCode 365 e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.363 — Transições em lote

Seleção de todas as junções ou apenas junções compatíveis sem efeito, com contador antes de aplicar. Preserva efeitos existentes no modo seletivo e relógio do projeto. SDK 36, versionCode 364 e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.362 — Auditoria do CI

O executor de regressões registra todos os resultados antes de bloquear o build se houver falhas. Mantém os testes existentes, SDK 36, assinatura e cinco APKs. VersionCode 363. Compilação Android pendente.

# ALStudio · versão 0.1.361 — Otimização da reprodução

Índice de tempos acumulados reutilizado pelo relógio de legendas e pelo cursor do editor; consulta O(1), com reconstrução quando as durações mudam. Lista de durações reutilizada nas consultas de clipe ativo. Preserva regras de seek, exportação, SDK 36 e cinco APKs. VersionCode 362. Compilação e desempenho Android pendentes.

# ALStudio · versão 0.1.360 — Recuperação de projetos

Rascunhos reconhecem a cópia .bak do AtomicFile mesmo sem arquivo principal; leitura após restauração valida tamanho e checksum existentes. Geração de gravação reservada antes do atraso de 650 ms, invalidando gravações anteriores quando uma nova edição inicia. Não altera o cadastro de projetos ou o formato de rascunho. SDK 36, versionCode 361 e cinco APKs mantidos. Testes Android pendentes.

# ALStudio · versão 0.1.359 — Armazenamento de mídias

Cópias privadas serializadas para evitar duplicações concorrentes da mesma referência. Reserva de 32 MiB no volume privado antes de copiar; fontes de tamanho desconhecido verificadas durante a escrita. Preserva mídias confirmadas e originais; não exclui duplicatas antigas. SDK 36, versionCode 360 e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.358 — Importação e correção do CI

Workflow 10: contrato de remoção de integrações sociais permite exclusivamente o helper local YouTubeChapters.kt, mantendo bloqueios de rede e SDKs. Importação verifica cancelamento entre operações e evita consultar nome de mídia inválida. Mantidos SDK 36, versionCode 359 e cinco APKs. Build Android pendente.

# ALStudio · versão 0.1.357 — Estabilidade da exportação de legendas

Limite UTF-8 de 2 MB aplicado por bloco durante a montagem, evitando construir um resultado agregado excessivo. Intervalos que terminam antes ou no instante zero são descartados. Mantidos Download/ALStudio, extensão automática, SDK 36, versionCode 358 e cinco APKs. Build Android pendente.

# ALStudio · versão 0.1.356 — Exportação direta de legendas

SRT e TXT salvos em Download/ALStudio com nome editável sem extensão; sufixo automático e normalização de extensões repetidas. MediaStore nas APIs 29+, permissão de escrita restrita às APIs 26–28. Preserva tempos e evita sobrescrever arquivos. SDK 36, versionCode 357 e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.355 — Recuperação de temporários e correção do CI

Corrige o contrato antigo da tela de exportação apontado no workflow 9, preservando as configurações de projeto. Limpa temporários de renderização órfãos uma vez por processo, antes da primeira criação do exportador. Não retoma MP4 parcial nem recupera publicação interrompida no MediaStore. SDK 36, versionCode 356, assinatura e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.354 — Capítulos para YouTube

Capítulos locais na tela Descrição e hashtags, gerados pelos cortes dos clipes, com início 00:00, mínimo de três capítulos e dez segundos por capítulo. Cortes próximos são agrupados; nomes vêm dos arquivos. Cópia separada do limite de 100 caracteres dos Shorts. SDK 36, versionCode 355, atualizador por ABI e cinco APKs preservados. Build Android pendente.

# ALStudio · versão 0.1.353 — Atualização por arquitetura

O atualizador identifica as ABIs do APK instalado e do processo Android, prefere a variante específica arm32, arm64, x86 ou x86_64 e usa universal como alternativa. Para instalações universais, prioriza a ABI do processo. Exibe a variante real; mantém SHA-256, validação de pacote e versão e instalação consentida. Workflow já gera e verifica cinco APKs; sem alteração da assinatura. SDK 36, versionCode 354. Capítulos automáticos adiados para a próxima etapa. Build e publicação ainda não verificados nesta versão.

# ALStudio · versão 0.1.352 — Laterais personalizadas

Três cores sólidas para margens de formatos fixos: azul-marinho, grafite e creme. Escolha persistida no enquadramento existente, compartilhada com exportação. Prévia rápida não mostra a cor; trecho renderizado usa o shader. Imagens com enquadramento manual conservam o comportamento anterior. Sem texto, logo ou seletor RGB nesta etapa. SDK 36, versionCode 353 e cinco APKs mantidos. Build Android pendente.

# ALStudio · versão 0.1.351 — Formato no editor

Formato e enquadramento persistidos no projeto e compartilhados com a exportação. Prévia rápida sem desfoque; imagens conservam enquadramento próprio. SDK 36, versionCode 352 e cinco APKs mantidos. Build Android pendente.

# ALStudio · versão 0.1.350 — Auditoria de integração

Prévias e quadros renderizados reservam espaço para um único temporário, sem exigir cópia na galeria; captura de quadro não reserva áudio. Exportação final mantém reserva dupla. Preferências de inclusão de abertura e encerramento persistem; diálogo de nome sobrevive à recriação da Activity. SDK 36, versionCode 351 e cinco APKs mantidos. Compilação Android e testes reais pendentes.

# ALStudio · versão 0.1.349 — Segurança de exportação longa

Reserva estimada exibida na confirmação, bloqueio quando insuficiente, verificação antes da preparação de áudio/transições e nova verificação pelo tamanho real do MP4 antes da cópia. Mantido rollback existente da galeria. SDK 36, versionCode 350 e cinco APKs mantidos. Sem retomada parcial do encoder; testes Android pendentes.

# ALStudio · versão 0.1.348 — Memória e desempenho

Pistas com composição limitada à janela horizontal e margem de pré-carregamento; mantém seleção e extensão. Transições fora da janela não são compostas. Galeria com cache de 12 MiB, até duas decodificações simultâneas e quadros reduzidos nas APIs 26–28 (API 26 ainda decodifica um quadro integral antes de reduzir). SDK 36, versionCode 349 e cinco APKs mantidos. Compilação Android e medição real de RAM pendentes.

# ALStudio · versão 0.1.347 — Navegação de clipes

Lista pesquisável com numeração e horários acumulados, atalhos anterior/próximo e centralização da rolagem em saltos explícitos. Zoom 16× em projetos a partir de dois minutos. A lista usa LazyColumn; as pistas existentes ainda não são virtualizadas. SDK 36, versionCode 348, cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.346 — Equilíbrio de volume

Opção na exportação, ligada por padrão em compilações. Análise local de RMS em até três janelas de cinco segundos por clipe; reduz apenas áudio original sem ajuste manual, tom ou dublagem. Não amplifica áudio baixo, não é LUFS e não altera o projeto. Falhas de leitura da análise mantêm ganho original; validação de fontes continua. Prévia rápida sem efeito; teste renderizado analisa somente os recortes do teste. SDK 36, versionCode 347, cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.345 — Abertura e encerramento

Modelos opcionais de introdução e encerramento em vídeo, armazenados como referências SAF com permissão persistente. Cada nova compilação pode incluir, trocar ou remover os modelos; a importação protegida insere clipes normais antes e depois do conteúdo. A duração na galeria não inclui os modelos. Arquivo original deve continuar acessível para reutilização. SDK 36, versionCode 346 e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.344 — Modo compilação

Novo atalho Nova compilação na Home, seleção múltipla com duração estimada e revisão de ordem na galeria. Projeto persistido com marcador opcional compilation (legado false, schema 4 mantido). Exportação inicia em 16:9 e fundo desfocado, ambos editáveis. Reutiliza editor, importação protegida e motor existente. Seletor Android externo mantém a ordem entregue pelo provedor; reordenação posterior no editor. SDK 36, versionCode 345 e cinco APKs mantidos. Compilação Android pendente.

# ALStudio · versão 0.1.343 — Fundo desfocado

Novo modo de enquadramento na exportação fixa 16:9 e 9:16. Efeito GPU com imagem inteira e fundo desfocado da mesma textura, sem segunda faixa de áudio ou vídeo. Prévia rápida mantém FIT; trecho renderizado usa o efeito real. Imagens com enquadramento manual preservam o modo anterior. SDK 36, versionCode 344, assinatura e cinco APKs mantidos. Compilação Android e validação visual pendentes.

# ALStudio · versão 0.1.342 — Vídeo horizontal 16:9

Exportação horizontal 1280×720 ou 1920×1080, com Mostrar tudo (barras) ou Preencher (corte central), prévias de enquadramento, legendas, transições e trecho renderizado. Original e Vertical continuam disponíveis. Importação múltipla e montagem existentes são reaproveitadas. A escolha é feita na tela Exportar; fundo desfocado e modo compilação dedicado ficam para próximas versões. SDK 36, versionCode 343, assinatura e cinco APKs preservados. Validação Android pendente.

# ALStudio · versão 0.1.341 — Correção do APK universal

O workflow 5 da versão 0.1.340 concluiu os testes, Lint e assembleRelease (BUILD SUCCESSFUL), e verificou assinatura, pacote e versão dos cinco APKs. A publicação foi bloqueada pela presença de mips64 no APK universal, sem libchromaprint.so. O empacotamento JNI agora exclui armeabi, mips e mips64 antes da assinatura. O verificador exige exatamente as quatro ABIs suportadas no universal e uma ABI no APK específico, com Chromaprint, biblioteca JNI, runtime C++ e licenças em todos os pacotes. Testes de regressão simulam ABIs extras, bibliotecas e licenças ausentes. Mantidos SDK 36, canal drilemoz/ALStudio, assinatura e cinco APKs Release. VersionCode 342. Próximo passo: executar o workflow e confirmar o conteúdo real do APK universal e a publicação.

# ALStudio · versão 0.1.340 — Correção de backup musical

O workflow 4 compilou Kotlin Debug e Release, mas um dos 1.100 testes unitários falhou: `BackupArchiveTest.roundTripMp3AndM4a`. O importador ainda reconhecia os identificadores antigos UAI2/UAI3 enquanto `TagBackup` já escrevia ALS2/ALS3. Os três identificadores ALS1/ALS2/ALS3 agora são definidos em um único lugar e validados explicitamente para MP3, M4A e FLAC. Acrescentados testes de ida e volta dos três formatos e rejeição de identificadores desconhecidos ou incompatíveis. Mantidas as verificações de integridade, a identidade, o SDK 36, a assinatura persistente e os cinco APKs. VersionCode 341. A compilação Android completa e a publicação dependem do CI.

# ALStudio · versão 0.1.339 — Compatibilidade do CI com a biblioteca musical

O workflow 3 confirmou a assinatura persistente e parou na regressão Media3: o contrato anterior esperava cinco módulos, mas a integração musical utiliza também `media3-session`. O contrato agora exige os seis módulos na mesma versão 1.11.1, preservando a validação da exportação. VersionCode 340; SDK 36, identidade, canal e assinatura inalterados. A compilação Android continua sujeita à execução do CI.

# ALStudio · versão 0.1.338 — Diagnóstico da assinatura

O log do workflow 2 mostrou quatro Secrets vazios e interrupção antes da compilação Android. O CI agora valida a assinatura antes da instalação do SDK, informa os nomes ausentes no resumo do GitHub Actions, verifica o Base64 e testa o acesso à chave privada. O canal `drilemoz/ALStudio`, pacote `alsistemas.alstudio`, SDK 36 e cinco APKs permanecem. VersionCode 339. Configure os Secrets uma vez conforme [docs/ASSINATURA.md](docs/ASSINATURA.md); o código não cria uma chave efêmera nem contorna a assinatura de Release.

# ALStudio · versão 0.1.337 — Nova identidade

Aplicativo unificado de edição de vídeo, áudio e biblioteca musical. Identificador e namespace: `alsistemas.alstudio`. Repositório e canal oficial: `drilemoz/ALStudio` (https://github.com/drilemoz/ALStudio/releases). APKs: `ALStudio-v0.1.337-{arm32,arm64,x86,x86_64,universal}.apk`. SDK 36 e versionCode 338. Instalação independente; dados privados e formatos de backup antigos não são migrados automaticamente. O histórico abaixo conserva as versões anteriores com os títulos normalizados à marca atual; capturas históricas não representam a interface atual.

# ALStudio v0.1.336 — Música integrada

Biblioteca musical integrada: player local e em segundo plano, playlists, metadados, capas, organização, duplicatas, backups e identificação acústica. A Home abre o módulo Música; o seletor de áudio do editor aceita faixas da biblioteca. Um pacote, um atualizador e um workflow; preservadas cinco variantes.

# ALStudio · versão 0.1.335 — Textura da legenda no MP4

A exportação alinha a textura com margem transparente, preservando as dimensões visíveis e a posição da legenda.

# ALStudio · versão 0.1.334 — Identidade AL Sistemas

O identificador Android e o namespace foram alterados naquela versão. A instalação começa com projetos e preferências próprios. Os dados privados de versões anteriores permanecem na instalação de origem.

# ALStudio · versão 0.1.333 — Exportação com karaokê

Projetos com karaokê solicitam ao codificador um quadro-chave a cada meio segundo para limitar a persistência de artefatos entre quadros.

# ALStudio · versão 0.1.332 — Correção do build 279

A legenda usa quebra balanceada a partir da API 29 e a quebra padrão do Android nas APIs 26 a 28.

# ALStudio · versão 0.1.331 — Quebra automática das legendas

A fonte mantém o tamanho escolhido. O desenho compartilhado da prévia e do MP4 distribui frases longas em linhas.

# ALStudio · versão 0.1.330 — Reprodução após voltar na régua

A engrenagem de Legendas automáticas reúne modelo e teste ao lado da ajuda. O arraste busca ao soltar o cursor. A reprodução tenta recuperar o carregamento travado no ponto escolhido.

# ALStudio · versão 0.1.329 — Tom pelo áudio original

Em Vozes IA, a geração pode analisar a interpretação de cada fala com o Gemini. Tons já definidos têm prioridade.

# ALStudio · versão 0.1.328 — Voz original por fala

Abra a fala em Vozes IA e toque em Usar voz original. A faixa gerada continua disponível como rascunho.

# ALStudio · versão 0.1.327 — Arquivos de legenda com o título do projeto

O título é usado no seletor de arquivos e no SRT salvo em Downloads. A importação informa quando acrescentará falas a legendas existentes.

# ALStudio · versão 0.1.326 — Divisão em 5 segundos

O preset de 5 s substitui o de 9,5 s. Uma sobra final confirmada sem quadro de vídeo é incorporada à parte anterior. A última parte segue até o fim da mídia.

# ALStudio · versão 0.1.325 — Palavras e vozes

Uma palavra por vez mantém a palavra anterior nas pausas de até 120 ms dentro da legenda. Vozes IA mostra a voz da faixa inserida ou, antes da inserção, a voz do áudio preparado.

# ALStudio · versão 0.1.324 — Salvar e voltar em Vozes IA

Após inserir as faixas, Salvar e voltar confirma a gravação do projeto. A Central ordena nomes numerados em sequência e mantém as favoritas no topo.

# ALStudio · versão 0.1.323 — Frases e sincronização do karaokê

A transcrição Gemini com horários por palavra considera pontuação e pausas para separar frases. O ajuste local de entrada e saída mantém as palavras dentro do intervalo em seus horários originais.

# ALStudio · versão 0.1.322 — Voz guiada pela legenda

Na narração sincronizada, o Gemini recebe orientações por fala. O editor considera o início marcado, o fim da legenda e a próxima fala para indicar janelas curtas antes da síntese.

# ALStudio · versão 0.1.321 — Legenda rosa mais compacta

Karaokê rosa e Uma palavra por vez começam em 16 sp com contorno 3. A tarja tem menos espaço vertical na prévia e no MP4.

# ALStudio · versão 0.1.320 — Posição e leitura das legendas

O karaokê rosa gerado usa a base em 83% da altura do vídeo. O editor oferece ajuste de altura, palavra isolada em maiúsculas e reprodução do trecho original.

# ALStudio · versão 0.1.319 — Teste de legendas em português

A amostra sintética diz “O gato pulou.”. O teste exibe a frase transcrita, o modelo que respondeu e o tipo de horário retornado.

# ALStudio · versão 0.1.318 — Lotes e teste de voz do Gemini

A consulta lê as páginas de operações e reconhece os estados de lote e de job. O teste de voz usa exclusivamente o perfil indicado e permite escolher Flash-Lite ou Flash.

# ALStudio · versão 0.1.317 — Correção do build 271

A validação acompanha o ajuste automático de escala pelos controles de tamanho do PiP.

# ALStudio · versão 0.1.316 — Ajuste automático do PiP

Ao redimensionar em Ajustar, a camada cabe inteira no quadro. Preencher permite ampliar até 150%. O arraste permite escolher a posição após o encaixe.

# ALStudio · versão 0.1.315 — Testar trecho

Na exportação, escolha o início e a duração de 3, 4 ou 5 segundos. O teste usa o perfil selecionado e reproduz o MP4 temporário com o áudio e as camadas do intervalo.

# ALStudio 0.1.314 — Nitidez da logo no PiP

A exportação reduz em etapas as imagens PiP no topo da composição conforme seu tamanho no quadro final. O aviso de ampliação diferencia a resolução dos clipes e das camadas adicionadas.

# v0.1.313 — Flash-Lite nas legendas

- Base v0.1.312/versionCode 313. Nova v0.1.313/versionCode 314; SDK 36.
- Legendas Gemini fazem uma única tentativa com o Flash-Lite em HTTP 404, 429 ou 503 da geração do Transcribe. Não repetir após timeout ou erro de upload, não selecionar outra chave e não escalar para modelo mais caro.
- Flash-Lite aceita áudio mas não oferece o contrato de palavras da ASR. Sem karaokê por palavra ou diarização no resultado leve; avisar da aproximação e jamais aplicar sem revisão.

# v0.1.312 — Gemini nas legendas automáticas

- Base v0.1.311/versionCode 312. Nova v0.1.312/versionCode 313. Preservar SDK 36 e a seleção dos demais modelos.
- A preferência de transcrição padrão abre Gemini em Legendas automáticas quando há chave, mas não envia áudio. Vosk continua disponível.
- Enviar WAV pequeno inline, WAV maior pela Files API. Manter transcrição por palavra e diarização opcional. Não repetir automaticamente requisição possivelmente cobrada nem trocar para modelo de revisão.
- O teste usa uma amostra sintética incluída no app e a chave ativa, após confirmação. O relatório não contém a chave, texto nem mídia.

# v0.1.311 — Recuperação Gemini

- Base v0.1.310/versionCode 311. Entrega v0.1.311/versionCode 312. Preservar SDK 36, schema 4, assinatura, cinco variantes e a linha única da versão anterior.
- Política central permite no máximo uma troca de modelo. Só usa alternativas documentadas para a modalidade. Falhas ambíguas, 429, autorização e resultados inválidos não disparam outra geração. Manter a política existente de credenciais separada da troca de modelo.
- Transcrição com palavra e diarização não cai para texto genérico. Prévia com cache e filas persistentes mantêm modelo exato. Voz avulsa envia o mesmo ID e guarda o modelo real sem invalidar WAV já pronto. Lote só troca em 404 do envio, sem repetir criação por falha de rede.
- Relatórios locais usam apenas campos controlados. Nunca arquivar prompts, texto, mídia, credenciais, IDs privados ou corpo de erro.

# v0.1.310 — Legendas em uma linha

- Base v0.1.309/versionCode 310, nova v0.1.310/versionCode 311. Preservar schema 4, assinatura e cinco variantes.
- Prévia, galeria e MP4 usam o mesmo rasterizador de uma linha. Substituir quebras só no desenho, sem mudar índices de palavra, texto salvo, horários e arquivos SRT/TXT. Preservar relógio da 0.1.309 e a marca de texto legada.
- O diálogo de formatos mantém SRT e TXT reimportáveis e SRT em Downloads. Revisão permanece explícita, sem nova política de troca de modelo nesta etapa.

# v0.1.309 — Sincronia das legendas no MP4

- Base v0.1.308/versionCode 309, nova v0.1.309/versionCode 310. Preservar schema 4, assinatura e cinco variantes.
- Media3 1.11.1 já entrega o timestamp de montagem aos efeitos de vídeo, inclusive por clipe. Não recompor o horário somando a duração dos clipes anteriores. Usar o mesmo timestamp de quadro para a frase, a palavra e a visibilidade. Manter a ordem de camadas, transformações, áudio e estilos.
- Validar foto de 2 s seguida de vídeo aparado com AAC, com e sem PiP, e repetir a exportação no dispositivo. Não deslocar dados de legendas nem aplicar compensação fixa no projeto.

# v0.1.308 — Exportação de legendas

- Base v0.1.307/versionCode 308, nova v0.1.308/versionCode 309. Preservar schema 4, assinatura e variantes.
- SRT e TXT têm o mesmo conteúdo temporizado. MIME distinto no seletor. Não inferir o nome escolhido por provedores que não o informam. Em Downloads, publicar apenas arquivo gravado e com a extensão esperada.
- Diante de 503, oferecer nova chamada apenas por escolha explícita. Não alternar modelo sozinho, não esconder o erro e não alterar as legendas sem confirmação.

# v0.1.307 — Legendas, nitidez e prévias

- Base v0.1.306/versionCode 307, nova v0.1.307/versionCode 308. Preservar schema 4, assinatura e cinco variantes.
- Gemini transcreve mídia autorizada após toque explícito. Diagnóstico registra fase, categoria e HTTP permitido, nunca resposta, credencial, prompt, texto ou nomes de arquivos.
- Revisão de português é textual, mantém janelas de legendas e só salva sugestões selecionadas. Não fingir que horários reestimados por mudança de palavras foram medidos.
- Resolução e bitrate escolhidos não mudam ao alternar proporção. O atalho pede 1080p e 28 Mb/s; o Media3 pode usar valores diferentes, que devem ser relatados.
- Prévia reduzida só para corte simples quando relógio de legendas e vídeo são preserváveis. Mixagem/composição complexas mantêm o relógio integral. Distinguir MP4 pronto e primeiro quadro exibido.

# v0.1.306 — Correção do build 262

- Base v0.1.305/versionCode 306, nova v0.1.306/versionCode 307. Preservar schema 4, assinatura e cinco variantes.
- A correção está no contrato JUnit de aparência. SRT importado em 14 sp, karaokê rosa em 20 sp com contorno 4 e tamanho explícito respeitado. Não reverter o visual nem a lógica de voz.
- O build 262 compilou Kotlin, mas o Gradle parou no teste da expectativa antiga. Confirmar o novo job antes de afirmar publicação de APK.

# v0.1.305 — Modelos e encaixe de voz

- Base v0.1.304/versionCode 305, nova v0.1.305/versionCode 306. Preservar schema 4, assinatura e variantes.
- Galeria de fábrica limitada a cinco. Não limitar número de legendas no projeto, navegação da lista, modelos pessoais ou renderização de projetos salvos.
- Encaixe automático é local e opcional por trecho quando possível. Não reescrever texto, editar lábios ou cortar palavras intencionalmente. Preservar o áudio original e não executar outra chamada de síntese.
- Ao contar falas para inserir, excluir exatamente as versões já gravadas na timeline. Versão nova continua disponível para substituir.

# v0.1.304 — Vozes e Legendas

- Base v0.1.303/versionCode 304, nova v0.1.304/versionCode 305. Preservar schema 4, assinatura e variantes.
- Não mostrar novamente só vale para a ação confirmada. Prévia usa cache quando possível e, se necessário, uma chamada explícita. Comparação cega continua offline. Não pular confirmação de geração de falas ou exclusão.
- Aplicar teto de volume no mesmo salvamento de cada voz gerada inserida. Só clipes de vídeo da faixa principal que cruzam a fala, preservando volumes já menores e sem alterar fontes.
- Paginar somente a lista de legendas. Busca, filtros, ações em lote, timeline, salvamento e exportação continuam trabalhando com o conjunto completo.

# v0.1.303 — Seletor de áudio compartilhado

- Base v0.1.302/versionCode 303, nova v0.1.303/versionCode 304. Preservar schema 4, assinatura e variantes.
- Consultar áudio do MediaStore em volumes públicos montados, no dispatcher de IO, somente ao abrir a lista com permissão. Preservar o OpenDocument como alternativa, inclusive para referências de vídeo.
- Não filtrar por IS_MUSIC. Para clonagem, listar WAV e manter as validações de formato e duração do importador.
- Projetos gravados e reparos de áudio usam cópia privada, nunca alteram o original e não dependem da permissão de catálogo após salvo.

# v0.1.302 — Consulta e erros do Polly

- Base v0.1.301/versionCode 302, nova v0.1.302/versionCode 303. Preservar esquema, assinatura e cinco variantes.
- DescribeVoices usa o filtro principal pt-BR, sem parâmetro para idiomas adicionais. Não repetir síntese automaticamente. Não atribuir HTTP 400 a uma credencial sem código conhecido.
- Apenas código de erro permitido pode ser mostrado. Não salvar, mostrar, copiar nem transmitir em relatórios o corpo bruto do erro, assinatura, tokens ou segredos.

# v0.1.301 — Configuração do Polly em português

- Base v0.1.300/versionCode 301, nova v0.1.301/versionCode 302. Preservar schema 4, assinatura e cinco variantes.
- Testar conexão consulta DescribeVoices. Testar voz exige confirmação e respeita limites locais antes do POST, sem repetição automática. A interface indica a origem das credenciais usadas e nunca combina chave preenchida com a salva.
- Credenciais não aparecem em notas, capturas de demonstração ou registros. Preservar o armazenamento protegido e as confirmações para cópia/exportação.

# v0.1.300 — Fotos PiP sem troca de trilha no início

- Base v0.1.299/versionCode 300, nova v0.1.300/versionCode 301. Preservar schema 4, assinatura e cinco variantes.
- Renderizar as fotos consecutivas no topo da pilha como BitmapOverlay temporizado sobre a composição. Fora do intervalo, usar textura transparente e alfa zero. O restante fica no compositor existente para preservar a ordem entre fotos e vídeos.
- Não alterar o projeto, adaptar o horário do logo, modificar áudio ou tentar corrigir a ordem de quadros dos clipes nesta revisão. Verificar regressão de dois quadros no Android antes de declarar confirmação no dispositivo.

# v0.1.299 — Diagnóstico de engasgos da exportação

- Base v0.1.298/versionCode 299, nova v0.1.299/versionCode 300. Preservar schema 4, assinatura e cinco variantes.
- Comparar até cinco segundos de um mesmo clipe no relógio original, no MP4 e no teste isolado. Identificar conteúdo dos quadros, não inferir desordem pela ordem dos pacotes B-frame nem pela simples duplicação de quadros na conversão de FPS.
- Renderizar o teste com ExportEngine em cache via callback privado e descartar ao cancelar/concluir. Nenhuma gravação MediaStore, alteração de projeto, upload ou reparo automático. Relatório guarda apenas agregados e horários de montagem, sem nomes, URIs ou assinaturas visuais.

# v0.1.298 — Cursor e diagnóstico do editor

- Base v0.1.297/versionCode 298, nova v0.1.298/versionCode 299. Preservar schema 4, assinatura e cinco variantes.
- A régua tem 48 dp, alça de 22 × 15 dp e pausa no seek. O arrasto não altera projeto/histórico nem bloqueia os gestos dos clipes. Compatível com zoom e extensão sem seek além do fim real.
- Diagnóstico local usa estágios e códigos fechados. Nunca registrar URI, título ou conteúdo de mídia. Não atribuir uma falha geral do codificador a uma junção específica sem evidência.

# v0.1.297 — Transições simplificadas e correção do build 253

- Base v0.1.296/versionCode 297, nova v0.1.297/versionCode 298. Preservar schema 4, assinatura e cinco variantes.
- Preservar formatos de efeitos antigos na leitura/exportação sem oferecer o menu Mais efeitos. Aplicar a todos fica ao lado do som e só grava após Aplicar.
- Em efeitos compostos, substituir só o lado de apoio de fontes com áudio por quadro de borda. Não reposicionar áudio nem aplicar compensação global. Não inferir a causa de sincronia labial de um MP4 sem a fonte correspondente.
- Os testes de legenda devem validar os recursos e a integridade do catálogo, sem pressupor quantidades anteriores à inclusão do estilo single_word.

# v0.1.296 — Remoção de duas ferramentas independentes

- Base v0.1.295/versionCode 296, nova v0.1.296/versionCode 297. Preservar schema 4, assinatura e cinco variantes.
- Remover a UI, navegação e implementação exclusiva de Estúdio de Cenas e Animar Imagens. Não apagar arquivos antigos nem remover a importação de fotos, os efeitos de legendas, a exportação ou o Estúdio de Voz.
- Campos de cenas já incorporados ao JSON de projetos continuam opacos. Não reativar serviços de geração de cenas nem migrar ou apagar arquivos dos módulos removidos.

# v0.1.295 — Relógio da prévia, palavra ativa e ações compactas

- Base v0.1.294/versionCode 295, nova v0.1.295/versionCode 296. Preservar schema 4, assinatura e cinco variantes.
- O MP4 de prévia da junção renderiza no relógio original do projeto. O player limita a reprodução ao trecho e preserva repetições, voz, PiP e horários das palavras. Nunca compensar o MP4 final com adiantamento artificial.
- O modo single_word não altera os tempos/trilhas e não mostra a última palavra durante pausas com horários definidos. O texto completo continua no SRT.
- Rascunho nomeado tem ID distinto. Mídias privadas válidas não são recopiadas entre projetos. Não apagar originais nem suas cópias compartilhadas.
- Eventos de diagnóstico locais e agregados, sem texto, caminhos, identificadores de mídia, áudio ou vídeo. Distinguir testes estáticos, compilação e ensaios Android executados.

# v0.1.294 — Correção do workflow 250

- Base v0.1.293/versionCode 294, nova v0.1.294/versionCode 295. Preservar schema 4, assinatura e variantes de APK.
- Na construção da lista de junções, verifique nomes na coleção de tipos de efeitos. Não chame o contains implícito do receptor de uma lista de Join com uma String.
- Os efeitos novos e antigos, a prévia de vídeo e o relógio da montagem não mudam. Confirmar Kotlin Debug/Release e Lint no runner de Android.

# v0.1.293 — Composição na junção e prévia em vídeo

- Base v0.1.292/versionCode 293, nova v0.1.293/versionCode 294. Preservar schema 4, assinatura e variantes de APK.
- Dissolver e Empurrão usam janela centrada na junção existente, com pista de apoio sem áudio. A faixa principal, os horários globais e os arquivos de origem permanecem intactos.
- Usar sobra da mídia ou um quadro de apoio temporário. PiP fica acima da composição e legendas são renderizadas depois. O painel reutiliza o exportador para uma amostra curta privada em loop. Verificar pixels, sincronismo e codecs no Android antes de afirmar compatibilidade.

# v0.1.292 — Corte com início e fim

- Base v0.1.291/versionCode 292, nova v0.1.292/versionCode 293. Preservar schema 4, assinatura e variantes de APK.
- Marcas e alças usam tempos absolutos da fonte. A interação e a régua usam o intervalo confirmado do clipe. Pronto aplica os rascunhos por ID sem regravar a fonte.
- A prévia toca uma janela Media3 recortada e não reinicia sozinha. O passo por quadro usa FPS nominal e é aproximado.
- Manter remoção e divisão não destrutivas e preservar ajustes de duração de fotos.

# v0.1.291 — Editor sem módulo social

- Base v0.1.290/versionCode 291; nova v0.1.291/versionCode 292. Preservar schema 4, assinatura e cinco variantes da automação de build.
- Retirar rotas, clientes, SDKs e configuração de build de redes sociais. Não remover Gemini, Polly, ElevenLabs ou seus fluxos de edição.
- Manter saída Original/Vertical, compartilhamento padrão do Android, metadados locais de descrição e compatibilidade de leitura. Não apagar catálogos antigos do aparelho nem revogar contas remotas.
- Notas históricas de versões anteriores não representam recursos ativos.

# v0.1.290 — Pistas vazias compactas

- Base v0.1.289/versionCode 290, nova v0.1.290/versionCode 291. Preservar schema 4, exportação e assinatura.
- Toda pista tem atalho, mesmo quando vazia. A ordem usa os blocos confirmados, não posição do cursor ou rascunho de gesto. Música vazia permanece por último.
- Transições continuam nos cortes da sequência principal. A velocidade compacta afeta somente a prévia.

# v0.1.289 — Barra compacta do editor

- Base v0.1.288/versionCode 289, nova v0.1.289/versionCode 290. Preservar schema 4, exportação e variantes assinadas do CI.
- O relógio e o painel Ir para só movem a prévia e a posição do editor. Não alteram duração nem histórico. Zoom, encaixe, undo/redo e cabeçalhos das pistas mantêm os fluxos existentes.
- A barra inferior usa as rotas existentes de Vídeo e Foto. PiP continua em Camadas. Nenhuma ferramenta da Home deve voltar à barra do editor.

# v0.1.288 — Legendas automáticas em painel

- Base v0.1.287/versionCode 288, nova v0.1.288/versionCode 289. Preservar schema 4 e as cinco variantes assinadas do CI.
- Escolher o card nunca inicia transcrição, upload ou análise visual. Lembrar somente a explicação longa, mantendo ações de envio explícitas.
- A fonte compartilhada com revisão de SRT deve respeitar o recorte, duração verificada e deslocamento da faixa. Reprocessar só o intervalo escolhido e não perder a última transcrição recuperável numa falha.
- Preservar horários das palavras conhecidas nas correções, avisar sobre horários aproximados de palavras novas e manter a confirmação antes de alterar o projeto.

# v0.1.287 — Sincronia labial das legendas

- Base v0.1.286/versionCode 287, nova v0.1.287/versionCode 288. Preservar schema 4, assinatura e cinco variantes de APK no CI.
- Revisão por quadros só após o toque Analisar com Gemini. Nunca enviar áudio, texto da legenda, URIs ou o vídeo integral. Não exportar nem guardar quadros em disco.
- A IA propõe somente índices de quadros, não timestamps absolutos ou palavras. Validar limites por clipe, transições, PiP, distância do horário original, vizinhos, duração mínima e âncoras por palavra.
- Só aplicar mudanças selecionadas e com Desfazer. Conferir realismo visual, autorização e desempenho em Android com vídeos reais.

# v0.1.286 — Estúdio de Voz

- Base v0.1.285/versionCode 286, nova v0.1.286/versionCode 287. Preservar schema 4, assinatura e cinco APKs do CI.
- Sugestão local de interpretação não envia texto nem muda o roteiro. Uso da IA de texto e da síntese exige ação confirmada e mantém modelo/voz separados.
- Em narração por cenas, guardar cada WAV antes da próxima chamada. Duração da fala é medida. Arquivos prontos não podem ser truncados nem deslocados para passar na janela. 429 genérico não equivale a cota diária.
- A montagem usa o WAV local e insere com início zero no modo de clipes do projeto. Verificar em Android os cortes com fala curta e ouvir as amostras de 7/10 s.

# v0.1.285 — Linha do tempo compacta

- Base v0.1.284/versionCode 285, nova v0.1.285/versionCode 286. Preservar schema 4, assinatura e variantes do CI.
- Música aparece mesmo vazia. Mover áudio avulso é uma única alteração desfeita pela timeline; preserve o URI, recorte, posição, volume e tratamento no exportador. Não migrar pelo nome e não mover vozes ou áudios vinculados.
- A régua normal termina no projeto. Estender final só dá folga temporária se houver mídia disponível no último clipe selecionado. Manter a escala temporal, gestos, rolagem e encaixe.

# v0.1.284 — Correção do CI 241

- Base v0.1.283/versionCode 284; atual v0.1.284/versionCode 285. No CI 241, compilaram Debug e Release, mas 1 de 761 testes unitários falhou no estilo clássico (tamanho padrão mudou de 12 para 14).
- O teste de equivalência deve usar o valor padrão atual e a importação SRT real. Testar tamanho 12 separadamente como escolha explícita. Preservar produção, schema 4, assinatura e workflow das cinco variantes.

# v0.1.283 — Legendas e sincronia

- Base v0.1.282/versionCode 283; atual v0.1.283/versionCode 284. Preservar schema 4 e assinatura.
- Novas legendas em tamanho 14 independentemente da origem, preservando tamanho salvo. O ajuste manual continua disponível.
- A revisão de SRT nunca altera texto, IDs ou horários de trechos sem correspondência. Vosk é local; Gemini só envia o áudio escolhido por ação explícita. A faixa avulsa mantém seu deslocamento no projeto.
- A prévia de exportação usa o mesmo Transformer, não é publicada no MediaStore e deve ser apagada ao fechar. O preset rosa novo não tem sombra; validar em Android antes de afirmar paridade visual.

# v0.1.282 — Música e linha do tempo

- Base v0.1.281/versionCode 282; atual v0.1.282/versionCode 283. Preservar schema 4, cinco APKs e assinatura.
- Música de fundo é um único `VideoProject.music`, separado de `audioTracks`. A janela fica em tempo absoluto. Novas músicas não repetem, e projetos legados mantêm repetição desde zero. Nunca adicione silêncio dentro da sequência repetida.
- Áudio e Música usam o mesmo pop-up. Só Aplicar substitui o campo e copia a fonte. A faixa de Música abre o pop-up no toque e não tem alças.
- Áudio no MP4 deve ser validado por amostras decodificadas antes de declarar sincronismo comprovado em Android.

# v0.1.281 — Camadas compactas

- Base v0.1.280/versionCode 281; atual v0.1.281/versionCode 282. Preservar schema 4, cinco APKs, assinatura e menu rápido de áudio.
- `TextWatermark.clipId` opcional: ausente = projeto inteiro; vinculado acompanha o clipe. Se o clipe for removido, não ampliar a marca para o restante do projeto. Padrões locais não guardam o vínculo. Prévia e exportação usam o mesmo intervalo.
- PiP mantém a margem nos atalhos e fontes originais. Compactar a UI sem alterar composição de mídia. Tamanho manual, Ajustar/Preencher, posições, som e duração continuam funcionais.
- Validar timing do texto com e sem PiP e o recorte usado na captura de quadros. Android real separado da validação estrutural.

# v0.1.280 — Áudio e Camadas

- Base v0.1.279/versionCode 280. Nova v0.1.280/versionCode 281. Preservar schema 4, cinco APKs Release e assinatura.
- Adicionar/editar áudio global no editor aplica uma faixa contínua. Escolher arquivo só lê metadados; cópia e alteração do projeto em Aplicar. Respeitar início, janela e duração do projeto. Vozes IA e Áudio do clipe mantêm fluxos próprios.
- Marca d'água usa os mesmos cartões do PiP; os atalhos de posição do PiP têm margem, sem migrar coordenadas ou bloquear arraste manual.
- Validação Android de PiP compara pixels e posição em 720p/1080p. Essa validação requer execução instrumentada com OpenGL e encoder H.264, não apenas compilar o teste.

# v0.1.279 — Camadas

- Base v0.1.278/versionCode 279; atual v0.1.279/versionCode 280. MainActivity está em 799 linhas (limite 800): edite linhas existentes em vez de adicionar.
- Camadas = rota "pip" + `LayersTabs`; Marca d'água segue na rota "watermark". Próximo: Música (navegador MediaStore + pop-up de volume/aplicar a clipes).

# v0.1.278 — correção de CI

- Base v0.1.277/versionCode 278; atual v0.1.278/versionCode 279. `FrameSnapshotProject.kt` é compilado isoladamente no CI com FrameSnapshotTiming, FrameCapturePlan e stubs: não referenciar outras classes do app ali (use FrameSnapshotTiming ou adicione stubs ao teste 266).
- Testes com kotlinc só rodam no CI (ambiente local pode não ter o compilador).

# v0.1.277 — Exportar simplificado

- Base v0.1.276/versionCode 277; atual v0.1.277/versionCode 278. UI de Exportar: 720p/1080p; ExportDestination continua com SHORTS/REELS/TIKTOK no código (vertical = SHORTS).
- Próximas etapas combinadas: barra do editor (Música, Camadas), navegador de áudios do aparelho, limpeza da tela Áudio.

# v0.1.276 — print do editor

- Base v0.1.275/versionCode 276; atual v0.1.276/versionCode 277. Manter literais de ExportEngine exigidos por validate_source (`videoBitrateBps(height, preset)`, `setiFrameIntervalSeconds(VideoExportQuality.REQUESTED_KEYFRAME_INTERVAL_SECONDS)`).
- `FrameSnapshotProject` só pode passar degraus 480/720/1080 ao ExportEngine.

# v0.1.275 — sincronia por palavra e ajuste manual

- Base v0.1.274/versionCode 275; atual v0.1.275/versionCode 276. Preservar schema 4, cinco APKs e assinatura.
- `refineWords` é tudo-ou-nada por legenda e nunca altera texto; `SubtitleGlobalShift` limita o deslocamento para nenhuma legenda sair do vídeo e usa `SubtitleBatchUndo`.
- Testes de contrato não substituem Gradle/Android real.

# v0.1.274 — sincronismo de legendas Gemini e Vozes IA sem legendas

- Base v0.1.273/versionCode 274; atual v0.1.274/versionCode 275. Manter projeto schema 4, cinco APKs, assinatura e SocialStore.
- `AutoSubtitleEngine.readClip` alinha o PCM aos timestamps do contêiner (silêncio em início tardio/lacunas >30 ms). `SubtitleTimingRefiner` confere horários do Gemini com o envelope de energia do WAV; sem ganho claro não altera nada e nunca muda texto/ordem.
- Vozes IA sem legendas via `VoiceIaFreeScript` (IDs `livre-N`, sessão apenas; legendas do projeto intocadas). `VoiceIaWavStretch.fit` = trim de silêncio + WSOLA; `MAX_LOCAL_SPEED` permanece 1,25.
- Testes de contrato não substituem Gradle/Android real; validar em aparelho com Gemini.

# v0.1.273 — publicação em lote com resultado verificável

- Base v0.1.272/versionCode 273; atual v0.1.273/versionCode 274. Manter esquema de projeto de vídeo 4 e SocialStore schema 1, cinco APKs e assinatura.
- Primeiro apresentar uma confirmação única dos destinos previamente selecionados; depois autorizar cada canal YouTube e acompanhar em página própria, fila sequencial, bytes confirmados/ETA.
- Identidade do canal deve coincidir antes de marcar upload; persistir UPLOAD_REVIEW antes do POST e CONFIRMED_BY_API somente após ID válido da API. Nunca reenvie automaticamente se a conclusão for incerta.
- Salvar relatório de último lote com AtomicFile privado, sem tokens, URIs de sessão ou e-mails de contas. Outras redes continuam com fluxo OAuth/compartilhamento específico.
- Manter o app aberto durante upload: não alegar garantia em segundo plano; futura migração para trabalho de longa duração exige serviço apropriado, persistência de sessões e tratamento de token.
- Corrigir regressão do build 229 causada por teste de versionName exato da v0.1.271. Testes de contrato não substituem Gradle/Android real.

# v0.1.272 — ElevenLabs nas Integrações e APIs

- Base v0.1.271/versionCode 272; nova v0.1.272/versionCode 273. Incluir ElevenLabs na Central de APIs, como Gemini e Polly, com tela própria e retorno à Central.
- Salvar API Key do usuário somente com AES-GCM/Android Keystore; nunca fixar no APK, registro de diagnóstico, CI, projetos ou backup. Opções colar, ver/ocultar, copiar, salvar, importar e remover com confirmação.
- Teste GET /v1/user e vozes GET /v2/voices com paginação não geram áudio. Escopos/limites/403 dependem da chave fornecida pelo usuário.
- Prévia POST /v1/text-to-speech com eleven_multilingual_v2 e MP3 requer confirmação explícita de possíveis créditos, sem retry automático; áudio privado em cache e exportação via SAF.
- Preservar Gemini, Amazon Polly, projetos schema 4, cinco APKs assinados, configuração das redes sociais e exportador Media3. Executar validação, testes Kotlin/Android, Gradle CI e testes físicos. Não prometer geração sem credenciais reais.

# v0.1.271 — revisão do som PiP e legendas na borda da timeline

- Base 0.1.270/versionCode 271; atual 0.1.271/versionCode 272. Evitar falsas exigências de áudio ao exportar PiPs de vídeo sem faixa sonora.
- Usar `ExportMp4Inspector.sourceHasAudio()` para verificar a presença real de trilha no PiP antes de compor a faixa de áudio. O controle de volume sozinho não comprova presença de áudio.
- Legenda com `startMs < 0` e `endMs > 0` aparece no início da composição: não classificá-la como invisível. Preservar prioridade da primeira cue ativa e não alterar tempos do usuário.
- Testes: fixture H.264 sem áudio, instrumentado de presença de faixa, testes unitários Kotlin e contratos Python. Compilação Android e escuta real seguem pendentes.
- Manter projetos schema 4, recursos existentes, 5 APKs assinados, versionamento sequencial, validação e empacotamento oficial.

# v0.1.270 — validação de exportação, áudio e legendas

- Base 0.1.269/versionCode 270; atual 0.1.270/versionCode 271. Preservar projeto schema 4, cinco APKs Release, assinatura, originais, editor, PiP, captura de quadros, download e integrações sociais.
- Ignorar áudio extra/música com volume zero e evitar `mediaDuration()` de 1000 ms na exportação. Tempo de áudio deve vir de metadados verificáveis e ser limitado pela origem/timeline; sem metadados informar erro, nunca truncar silenciosamente.
- Conferir faixas do MP4 temporário e da cópia final no MediaStore, com rollback se arquivo inválido. Presença de áudio não comprova que seja audível. Nunca alegar que testes estáticos validam codificadores ou pixels.
- Mostrar na confirmação contagem de faixas ativas e avisos de sobreposição/limite de legendas, preservando a prioridade atual da primeira cue ativa. A prévia não é uma simulação da mixagem final.
- Rodar validações Python e Kotlin direcionadas, compilar Android e testar renderização/legendas/som em aparelho após CI. Empacotar apenas com `tools/package_source.py`.

# v0.1.269 — Galeria integrada no Editor de Áudio, ação de áudio por clipe restaurada

- Base 0.1.268/versionCode 269; atual 0.1.269/versionCode 270. Manter sincronização de versões, cinco variantes de APK Release, assinatura e schema dos projetos.
- Editor de Áudio usa a galeria interna com `GalleryScope.VIDEOS` e seleção única. A opção Arquivos do Android continua permitindo escolher `video/*`; `audio/*` permanece separado para arquivos de áudio.
- O botão de adicionar/editar áudio somente ao clipe fica visível no menu principal do clipe aberto por toque curto, sem depender de expandir Editar; ClipAudioScreen permanece funcional.
- Preservar as ações Cortar/Editar/Excluir, Duplicar/Antes/Depois, volume e principalmente o gesto de segurar e arrastar o clipe livremente.
- Teste obrigatório: `python3 tools/test_audio_clip_gallery_269_contract.py`, além dos testes de galeria, recorte de áudio, toque/arrasto e `tools/validate_source.py`.

# v0.1.268 — CI 225: teste unitário de captura próximo ao fim

- Workflow 225: validação Python passou e Kotlin compilou, mas `:app:testDebugUnitTest` reprovou `FrameSnapshotTimingTest.nearEndNeverExceedsOriginal` (713/714 testes aprovados). A expectativa de `frameAtMs == 500` ficou obsoleta após v0.1.266 mudar a janela para 1600 ms e deslocá-la para trás próximo do fim do clipe.
- Não reverter o deslocamento nem reduzir janela, pois o objetivo é evitar `ERROR_CODE_MUXING_TIMEOUT` observado na renderização Media3 em aparelhos Xiaomi. Corrigir o teste para esperar tempo relativo coerente com a janela calculada, verificando início, fim, duração e a igualdade entre tempo solicitado e startMs + frameAtMs.
- Ampliar os testes dos limites com casos no final de clipe longo, clipe curto e solicitações fora da duração. Preservar fonte de produção, captura direta, PiP/legendas, menu/arrasto, dados de usuário, assinatura e workflow de 5 APKs.
- Versionamento 0.1.268/versionCode 269 sincronizado em Gradle, Android, workflow, README, CHANGELOG, RELEASE_NOTES e notas no app. Rodar testes Kotlin isolados, contratos Python, `tools/validate_source.py` e gerar fonte apenas por `tools/package_source.py`; Gradle Android completo deve ser validado pelo próximo CI.

# v0.1.267 — CI 224: contrato de imagens resiliente a formatação Kotlin

- O workflow 224 reprovou `test_main_image_clip_169_contract.py` porque procurava uma única string `.apply { if (clip.isImage) setFrameRate(30) }`. Desde a captura de quadros com remoção opcional de áudio, a mesma chamada está em bloco `.apply` multilinha de `EditedMediaItem.Builder(item)`.
- Não modificar a exportação, taxa de quadros, snapshot, projetos, assinatura nem editor. Corrigir o teste para localizar a regra principal dentro do builder correto sem depender da quebra de linha ou espaços, e garantir a preservação de `setRemoveAudio(true)` quando `onRenderedFrame != null`.
- Versão 0.1.267/versionCode 268. Atualizar Gradle, workflow, metadados, notas, RELEASE/README/CHANGELOG; executar a validação e a mesma sequência Python do CI antes de empacotar. Build Android real segue pendente.

# v0.1.266 — captura confiável e ações diretamente sobre o clipe

- Diagnóstico real da v0.1.265 registrou `ERROR_CODE_MUXING_TIMEOUT` na captura renderizada de quadro, durante a espera por amostras de Media3 Transformer. O vídeo de um clipe simples não requer muxer: extrair diretamente do original com MediaMetadataRetriever, em PNG sem bordas e sem redimensionar a prévia.
- Quando houver PiP, legenda ativa ou marca d'água, continuar usando a composição Media3, mas renderizar uma janela de até 1,6 s, sem áudio e com timeout isolado de 30 s; se falhar, oferecer explicitamente o quadro original sem camadas, nunca salvar uma imagem incompleta como composição final.
- Linha do tempo: um toque no vídeo abre as ações Cortar, Editar (ajustes de áudio/volume/duplicar/mover), Excluir com confirmação. O botão Editar destacado fora da linha foi removido. `detectDragGestures` permanece, selecionando sem abrir o menu no arrasto, e preserva alças de início/fim e reordenação livre com gesto mantido.
- Preservar projetos, assinatura, Media3 regular, linha de tempo, áudio, Gemini, cinco APKs e fluxos sociais. Versão 0.1.266/versionCode 267. Validar contratos, Kotlin PSI, pacote oficial e Android no CI antes de afirmar conclusão real.

# v0.1.265 — captura de quadro via renderização Media3

- Base 0.1.264/versionCode 265; nova 0.1.265/versionCode 266. Preservar módulos, projeto schema 4, assinatura, cinco APKs, permissões e mídias.
- Ao fotografar, não usar PixelCopy da janela. Renderizar trecho curto da fonte com efeitos de exportação, PiP, legendas e marca d’água, sem bordas/GUI e sem salvar MP4 de intermediário na galeria.
- Posicionar clipes, PiPs e legendas segundo o tempo congelado; recusar de forma explícita instantes dentro de transições incompatíveis com a renderização isolada de um clipe.
- Extrair bitmap do MP4 temporário na resolução da mídia (lado menor limitado a 1080px), publicar PNG no MediaStore com IS_PENDING e remover temporários sempre que possível. Nunca alterar fonte/projeto.
- Atualizar os contratos legados de captura v218; validar versão, Kotlin PSI/compilação do helper, suíte Python e ZIP oficial com .github. Build Android e teste físico ainda obrigatórios.

# v0.1.264 — correção CI 221: import Compose Material 3 Surface

- Base v0.1.263/versionCode 264; nova v0.1.264/versionCode 265. Preservar cinco APKs, assinatura, todos os recursos do Editor de Áudio e dados de projetos.
- Workflow 221 passou validação Python, mas falhou em `:app:compileDebugKotlin` porque `ProjectDraftUi.kt` usa `Surface` sem `import androidx.compose.material3.Surface`. Os erros de invocação `@Composable` são consequência.
- Adicionar somente o import Material 3 necessário, sem reverter o design dos diálogos nem alterar o funcionamento de recuperação e persistência dos projetos.
- Acrescentar contrato Python para prevenir ausência do import e executar verificação estrutural, versionamento, ZIP oficial com `.github` e testes direcionados. O teste estático não substitui compilação Android.

# v0.1.263 — Cursor de áudio e extração de vídeo na mesma tela

- Base 0.1.262/versionCode 263; nova 0.1.263/versionCode 264. Preservar os cinco APKs, assinaturas, projetos, editor, Media3, vozes, redes sociais e UI das atualizações.
- No Editor de Áudio, atualizar o cursor visual da onda em sincronia com ExoPlayer e permitir busca com toque limitada à seleção, sem confundir o cursor com as duas alças de corte. Ao pausar, manter posição; no fim, parar sem loop, salvo se a opção Repetir estiver ativada.
- Expor seletor de vídeo por OpenDocument; selecionar a faixa audio/* no MediaExtractor e desativar o renderer de vídeo na prévia. A exportação Media3 continua setRemoveVideo(true), produzindo somente AAC/M4A, sem criar arquivos de extração intermediários nem alterar as fontes.
- Quando vídeo não possuir áudio válido ou formato/duração suportados, mostrar falha clara. Não prometer compatibilidade universal de codecs; validar em Android após CI.
- Atualizar regressões, versão sequencial, notas, workflow e metadados; gerar ZIP somente pelo tools/package_source.py.

# v0.1.262 — pop-ups refinados e ações de atualização responsivas

- Base 0.1.261/versionCode 262; nova 0.1.262/versionCode 263. Preservar cinco APKs, assinatura, projetos, editor de áudio, redes sociais, Gemini e Media3.
- Melhorar visualmente os diálogos da Home e de Atualizações mostrados pelo usuário: Recuperar edição interrompida, Atualização disponível e Nome do novo projeto. Usar melhor hierarquia visual, apoio textual e formas já existentes do app, sem criar fluxos novos ou salvar dados extras.
- Na tela Atualizações, impedir que o botão de reiniciar download quebre em telas estreitas. Adotar layout responsivo (empilhado quando necessário) em vez de três botões comprimidos na mesma linha.
- Sincronizar versionName/versionCode, README, CHANGELOG, RELEASE_NOTES, AppReleaseNotes, workflow e metadados. Validar fonte com tools/validate_source.py e empacotar somente com tools/package_source.py.

# v0.1.261 — CI 218, captura visível e corte sem loop

- Base 0.1.260/versionCode 261; nova 0.1.261/versionCode 262. Preservar os cinco APKs, novos módulos, assinatura, mídia existente e esquema de projeto.
- O contrato `test_quick_split_196_contract.py` deve reconhecer a inclusão de edit_audio sem exigir a sequência anterior literal de rotas.
- Câmera no editor deve capturar a prévia visível via PixelCopy no retângulo do conteúdo, com PiP/legendas/efeitos; não afirmar ser a resolução da fonte. Se falhar, informar ao usuário sem criar PNG incorreto.
- TrimScreen toca o intervalo só uma vez. No fim, pausar e deixar cursor no fim; próximo toque de play permite reiniciar.
- Validar teste Kotlin/JVM do limite, contrato Python e ZIP oficial com workflow; compilar Android e testar PixelCopy em aparelho/CI.

# v0.1.260 — Editor de Áudio independente

- Base 0.1.259/versionCode 260; nova 0.1.260/versionCode 261. Preservar esquema de projeto, cinco APKs, autenticação Google/Meta, Gemini e ferramentas anteriores.
- Home inclui Editar áudio entre Texto para Voz e Extrair áudio. Um arquivo por vez via OpenDocument com permissão de leitura persistível; nunca modificar a origem.
- Editor com áudio local, seleção por alças, prévia limitada, ajuste fino 100 ms, repetição e exportação AAC/M4A via Media3 Transformer para SAF. Cancelar deve invalidar callbacks antigos; não exibir porcentagem inventada.
- Onda de áudio decodificada por MediaCodec em segundo plano e reduzida a 160 picos, sem PCM completo em memória; arquivos longos podem usar controles sem onda.
- Testar intervalos puros Kotlin/JVM, UI/contratos, PSI e ZIP oficial com .github. Não afirmar compilação Android sem Gradle/CI ou compatibilidade MP3 universal.

# v0.1.259 — Estúdio de Voz redesenhado e biblioteca WAV

- Base 0.1.258/versionCode 259; entrega 0.1.259/versionCode 260. Preservar editor, SocialStore, Coqui/Chatterbox, catálogo de vozes Gemini, 5 APKs e workflow Android.
- Texto para Voz mantém título na navegação, mas exibe Estúdio de Voz internamente. Editor compacto, botão inferior respeitando IME, cartão com voz escolhida/renomeada, chips de estilos, idioma e opções técnicas recolhidas.
- Salvar rascunho em armazenamento privado somente após toque, com Restaurar/Apagar salvo; texto não vai para diagnóstico, nunca salvar token. Campo mantém limite de 4000 caracteres e estimativas identificadas como tal.
- Histórico WAV preserva nomes físicos/arquivos antigos; metadados opcionais locais por sidecar .info, renomear/favoritar sem tocar no WAV, exclusão confirmada apaga apenas WAV + metadados. Salvar WAV via SAF, reprodução, cancelamento e consentimento de cota mantidos.
- Adicionar áudio ao editor somente se houver projeto aberto, com confirmação; copiar para ProjectMediaCopies antes de associar e verificar duração disponível e sessão inalterada. Sem corte silencioso e sem dependência do WAV removível da biblioteca.
- Testar contratos Python, regras Kotlin/JVM isoladas, PSI Kotlin, versões, ZIP oficial com .github; só CI/Android e teste Gemini real comprovam compilação e aparência/geração.

# v0.1.258 — CI 215: correção de compilação da Central de Vozes

- Base 0.1.257/versionCode 258; nova 0.1.258/versionCode 259. Preservar catálogo de 500 vozes, paginação 50/pg, favoritos, apelidos, cache de prévias, 5 APKs, assinatura e workflow.
- Workflow 215: `GeminiVoiceCenterScreen.kt:519:94 Unresolved reference 'last'` em Kotlin Debug e Release. `GeminiVoicePaging.range()` retorna `Pair<Int, Int>` e a tela acessava `.last`, inexistente em Pair. Corrigir para `.second` sem modificar o helper.
- Adicionar teste de contrato que rejeita `.last` no intervalo e compile helper real com validação de faixas e índices. Não substituir compilação Android real por validação de sintaxe.
- Versionamento sincronizado incluindo workflow `.github/workflows/android-apk.yml`; pacote apenas pelo `tools/package_source.py`.
- CI Android e teste visual no celular ainda são necessários.

# v0.1.257 — Paginação e desempenho da Central de Vozes Google

- Base v0.1.256/versionCode 257; nova v0.1.257/versionCode 258. Preservar os cinco APKs, assinatura, schema de projetos, SocialStore, contas Google/Meta, prévias offline, apelidos e favoritos.
- Paginar a visualização local em blocos de 50 vozes, com controles anterior/próxima no topo e rodapé; pesquisa e filtros continuam sobre TODAS as até 500 vozes. `LazyColumn` virtualiza somente a página atual. Não consultar API ao trocar página.
- Filtros rápidos: Favoritas, português BR (apenas se catalogado), Masculinas/Femininas e prévias históricas; filtros detalhados continuam no diálogo.
- Quatro ações Renomear/Favoritar/Prévia/Detalhes na mesma linha, sem quebrar nome/metadados. Comparação A/B e seleção de voz existentes preservadas.
- Otimizar índice local normalizado e lembrar filtros; debounce da pesquisa (180 ms). Prévia nunca sintetiza sem confirmação explícita. Métricas opcionais sem dados privados, amostra curta de intervalos de quadros e durações de abertura, filtro, página e leitura de cache; NÃO chamar amostra de ANR.
- Validar limites de paginação, contratos antigos, sincronização, Kotlin isolado e ZIP oficial com `.github`; compilação Android e fluidez física ainda precisam de CI/aparelho.

# v0.1.256 — Contas Google automáticas e correção CI 213

- Partir da 0.1.255/versionCode 256, nova 0.1.256/versionCode 257; preservar projetos, SocialStore schema 1, módulos, 5 APKs e workflow.
- Corrigir import androidx.compose.foundation.horizontalScroll em StandaloneTextToVoiceScreen (CI 213, Kotlin Debug/Release).
- Ao atualizar canal antigo sem e-mail, solicitar escolha da conta UMA VEZ sob ação explícita; solicitar userinfo.email somente no fluxo de identificação. Verificar pela API YouTube o ID exato do canal e ler e-mail verificado no userinfo Google; persistir apenas a associação no SocialStore. Não persistir access_token, refresh_token nem conteúdo de conta no diagnóstico.
- Canais já associados usam setAccount com escopo youtube.readonly; não forçar seletor. Credenciais expiram e Google poderá pedir novo consentimento, não prometer ausência absoluta de UI. Sem reautorização automática de segundo plano.
- Ao criar/vincular canal sob escolha explícita, gravar o e-mail depois de confirmar conta, canal e API. Em divergência, falhar sem alterar associação anterior. Não usar perfil de conta como prova de propriedade de outro canal.
- Regressões: import Compose, vinculação em refresh, ID exato, scopes, publicação confirmada e schema; pacote pelo empacotador oficial incluindo .github. Testes Kotlin PSI e Android CI, sem confundir com compile real.

# v0.1.255 — Nomes personalizados e português brasileiro nas vozes Gemini

- Base 0.1.254/versionCode 255; nova 0.1.255/versionCode 256. Preservar todos os módulos, projetos, schemas, cinco APKs, APIs e credenciais.
- Exibir Renomear diretamente no catálogo de vozes Google; manter SharedPreferences de apelidos, ID real da API, favoritos, voz usada em projetos e prévias. O nome é apenas local.
- Gemini 3.8 TTS aceita português, mas não garante sotaque natural em todas as vozes. Orientar pt-BR explicitamente no speech_metadata.style por padrão; opção de detecção automática na Central de Vozes (prévias) e em Texto para Voz. Não traduzir nem modificar a fala do usuário.
- Cache de prévias novo usa v3 para evitar confundir gravações antigas sem orientação pt-BR; histórico offline preservado.
- Sem novas APIs, sem servidor, sem chamadas automáticas ao Gemini. Requer testes Android e síntese real antes de prometer pronúncia perfeita.
- Compilar e validar CI, versão, ZIP oficial com .github.

# v0.1.254 — Autorização YouTube por canal sem seleção repetitiva

- Base 0.1.253/versionCode 254; nova 0.1.254/versionCode 255. Preservar os cinco APKs, assinatura, Media3, schemaVersion de projetos 4 e schema do SocialStore 1.
- Em Ajustes > Minhas contas e canais, permitir associação explícita de e-mail Google a um ID de canal previamente vinculado. Persistir somente e-mail normalizado após `YouTubeSocialApi.channel()` confirmar correspondência EXATA; nenhum OAuth access_token ou refresh_token em disco, backup, logs ou projeto.
- Para atualizar biblioteca, estatísticas e status: requer conta associada e chama Google Identity `AuthorizationRequest.Builder.setAccount(Account(email, "com.google"))` com escopo APENAS youtube.readonly; não forçar prompt SELECT_ACCOUNT nem abrir seletor automaticamente ao encontrar conta errada. Sem vinculação, orientar uma única associação e não tentar outra conta.
- Para publicar: pedir `youtube.upload` mais `youtube.readonly` somente após confirmação de envio e verificar novamente o ID do canal antes do POST. Não repetir uploads incertos.
- Manter persistência retrocompatível SocialStore schema 1, preservar contas e publicações existentes. Validar e-mail, rejeitar mapping em outros destinos, limpar vínculo ao trocar canal. Google poderá mostrar consentimento novamente se necessário; não garantir autenticação sem UI em todos os aparelhos.
- Empacotar somente com `tools/package_source.py`, confirmar `.github/workflows/android-apk.yml` e sincronização de versões. Testes de contrato, Kotlin PSI, ZIP e CI; compilação Android física ainda depende do GitHub Actions.

# v0.1.253 — Correção de distribuição do workflow no CI 210

- O workflow 210 parou na validação antes do Gradle: o código Android estava em 0.1.252/versionCode 253, mas o workflow mantido no repositório estava em 0.1.251/versionCode 252.
- O ZIP entregue na v0.1.252 não continha `.github/workflows/android-apk.yml`, embora `tools/package_source.py` já exigisse o arquivo. Não usar compactação manual que omita diretórios ocultos; usar `python3 tools/package_source.py --output <zip fora da raiz>`.
- Na v0.1.253/versionCode 254, incluir explicitamente o workflow no ZIP e conferir a extração, a sincronização de versões e a presença do diretório oculto. Reprovar ZIPs sem `.github`.
- Preservar módulos, schemas, chaves e cinco APKs planejados. O workflow novo só valerá no GitHub após importar/commitá-lo; a validação local não comprova o build Android.

# v0.1.252 — Correção de compilação Compose do CI 209

- Base v0.1.251/versionCode 252, nova v0.1.252/versionCode 253. O workflow 209 executou as regressões Python e interrompeu na tarefa `:app:compileDebugKotlin`, com `ExportScreen.kt:501:36 Unresolved reference 'InfoOutline'`.
- Substituir `Icons.Default.InfoOutline` por `Icons.Default.Info` (símbolo Compose Material já utilizado no projeto), sem alterar texto ou comportamento do aviso da confirmação de exportação.
- Acrescentar teste de contrato que rejeite `InfoOutline` e exija o aviso de não-publicação automática. Preservar cinco APKs, assinatura, schemas, APIs, projeto e funcionalidade existente.
- Sincronizar Gradle, workflow, pacote, tela Novidades, README, CHANGELOG e release. Testes locais não comprovam compilação Gradle Android; requer novo CI.

# v0.1.251 — Correção do CI 208 sem restaurar navegação antiga

- Base 0.1.250/versionCode 251, nova 0.1.251/versionCode 252. Preservar cinco APKs, assinatura, SocialStore schema 1, projetos schema 4, YouTube/Facebook Páginas, Gemini e Coqui/Chatterbox.
- Workflow 208 parou antes do Gradle em `tools/test_about_whatsnew_207_contract.py`: o contrato procurava o item Novidades e o histórico antigos, removidos intencionalmente na 0.1.248. Atualizar teste de acordo com comportamento atual: sobre compacto; Novidades só após update e apenas versão atual; catálogo histórico retido em `AppReleaseNotes` sem aparecer nessa tela; Configurações sem item Novidades.
- O contrato de Facebook 0.1.250 deve aceitar versões posteriores sem exigir código 251, mantendo verificações de segurança Meta. O contrato de Atualizações 201 não deve exigir showHistory na tela pós-atualização, removido intencionalmente em 0.1.248. Nada de alterar OAuth, publicar sem confirmação ou inserir tokens em arquivos.
- Executar validação estática, testes de contratos, versionamento e integridade ZIP. Compilação Android real e testes físicos não podem ser presumidos a partir do parser Kotlin.

# v0.1.250 — Consulta limitada de publicações com vídeo em Páginas Facebook

- Base 0.1.249/versionCode 250, nova 0.1.250/versionCode 251; preservar SocialStore schema 1, projetos schema 4, cinco APKs e publicações existentes.
- Na aba Redes, filtro YouTube/Facebook. Consulta Facebook por Página autorizada e atualização explícita em GET /{page-id}/posts com anexo de vídeo; a Graph API pode omitir Reels e não oferecer estatísticas. Não apresentar resultado como biblioteca completa.
- Tokens Meta ficam somente em RAM e leitura usa pages_read_engagement e pages_read_user_content, sem exigir pages_manage_posts; não iniciar upload nem OAuth sem toque. Validar Página recebida de /me/accounts antes da consulta.
- Mostrar thumbnails apenas de CDN *.fbcdn.net sobre HTTPS com limite de bytes/pixels, sem persistir URLs de sessão; links de posts apenas facebook.com. Paginar com cursor validado e limite de 300 por Página. Não inventar visualizações.
- Sem migração de schemas; testar parser de anexos, links, paginação, ausência de vídeos, contratos, PSI, versão e ZIP. Build completo Android/OAuth Meta/consulta real pendentes até CI e teste físico.


- Base v0.1.248/versionCode 249; nova v0.1.249/versionCode 250. Alterações apenas de interface; preservar SocialStore schema 1, projetos schema 4, cinco APKs, OAuth exclusivamente em RAM, atualizações manuais e publicação confirmada.
- Cartão azul de publicação, título/estatísticas em hierarquia melhorada, filtros por canal com cantos arredondados e cartões 16:9 em duas colunas. Visualizações vêm do valor da API ou são exibidas como indisponíveis, nunca inventadas.
- Busca em diálogo com resultados legíveis e estado vazio; não efetuar rede ao digitar, abrir página YouTube apenas com ID validado. Consultas ao YouTube continuam somente por ação explícita.
- Suporte a temas via MaterialTheme; nenhum texto fixo assume cores escuras exceto o cartão azul e selo sobre miniatura. Gerenciamento permanece em Configurações; Facebook ainda não fornece biblioteca remota.
- Validar testes/versões/PSI/ZIP e CI Android antes de declarar compilação aprovada.

# v0.1.248 — Redes Sociais, publicação e diálogos personalizados

- Base v0.1.247/versionCode 248; nova v0.1.248/versionCode 249. Preservar projetos schema 4, histórico SocialStore schema 1, credenciais OAuth só na RAM, todas as funcionalidades e cinco APKs.
- A aba Redes apresenta vídeos publicados de canais YouTube em grade de duas colunas, com thumbs reais por ID/metadata e visualizações destacadas; pesquisa abre Dialog central e filtra título/canal apenas dos vídeos carregados, sem chamada de API por tecla.
- Centralizar cadastro, vínculo e autorização de contas em Configurações > Minhas contas e canais; não deixar controles de contas duplicados na aba Redes. Manter Facebook Página existente sem inventar listagem remota Facebook ainda não implementada.
- Publicação usa um único vídeo selecionado; prévia de quadro via MediaMetadataRetriever local e ação X removem a seleção. Um vídeo pode manter vários destinos permitidos.
- Diálogos personalizados para confirmação de exportação e envio ao YouTube, preservando checagens, autorização explícita e tratamento de falha/resultado incerto. Novidades mostra só versão atual e sai de Configurações; o catálogo histórico permanece no código/docs.
- Testar regras de thumbnail, URL restrita, fonte de cache, opções de navegação, confirmação, sintaxe Kotlin, versão e ZIP; build Android CI e testes físicos obrigatórios.

# v0.1.247 — Histórico de prévias de Vozes Google sem nova chamada de API

- Base 0.1.246/versionCode 247; nova 0.1.247/versionCode 248. Preservar schemaVersion 4, projetos, credenciais, cinco APKs, assinatura, clipes, Coqui/Chatterbox, legendas e fluxos existentes.
- Central Gemini mostra prévias de qualquer frase/modelo por voz, lendo apenas o índice local de WAVs existente. Não inferir modelo, frase nem estilo a partir de hash antigo; não salvar conteúdo do texto em novos metadados.
- Histórico permite ouvir/parar, exportar WAV com SAF e apagar somente uma amostra com confirmação; voz, favoritos, prévias restantes e narrações de projetos intactos. Nenhuma ação de histórico dispara síntese ou rede.
- Distinção clara entre filtro prévia do perfil atual e histórico de qualquer amostra salva. Atualizar contagem após salvar, apagar, limpar e limitar cache.
- Fixar modelo/frase/estilo antes da primeira suspensão de síntese e usar os mesmos valores para hash, pacing e requisição para evitar cache sob identidade errada.
- Testar contrato novo, AndroidTest de cache offline, PSI, versionamento e integridade ZIP; compilação completa Android e testes físicos continuam necessários, não presumir aprovação de CI.

# v0.1.246 — Robustez na importação de imagens e recuperação de mídias

- Base 0.1.245/versionCode 246, nova 0.1.246/versionCode 247. Não modificar schemaVersion 4, manter cópias privadas, editor, Coqui/Chatterbox, legendas rosa, atualizador SHA-256, cinco APKs e assinatura.
- Para fotos: provedores de galeria podem retornar MIME genérico ou falhar ao consultar SIZE. A validação deve usar os cabeçalhos decodificados, os limites existentes 24 MiB e 24 megapixels e a cópia privada com checagem de cancelamento. Não aceitar GIF disfarçado de PNG; não persistir caminhos de fotos em logs.
- Um projeto com mídia inacessível apresenta aviso único por projeto/sessão com acesso ao reparo. Não apagar/alterar cortes, áudios, legendas ou mídia original. Cópias de imagem no reparo que não forem salvas devem ser eliminadas.
- Catches de importação/reparo preservam CancellationException; mensagens de erro ao usuário não podem reproduzir URIs ou detalhes livres de provedores. Diagnóstico agrega apenas contagem de fontes perdidas.
- Testar regras puras Kotlin, contratos Python, PSI, sincronização de versão e integridade ZIP. Build completo Android e reprodução física ainda dependem do CI/dispositivo; não declarar correção visual de legendas sem confronto de MP4.

# v0.1.245 — Atualização controlável, paridade proporcional de legendas e fluxo de exportação

- Base 0.1.244/versionCode 245; nova 0.1.245/versionCode 246. Preservar schemaVersion 4, mídia privada, voices Coqui/Chatterbox, cinco APKs Release e configurações anteriores. Não apagar dados de projetos.
- Atualização: pausar mantém parcial temporário, parar remove bytes incompletos, retomar exige HTTP 206 com Content-Range exato (senão reinicia sem concatenar). Não instalar sem SHA-256 completo e checagem do APK/versão. Nenhuma instalação automática.
- Legendas: tamanho de fonte proporcional à largura REAL do quadro, régua comum de 280 e área horizontal máxima 90% na prévia e exportação. Medir pixels do MP4 no aparelho antes de afirmar paridade total entre Compose e Media3.
- Exportação: campo de nome mostra só nome; `.mp4` é acrescentado na persistência, com limpeza de caracteres inválidos; confirmação antes de iniciar (não publicar por engano); novo progresso por fase e resumo de vídeo salvo; Descrição permanece apenas após exportar, removida da barra do editor.
- Diagnóstico: captura opcional sem tokens, URIs, nomes de mídia ou conteúdo; estados de download/exportação e motivo de saída anterior do Android quando disponível, sem promessa de detectar todo ANR; eventos de toque amostrados.
- Testes Python/JVM, PSI, sintaxe e ZIP devem ser executados; compilação Android Media3 e validação visual em aparelho exigem CI, não equiparar teste estático a build.

# v0.1.244 — Correção de compilação Kotlin do karaokê rosa (workflow 203)

- Corrigir também o contrato legado `test_standalone_text_to_voice_229_contract.py`: após a home 0.1.243, Texto para Voz é `HomeActionTile` na faixa horizontal, não mais `ItemCard`. Conferir a rota `navTo("text_to_voice")` e preservar o editor separado.

- O workflow 203 compilou a v0.1.242/versionCode 243 e falhou nas tarefas `:app:compileDebugKotlin` e `:app:compileReleaseKotlin`: `SubtitleKaraokeBadge.kt` importava `drawBehind` do pacote inexistente `androidx.compose.foundation.drawBehind`.
- Corrigir exclusivamente para `androidx.compose.ui.draw.drawBehind` (Jetpack Compose UI); `drawRoundRect` é uma operação de `DrawScope` disponível dentro desse modificador. Acrescentar contrato de regressão que rejeite o import errado.
- Partir da versão mais nova 0.1.243/versionCode 244, conservando a faixa superior de sete atalhos, renomeação de projetos, Coqui/Chatterbox, karaoke rosa, schema 4, assinaturas e cinco variantes APK Release. Nova versão 0.1.244/versionCode 245.
- Sincronizar Gradle, GitHub Actions, metadados, README, CHANGELOG, notas e Novidades. Testes estáticos não substituem CI/Gradle Android completo, exportação MP4 e teste em aparelho.

# v0.1.243 — Faixa horizontal com sete atalhos e renomeação segura de projetos

- Tela inicial: os atalhos Novo projeto, Animar fotos, Estúdio de Cenas, Vozes Google, Texto para Voz, Extrair áudio e Dividir vídeo aparecem como cartões azuis de largura fixa em uma `Row.horizontalScroll`, com alvos individuais e texto de orientação. Remover cartões grandes e botões duplicados, preservando navegação, mídia original e serviços externos.
- Listas Edições recentes e Projetos: botão de lápis para renomear, ao lado de Excluir. Diálogo valida nome não vazio com limite de 80 caracteres e não confirma nome idêntico. A persistência de renomeação altera apenas título e data de atualização no snapshot atual, preservando ID, clipes, trilhas, legendas, projeto schema 4 e outros metadados. Se falhar, manter todos os dados e o diálogo aberto.
- ViewModel impede renomeação enquanto houver edição não salva; reidratar sessão ativa depois do commit. Preservar exclusão existente, recuperação de rascunho e backups.
- Versão 0.1.243/versionCode 244 em Gradle, CI, GitHub Manager, pacote, Sobre/Novidades, README, CHANGELOG e notas. Testes Kotlin/JUnit, contratos Python, PSI e build Android quando disponível; não confundir testes estáticos com APK validado.

# v0.1.242 — Destaque rosa por palavra do vídeo de referência

- Novo preset em primeiro lugar: **Karaokê rosa do vídeo**, com texto branco em maiúsculas, contorno preto de 4 dp, sombra, tarja rosa arredondada na palavra ativa e sem tarja de fundo na frase.
- Animação `karaoke_badge` persistida como texto no schema 4. Prévia Compose, galeria de estilos e exportação Media3 usam os mesmos intervalos de palavra; os tempos reais têm prioridade sobre distribuição uniforme aproximada.
- Geração automática exibe o modo **Rosa do vídeo** como padrão novo (22 sp, eixo X central, base a 79% do quadro); os modos clássicos continuam disponíveis. Novas legendas manuais adotam o estilo rosa. Projetos já salvos e estilos antigos não são migrados ou apagados.
- Não há inferência automática de horários reais a partir do áudio: sem `wordTimings`, o tempo é dividido entre palavras. Não carrega fontes comerciais/externas. Validar aparência real após build Android.
- Versão 0.1.242/versionCode 243, cinco APKs Release, clonagem Coqui/Chatterbox, outros serviços e projetos schemaVersion 4 preservados.

# v0.1.241 — Biblioteca de voz clonada, Coqui e Chatterbox + correção CI201

- Reutilizar perfis WAV privados entre projetos; vincular explicitamente por personagem (campos opcionais `speakerCloneProfiles`) ou fala (`cueCloneProfiles`) no JSON do projeto, mantendo `schemaVersion=4`.
- Não executar PyTorch dentro do APK. Motor Coqui XTTS-v2/Chatterbox Multilingual V3 no serviço Python externo; HTTPS confiável, token apenas em memória da tela, conexão somente sob toque, sem retry automático. Não enviar referências a Gemini.
- Em falha de rede, validação ou `onSave`, não substituir faixa antiga; eliminar WAV parcial. Respeitar duração do vídeo e não regenerar faixas clonadas nas filas Gemini.
- Chatterbox é um projeto arquivado; modelo geral suporta português (`pt`), não promete sotaque pt-BR. Coqui XTTS-v2 tem licença com restrições comerciais; declarar isso no app/docs.
- Manter 5 APKs Release, assinatura, funcionamento dos demais módulos e schema 4. Corrigir os dois testes legados v193 que pararam o CI201 antes do Gradle.
- Avançar v0.1.241/versionCode 242, sincronizar metadados, novidades e histórico. Testes Python/Kotlin/Gradle quando disponíveis; não chamar validação estática de APK compilado.

# v0.1.240 — Voz fixa por personagem, humor individual e áudio externo

- Personagem com voz definida prevalece sobre escolhas legadas por fala. Novas escolhas de voz individual só para falas sem personagem; estilos/humor continuam por fala com herança do personagem. Ao fixar voz, remover apenas metadados de voz legados desse personagem, preservando WAVs e legendas.
- O botão Gerar respeita voz/personagem/humor específicos e não regenera faixas externas já inseridas. Toque curto na fala abre ações, incluindo importar áudio externo privado (SAF, formatos aceitos, limite e duração verificados) com confirmação, sem enviar áudio para Gemini.
- O lembrete inicial de pendências tem X explícito, com decisão restrita à sessão. Preservar filas e resultados de chamada incerta sem retry automático, schema de projeto 4, Gemini/Polly, integrações e cinco APKs.
- Versão 0.1.240/versionCode 241, Novidades e metadados sincronizados. Validar testes e build Android no CI; PSI estático não é compilação.

# v0.1.239 — Cópias privadas de projeto e regressão CI199

- Em `ProjectMediaCopies.kt`, novas cópias de VIDEO/AUDIO/IMAGE em qualquer Android suportado ficam no armazenamento privado `filesDir/project_media_v1/<projectId>/<kind>/`, acessíveis pelo FileProvider já configurado; não chamar MediaStore.insert nem tornar backups visíveis na galeria. Finalização atômica via `.partial`, checar tamanho/bytes e assegurar cancelamento/rollback.
- Preservar projetos legados e os arquivos MediaStore criados em versões anteriores, sem excluí-los, migrá-los compulsoriamente ou sobrescrevê-los. `alreadyProtected` reconhece URLs legadas do projeto e os caminhos privados exatos; mapeamento antigo continua válido.
- Exportações finais (vídeo, áudio, imagem) continuam usando os destinos públicos próprios; a alteração é somente na mídia importada como cópia de trabalho.
- Corrigir `SocialYouTubeLibraryAggregateTest` reprovado no CI199 (contar canais não vazios), preservando métricas oficiais e o painel Redes.
- Avançar versão 0.1.239/versionCode 240 e sincronizar CI, Gradle, metadados, Novidades e documentação. Executar regressões, Kotlin PSI, ZIP/CRC e build Android real sempre que disponível, sem confundir sintaxe com compilação.

# v0.1.238 — Redes unificadas por canal, métricas e OAuth sem prompt forçado

- Manter canais cadastrados, vídeos remotos e envios confirmados em uma lista única filtrada por canal, preservando o histórico de operações pendentes ou incertas.
- Exibir canais horizontalmente com seleção Todos, métricas de channels.list(statistics) por canal e somas apenas de canais efetivamente consultados, distinguindo totais oficiais de somas de vídeos carregados.
- Reduzir prompts de contas Google: utilizar AuthorizationClient sem SELECT_ACCOUNT na consulta normal e memorizar tokens somente em RAM por canal verificado, com confirmação do canal na API e fallback explícito se a conta não corresponder. Nunca persistir OAuth, nem fazer upload ou repetição automáticos.
- Preservar YouTube, Facebook, Gemini, Polly, editor, projetos schema 4, SocialStore schema 1 e cinco APKs. Sincronizar 0.1.238/versionCode 239; Android Gradle real e consulta remota precisam validação.

# v0.1.237 — Reprodução da prévia do editor sem loop e sem áudio em segundo plano

- Na tela EditorScreen, usar `Player.REPEAT_MODE_OFF` para encerrar a reprodução ao fim do último clipe em vez de repetir o projeto continuamente.
- Observar ON_PAUSE/ON_STOP do ciclo de vida Android e pausar imediatamente o ExoPlayer do editor; não retomar automaticamente ao voltar do segundo plano. Manter posição do cursor e manter a liberação no onDispose.
- Após STATE_ENDED, tocar em Play retorna ao início do projeto; retorno de navegação interna com autoPlayOnReturn só reproduz se a Activity estiver RESUMED.
- Preservar sequência de clipes, volume, velocidade, faixas, projetos schema 4, YouTube/OAuth, Gemini e Polly. Versão 0.1.237/versionCode 238 e testes/CI sincronizados. Compilação Android completa e teste físico pendentes.

# v0.1.236 — Correção de regressão CI196

- O workflow 196 falhou antes do Gradle porque `test_social_youtube_history_228_contract.py` exigia rótulos e estado de canal único descartados na v0.1.235. Atualizar o teste para a arquitetura agregada, preservando checagens de OAuth, paginação individual, limite de 300 vídeos por canal e separação do histórico local.
- Não reverter a grade de contas nem as visualizações; preservar o catálogo social schema 1, tokens temporários, cinco APKs e assinatura.
- Sincronizar 0.1.236/versionCode 237 em CI, metadados e Novidades. Validar regressões e ZIP; somente build Android real confirma compilação.

# v0.1.235 — Redes compactas e biblioteca YouTube agregada

- Evoluir a tela Redes para economizar espaço, exibindo contas em grade com dois cartões por linha quando viável, mantendo ações de verificar/vincular/remover dentro do próprio cartão.
- A biblioteca de vídeos antigos do YouTube deve mostrar visualizações por vídeo quando a API retornar estatísticas e agregar, numa única lista e resumo, os vídeos já carregados de todos os canais consultados na sessão.
- Carregar mais páginas continua por canal selecionado; não fazer busca automática em massa nem persistir tokens OAuth. Não confundir vídeos consultados com envios do aplicativo.
- Sincronizar versionName 0.1.235/versionCode 236, Novidades, README, release e metadados. Validar sintaxe e testes locais; build Android real permanece obrigatório para comprovar APK.

# v0.1.234 — Comparação sem nomes e agrupamento coerente de vozes Gemini

- Evoluir a Central 0.1.233 com teste de escuta sem nomes somente sobre duas prévias offline existentes para a mesma frase, estilo e modelo; não iniciar síntese automaticamente nem exibir nome antes da avaliação/revelação voluntária.
- Priorização de pares não avaliados, sem repetir imediatamente quando houver alternativa; avaliações subjetivas continuam locais e privadas. Comparação de uma voz com ela mesma inválida.
- A regra de ocultar vozes marcadas como similares não deve contrariar nenhum par explicitamente marcado como **Diferentes**, inclusive por transitividade. Favoritos e prévias continuam intactos.
- Preservar Gemini (chaves/tokens), Amazon Polly (credenciais/consumo), projetos schema 4, OAuth, cinco APKs, assinatura e catálogo de vozes schema 1. Sem biometria/identificação real de locutores.
- Sincronizar 0.1.234/versionCode 235, CI, metadados, Novidades, README e release; testar lógica Kotlin/JVM, sintaxe e regressões. Build Android real continua requisito para comprovar APK.

# v0.1.233 — Descoberta e comparação criteriosa de vozes Gemini

- Prosseguir a Central Gemini da 0.1.232 com seleção A/B diretamente nos cartões, avaliação **subjetiva** de vozes parecidas/diferentes persistida localmente, filtro opcional que mantém ao menos uma voz por conjunto marcado similar; não usar fingerprint/biometria nem sugerir que o app comprovou igualdade acústica.
- Consultar vozes de outros idiomas somente após ação explícita, preservar catálogo, favoritos, apelidos e prévias existentes e limitar a 500 entradas do formato local schema 1; en-US não comprova fala adequada em português.
- Nada gera áudio sem confirmação, não repetir síntese em caso de incerteza; preservar a integração Polly, credenciais e custo por caracteres. Não alterar schema de projetos 4, OAuth, cinco APKs ou assinatura.
- Sincronizar versionName 0.1.233/versionCode 234, CI, metadados e Novidades; rodar regressões, sintaxe Kotlin e build Android quando possível, sem alegar compilação completa a partir de validação estática.

# v0.1.232 — Amazon Polly em Serviços e APIs

- Integrar Amazon Polly em tela própria, separado de Gemini e sem chave embutida no APK. AES-GCM/Keystore, credenciais AWS importáveis/exportáveis somente mediante confirmação explícita, sem registrar segredos no log ou projeto. Não criar credenciais reais nos arquivos.
- AWS Signature V4 para polly.<região>.amazonaws.com; somente DescribeVoices sob toque e SynthesizeSpeech após confirmação; nenhuma repetição automática de POST incerto. Prévia local MP3 apenas após resposta confirmada.
- Contabilizar caracteres x-amzn-RequestCharacters de respostas bem-sucedidas e preços brutos AWS de referência, sem fingir medição de saldo Free Tier/fatura. Limites locais opcionais, histórico em armazenamento privado sem texto/chaves, CSV sanitizado.
- Não mudar Gemini, projetos schema 4, Redes, histórico ou cinco APKs; versão 0.1.232/versionCode 233, novidades e metadados sincronizados. Sintaxe Kotlin e testes estruturais não equivalem a compilação Gradle nem teste real de AWS.

# v0.1.231 — Central de Vozes, filtros e comparação de timbres

- Preservar os `voice.id` do Gemini, o snapshot público do catálogo schema 1, favoritos, WAVs anteriores e VideoProject schema 4. Apelidos são somente locais e não devem afetar chamadas HTTP nem a classificação acústica.
- UI edge-to-edge respeita status bar, filtros de metadados exibem exclusivamente valores de idioma, sotaque, persona e contexto fornecidos pela API; nenhuma classificação automática sem evidências. Lista local paginada visualmente de 30 em 30, sem varreduras ou gasto de cota.
- Comparador A/B reproduz duas vozes com o mesmo texto, modelo e estilo; só gera nova prévia após consentimento. Identificador SHA-256 do texto padrão permanece idêntico ao legado, novas frases recebem IDs distintos e não removem WAVs antigos.
- Sincronizar 0.1.231/versionCode 232, Novidades, CI, ZIP e docs. Testar regressões Kotlin/Python; não afirmar build Android antes do GitHub Actions e validação real de áudio. Cinco APKs, assinatura e login social preservados.

# v0.1.230 — Correção CI191 da tela Texto para Voz

- O workflow 191 falhou em `:app:compileDebugKotlin` e `:app:compileReleaseKotlin` porque `StandaloneTextToVoiceScreen.kt` importava `androidx.activity.BackHandler`, em vez de `androidx.activity.compose.BackHandler`. Corrigir somente a origem do import, preservar os dois handlers, a navegação e a ferramenta Gemini.
- Adicionar regressão estática do namespace Compose; manter testes de texto/vozes, schema 4, assinatura e os cinco APKs Release. Sincronizar 0.1.230/versionCode 231, metadados, Novidades e documentação. Não alegar build Android aprovado sem execução real no GitHub Actions.

# v0.1.229 — Texto para Voz Gemini independente

- Adicionar a ferramenta Home > Texto para Voz fora do editor, sem usar VideoProject, schemaVersion, faixas ou timeline. Reutilizar Central de Vozes, GeminiTtsClient, GeminiNarrationStyling, chave Gemini e GeminiUsageLedger já existentes.
- Apenas a confirmação explícita gera TTS. A abertura, digitação, seleção de voz e reprodução local não consomem API; seleção da voz pode consultar o catálogo somente após toque/opt-in existente. Contagem de caracteres (máximo suportado de 4.000 unidades UTF-16) e tokens estimados não são cota real; mostrar tokens reais somente se informados pela resposta.
- WAVs em armazenamento interno exclusivo do módulo, com exportação por SAF, reprodução e exclusão confirmada. Não inserir no editor automaticamente, não transmitir tokens em logs, não repetir chamadas de rede após cancelamento/incerteza. Rascunho apenas em memória para preservar a privacidade.
- Continuar 0.1.229 / versionCode 230, cinco APKs, assinatura, catálogo Gemini, schema 4 e segurança anteriores. Validar regressões, Kotlin PSI, compilação Android e áudio real quando possível.

# v0.1.228 — Biblioteca remota do YouTube e Redes compactas

- A tela **Vídeos do YouTube** consulta `channels.list(mine=true, part=contentDetails)` e a playlist `relatedPlaylists.uploads` via `playlistItems.list` (20 por página), só sob ação explícita e com conferência exata do canal previamente cadastrado. Não usar `search.list` para tentar importar todo o histórico; paginação limitada a 300 itens por sessão e busca por título somente nos itens carregados.
- A consulta remota não altera `SocialStore`, nenhuma credencial OAuth é persistida, nenhum envio/retry automático é acionado. Histórico local permanece diferenciado como **Envios pelo ALStudio**.
- Continuar versionamento sequencial 0.1.228/versionCode 229, sem alterar `schemaVersion=4`, cinco APKs, SHA-1 de assinatura ou a regra de não repetir uploads incertos. Validar testes locais e Android real.

# v0.1.227 — Refatoração do módulo social e adequação visual

- Separar Redes, Publicar, diálogos, cartões e backup público em arquivos dedicados. Não alterar rotas da MainActivity, contratos OAuth, tokens temporários, SocialStore schema 1, VideoProject schemaVersion 4 ou regras de publicação.
- Contas exibem status resumido e ações recolhidas. Histórico mostra alertas sobre resultados incertos mesmo quando ações estão recolhidas. Nenhum status de cadastro implica login persistente.
- Preservar verificação de canal antes de upload, marcação de risco antes de enviar e proibição de repetição automática. Recebido pela API não equivale a vídeo público.
- Sincronizar 0.1.227/versionCode 228 em Gradle, CI, APKs, documentação e Novidades. Executar todos os testes Python, PSI Kotlin, build Gradle e verificações Android quando disponíveis; não confundir teste sintático com compilação real.

# v0.1.226 — Histórico social e processamento remoto sob demanda

- Continuar a evolução do fluxo exportar → publicar da 0.1.225 sem mexer em autenticação, schema de projetos 4 ou assinatura Android.
- Histórico de publicações usa filtros e estados reais, sem confundir compartilhamento aberto, upload incerto e vídeo recebido; oferecer Studio e métricas apenas para vídeos confirmados. Corrigir o botão Compartilhar em envios confirmados.
- Consultar status YouTube apenas por ação explícita, conferindo canal OAuth atual contra o destino e vídeo ID exato. `videos.list(part=status,processingDetails)` armazena somente último estado e timestamp, nunca tokens. Resultados de processamento e privacidade não garantem disponibilidade global ou monetização.
- Catálogo social schema 1 preservado, campos opcionais no JSON para status do YouTube e fallback de versões anteriores. Sem retry automático nem transferência de tokens.
- Versão 0.1.226/versionCode 227; sincronizar metadados, CI, novidades e testes; Gradle real e teste em Android obrigatórios antes de afirmar APK validado.

# v0.1.225 — Primeira etapa da sequência exportar → publicar
- Simplificar a saída após exportação: ação principal Publicar vídeo e ações opcionais recolhidas. Preservar descrição/IA, cópia e compartilhamento Android.
- Formulário de publicação: título do YouTube independente do nome MP4; descrição, hashtags, canal e privacidade antes de preparar. Com um único canal, confirmar e autorizar diretamente, sem segundo botão de envio. Para múltiplos destinos, manter operações individuais.
- Persistir título opcional no catálogo social schema 1 (compatível com registros anteriores, fallback no nome do arquivo); schemaVersion 4 e OAuth existentes intocados.
- UPLOAD_REVIEW é marcação persistente de segurança antes do POST; durante transmissão exibir progresso real e não “Upload incerto”. Após interrupção, orientar conferência no Studio, sem retry automático. Confirmar recebimento somente com ID validado pela API, nunca assumir disponibilidade pública.
- Diagnóstico de orientação: ler metadados do MP4 salvo em thread de fundo com MediaMetadataRetriever; fallback explícito quando indisponível. Testar rotação no aparelho.
- 0.1.225/versionCode 226, sincronizar Gradle/CI/README/CHANGELOG/RELEASE e Novidades. Executar regressões, PSI e compilação Android/fluxo real quando possível. Refatoração completa e acompanhamento remoto de processamento continuam etapas futuras.

# v0.1.224 — Confirmação social compacta e compartilhada
- Central e Redes compartilham `SocialIdentifiedAccountDialog.kt` para confirmação de canais YouTube e Páginas Facebook (adicionar e vincular). Preservar somente nome/ID públicos, sem token persistido; nenhum cadastro sem confirmação.
- Modal Material 3 usa `ALStudioShapes.dialog` e `ALStudioShapes.button`, altura com rolagem, largura limitada, controles de toque de 48 dp e cores do tema. Manter confirmação acessível em telas pequenas e fontes ampliadas.
- Versão 0.1.224/versionCode 225, notas/CI/identidade sincronizadas; testar regressões, sintaxe Kotlin, build Gradle e UI em Android antes de afirmar APK aprovado. Schema projeto 4 e catálogo social 1 inalterados.

# v0.1.223 — Redes sociais: canais múltiplos e diagnóstico de autenticação
- Ao conectar YouTube, chamar AuthorizationClient com seleção explícita de conta (`setPrompt(SELECT_ACCOUNT)`), consultar `channels.list mine=true` e salvar somente ID e título públicos após confirmação. Permitir vários canais distintos sem duplicar o mesmo ID; tokens nunca persistidos.
- Páginas Facebook podem ser adicionadas a partir da lista validada pelo SDK Meta; sem configuração de build e permissões Meta, não simular conexão. Compartilhamento manual preservado para Facebook Perfil, Kwai e TikTok.
- Diferenciar cadastro salvo de autorização verificada na sessão. Antes de publicar, comparar canal OAuth atual ao destino; jamais enviar automaticamente para canal diferente. Conservar proteção contra duplicatas/retries após upload incerto.
- Erros YouTube 403 devem interpretar somente razões permitidas da API sem exibir corpos, contas, tokens ou dados pessoais. A API precisa estar habilitada externamente no Google Cloud.
- Atualizar 0.1.223/versionCode 224, contratos, notas, README, CI, identidade e testes. Preservar schema 4 e catálogo social 1. Compilação real Android/OAuth/Meta pendente.

# v0.1.222 — CI184: autorizar API experimental do painel de voz
- O workflow 184 passou nas verificações locais, mas `:app:compileReleaseKotlin` e `:app:compileDebugKotlin` falharam em `VoiceTonePanel.kt` linhas 201–202: `ModalBottomSheet` e `rememberModalBottomSheetState` exigem `ExperimentalMaterial3Api` no Compose Material 3 utilizado.
- Aplicar `@OptIn(ExperimentalMaterial3Api::class)` exclusivamente ao composable `VoiceTonePanel`, mantendo painéis, filtros, prévia A/B, assinaturas, schemaVersion 4 e cinco APKs inalterados. Contrato de regressão deve impedir remoção acidental do opt-in.
- v0.1.222/versionCode 223; testes estáticos não equivalem a compilação Gradle, reexecutar workflow e validar no Android.

# v0.1.221 — Organizar o tratamento de voz em painéis compactos
- Em Áudio > Melhorar voz, manter a seleção de faixa, o estilo ativo e A/B visíveis, com atalhos Estilo, Ajustes, Equalizador, Limpeza e Meus ajustes. Cada grupo abre ModalBottomSheet com ALStudioShapes.sheet, sem rolagem horizontal de presets.
- Preservar campos, alcance e valores de VoiceTone, favoritos, cópia confirmada, salvamento do projeto, exportação Media3, schemaVersion 4 e cinco APKs. Esta é uma mudança de UI, não de DSP, RNNoise ou mixagem.
- v0.1.221/versionCode 222; atualizar CI, sobre/novidades, documentação e contratos, testar tela estreita/fonte ampliada/temas e compilar Gradle quando possível.

# v0.1.220 — Voz mais encorpada sem quebrar o editor
- Ajustar VoiceTone DSP para melhorar volume percebido sem hard clipping, com compressor/auto makeup, EQ de quatro bandas, de-esser e expander leve opcional; não chamar expander de RNNoise nem de separador de voz e música. Pico é por amostra, não true peak.
- Preservar modo desligado e fluxo GainProcessor; prévia A/B deve retomar o mesmo ponto em vez de reiniciar. Não alterar music automaticamente. Perfis locais de ajuste são opcionais e não armazenam tokens nem arquivos; copiar para outros clipes exige confirmação.
- Campos novos `voiceTone` opcionais no JSON não incrementam schemaVersion 4. VersionName 0.1.220/versionCode 221; docs, CI e tela de Novidades sincronizados. Executar testes de processamento com sinais sintéticos, regressões, Kotlin PSI e Gradle/Android quando disponível.

# v0.1.219 — Tratamento de voz por faixa, EQ e prévia comparativa
- Em Áudio > Melhorar voz, selecionar vídeo com áudio original ou faixa de áudio, ajustar presets Desligado/Natural/Encorpada/Clara, intensidade e EQ de graves, corpo e clareza. Nunca tratar música por padrão.
- Preservar originais e ajustes por fonte em JSON opcional, sem mudar schemaVersion 4: leitura de projetos antigos recebe preset desligado. Media3 Transformer usa VoiceToneProcessor PCM 16-bit por faixa; prévia isolada usa o mesmo DSP via AudioSink PCM. Não prometer redução de ruído IA/RNNoise, separação de voz/música ou normalização LUFS nesta versão.
- Validar DSP com sinais sintéticos, contratos de persistência/exportação, PSI Kotlin, 112+ testes de regressão, CI e testes físicos em Android. Desativado deve preservar a cadeia de ganho anterior; não compartilhar o DSP de áudio entre canais/faixas ou prévias. versionName 0.1.219/versionCode 220.

# v0.1.218 — Correção do CI180 após modularização do YouTube
- O workflow 180 falhou no teste estático `test_social_youtube_166_contract.py` porque exigia `testBusy` em `SocialScreens.kt`. A versão 0.1.217 separou a Central para `SocialIntegrationsUi.kt`, e o controle da publicação continuou com `youtubeBusy`. Atualizar o contrato para verificar cada fluxo no arquivo correto, não restaurar variáveis removidas apenas por testes.
- Incluir teste de regressão CI180 para o upload protegido, revisão de resultado e autorização Google real no novo arquivo. Preservar credenciais, `SocialStore`, schemaVersion 4, assinatura e cinco APKs. VersionName 0.1.218, versionCode 219. Executar Gradle/Android e OAuth de verdade antes de afirmar build funcional.

# v0.1.217 — Central de Integrações e Redes compactas
- Mover a tela `SocialApiCenterScreen` de `SocialScreens.kt` para `SocialIntegrationsUi.kt`, separando guias por serviço da lógica de apresentação e preservando `SocialPublicConfig`/backup somente de identificadores públicos.
- Central compacta por serviços com detalhes por destino, orientação para usuários e desenvolvedores, links oficiais, autorização Google real por ação, login Meta somente se build configurado, opção avançada para teste de token Meta/TikTok e compartilhamento manual para Kwai/Facebook Perfil. Não inventar login TikTok, token persistido ou status de publicação.
- Em Redes, manter criação/publicação, importação SAF, vínculos, confirmação e métricas; reduzir cartão inicial, recolher conexão Meta para quando houver Página cadastrada e recolher métricas. `SocialMetaAuth` continua protegido e sem App Secret no APK. Preservar schemaVersion 4, cinco APKs Release, assinatura, Android 16 e histórico.
- Sincronizar Gradle versionName 0.1.217/versionCode 218, README/CHANGELOG/RELEASE/Novidades/JSON/CI; validar contratos, Kotlin PSI, CI Gradle e teste físico OAuth/tema/scroll; compilação local ainda a confirmar.

# v0.1.216 — Revisão da divisão e proteção no salvamento
- `GalleryVideoSaver.save` aceita callback opcional de continuidade e verifica cancelamento entre blocos de 256 KiB e antes de publicar `IS_PENDING=0`, descartando arquivo parcial em erro/cancelamento. Compatibilidade do método anterior preservada.
- `QuickVideoSplitEngine` passa a usar geração visível à thread de cópia e ignora callbacks antigos antes de modificar flags da nova execução. A janela residual entre publicação e cancelamento não torna o fluxo persistente em background.
- A UI preserva duração selecionada separadamente em Segundos e Minutos e empilha HH/MM/SS em telas estreitas ou fontes ampliadas. v0.1.216/versionCode 217. Manter 180 partes e todos os modos de áudio. Validar build Android e execução real pendentes.

# v0.1.215 — Durações de cortes por redes sociais e tempo personalizado
- Dividir vídeo mantém 9,5 e 10 s e oferece presets 30 s, 60 s, 1 min, 1min05s, 2 min, 2min59s, 3 min, 4 min e 8 min, organizados em grupos Segundos/Minutos/Personalizado. Durações são referências editoriais, não garantias de monetização.
- Tempo personalizado: campos HH/MM/SS, limites de 00:00:01 a 23:59:59, minutos e segundos <=59; entradas inválidas bloqueiam geração. Não criar duração presumida no preview. Limite MAX_PARTS=180 continua com validação antes de alocar lista.
- Prévia de cortes preserva os 500 ms dos 9,5 segundos e mostra horas para trechos longos. Exibir aviso para grande número de partes; manter opções de áudio, tela cheia de execução, resultados/URIs, original, schema 4, CI e cinco APKs. v0.1.215/versionCode 216. Build Android e aparelho pendentes.

# v0.1.214 — Revisão de cancelamento e arquivos parciais da extração de áudio
- Ao cancelar ou falhar uma extração rápida, a tela Resultado deve oferecer **Excluir M4A incompleto** somente após confirmação explícita do usuário; não excluir automaticamente o arquivo criado pelo SAF.
- Em exclusão autorizada, aguardar até 5 segundos o fechamento da escrita interrompida antes de excluir; se a escrita continuar ativa ou o provedor de Documentos impedir exclusão, informar o problema e permitir ação manual no app Arquivos.
- Nunca excluir o vídeo original, arquivos já concluídos ou outro destino por engano; não navegar para uma nova extração enquanto a exclusão estiver ativa. Preservar callback `onPhase` e consumidores `AudioScreen` / `QuickVideoSplitEngine`.
- Preservar modo de divisão, schemaVersion 4, cinco APKs Release, assinatura, Sem percentuais inventados. versionName 0.1.214/versionCode 215. Testes Kotlin PSI e contratos estáticos não substituem CI/Media3/SAF reais.

# v0.1.213 — Extração de áudio em tela inteira e resultado verificado
- Ferramenta rápida Extrair áudio: manter seletor SAF `CreateDocument(audio/mp4)` antes de iniciar; depois mostrar tela exclusiva com etapa real do Media3 (extraindo/salvando), indicador indeterminado, cancelamento com confirmação e resultado.
- Só apresentar M4A para abrir/ouvir após `AudioExtractionEngine.onSuccess` terminar a cópia no destino; em erro/cancelamento não afirmar que o arquivo está íntegro. Alertar que pode restar arquivo parcial no destino SAF; não apagar o arquivo do usuário automaticamente.
- `AudioExtractionEngine` aceita callback opcional `onPhase`, preservando os consumidores anteriores; invalida callbacks atrasados e interrompe a cópia ao cancelar. Não fabricar progresso percentual ou tempo restante.
- Manter Dividir vídeo da 0.1.212, áudio independente, formato M4A AAC, origem intacta, cinco APKs Release, schema 4 e assinatura. `versionName=0.1.213` e `versionCode=214`. Build Gradle e teste físico pendentes.

# v0.1.212 — Divisão em tela inteira com resultado real
- Após iniciar Dividir vídeo, sair da configuração visual para uma tela de execução exclusiva, mostrando parte atual, fase Media3, partes concluídas e cancelamento com confirmação; não inventar porcentagem de transcodificação.
- Conclusão/cancelamento/erro abre tela de resultado com MP4 e M4A realmente publicados em MediaStore, com nomes e abertura individual via ACTION_VIEW e permissão de leitura. Arquivos não concluídos não devem aparecer. Manter arquivos existentes e originais intocados.
- Preservar 9,5/10 s, 180 partes, Media3, salvamento pendente e separado, extração rápida sem alterações, novo fluxo sem mexer em projetos. `versionName=0.1.212`, `versionCode=213`, schema 4 e cinco APKs Release. Validação Gradle, Lint e aparelho ainda pendentes.

# v0.1.211 — Dividir vídeo responsivo e acessível
- Em `QuickVideoToolsScreen.kt`, os cartões 9,5 s/10 s passam de duas colunas a empilhados quando a largura útil for menor que 330 dp ou o fontScale for pelo menos 1,3. Não reduzir área de toque nem mudar opções ou duração real.
- Escolhas de duração/áudio expõem estado de seleção acessível; mensagens de resultado e progresso comunicam mudanças, sem afirmar porcentagem não medida. Evitar forçar uma paleta que prejudique tema AMOLED/escuro.
- Preservar Media3, limites 180 partes, áudio, SAF, cancelamento e caminhos públicos; compilação Android e testes visuais em aparelho ainda pendentes. `versionName=0.1.211`, `versionCode=212`, schemaVersion 4, cinco APKs Release.

# v0.1.210 — reformulação visual de Dividir vídeo
- `QuickVideoToolsScreen.kt`: reformulação apenas visual da ferramenta rápida Dividir vídeo; cartão da mídia selecionada, etapas numeradas, seleção de duração e áudio em cartões completos, prévia recolhível e barra de ação fixa. Extração de áudio independente compartilha o visual, sem alterar seus contratos.
- Preservar a galeria integrada e fallback SAF, 9,5/10 s, limite 180 partes, detecção de áudio, Media3, cancelamento/rollback, destinos, áudio opcional e não alteração dos originais nem projetos.
- Testes estruturais de regressão, regras de divisão e sync de versão. Build Gradle, Lint e teste em aparelho ainda pendentes. `versionName=0.1.210`, `versionCode=211`, schemaVersion 4 e cinco APKs Release mantidos.

# v0.1.209 — ferramentas independentes fora do menu do editor
- Remover apenas os atalhos Animar imagens e Prompt Flow da barra horizontal do EditorScreen, pois pertencem à Home, não ao projeto/timeline.
- Preservar acesso a Animar fotos e Estúdio de Cenas na Home, rotas existentes e projetos antigos, sem mexer em exportação, cópia de mídias, schemaVersion 4, assinatura ou cinco APKs.
- Atualizar contratos antigos v194, v206 e Flow para verificar a nova separação e acrescentar teste de regressão v209. versionName 0.1.209, versionCode 210; Gradle/Android Lint e aparelho pendentes.

# v0.1.208 — CI172: teste legado de Imagem deve acompanhar o editor reorganizado
- O workflow 172 parou em `tools/test_main_image_clip_169_contract.py`: esperava `Triple("Imagem", Icons.Default.AddPhotoAlternate, "image")` na barra, removido deliberadamente na 0.1.206.
- Atualizar o teste para exigir a rota real `EditorScreen(onAddImage) -> UnifiedEditorTimeline -> Adicionar > Imagem -> onAddImage()`, sem reintroduzir duplicatas.
- Sem mudanças funcionais; preservar mídia protegida, animação de imagens, schema 4, Gradle/AGP, assinatura, cinco variantes Release e as novidades pós-atualização. Versão 0.1.208, versionCode 209.
- Gradle/Lint e testes físicos continuam pendentes até novo workflow.

# v0.1.207 — Sobre compacto sem comprometer Novidades
- Sobre tem apenas um destaque vindo de `AppReleaseNotes.forAbout()`, desenvolvedor Adriedson Lemos, Pix com copiar e GitHub vindo de `BuildConfig.GITHUB_RELEASE_REPOSITORY`; não inventar repositório. Novidades sobe nas Configurações, mas a tela de primeira execução, fingerprint, marcação e histórico completo não podem ser removidos.
- `schemaVersion=4` preservado; versionName 0.1.207, versionCode 208.

# v0.1.206 — Navegação das ferramentas do editor
- Salvar fixo no cabeçalho, Reparar mídia em Mais, remover atalhos redundantes Vídeo+/Imagem/PiP da barra; inclusões continuam em Linha do tempo > Adicionar. Animar imagens no início, retorno ao editor no modo append. Não alterar corte, composição, clipes, exportação e undo/redo.
- versionName 0.1.206, versionCode 207.

# v0.1.205 — Cópias seguras de mídias do projeto
- Importar vídeo, áudio e PiP com `ProjectMediaCopies.copy` em IO; Android 10+ usa MediaStore `IS_PENDING` e pastas nativas por tipo, Android 8/9 usa arquivo privado e FileProvider. Não deletar originais nem copiar URI parcial. Imagens principais já têm cópia durável privada.
- Abrir projeto legado deve copiar fontes acessíveis sem sobrescrever alterações ocorridas durante a operação. Após migrar, solicitar salvar novo rascunho. `ProjectBackupStore` continua guardando o JSON e não vira backup completo dos arquivos.
- Preservar schemaVersion 4, assinatura, cinco APKs e versionamento CI. versionName 0.1.205, versionCode 206.

# v0.1.204 — Subtitle Studio: curvas temporais suaves e compatibilidade
- `SubtitleMotionPolicy` em `:subtitle-core` implementa 5 curvas puras e determinísticas (`soft_pop`, `cinematic`, `soft_fade`, `impact`, `glide`), sem chamadas de rede, biblioteca externa ou estado dependente de FPS. Ambas as renderizações devem continuar consumindo `SubtitleAnimations.frame`, compartilhando transformações de alpha, escala e posição.
- Efeitos novos nunca reescrevem `SubtitleCue.text`, SRT, horários, vozes Gemini, personagens ou o esquema do projeto (`schemaVersion=4`). 22 animações existentes e 25 presets legados permanecem compatíveis, incluindo carregamento de projetos anteriores.
- `SubtitleStudioPresets` mantém 8 estilos recomendados, com curvas novas quando apropriado; velocidades de 0,5×–2×. Não alterar a renderização de legendas legadas por acidente.
- Testar `:subtitle-core:test`, `:app:testDebugUnitTest`, Android Lint e a exportação MP4 em 720p/1080p (especialmente 9:16) no CI/aparelho. Teste sintático não equivale a build Android. versionName 0.1.204, versionCode 205, cinco APKs Release e assinatura preservados.

# v0.1.203 — CI169: contrato de tipografia após introdução de Cursiva
- Workflow 169: 636 testes, 1 falha em `SubtitleTypographyTest.fontsAreLocalAndUnknownFallsBack`. A fonte local Cursiva foi introduzida na 0.1.202 mas o teste exigia apenas sans, serif e mono.
- Atualizar o teste para quatro famílias, incluindo Cursiva, validação de fallback seguro para nomes/URLs desconhecidos e round-trip no JSON. Não remover a fonte nem mudar o normalizador funcional para satisfazer um teste desatualizado.
- Manter `:subtitle-core`, schemaVersion 4, estilos, dados, cinco APKs e assinatura. Reexecutar JUnit, Android Lint e Release no GitHub Actions antes de afirmar APK compilado.

# v0.1.202 — Subtitle Studio: primeira etapa
- Preservar `SubtitleCue.text` como fonte original: `textCase` (original/upper/lower) é visual e pode ser aplicado por fala/personagem ou modelo pessoal. Não modificar texto para narração Gemini nem SRT exportado.
- `:subtitle-core` encapsula política pt-BR sem Android; o Gradle `:app` depende dele. O pacote-fonte deve incluir esse módulo. Prévia Compose, galeria e `TimedSubtitleOverlay` compartilham `SubtitleAnimations.frame` e tratamento de cores das palavras no texto apresentado.
- Oito presets modernos em `SubtitleStudioPresets`, legados preservados em `SubtitleStyles.presets` e efeitos antigos recolhidos. Fonte cursiva usa recurso instalado no Android, sem distribuir arquivos de fontes.
- Manter schemaVersion=4, cinco APKs Release, assinatura, fila de vozes, horários, personagens e testes existentes. Checar compilação Gradle, Android Lint, testes JUnit e renderização em MP4 físico.

# v0.1.201 — Tela de atualização e novidades focadas na versão atual
- `AppReleaseNotes.forWhatsNew()` retorna somente a versão instalada; Sobre resume 3 versões, histórico completo é opcional. Não reapresentar versões anteriores na abertura automática.
- `GitHubDownloadProgress` calcula taxa local de bytes/tempo, não faz consultas extras; mostrar progresso em MiB e MiB/s com estimativa somente com medição suficiente, sem confundir com velocidade de rede do Android.
- Download continua 100% iniciado pelo usuário, valida SHA-256, pacote, versão e assinatura Android na instalação. Não instalar automaticamente, não remover projetos, não afrouxar host/HTTPS. Testar Gradle, Lint e aparelho antes de afirmar APK funcional.
- VersionName 0.1.201, versionCode 202, schemaVersion 4 e cinco variantes Release preservados.

# v0.1.200 — Expansão da padronização visual
- Usar `ALStudioShapes.button`, `.card`, `.item`, `.dialog` e `.sheet` nos controles de Flow, Vozes IA, Central de Vozes, Legendas, Corte, Exportação, Home e configurações Gemini. Não alterar formas de indicadores, seleção da galeria, miniaturas, PiP nem alças da timeline para fins cosméticos.
- Estúdio Flow: apenas formatos de botões e cartões mudam; preservados prompts, referências, créditos, modos de geração, cache e operações. Vozes Gemini preservam identidade, cota, fila e confirmação antes de chamadas.
- Diálogos de personagens e sincronização, cadastro de chaves, folha do editor e exportação usam cantos discretos; ações permanecem acessíveis. Manter os controles táteis e layout responsivo para fonte ampliada.
- VersionName 0.1.200/versionCode 201, schemaVersion 4 e cinco APKs previstos. Confirmar Gradle/Android Lint e testes visuais antes de afirmar compilação real.

# v0.1.199 — Padronização visual e pré-escuta isolada de áudio
- `ALStudioShapes` define tokens de cantos discretos e configura `MaterialTheme.shapes` para claro, escuro e AMOLED; manter áreas de toque adequadas e não substituir geometrias de máscaras, PiP ou controles circulares indiscriminadamente.
- PiP: prévia com altura máxima inicial 250 dp, expansão sob demanda; quatro ações 58 dp, opacidade compacta e rodapé fixo. Não modificar matriz/posição, origem, som, exportação ou limite de sobreposições.
- Áudio: player isolado único para ouvir faixa importada e música, respeitando recorte (`sourceStartMs`, `durationMs`) e volume local; pausar mixagem e demais players antes de iniciar, liberar player ao sair. Os áudios e projetos não são modificados pela prévia.
- Extração avançada no editor continua recolhida por padrão; extração sem projeto na Home permanece. Salvar/Descartar/Continuar mantém decisões originais com botões menos arredondados. VersionName 0.1.199, versionCode 200, schemaVersion 4, cinco APKs e assinatura preservados. Validar Gradle/Lint e aparelho antes de afirmar funcionamento certificado.

# v0.1.198 — Galeria de vídeos integrada nas ferramentas rápidas
- `QuickVideoToolsScreen` deve abrir `DeviceMediaBrowser` com `GalleryScope.VIDEOS` e seleção única em Dividir vídeo/Extrair áudio, igual aos caminhos existentes Criar projeto e Inserir imagem. Não abrir `OpenDocument` como primeira opção.
- O fallback por ícone de pasta permanece via SAF `OpenDocument(video/*)`, mantendo concessão persistível somente para URIs devolvidas por SAF. As URIs MediaStore da galeria não devem usar `takePersistableUriPermission`.
- Botão Voltar do sistema fecha a galeria antes de voltar à Home; navegação e processamento não podem iniciar geração, excluir origem ou criar projeto involuntariamente.
- Regras de divisão 9,5/10 s, cancelamento, Media3, dados schemaVersion 4, cinco APKs Release e assinatura preservados. Validar CI/Android real; testes estruturais não substituem build.

# v0.1.197 — CI163: Media3 UnstableApi no extrator rápido
- O workflow 163 compilou Kotlin/Release, mas `:app:lintDebug` reprovou 5 usos de `AudioExtractionEngine` a partir de `QuickVideoToolsScreen`, começando na linha 31. A classe usava `@UnstableApi`, propagando a exigência aos chamadores.
- Substituído marcador de API instável por `@androidx.annotation.OptIn(UnstableApi::class)` na implementação `AudioExtractionEngine`, conforme padrão existente em `QuickVideoSplitEngine`. O Media3 continua habilitado; o Lint permanece bloqueante, sem baseline ou supressão.
- Teste de regressão `tools/test_ci163_media3_quick_audio_optin.py`. Não alterar recursos de vídeo e áudio, projetos, schemaVersion 4 ou assinatura. v0.1.197/versionCode 198 e 5 APKs Release preservados. Reexecutar CI :app:lintDebug / assembleRelease.

# v0.1.196 — Dividir vídeo e extrair áudio sem projeto
- Home mantém três cards principais e a Central de Vozes; adicionados dois atalhos de ferramentas rápidas.
- `QuickVideoSplitPolicy` define intervalos exatos 9500/10000 ms e protege contra mais de 180 partes. Última parte não é descartada.
- `QuickVideoSplitEngine` processa 1 MP4 por vez com Media3 Transformer; salvar em galeria por entrada pendente e rollback, preservar arquivos já concluídos ao cancelar. M4A por parte é opcional e usa `AudioExtractionEngine` com destino MediaStore Android 10+.
- `QuickVideoToolsScreen` usa SAF OpenDocument sem alterações ao projeto, e CreateDocument para a extração independente. Nunca excluir/substituir fonte ou projeto.
- Seguir fluxo CI, Gradle :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug :app:assembleRelease; testar duração de segmentos, ausência de lacunas relevantes e compatibilidade de codecs em aparelho. Não afirmar build sem execução.
- VersionName 0.1.196, versionCode 197, project schemaVersion 4, cinco APKs e assinatura preservados.

# v0.1.195 — CI161: import Compose height no diálogo de saída
- O workflow Gerar APK 161 falhou em `:app:compileDebugKotlin` e `:app:compileReleaseKotlin` com `Unresolved reference 'height'` em `ProjectDraftUi.kt` nas linhas 44 e 48 da v0.1.194.
- Acrescentado `import androidx.compose.foundation.layout.height`. Sem mudanças na disposição das ações Salvar/Descartar/Continuar, no fluxo de Concluir, na inserção de vídeos/imagens ou na serialização de projetos.
- Novo teste de contrato `tools/test_ci161_project_draft_height_import.py` para impedir ausência desse import com usos de `Modifier.height`; Gradle completo deve ser reexecutado no GitHub Actions.
- v0.1.195/versionCode 196; cinco APKs Release, assinatura, projeto schemaVersion 4, Central de Vozes e cache preservados. Narrador global e por projeto continuam planejados para versão posterior.

# v0.1.194 — Exportação concluída, diálogo de saída e inserção de mídias
- A tela "Vídeo salvo!" do ExportScreen usa Concluir para confirmar commit do projeto ativo e voltar à Home; exportação de MP4 e gravação de projeto são operações distintas. Não dispensar rascunho nem navegar se o commit falhar. AnimateImages mantém comportamento próprio de fechar o diálogo.
- Editor: modal de saída com Salvar/Descartar/Continuar horizontal, cada ação com ícone e toque mínimo apropriado; Salvar como cópia quando já existe original.
- Vídeo + abre importação (galeria SAF existente) e só modifica rascunho depois de escolher posição Início/Antes/Depois/Final. Admite múltiplos vídeos, valida projetos e IDs, não duplica clipes nem perde conteúdos antigos. Reutilizar deslocamento temporal de ImageClipPolicy para legendas, wordTimings, overlays e áudios sem clipId; clip-bound audio não recebe deslocamento duplo.
- Inserir imagem mantém 1–30 s e apresenta as mesmas quatro posições na horizontal; antes/depois indisponíveis sem clipe selecionado. Barra inferior finita com cartões 56 dp, ícones 48 dp, 4 dp de gap.
- Versão 0.1.194/versionCode 195, project schemaVersion 4, cinco APKs, backups, vozes e progresso preservados. Testes de contrato/PSI não substituem build Gradle e teste físico de timeline, especialmente em junções e cortes.

# v0.1.193 — Vozes IA compacta e retomada consentida
- A tela Vozes IA apresenta cada fala em uma única linha: ouvir/gerar, tom e voz. O toque na fala seleciona a prévia; toque prolongado abre as ações avançadas (refazer, inserir/trocar, sincronizar, restaurar WAV original, remover faixa). Ícones têm rótulos acessíveis. Não criar síntese ao tocar em tom/voz.
- Progresso global com WAVs compatíveis efetivamente existentes, botão Gerar pendentes, Inserir e acesso à Central. Detalhes de fila, cota, sincronização e personagens são recolhidos por padrão, mas disponíveis. Filtro não oculta as falas do lote global.
- `VoiceIaCompactPolicy.shouldRemind` avisa uma vez por abertura quando projeto já iniciou geração e ainda há falas sem WAV compatível. Não incomodar projetos novos nem quando todas prontas; sem geração automática. Fila pendente/revisão/STale exige revisar ou descartar conscientemente antes de novo lote; chamada incerta nunca recebe retry silencioso.
- Preservar associação e interpretação por personagem, escolhas individuais, fila recuperável, áudio e projetos anteriores, cinco APKs Release, schemaVersion 4 e validação no CI. Sem build Android local completo; checar UI em aparelhos pequenos após compilar.

# v0.1.192 — estilos por personagem, lista estável e ferramentas finitas
- `SubtitleSpeakerStyles` persiste templates visuais por speakerId e IDs de exceções individuais como campos JSON opcionais do `VideoProject`, mantendo schemaVersion 4. Materializa o estilo em SubtitleCue para prévia e exportação, sem duplicar renderizadores. Texto, ID, horários e wordTimings não são substituídos. Novas atribuições herdam estilo; exceções resistem a alterações posteriores; edição textual isolada não cria exceção; restaurar estilo remove exceção.
- Em Legendas, menu Mais > Estilos por personagem aplica aparência/animação/posição apenas nas falas selecionadas, com confirmação e Desfazer. Perfis persistem no rascunho; Salvar projeto confirma. Apagar personagem remove seu perfil de estilo.
- `SubtitleScreen` não usa a lista inteira como chave do efeito de rolagem. Seleção manual suspende acompanhamento e o fechamento do editor não move a lista. Seguir reprodução é explicitamente reativável.
- `VoiceIaSubtitleGate` exige legenda com texto, intervalo válido e dentro da duração do projeto antes de entrar em Vozes IA. A Central de Vozes e Narração não dependem de legendas e permanecem disponíveis.
- `EditorScreen` possui menu finito sem `Int.MAX_VALUE`. A preparação da playlist Media3 detecta mudança na duração e ordem de fotos. Os pulos apontados pelo usuário ainda requerem teste físico de player/arquivo original/exportado; não alegar correção completa sem confirmação.
- v0.1.192/versionCode 193: preservar cinco APKs, assinatura, schema 4, backup, rascunhos e funcionalidades anteriores. Rodar CI Gradle/JUnit, Android instrumentado e comparar MP4 de origem, prévia e exportado.

# v0.1.191 — CI157: correção do teste da identidade de prévia
- O workflow 157 compilou Kotlin principal e instrumentado, mas falhou com 1/614 testes unitários, `GeminiVoicePresentationTest.previewIdentityChangesWithAccountModelVoiceOrStyle`.
- `GeminiPreviewIdentity` ignora deliberadamente a API key na identidade de amostras: troca de credencial não altera áudio compatível. O teste agora exige igualdade para chaves diferentes e diferença para modelo, voz ou interpretação; algoritmo e WAV existentes não são modificados.
- v0.1.191/versionCode 192. Preservar Central de Vozes, 5 APKs por ABI, assinaturas, backups e schema de projeto 4. Validar novamente no CI; implementação do narrador global/por projeto permanece futura.

# v0.1.190 — Central de Vozes, catálogo local e prévias duráveis
- A Central de Vozes é acessível pela Home, Vozes IA e Narração; catálogo local é carregado sem rede por padrão. Atualização manual ou opt-in explícito e erros nunca apagam a última lista válida. Lista é pública e não armazena chave, URIs nem texto de projetos.
- `GeminiVoiceLibrary` persiste JSON schema próprio 1 em `filesDir`, sem alterar `VideoProject` schemaVersion 4. Escrita via arquivo temporário, limits 500 vozes e 1 MiB. Uma lista vazia ou falha de atualização não sobrescreve o catálogo.
- `GeminiVoicePreviewCache` usa `filesDir` com limite 50/100/250 MiB (100 padrão), LRU, tentativa de preservar favoritas primeiro, WAV validado e limpeza voluntária. Arquivos não expiram por idade; desinstalar/limpar dados ainda remove tudo. A prévia é específica ao modelo, voz, interpretação e frase fixa, não à chave.
- `GeminiPreviewIdentity.TEXT` é uma frase única com pontuação e pausa; TTS só é chamado se cache válido ausente, após confirmação de cota. Não gerar catálogo inteiro, não inserir prévias no vídeo. A leitura do catálogo nunca executa síntese.
- Tela Vozes IA mantém voz fixa no personagem e tom variável por fala; barra concentra Central/Tom/Gerar/Inserir. A recuperação de fila continua comparando ID, modelo, voz e estilo; não regenerar WAVs antigos silenciosamente.
- v0.1.190/versionCode 191; preservar cinco APKs CI, assinatura, arquivos de projeto e versionamento. Build Gradle, emulador e testes Gemini reais ainda são necessários.

# v0.1.189 — Interpretação Gemini por personagem, teste e revisão do lote
- Em Vozes IA, persistir `defaultStyle`, `speakerStyles` e `cueStyles` opcionais dentro de `VideoProject.voiceIaVoices` (JSON schemaVersion 4). Precedência da interpretação: fala > personagem válido > geral > legado. Somente rascunhos confirmados com Salvar projeto são duráveis.
- Seleção por personagem não chama IA; o teste curto explícito usa frase fixa e **confirmação de consumo de cota Gemini**. Armazenar WAV temporário em cache, não adicionar à timeline e excluir ao abandonar a tela.
- Revisão local apresenta estados WAV pronto, pendente, sem voz, desatualizado, sincronização e chamada incerta. Geração filtrada não altera legendas, personagens nem outros áudios; mantém botão de confirmação antes da chamada.
- Uma fila retomada é reconciliada com voz, modelo e interpretação efetivos antes de enviar qualquer requisição. Incompatibilidade marca STALE, não tenta novamente nem remove WAV. Reutilização de WAV usa `VoiceIaPolicy.matches` (fingerprint, voz, modelo e estilo).
- Ao excluir um personagem, remover sua interpretação e voz; exceções de legenda permanecem até edição do usuário. Aplicar voz geral não apaga estilos e vice-versa.
- v0.1.189/versionCode 190: manter cinco APKs Release, CI, assinatura, segredos, histórico e backups; sem alterar schemaVersion 4. Build Gradle e testes Android físicos ainda requeridos.

# v0.1.188 — Voz Gemini por personagem, lista e estilos de legendas
- Aproveitar `SubtitleCue.speakerId`/`subtitleSpeakers` do projeto para associar voz Gemini a cada personagem, sem identificação automática. `VideoProject.voiceIaVoices` é campo JSON opcional do schemaVersion 4: voz geral, por personagem e por legenda, com ID estável e precedência fala > personagem > geral > legado. Persistência ocorre no rascunho, que só é confirmado pelo fluxo Salvar do editor.
- Aplicar uma voz por personagem a todas as falas já associadas, sem chamar API na escolha e sem sobrescrever exceções individuais. Permitir remover escolha e voltar à herança. Filtro/busca só afetam lista; timeline, fila e geração continuam completas.
- A tela Vozes IA usa cartões menores, ícones com acessibilidade e prévia compacta expansível. Não ocultar função de geração/consentimento nem estado da fila.
- `VoiceIaQueuePolicy.reconcileSelections` torna itens antigos STALE após troca de voz; nunca retomar automaticamente com voz antiga. WAVs anteriores ficam intactos e `VoiceIaPolicy.matches` precisa bater voz/modelo/estilo/fingerprint.
- Legendas automáticas permitem Clássica SRT ou Karaokê IA antes de aplicar. Estilo clássico imita padrão do SRT e preserva texto, horários e `wordTimings`, sem inventar tempos inexistentes.
- v0.1.188/versionCode 189; cinco APKs Release, CI, assinatura, backups, schemaVersion 4 e todas as funções anteriores preservadas. Gradle e Android físico pendentes.

# v0.1.187 — Correção CI154: compilação AndroidTest
- O workflow 154 falhou em `:app:compileDebugAndroidTestKotlin`, referência não resolvida a `androidx.compose.ui.test.assertDoesNotExist` no `HomeAboutPreviewAndroidTest.kt`. Remover o import inválido; `onNodeWithText(...).assertDoesNotExist()` é método do objeto de interação. Manter os dois testes e as verificações de interface, sem desativar AndroidTest.
- Contrato de regressão estático para imports de asserção não importáveis em AndroidTest; não substituir compilação Gradle por validação estrutural.
- Versão 0.1.187/versionCode 188; preservar cinco APKs Release, assinatura, projeto schemaVersion=4, salvamento, Sobre e atualizador GitHub. Compilação Android e teste físico continuam pendentes até o CI.

# v0.1.186 — Sobre, atualizações seguras e saída do editor
- Atualizações são acessadas apenas em Sobre > Verificar atualizações; eliminar a entrada de Configurações e os botões Ver novidades / Testar visual da Home em Sobre, mantendo o histórico de notas visível.
- Repositório GitHub de origem vem exclusivamente de `BuildConfig.GITHUB_RELEASE_REPOSITORY`, preenchido pelo GitHub Actions. Ignorar preferências manuais antigas para não consultar fonte incorreta. Se build não indicar origem, explicar indisponibilidade; nunca inventar um repositório ou chave de API.
- Consultar Releases públicas mais recentes sem truncamento indevido: `per_page=20`, limite de leitura de 8 milhões de caracteres, erro específico para resposta excessiva. Nunca expor corpo HTTP, URL privada ou tokens em erro.
- Nenhum download nem instalação automáticos. APK universal somente quando Release fornece SHA-256 válido, tamanho seguro, `packageName`, versão superior, e instalador com confirmação Android. Não desinstalar o app e não prometer instalação sobre APK com assinatura diferente.
- Diálogo Salvar projeto compacto, com ações Salvar/Descartar/Continuar e opção Salvar cópia para projeto existente. Preservar `EditorProjectViewModel`, recuperação de rascunhos, arquivos de mídia e schemaVersion=4.
- v0.1.186/versionCode 187, cinco APKs Release, metadados sincronizados. Testes físicos de UI, atualização por GitHub e Gradle ainda necessários.

- Mostrar estado do modelo Vosk, limite/duração e ações de transcrição na tela principal. Detalhes sobre processamento, cache e diarização ficam em `SubtitleHelpButton` sob toque, sem remover instruções essenciais.
- Confirmação de envio Gemini deve exibir SEMPRE que somente áudio é enviado ao Google e que a chamada pode consumir cota/cobrança. `GeminiUsageHint` permanece acessível por expansão sob demanda, sem segunda chamada nem prometer saldo oficial.
- `SubtitleSpeakerPicker` usa diálogo proporcional ao conteúdo. Nunca atribuir personagem por imagem/nome presumido: somente ação manual. A revisão Gemini continua opcional e sem aplicar cores automaticamente.
- Manter `schemaVersion=4`, editor/ráscunhos, backups, Vosk offline, cinco APKs e `versionCode=186`; CI e teste real da interface ainda necessários.

# v0.1.184 — Legendas compactas, filtros visuais e navegação
- `SubtitlePositionPreview` reúne título Linha do tempo, ajuda, controles do player, alternância seguir e ampliar em uma única barra; dropdown Zoom ao lado do progresso, sem esconder controle de navegação. `followPlayback` não altera seleção manual nem texto/tempo. Toque físico na lista suspende seguir sem consumir gestos; usuário pode reativar pelo ícone.
- `SubtitleCompactTimeline` recebe todos os cues ordenados mesmo sob filtro de personagem/busca. Cues não pertencentes ao filtro continuam visíveis atenuados, e tocar nelas limpa filtro e busca; a lista é que permanece filtrada. Nunca exportar somente o subconjunto filtrado.
- Ações principais compactas: Salvar, Desfazer, Buscar e menu Mais com Importar, Exportar, Editar todas e Apagar todas (confirmar). Filtro permite Gerenciar personagens. Offline/Gemini navegam pela mesma tela de automação anterior, sem nova cobrança. Prévia compacta limitada a 190 dp.
- Preservar `schemaVersion=4`, todos os personagens e rascunhos, Vosk/Gemini, cinco APKs Release, `versionCode=185`. Validar navegação e overflow visual em aparelhos; testes locais não equivalem a build Android.

# v0.1.183 — Diarização Gemini com revisão explícita
- A transcrição Gemini online pode solicitar `diarization_mode: speaker` junto com `timestamp_granularities: [word]`, dentro de `transcription_config.mode`, na MESMA chamada confirmada pelo usuário. O modo offline Vosk não inventa locutores. A API pode cobrar e errar a atribuição, sobretudo com 3+ vozes.
- Anotações `word_info.speaker` são opcionais; apenas `spk_1` a `spk_8` geram rótulos provisórios, com namespace aleatório POR TRANSCRIÇÃO. Nunca usar `Voz 1` de sessões diferentes como identidade comum. Se faltar marcação, não inventar nomes ou horários; separar cue na troca de voz.
- Antes de aplicar, usuário deve poder criar novo personagem com nome revisável, vincular a existente ou ignorar a sugestão. Confirmar aplicação de legendas e vínculos em uma única alteração de rascunho. Sem segunda chamada Gemini para os nomes, sem aplicar cores automaticamente, sem enviar vídeo ou áudio no offline.
- Preservar checkpoint Gemini, `schemaVersion=4`, versionCode 184, 5 APKs Release e projetos legados. CI/Android físico ainda pendentes.

# v0.1.182 — Personagens manuais e legendas legíveis
- `SubtitleSpeaker` usa ID estável, nome e cor por projeto; `SubtitleCue.speakerId` opcional. Campos opcionais em JSON com `schemaVersion=4`. Arquivos antigos continuam sem personagens; nenhum nome/voz é inferido automaticamente.
- Na tela Legendas, há prévia compacta (ampliável), zoom 1×/2×/4× sobre janelas virtuais, identidade visual por personagem, filtro incluindo Sem personagem, seleção manual independente da legenda em reprodução e acompanhamento opcional da lista.
- Atribuir personagem não altera automaticamente a cor do texto exportado. Aplicar cores dos personagens requer confirmação e modifica somente a cor das legendas atribuídas, sem mudar texto, ID, intervalo, posição ou arquivo original.
- Remover personagem preserva legendas e limpa seus vínculos. A edição continua em rascunho até Salvar conforme v0.1.179. Preservar Vosk, Gemini, 5 APKs e `versionCode 183`. Testar Compose, Media3 e exportação no aparelho antes de afirmar fidelidade.

# v0.1.181 — Vídeo sempre disponível nas Legendas
- `SubtitlePositionPreview` não pode depender de `selected != null`: mostrar vídeo e fotos desde a primeira entrada, com Play/Pause e cursor visível mesmo em projeto sem legendas.
- `SubtitleCompactTimeline` mantém as janelas virtuais de 10 s, com faixa de vídeo/foto acima da faixa de legendas; thumbnails em IO, sem ler todo o vídeo de uma vez.
- `Nova` usa o instante atual do cursor, não o final da legenda selecionada; seleção de legenda posiciona o player em seu início; a prévia não grava o projeto ao mover o cursor.
- Preservar `schemaVersion=4`, sessão temporária v0.1.179 e salvamento explícito, 5 APKs Release, versionCode 182. Executar Gradle/Android no CI antes de declarar o APK funcional.

# v0.1.180 — Instalação de modelos Vosk com validação integral
- `VoskArchiveInstaller.extract` aceita ZIP oficial PT-0.3, um wrapper externo ou arquivos do modelo na raiz, valida segurança de caminhos, duplicações, tamanho, limite de entradas e CRC antes de promover o conteúdo.
- `VoskArchiveInstaller.installValidated` nunca substitui modelo válido; mantém rollback da pasta incompleta e recuperação de instalação interrompida. Nunca extrair direto sobre modelo existente.
- Mensagens na UI derivadas de códigos controlados de `VoskInstallFeedback`, sem exibir caminhos/URIs privados. Diagnóstico Vosk opt-in grava categoria segura.
- Preservar download voluntário, reconhecimento estritamente local, `schemaVersion=4`, rascunhos, backups, cinco APKs Release e versionCode sequencial 181. Não alegar teste físico sem Android.

# v0.1.179 — Edição só se torna projeto após consentimento
- `EditorProjectViewModel.stage` não pode chamar o ProjectStore. Salvar/Salvar cópia chamam `commit`/`commitCopy`, e Descartar retorna à versão anterior no armazenamento, sem apagar arquivos originais. Sempre confirmar saída com alterações, inclusive botão Voltar do Android.
- `ProjectDraftRecoveryStore` usa AtomicFile/sha256 no armazenamento privado; rascunhos nunca entram no catálogo nem em `project_backups`, devem validar o baseline salvo e pedir recuperação explicitamente. Operações assíncronas canceladas não podem recriar rascunho após descarte.
- `ProjectBackupLifecycle` não deve capturar uma edição não confirmada. Backups históricos só de projetos salvos; limpar órfãos apenas sob confirmação, exclusivamente na pasta privada gerada e sem excluir mídias ou cópias externas.
- Versão 0.1.179, versionCode 180, `schemaVersion=4`, cinco APKs Release, metadados sincronizados. Sem build real confirmado até CI.

# v0.1.178 — Recuperação segura de fontes locais
- Novo fluxo `media_repair` no editor: localizar arquivos com acesso perdido por `OpenDocument`, verificar tipo, origem, duração necessária para trim e concessão persistente SAF (ou cópia privada no caso de imagem). Rejeitar picks atrasados; nunca inventar duração, substituir arquivos sem consentimento ou tratar URI inacessível como mídia apagada.
- `ProjectMediaRelink` troca apenas `uri` do item correto por ID e URI original; preservar IDs, trims, sourceStartMs, volume, PiPs, áudio, legendas e schemaVersion 4. Não modificar projeto antes de validar a nova mídia e concluir o salvamento atômico via `ProjectStore`.
- 0.1.178/versionCode 179, cinco APKs Release, Meta/Gemini/Flow e mídia original preservados; Gradle/Android real pendente, não afirmar build aprovado sem CI.

# CI147 / v0.1.177 — Teste compatível com a escala PiP atual
- `OverlayEditorLogic.MIN_SCALE=0.05f` e `MAX_SCALE=1.50f`: `parsePercentage` deve aceitar de 5% a 150%, inclusive 91%, 100% e 150%. Testes legados não podem exigir `91` como inválido; `151`, `0` e strings inválidas continuam rejeitados.
- Workflow 147 compilou Debug e Release, mas parou em `:app:testDebugUnitTest` após 553 testes aprovados e 1 falha de expectativa desatualizada. Manter regressão JUnit atualizada; não modificar o algoritmo do PiP para satisfazer o teste obsoleto.
- Preservar `schemaVersion=4`, cinco APKs Release, Lint, metadados, histórico, imagens/recortes e integrações. Validar novo CI antes de declarar APK funcional.

# Regras de manutenção do ALStudio
- Atualizar sequencialmente `versionName`, `versionCode`, README, RELEASE_NOTES e nomes do APK em workflow.
- Entregar cinco APKs Release diretamente em Release Assets no formato `ALStudio-vX.Y.Z-{arm32,arm64,x86,x86_64,universal}.apk`; nunca publicar APK duplicado como Actions Artifact.
- Entregas de código-fonte podem ser ZIP, mas a saída de instalação não pode ser ZIP.
- Sem autenticação, publicidade ou serviço de nuvem para edição. Reconhecimento de fala por IA local é opcional e requer download voluntário do modelo; nunca transmite áudio do usuário.
- Não declarar recurso pronto sem implementação e teste. Dissolvência real continua pendente; fade para preto/branco precisa de compilação e teste em aparelho.
- Nunca adicionar chaves, tokens ou keystores ao repositório.

- PiP: manter aspecto original ao carregar logotipos, sem crop, controles Começa em/Termina em e nove atalhos de posição, agora com quatro controles quadrados compactos em uma linha e painel inferior ModalBottomSheet por cima dos controles (nunca no centro ou expandindo a página).
- PiP: manter lista de até quatro camadas e reposicionamento automático por espaço e intervalo de tempo; evitar alterações silenciosas se não couber.
- PiP: manter biblioteca por imagens/vídeos e pastas, alternativa SAF, controle de áudio de vídeo separado e opção silenciosa persistida.
- Confirmar fidelidade entre visualização e exportação no aparelho físico antes de afirmar funcionamento completo.

- PiP v0.1.10: Bottom Sheet sem alça superior, 4 ferramentas na mesma linha, edição direta dos horários, PiPs sequenciais (começar depois do último) e diálogo quando acabar o vídeo.
- PiP v0.1.10: colisões detectadas por região e período; permitir sobrepor somente mediante aprovação explícita do usuário para o par afetado, persistindo `overlapWith` no JSON, preservando auto-reposicionamento como alternativa.

- v0.1.11: tela Cortar e unir com preview do vídeo, miniaturas locais, RangeSlider duplo, cursor de reprodução, marcação início/fim, aplicação explícita, opção desfazer, divisão, reordenar e excluir.
- v0.1.11: entrada de tempo compartilhada `NumericTime` usa dígitos em décimos da direita para esquerda; máscara sem separadores no valor, validação do intervalo antes de salvar; reutilizar nos horários da tela PiP.

- v0.1.12: Cortar e unir deve manter miniaturas tocáveis abaixo do player, sem RangeSlider sobre elas; campo Tempo `autoApply` move o cursor imediatamente após entrada válida e os campos início/fim continuam locais até Aplicar corte.
- v0.1.12: botões Dividir, Desfazer, Antes, Depois e Excluir em uma única linha; marque fim deve explicar quando o cursor não produz intervalo mínimo, e Desfazer cobre a última alteração de lista de clipes.

- v0.1.13: reproduzir indefinidamente na prévia de corte (REPEAT_MODE_ONE) e editor (REPEAT_MODE_ALL), até pausar.
- v0.1.13: seletor 0,25×–2× só afeta prévia; sincronizar PiPs com velocidade do editor. Nunca afetar o MP4 exportado sem escolha separada do usuário.
- v0.1.13: mini tutorial textual abaixo dos botões Cortar/Dividir/Desfazer/Mover/Excluir, preservando organização compacta e suporte a temas.

- v0.1.14: mesma geometria e barras retangulares nas faixas Vídeo/PiP/Áudio/Legenda; toque em clipe abre Bottom Sheet com volume individual, duplicar, cortar, mover e excluir com confirmação.
- v0.1.14: schemaVersion 4, legendas manuais e SRT por tempo absoluto, fades por par de IDs, faixas de áudio extras, extrair M4A/AAC com SAF, sem inventar suporte a MP3/WAV ou dissolvência.
- Conservar compatibilidade de projetos legados, controle de volume na prévia/exportação, 4 PiPs e progressão sequencial.

- v0.1.15: a API `ModalBottomSheet`/`rememberModalBottomSheetState` exige opt-in Kotlin Material3 nos respectivos composables; preservar o opt-in AndroidX do Media3 separadamente. Capturar `maxWidth` diretamente no `BoxWithConstraints` antes de entrar em `Row` aninhado. Não confundir análise sintática com build Android.

- v0.1.16: manter `splits.abi` nas quatro ABIs e `isUniversalApk=true`, todas com o mesmo versionCode para downloads externos (não configura multi-APK Play Store). Empacotar somente metadados Release via `tools/package_apks.py`; abortar CI se não houver exatamente cinco saídas válidas.
- v0.1.16: não adicionar gatilho `push.tags: v*` ao workflow de Releases automáticas; criação de tag pelo `gh release create` provoca segundo build. Não adicionar `actions/upload-artifact` com cópia dos APKs já publicados.
- v0.1.16: chamadas `UnstableApi` da Media3 devem permanecer isoladas em função Kotlin anotada com `androidx.annotation.OptIn`, não dentro de lambdas `AndroidView` de Compose; validar lint no CI.

- v0.1.23: manter `AudioTrack.sourceStartMs` (entrada no arquivo) distinto de `startMs` (posição no projeto); `durationMs` é a duração do trecho após o recorte. Projetos antigos assumem início de fonte 0 ms.
- Ajustes de faixa precisam refletir na prévia do editor e no `ExportEngine`, sem modificar arquivos originais. Não afirmar teste de áudio real sem Android.

- v0.1.24: edição visual de áudio deve modificar campos `sourceStartMs`, `startMs`, `durationMs` apenas por ações explícitas; alças de trim no editor de Áudio são rascunho até Salvar corte, enquanto o arrasto da timeline principal grava a posição ao soltar.
- Gestos não podem mover/clipe para fora do projeto ou da mídia de origem, nem produzir trecho <250 ms. A faixa de música legada continua abrindo a tela Áudio, sem fingir recorte suportado.

- v0.1.25: legendas usam posição normalizada em x/y, com âncora horizontal central e vertical inferior igual ao exportador. Não restaurar offsets fixos em dp; verificar formatos de vídeo distintos antes de afirmar fidelidade completa.
- O arrasto da legenda só persiste no projeto ao soltar; a miniatura é recurso local opcional. Passos de ajuste fino do cursor mantêm limites [0,duração].

- v0.1.26: edição de legendas mantém IDs e intervalos absolutos; cada bloco da timeline deve selecionar o texto correto. Gestos modificam só `startMs`/`endMs`, salvando ao soltar, sem alterar o arquivo SRT ou reescrever propriedades visuais. Não bloquear legendas legadas curtas; manter campos numéricos de tempo como alternativa.
- v0.1.27: `SubtitleCue.backgroundColor` e `bold` devem manter defaults compatíveis com projetos legados; estilos são aplicados à prévia e à exportação, com cor ARGB. Fundo transparente não recebe BackgroundColorSpan. Copiar aparência para todas nunca modifica IDs, texto, início/fim ou posição X/Y. Não aumentar schemaVersion sem necessidade de migração.

- v0.1.28: guardar apenas IDs de famílias de fontes locais (`sans`, `serif`, `mono`) em `SubtitleCue` e normalizar desconhecidas para `sans`; contorno limitado a 0–4 dp (0 = desabilitado). Projetos antigos assumem fonte sans-serif e nenhum contorno. Não mexer na posição ou tempos ao aplicar estilos e não alterar schemaVersion 4. Conferir fidelidade de fontes/contornos e alinhamento multilinha no MP4 real antes de declarar equivalência completa.

- v0.1.29: `SubtitleCue.shadowOffsetDp` (0–6), `shadowColor` (preto/branco), `lineSpacingPercent` (100–160) e `textAlignment` (`left`/`center`/`right`) são atributos opcionais por legenda; defaults legado 0, preto, 100, centro. Contorno/fonte e schemaVersion 4 preservados.
- Sombra implementada como cópia de texto deslocada, sem blur; espaçamento e alinhamento afetam linhas dentro do bloco, não posição X/Y. Conferir Compose versus Media3 no Android antes de afirmar fidelidade visual total.

- v0.1.30: no Compose, o parâmetro `Stroke.join` usa `androidx.compose.ui.graphics.StrokeJoin`; `PathJoin` não existe nesta API. Não reintroduzir o import ou uso antigo. O workflow 26 falhou em Debug/Release por esse motivo. Atualizar sempre Gradle, workflow, `tools/package_apks.py`, validador e docs ao avançar de versão.

- v0.1.31: o cartão Salvar no editor chama a persistência de projeto antes de voltar à Home, e a barra inferior é rolável circularmente nos dois sentidos. Não confundir salvar projeto com exportar MP4.
- v0.1.31: na tela Cortar e unir, o novo Salvar permanece após Excluir em faixa horizontal; deve validar e aplicar o corte pendente antes de voltar à Home, mantendo o usuário na tela se o intervalo for inválido.

- v0.1.32: ao dividir, criar parte esquerda e direita na ordem original, selecionar a direita e posicionar o cursor na fronteira usando horário de origem. Persistir IDs/horários opcionais do último corte sem mudar `schemaVersion=4`.
- v0.1.32: faixa LazyRow mostra miniatura de cada parte visível (carregamento sob demanda), duração e seleção; rolar automaticamente para o trecho escolhido. Desfazer e excluir devem manter marcador consistente, sem afetar arquivos originais nem transições de clipes vizinhos.

- v0.1.33: Legendas tem uma única timeline horizontal virtualizada e lista LazyColumn compacta. Não reintroduzir uma pista completa por legenda nem duplicar lista. Prévia Media3 fica acima da lista, não acompanha rolagem; apenas o editor da legenda ativa pode expandir.
- v0.1.33: edição avançada inicia recolhida; preservar campos numéricos de tempo, gestos para ajustar intervalo, arrasto x/y, presets/fonte/contorno/sombra e `schemaVersion=4`. Ao escolher uma legenda, reproduzir prévia a partir do início; prévia não altera exportação. Validar alinhamento UI/export em aparelho.

- v0.1.34: filtro textual de legendas deve ser insensível a acentos/maiúsculas, manter a numeração original e não alterar projeto enquanto se busca. Navegação cronológica anterior/próxima não deve fazer loop entre extremos; a prévia deve buscar o início da legenda ativa.
- v0.1.34: exclusão requer confirmação explícita e não pode remover o arquivo de vídeo. Criar legenda apenas se houver duração positiva, com horários dentro de [0, duração]. SRT maior que 250 mil caracteres deve falhar visivelmente, sem importar conteúdo truncado. Manter `schemaVersion=4`.

- v0.1.35: toda prévia de vídeo deve preservar a proporção do arquivo e, em projetos mistos, acompanhar o clipe ativo. Prévia inline usa altura responsiva limitada pela tela, preservando lista/controles abaixo.
- v0.1.35: legenda na prévia adapta tamanho apenas quando a maior palavra não cabe na largura do vídeo; não modificar `SubtitleCue.sizeSp`, posição, tempos, SRT ou exportador de forma implícita. Confirmar alinhamento visual e MP4 com teste físico antes de declarar fidelidade total.

- v0.1.36: `searchQuery` deve ser declarado antes de `rememberLauncherForActivityResult` na tela `SubtitleScreen`, pois o callback de SRT limpa a pesquisa; o workflow 31 falhou em Debug/Release quando a variável estava declarada depois. Preservar teste estrutural de ordem no validador, mas sempre confirmar build Android no CI.

- v0.1.37: `SubtitleCue.sizeSp` padrão de novas legendas = 12; ao ler projeto anterior sem `sizeSp`, assumir 22. `animation` e `animationSpeed` opcionais com defaults sem efeito / 1.0. Não elevar schemaVersion=4.
- v0.1.37: editor modal usa rascunho; Cancelar não persiste edições. Aplicar a todas sempre confirma e copia somente aparência, posição e/ou animação conforme seleção; IDs, texto e tempo ficam intactos. Preview e Media3 usam o mesmo SubtitleAnimations.frame, mas fidelidade de renderização física depende de teste Android.

- v0.1.38: Salvar em Legendas persiste projeto editável e volta à Home; preservar Nova/SRT e busca na mesma área. Efeitos devem ficar em LazyRow circular sem duplicar dados persistidos.
- v0.1.38: Áudio mantém volumes legados acessíveis por expansão e faixas adicionais acessíveis sem expandir, com volume individual opcional; remover faixa precisa de confirmação e não apaga arquivo original. Projetos antigos continuam sem migração (`schemaVersion=4`).

- v0.1.39: `EditedMediaItem.Builder.setDurationUs` para vídeo/áudio NÃO deve receber a duração do recorte. Para `Transformer` com duração intrínseca, deixe Media3 ler o arquivo original. Mantenha clipping explícito e valide acesso às mídias e os limites dos cortes.
- v0.1.39: prévia de Exportar desenha legendas/PiPs/fades salvos, mas a exportação real precisa ser testada em aparelho com áudio e vídeo. Apresentar código/causa original em erros de AssetLoader, não afirmar que foi resolvido sem novo teste.

- v0.1.40: `TextOverlay.getBitmap` não aceita texto vazio, pois gera StaticLayout de largura zero. `TimedSubtitleOverlay.getText` deve sempre fornecer placeholder NBSP transparente nos intervalos sem legenda ou na primeira amostra do typewriter, e `getOverlaySettings` precisa usar alpha 0 nessas condições. Guardar texto/tempos/SRT originais sem alterações; testar exportação física antes de declarar resolução definitiva.

- v0.1.41: diagnóstico desativado por padrão; registros locais de tela/toque aproximado (5%) e erros categorizados, sem texto/URI/nome de mídia/projeto/tokens. Histórico rotativo ≤512 KiB, apagável; compartilhamento apenas iniciado pelo usuário. Não gravar teclas ou capturar tela e não adicionar upload automático.
- v0.1.41: usar FileProvider limitado ao cache de diagnósticos, respeitar callbacks de erros Media3/transformer e manter compatibilidade de projetos (`schemaVersion=4`). Confirmar taps, crashes, exportação e permissões no aparelho após compilar.

- v0.1.42: legenda na exportação deve fazer StaticLayout no máximo 90% da largura REAL do quadro, com fonte escalada pela largura e quebra automática. Não regressar ao TextOverlay padrão de largura baseada em linha única. Teste em MP4 físico pendente.
- v0.1.42: mostrar confirmação de sucesso em tela cheia SOMENTE depois da gravação concluída no MediaStore. Deve oferecer abrir, compartilhar, fechar e voltar ao editor; não exibir sucesso se falhar.

- v0.1.43: antes da confirmação em tela cheia da exportação, declarar `savedName` e `savedVideo: Uri?` como estado de `ExportScreen` ANTES de callbacks `onSuccess` do Media3. CI workflow 37 falhou por referências não resolvidas; regressão estrutural no validador não substitui compilação real.

- v0.1.44: todas as importações visuais (novo projeto, adicionar clipes, PiP e vídeo para extração de áudio) passam pela galeria interna MediaStore. Usar SAF como alternativa, respeitar acesso parcial Android 14+, não supor URI MediaStore persistente após revogação. A importação múltipla de clipes preserva ordem e não copia arquivos originais; manter schemaVersion 4.

- v0.1.45: ao começar a exportar, abrir uma tela cheia bloqueada contra retorno acidental, com percentual Media3 apenas quando `PROGRESS_STATE_AVAILABLE`, cronômetro e confirmação de cancelamento.
- v0.1.45: após `Transformer.onCompleted`, mostrar etapa de cópia MediaStore indeterminada, não mostrar conclusão antes do sucesso efetivo. Cancelamento desativado durante a cópia; não alegar exportação em segundo plano ou ETA precisa.

- v0.1.46: transições são rascunho até o botão inferior Aplicar; atualizar apenas a junção escolhida ou todas as junções adjacentes se solicitado. O botão retorna ao editor após atualizar o projeto; voltar sem aplicar não grava mudanças.
- v0.1.46: modos adicionais Flash branco/preto, Fade azul/dourado, Preto e branco e Sépia atuam por matriz RgbMatrix em cada quadro, sem crossfade ou sobreposição entre clipes. `TransitionEffects` é lógica pura compartilhada com a prévia de quadros. Preservar fades legados e `schemaVersion=4`, validar MP4 real antes de afirmar identidade visual completa.

- v0.1.47: LaunchedEffect da galeria nunca transforma CancellationException / LeftCompositionCancellationException em erro. Cancelamento é propagado, indicadores não são atualizados por consultas abandonadas, e erros reais oferecem retry/SAF sem exibir caminhos. O diagnóstico de permissionamento em player do projeto é independente.

- v0.1.48: marca d'água em texto é propriedade opcional `VideoProject.textWatermark`, não legenda comum. Manter projeto JSON schemaVersion 4, presets de 9 posições, transparência e texto até 80 caracteres; remover marca não exclui legendas.
- Prévia do editor e de Exportar deve renderizar marca independentemente das legendas. Media3 deve adicionar `TimedSubtitleOverlay` exclusivo da marca em cada clipe, além do overlay de legendas existente. Validar MP4 real em aparelhos com orientação vertical/horizontal.
- Não anunciar legendas automáticas sem transcrição real: backend local deve ser opcional com download de modelo, limites de memória e revisão de SRT antes de aplicar; nenhuma API externa ou envio de áudio sem consentimento explícito.

- v0.1.49: voz automática precisa ser transcrita de verdade do áudio existente, respeitando cortes por clipe e 16 kHz mono PCM. Vosk opt-in; download HTTPS oficial e ZIP validado; nunca enviar áudio à nuvem. Permitir revisar e corrigir antes de gravar. Limite inicial de 10 minutos; não afirmar transcrição física validada sem APK em celular.
- v0.1.49: projeto deve solicitar confirmação antes de excluir e não apagar mídias originais; miniaturas são extraídas sob demanda pelo MediaMetadataRetriever na thread IO e devem falhar silenciosamente caso a permissão tenha sido revogada.
- v0.1.49: transições de zoom/pan devem ser realmente exportadas via MatrixTransformation, com identidade fora das janelas; não rotular como crossfade (não suportado pela versão atual Media3).

- v0.1.50: preservar módulo Animar Imagens totalmente offline, padrão 9:16/720p/30 FPS/5 s, seleção e reordenação, prévia, exportação H.264 e integração opcional na timeline. Limite 80 imagens; nenhum download nem modelos externos; paralaxe 2.5D não implementada. Conferir Media3 e desempenho em aparelho antes de alegar validação física. Atualizar versionCode e metadados sequencialmente.

- v0.1.51: nenhum `progress!!` em callbacks Compose, usar percentual local imutável limitado [0,1] ou indicador indeterminado. Regressão para `NullPointerException` de `LinearProgressIndicator`.
- v0.1.51: tela Animar Imagens mantém proporção com prévia compacta 238 dp, ordenação durante arrasto na alça e rolagem de borda, setas e remoção. Ajustes/Animar em mesma linha, mensagens de exportação com nome ALStudio.

- v0.1.52: Animar Imagens mantém rascunho local de URIs (MediaStore/SAF) e `ImageAnimationOptions`, sem alterar o schemaVersion 4 de projetos de vídeo. Não converter fotos em clipes MP4 fictícios; renderizar primeiro e depois usar a timeline existente para áudio/legendas/PiP/cortes.
- v0.1.52: usar `VideoSavedDialog` compartilhado somente após MediaStore concluir, botão Salvar no topo e confirmação ao sair com alterações não gravadas. Nunca bloquear Voltar após sucesso; durante gravação final impedir cancelamento sem explicação. O rascunho não garante acesso a mídias se a permissão Android tiver sido revogada.

- v0.1.53: `MainActivity.kt` coordena o aplicativo; telas extraídas por funcionalidade ficam em arquivos próprios no pacote `alsistemas.alstudio`. Não voltar a concentrar telas nesse arquivo. `EditorWorkspaceState` é estado transitório, não substitui `ProjectStore` nem garante recuperação após encerramento do processo.
- v0.1.53: ExportEngine e ImageAnimationEngine devem salvar MP4 por `GalleryVideoSaver`; nunca confirmar sucesso antes do MediaStore finalizar. Em erro, remover URI parcial; gravação ocorre fora da thread de interface.
- v0.1.53: `ProjectStore` exige JSON legível ou backup válido antes de salvar/excluir; impedir substituição silenciosa por `[]` ao ler dados corrompidos. Preservar `schemaVersion=4`, projetos legados e histórico. Gradle/Android e testes em aparelho continuam obrigatórios antes de declarar versão validada.

- v0.1.54: `EditorWorkspaceState` deve ser criado com `rememberSaveable` e saver de identificadores pequenos. `activeProjectId` também é saveable; o projeto vem do `ProjectStore`, nunca do Bundle. Não incluir JSON, bitmaps, gravações, tarefas de exportação ou chaves no saved state.
- v0.1.54: navegação/Voltar centralizada em `EditorNavigation`. Ao recuperar estado, verificar existência de clipe/áudio/legenda/PiP e limites de tempo. Falta de projeto volta para Home, evitando telas vazias. Morte de processo sem savedInstanceState, tarefas de exportação e estados internos de ferramentas não têm retomada garantida; não alegar isso.

- v0.1.55: preservar a extração `ProjectController`/`ProjectRepository`, `OverlayOperations` e `MediaImportRules`/`MediaImportController`. A UI deve confirmar mudanças de projeto apenas após `ProjectStore.save/delete` concluídos; não permitir que falha de cadastro substitua projetos em memória.
- v0.1.55: edição de PiP continua limitada a quatro camadas; inserção em tempo sobreposto exige confirmação e colisões precisam manter os pares aprovados por ID. O seletor SAF mantém a tentativa de persistir permissão de leitura, sem presumir concessões da galeria.
- v0.1.55: `MediaImportRules` não deve inventar dados de fontes inválidas; o helper legado `mediaDuration` ainda possui fallback de 1000 ms e merece auditoria específica antes de alegar validade de mídia. `schemaVersion=4` permanece igual. Teste completo Android/CI e validação física são pendentes.

- v0.1.56: exportação de vídeo solicita 8 Mb/s em 720p e 18 Mb/s em 1080p via DefaultEncoderFactory e VideoEncoderSettings; áudio AAC 192 kb/s. Manter fallback do Media3; hardware pode ignorar parâmetros. Registrar bitrate efetivo sem URIs no log e não alegar resultado 1080p/18Mb sem teste real.
- v0.1.56: Animar Imagens prepara arquivos PNG temporários sem perdas para evitar JPEG intermediário; manter checagem de espaço livre, limpeza de arquivos de trabalho e rascunho legado. O padrão do editor para instalação nova é 1080p, preservando escolha já salva.

- v0.1.56: verificar espaço projetado para 2 arquivos MP4 mais reserva de 96 MiB antes de exportar e durante o preparo de PNG; não afirmar que essa estimativa garante conclusão.

- v0.1.57: índices de junção são zero-based; com 2 clipes existe 1 junção, índice 0. Ao remover clipes sem trocar ID do projeto, revalidar seleções em `EditorWorkspaceState` e usar `TransitionBoundaryPolicy` antes de acessar `p.clips[index + 1]`. O teste do workflow 50 esperava incorretamente índice 1.
- v0.1.57: metadados de vídeo da galeria/SAF são obtidos fora da thread UI; só aplicar o lote se o projeto ativo ainda for o original, sem sobrescrever outro projeto. Durações não verificáveis são rejeitadas na importação; manter fallback legado fora desse fluxo por compatibilidade.

- v0.1.58: `MainActivity` usa `rememberCoroutineScope`, `importScope.launch`, `withContext(Dispatchers.IO)` e captura `CancellationException` que deve ser sempre relançada; verificar imports correspondentes antes de submeter o workflow, além da compilação Android real. CI 51 falhou por importações ausentes, não por incompatibilidade do Media3.

- v0.1.59: `MediaImportTasks` deve consultar durações e nomes de vídeos/áudio/PiP apenas em dispatcher de IO. Atualizações do `VideoProject` e de estado Compose devem ocorrer no dispatcher principal.
- v0.1.59: não iniciar importações simultâneas; descartar resultados atrasados ao mudar projeto, tela ou ferramenta. Preservar cancelamento de corrotinas, permissões SAF e o `schemaVersion=4`.
- v0.1.59: o workflow 51 exigiu imports explícitos de corrotinas. O validador agora verifica a arquitetura com serviço compartilhado, mas a compilação Android real continua obrigatória.

- v0.1.60: `MediaTaskCoordinator` pertence ao ciclo de composição; não reter Activity/Context no serviço nem declarar recuperação de tarefas após rotação/morte do processo. `DisposableEffect` cancela ao sair da composição; a mudança de projeto/tela/ação cancela a importação pendente.
- v0.1.60: sempre usar `MediaTaskTicket` ao liberar a exclusão mútua. Uma tarefa antiga, mesmo do mesmo tipo, não pode liberar a nova. Propagar `CancellationException` sem reportar falha; nunca gravar projeto após importação cancelada.
- v0.1.60: testar no CI Gradle, no Android real e em rotação/troca rápida de tela antes de alegar estabilidade definitiva. O botão Cancelar atua na leitura/importação, não no processo de exportação MP4.

- v0.1.61: `EditorProjectViewModel` é dono do catálogo e do projeto ativo; não voltar a duplicar `projects`, `project` ou `activeProjectId` em `remember` da UI. O ViewModel usa `applicationContext` e `ProjectSessionCoordinator`, nunca `Activity`/`Composable`/`Uri` de tarefa.
- v0.1.61: no `SavedStateHandle` persistir somente o identificador `editor_active_project_id`; recuperar dados através de `ProjectStore`, sem serializar vídeo, mídia, JSON ou trabalhos de exportação. `EditorWorkspaceState` permanece saveable na composição para seleções de interface.
- v0.1.61: manter snapshots inalterados se operações do repositório lançarem exceção. Não criar projeto fictício ao restaurar um ID que não existe mais. Validar rotação e recuperação após morte de processo em testes Android reais antes de afirmar estabilidade completa.

- v0.1.62: estado do MP4 principal pertence a `ExportTaskViewModel`, não a `remember` do ExportScreen; não serializar `ExportEngine`/Uri/frames/arquivos no SavedStateHandle. Progresso desconhecido deve permanecer indeterminado.
- v0.1.62: manter tickets de `ExportTaskCoordinator` para ignorar callbacks atrasados; não cancelar o Transformer durante a cópia de arquivo final ao MediaStore; finalizar e limpar na thread principal. Testar rotação, cancelar, sair e falha de espaço no Android antes de afirmar fidelidade.

- v0.1.63: `ImageAnimationTaskViewModel` gerencia o motor e progresso do Animar Imagens, reutilizando `ExportTaskCoordinator` sem gravar URIs/bitmaps/jobs no SavedStateHandle. Não reintroduzir `ImageAnimationEngine` ou `Job` em remember da tela.
- v0.1.63: cada tentativa de animação usa motor independente; cancelamento durante preparo não remove arquivos em escrita nem afeta nova tentativa. Não cancelar a cópia final MediaStore; rejeitar callbacks de tickets antigos. Rotação pode preservar a tarefa se ViewModel sobreviver; morte de processo não retoma exportação.

- v0.1.64: `TimelinePlaybackCoordinator` é a fonte única da conversão entre tempo global e clipe, inclusive para ±5 s; não voltar a duplicar laços de seek na UI. Fronteira exata mantém o clipe anterior por compatibilidade com projetos antigos.
- v0.1.64: `EditorPlaybackViewModel` conserva somente ID de projeto e velocidade da prévia no SavedStateHandle. Nunca guardar ExoPlayer/MediaItem/Uri de tarefa; o player continua com release no DisposableEffect da tela.
- v0.1.64: durante scrubbing, não sobrescrever o cursor com polling; restaurar posição saveable após setMediaItems/prepare; comunicar isPlaying pelo Player.Listener. Preservar velocidades exclusivamente de prévia e schemaVersion 4. Validar em CI e aparelho real antes de alegar estabilidade.

- v0.1.65: `ProjectCollectionCodec.inspect()` deve distinguir instalação nova, primário válido, recuperação por backup e corrupção de ambas as cópias. Nunca tratar uma chave primária ausente como `[]` quando existir backup. `prepareWrite()` só permite backup de um JSON validado, nunca texto corrompido. IDs duplicados/vazios são inválidos. Falha de gravação não pode navegar para Home como se tivesse sido salva; UI deve mostrar aviso e manter o estado atual. Preservar `schemaVersion=4`, compilar e testar em Android real antes de declarar estabilidade.

- v0.1.66: `ImageAnimationDraftCodec` deve manter compatibilidade com JSON antigo sem `fps`; nunca tratar rascunho corrompido como lista vazia e sobrescrever sem confirmação. Preservar somente o JSON anterior validado em `backup`, incluindo recuperação quando a chave principal está ausente.
- v0.1.66: verificar acesso real às URIs antes de renderizar, fora da thread UI; não apagar imagens de rascunhos automaticamente quando a permissão for revogada. SAF `OpenMultipleDocuments` mantém tentativa de concessão persistente; MediaStore depende das permissões do Android e deve ser revalidado ao reabrir. `schemaVersion=4` e qualidade de exportação inalterados.

- v0.1.67: manter nome do projeto separado de nome MP4, sanitizar com ProjectNaming e não alterar `schemaVersion=4`. Excluir tudo pede confirmação e gravação atômica; não excluir mídias originais. Galeria de tipo único sem chip redundante e pesquisa opcional. Instalador Vosk fica em Configurações, com progresso percentual real/indeterminado e erro explícito; não afirmar download testado sem execução em rede real. PiP usa faixas globais derivadas dos cortes e nunca alonga vídeo PiP além da duração da fonte sem loop implementado.

- v0.1.68: manter uma única fonte `AppReleaseNotes` para Sobre/Novidades; assinatura do conteúdo de novidades evita repetição em compilações sem alterações. Registrar como vista somente ao continuar/voltar; permitir acesso manual. Não alterar schemaVersion 4, projetos, mídia ou exportação.

- v0.1.69: suporte à instalação de Vosk de ZIP via SAF após baixar do endereço oficial no navegador. Usar mesmo validador de ZIP das transferências internas, limitar bytes compactados/extraídos e rejeitar path traversal. Nunca instalar sem os arquivos essenciais exigidos pelo layout detectado (legado ou moderno). Preservar reconhecimento offline e não enviar áudio. Progresso deve apresentar bytes reais mesmo em 0% ou tamanho desconhecido; não afirmar rede validada sem testes.

- v0.1.70: `vosk-model-small-pt-0.3` oficial usa layout legado plano (`final.mdl`, `mfcc.conf`, `HCLr.fst`, `Gr.fst`), que o Vosk nativo suporta. Não voltar a exigir exclusivamente `am/final.mdl` e `conf/model.conf`; continuar aceitando também o layout moderno. Verificar integridade e caminhos seguros no ZIP. Três botões de instalação devem permanecer lado a lado em uma linha e funcionar em largura pequena.

- v0.1.71: não exibir `stage` antiga se `installed=true`; limpar `stage` quando importação/download confirmam instalação, manter botão tríplice, ZIP legado/moderno e testes de status. Detecção de arquivos não equivale a reconhecimento de fala testado.

- v0.1.72: velocidade da prévia de 0,25× a 5× com opções compactas; nunca aplicar velocidade ao MP4 sem opção separada. Um botão câmera ao lado da velocidade salva quadro original em PNG usando o tempo global, o início de cada corte e `MediaMetadataRetriever.OPTION_CLOSEST`. Não confundir captura do arquivo com screenshot de PiP/legendas da composição; informar a diferença.
- v0.1.72: salvar em `Pictures/ALStudio` com MediaStore `IS_PENDING` Android 10+, descartar entradas parciais em erro, recuperar falhas de permissão sem crash. Android 8/9 usa pasta específica do app. Analisar orientação real, codecs, cortes e velocidades 3×–5× no APK antes de confirmar fidelidade.

- v0.1.73: velocidade da prévia com -/+/toque no valor, 14 passos 0,1×–6×, restaurar 1×; não alterar MP4. Substituir ajustes finos por buscas aproximadas de quadro via FPS nominal quando disponível; não prometer frame stepping exato em arquivos de FPS variável. Manter captura PNG. Verificar Media3 no aparelho antes de declarar velocidades extremas validadas.

- v0.1.74: preservar organização da tela Áudio em três cartões com UI em `AudioSectionUi.kt`. Não substituir seletor SAF por URI efêmera sem persistência; áudio escolhido já entra no projeto. Manter controles de volume por clipe e trilha, corte com rascunho, confirmação de exclusão, pré-escuta e extração M4A/MP4. `schemaVersion=4` inalterado.

- v0.1.75: faixa de áudio com `clipId` e `clipSourceAnchorMs` opcionais mantém JSON esquema 4. Resolver posição/recorte da faixa ancorada dinamicamente na prévia, timeline e exportação; após dividir/duplicar preservar fragmentos com novos IDs. Na remoção ou desfazer de divisão, limpar trilhas órfãs. O controle de volume no editor e Áudio do clipe nunca alteram a origem. Não alegar build Android sem CI.

- v0.1.76: Gemini TTS opcional é exceção explícita à edição offline: somente texto e parâmetros TTS enviados após ação do usuário. Não enviar vídeos nem chaves em diagnósticos.
- v0.1.76: credencial AES/GCM no Keystore e arquivo privado sem backup; importação SAF, cópia/exportação sob confirmação. Nunca embutir chaves. A versão pública com credencial administrada exige backend.
- v0.1.76: usar apenas modelos reais `gemini-3.8-flash-tts` e `gemini-3.8-flash-lite-tts` pela Interactions API; WAV unary com RIFF intacto. Inserir áudio como AudioTrack global com URI durável mantendo schemaVersion=4; compilar e validar renderização final em dispositivo antes de declarar equivalência.

- v0.1.77: Gemini aparece em Configurações como `ItemCard` navegável para `gemini_settings`. Back retorna a Áudio se originado em Áudio, senão a Configurações; não inserir o formulário diretamente na listagem.
- v0.1.77: Áudio mostra somente `Gerar por IA`; modal de narração usa rolagem interna, escolha de vozes pesquisável por nome/ID oficial sem inventar descrição ou código. Não descartar o rascunho de texto ao fechar durante a sessão, não fechar durante geração e preservar confirmação de cota.
- v0.1.77: preservar Keystore, SAF, API Interactions, WAV, schemaVersion 4, CI de cinco APKs e assinatura. Testar UX real/teclado/back e build Gradle antes de afirmar funcionalidade Android validada.

- v0.1.78: salvar na tela Legendas retorna ao editor do mesmo projeto somente após persistência bem-sucedida. Não usar Home no callback `onSaveEditor`.
- v0.1.78: `Editar todas` copia somente propriedades visuais selecionadas (Estilo/Animação/Posição) e nunca texto, IDs ou horários; confirmar e permitir desfazer condicionado ao snapshot. Edição individual preservada.
- v0.1.78: progresso Vosk baseado no áudio decodificado por `MediaCodec`, e não em timer; carga do modelo indeterminada, cronômetro apenas elapsed. Preservar cancelamento/recursos offline e `schemaVersion=4`.

- v0.1.79: defaults de legendas novas em `y=.92f` e gesto vertical até 0.95, sem reposicionar legendas já persistidas (`y` explícito). Prévia e exportação devem usar escala de texto adaptativa comum, sem truncar frases, sob validação de pixels no aparelho.
- v0.1.79: PiP opcional `opacity` 0–1 como campo adicional ao esquema 4 (default 1f em projetos antigos); aplicar a propriedade no Compose/TextureView e `PipCompositor.getOverlaySettings`, sem alterá-la no áudio nem mascarar os controles de edição.
- v0.1.79: ao fotografar quadro, pausar player antes de obter posição efetiva e manter pausado; salvar PNG original sem sobreposições, sem repetir captura, e continuar em dispatcher IO. Não confundir feedback de salvamento com processamento percentual real.

- v0.1.80: `SubtitleAutoFit.factor` deve garantir que a maior palavra caiba na largura disponível, mesmo quando precise reduzir abaixo de 48%. O piso de legibilidade de 48% restringe somente a redução decorrente do comprimento total da frase; `SubtitleExportSizing.relativeFontSize` não pode impor piso fixo que reintroduza corte no Media3. Manter testes `SubtitleAutoFitTest` e `SubtitleExportSizingTest` passando no CI antes de gerar APKs. Não alterar legendas persistidas ou `schemaVersion=4`.

- v0.1.81: dimensionar o lado menor do clipe de vídeo (Portrait/Landscape) por `Presentation.createForShortSide` ANTES do `TimedSubtitleOverlay` e da marca d'água; não adicionar `Presentation` global que reamostre os textos depois de renderizados. Preserve PiP e `schemaVersion=4`. Conferir aspecto e sincronismo em vídeos com resoluções/orientações diferentes no Android real antes de declarar fidelidade.
- v0.1.81: o relatório de exportação expõe somente métricas reais de `ExportResult` após sucesso do salvamento MediaStore; nunca confundir bitrate solicitado com bitrate médio efetivo, FPS médio estimado com FPS nominal, nem presumir ausência de recompressão social. `VideoSavedDialog` compartilhado mantém detalhes opcionais para Animar Imagens.

- v0.1.82: seleção de bitrate da exportação (Compacta/Alta/Máxima) é apenas parâmetro solicitado, nunca garantia de taxa obtida. O perfil padrão HIGH preserva 8 Mb/s (720p) e 18 Mb/s (1080p). Não reutilizar perfis para Animar Imagens sem pedido explícito.
- v0.1.82: `minimumFreeBytes` e a estimativa na UI devem usar o mesmo perfil entregue ao `ExportEngine` e encoder. `setiFrameIntervalSeconds(2f)` é solicitação sujeita ao codec, não evidência do GOP real no arquivo; não desativar fallback para forçar bitrate.
- v0.1.82: no diagnóstico `ExportQualityReport`, separar sempre taxa pedida da média medida. Bitrate abaixo do alvo pode ser efeito de conteúdo pouco complexo; não afirmar perda de qualidade sem inspeção do MP4. Manter 5 APKs Release e `schemaVersion=4`; validar em aparelho.
- v0.1.82: consulta da menor dimensão das fontes no seletor de exportação deve rodar em IO, somente como aviso não-bloqueante. Falha de metadados não impede renderização; orientação gira os eixos, mas não altera o lado menor. Estimativa do tamanho final usa duração do projeto e perfil selecionado e nunca é tamanho garantido.

- v0.1.83: revisar exportação anterior antes de declarar qualidade: resolução e bitrate são solicitações ao encoder, e métricas de `ExportResult` não substituem inspeção do MP4 final. Reservas/estimativas não devem truncar duração em 24h e devem usar aritmética saturada para entradas extremas. Mensagens de erro devem refletir o perfil realmente selecionado. Manter `schemaVersion=4`, cinco APKs, assinatura e demais recursos intactos.

- v0.1.84: `ExportEngine.start()` deve permanecer `internal` porque sua assinatura recebe `ExportBitratePreset` e retorna `ExportQualityReport`, ambos `internal`. O CI 70 reprovou a compilação Debug/Release ao expor esses tipos numa função `public`; a verificação estrutural deve proteger essa visibilidade. Preservar a API de chamada do ViewModel, demais parâmetros de exportação, schemaVersion 4, Secrets, assinatura e cinco APKs.

- v0.1.85: teste `WhatsNewReleaseNotesTest.reorderingOrChangingACaptionChangesTheFingerprint` deve usar pelo menos dois itens para verificar reordenação; `reversed()` de uma única novidade retorna conteúdo idêntico. Nunca acrescentar itens artificiais à UI só para passar no teste; validar separadamente alteração de título/descrição e preservar fingerprint SHA-256, política da tela Novidades e releases reais.

- v0.1.86: `SubtitleOutlineSpan` e `SubtitleShadowSpan` usam `TextOverlay.TEXT_SIZE_PIXELS`, que exige `@androidx.annotation.OptIn(UnstableApi::class)` nos dois pontos; manter import `androidx.annotation.OptIn` e não usar `kotlin.OptIn`, nem desativar o Lint ou criar baseline para ocultar erro. Workflow 72 passou pela compilação e assembleRelease, mas falhou em `:app:lintDebug` com 2 `UnsafeOptInUsageError`. Antes de anunciar cinco APKs, aguardar CI completo.

- v0.1.87: Animar Imagens acrescenta `ImageAnimationOptions.motion` opcional (`auto` legado / `zoom_in` / `zoom_out` / `horizontal` / `vertical`); manter o mesmo `ImageAnimationPlan.frame` na prévia e em `AnimatedImageMatrix`. Não modificar projetos de vídeo/schemaVersion 4. O rascunho JSON antigo sem `motion` assume `auto`; valores desconhecidos devem ser rejeitados sem apagar backup.
- v0.1.87: prévia mostra fundo da foto escurecido e foto central inteira, animados como uma única composição. Controles em bottom sheet, toque na foto seleciona instante, botão Rascunho não exporta, Gerar MP4 exporta sem obrigar à prévia. Ainda é preciso validar transições, EXIF, bitmaps, performance e MP4 no Android físico; não afirmar equivalência pixel-a-pixel.

- v0.1.88: manter gravação síncrona e validada em `ProjectStore` como salvamento primário. `ProjectBackupLifecycle` só agenda snapshots durante edição ativa e tenta gravar ao sair/ON_STOP; não prometer execução exata no background ou após morte do processo.
- v0.1.88: snapshots históricos `ProjectBackupStore` são JSON de configurações, não mídias; usar AtomicFile, SHA-256, limite de 2 MiB, nomes gerados de hashes dos IDs, retenção 3/5/10 e apenas alterações de conteúdo (ignorar campo updated). Corrompidos não podem sobrescrever cadastro anterior.
- v0.1.88: backup externo opcional requer pasta concedida por ACTION_OPEN_DOCUMENT_TREE, URI persistida e cópias distintas. Só limpar arquivos com prefixo exclusivo do aplicativo; não acessar Downloads ou mídias sem permissão explícita. Importação/exportação SAF exige confirmação antes de substituir versão.
- v0.1.88: MP4 final usa `GalleryVideoSaver`, destino `Movies/ALStudio` em Android 10+; não confundir backup JSON com arquivo MP4. Não elevar `schemaVersion=4`; validar funcionalidade Android, backup externo e restore em aparelho antes de declarar pronta a versão.

- v0.1.89: preserve `SubtitleCue.wordTimings` only for synchronized Vosk captions; if text or timings are manually edited, clear outdated timing rather than pretend precise synchronization. `wordColors` indices refer to `Regex("\\S+")` and survive only if text unchanged. The highlight color and italic are optional JSON fields with legacy defaults.
- v0.1.89: `SubtitleWordEffects.colors` must be used identically by preview and export. `schemaVersion=4` unchanged. Animation screen Back returns Home regardless of entry route, but must honor unsaved drafts and active export. No claim of Android UI/pixel validation without a device build.

- v0.1.90: presets com `shadowOffsetDp=null` não sobrescrevem sombra previamente configurada; aqueles com sombra explícita aplicam seu valor. Manter `SubtitlePresentationTest` e novos testes de exportação/ASR.
- v0.1.90: tela Legendas exibe ações em grade compacta 2×3 (8 dp); exportar SRT/TXT via SAF não altera projeto nem inclui efeitos visuais; apagar todas exige confirmação e disponibiliza desfazer apenas quando lista segue vazia.
- v0.1.90: Gemini ASR deve usar apenas a chave do Keystore já existente, após consentimento explícito. Enviar WAV temporário até 10 min respeitando cortes da timeline e excluir arquivo local e remoto ao terminar. Nunca logar chave, conteúdo de áudio, transcrição bruta ou URL do upload. Vosk offline continua sem upload; `schemaVersion=4`.

- v0.1.91: legendas usam faixas LazyRow finitas (sem circular), com modelos animados e animação aplicada pelo preset; seletores de cor, fonte e efeito seguem o mesmo padrão horizontal. Preservar tempo, conteúdo e IDs na aplicação em lote.
- v0.1.91: a extração WAV de Gemini pode ser reutilizada APENAS com mesmo projeto, ordem, URI e recortes dos clipes (e revisão da mídia quando disponível). Cache privado `cacheDir/subtitle-audio`, no máximo 2 WAVs e TTL 3h, sem armazenamento de segredo; não apagar WAV reaproveitado ao finalizar a chamada. Envio à API continua somente com confirmação.
- v0.1.91: Vosk e Gemini geram novos cues em 20 sp com ajuste 12–30 sp na revisão; nenhum projeto legado ou legenda já salva é redimensionado automaticamente. Validar escala prévia/exportação no aparelho. `schemaVersion=4` preservado.
- v0.1.92: após falha CI77 do Android Lint (Range), nunca passar `getColumnIndex()` diretamente a `getLong()` sem validar índice >= 0 e, quando apropriado, testar valor nulo. Manter Lint habilitado e regression checker de `SubtitleAudioCache.kt`.

- v0.1.93: o preview animado dos diálogos deve permanecer fora da coluna verticalScroll em edição individual e lote; não duplicar preview dentro das opções. Barras B/I/tamanho são básicas, sem alterar dados persistidos. Grupos de palavras/posição/avançado continuam acessíveis e edição em lote mantém confirmação e sem mudanças em texto/tempo. Checar Lint/Gradle no CI.

- v0.1.94: na tela Legendas, a prévia do Media3 não pausa no fim do cue selecionado; ela continua pelos recortes até `Player.STATE_ENDED` ou pausa explícita. Durante Play, mostrar todos os cues ativos por intervalo semiaberto [startMs,endMs), com lacunas vazias e sobreposições preservadas; ao pausar, restaurar a edição do cue selecionado. Ao terminar, novo Play reinicia do começo do projeto. Preservar `schemaVersion=4` e a independência entre prévia e exportação.
- v0.1.94: Adicionar áudio mostra Escolher áudio + Gerar por IA na mesma linha, reutilizando o componente Gemini existente; remover o atalho Extrair redundante sem remover o painel Extrair áudio de vídeo. Não alterar API/vozes/prévias nesta versão. VersionCode 95; validar CI e aparelho antes de considerar APK pronto.

- v0.1.95: mostrar rótulo em português apenas para termos conhecidos, preservar nome original/ID sem traduzir identificadores do Gemini. Metadados são opcionais, nunca inferir gênero/timbre, e a busca inclui nome, ID, descrições e características quando presentes.
- v0.1.95: `ListVoices` não retorna `sample_audio` para catálogo prebuilt. O botão Ouvir amostra verifica cache privado primeiro, sem rede/síntese em hit; miss exige confirmação antes de sintetizar. Identidade de cache inclui chave, modelo, voz, estilo e frase fixa; nunca guardar chave em arquivo ou usar a fala do usuário como amostra. Limites 24 WAV/12 MiB/30 dias, arquivo válido e escrita atômica. Cache removível pelo sistema e não é biblioteca do projeto. Não implementar scraping de amostras do site.
- v0.1.95: versionCode 96, schemaVersion 4, 5 APKs Release sem publicação duplicada; compilar no CI e testar fisicamente antes de considerar finalizado.

- v0.1.96: 16 estilos de narração mantêm os cinco da v0.1.95 sem mudanças de instrução por padrão; ritmo, expressividade e entonação são orientações textuais em `speech_metadata.style`, nunca valores exatos de velocidade/frequência/volume. Não contaminar texto verbatim com instruções.
- v0.1.96: usar a mesma composição de estilo tanto em Ouvir amostra quanto em Gerar áudio, incluindo todas as dimensões na chave de cache derivada. Mudanças de ajuste exigem nova confirmação de síntese se não houver amostra idêntica. Preservar chave, consentimento, vozes, schemaVersion 4, cinco APKs, versionCode 97.

- v0.1.97: reutilização de legendas existentes (manuais/offline/Gemini) é somente leitura até confirmação; nenhum upload/ASR ou solicitação TTS no ato da importação. Mostrar trechos, seleção, horário e limite 4000 caracteres, sem truncar silenciosamente. Texto da narração é cópia editável separada das legendas originais.
- v0.1.97: abertura do gerador não consulta vozes nem escolhe automaticamente. Consulta explícita via botão; seleção da voz confirmada separadamente; gerar amostra/áudio exige consentimento de cota; inserir WAV na timeline exige confirmação adicional. Não adicionar faixa automaticamente. Preservar `schemaVersion=4`, versionCode 98, 5 APKs. Validar via Gradle/Android antes de declarar build pronto.

- v0.1.98: após falha do workflow 83 por empacotamento incompleto, gerar ZIPs de fonte exclusivamente com `python3 tools/package_source.py --output <arquivo.zip>`. O script exige `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, wrapper, workflow e ferramentas; extrai numa pasta temporária e roda `tools/validate_source.py` nela. Jamais entregar pacote se qualquer script Gradle faltar. Preservar 5 APKs Release no GitHub, versionCode sequencial 99 e documentação sincronizada.

- v0.1.99: `HomePrimaryActions` é componente único usado na Home e na prévia da tela Sobre; a prévia é estritamente somente leitura (`preview = true`), sem executar fluxos de projetos. Home e Sobre exibem a versão da mesma `AppReleaseNotes`.
- v0.1.99: versionamento também deve atualizar `github-manager.json`, `app_identity.json` e `VERSION`. `tools/check_version_sync.py` verifica `Gradle`, `workflow`, `package_apks`, `AppReleaseNotes`, metadados para GitHub Manager, e documentação; `tools/test_version_sync.py` comprova que divergências são rejeitadas. Atualizar sempre antes de empacotar o ZIP.
- v0.1.99: teste de UI `HomeAboutPreviewAndroidTest` requer Android real/emulador e não substitui verificação manual de navegação, criação de projetos e desempenho.

- v0.1.100: na versão histórica, atualizações usavam o repositório do CI; desde v0.1.337, o canal é fixo em `drilemoz/ALStudio`. Consultar uma vez ao abrir, inclusive pré-releases, sem chamadas duplicadas por recomposição; nenhuma instalação/download automático.
- v0.1.100: exigir confirmação de download e instalação; validação SHA-256 quando GitHub informar digest, conferência de tamanho, packageName e versionCode; sem digest, somente abrir página oficial. Manter FileProvider privado e exigir assinatura persistente para atualização in-place. Verificação offline falha sem interromper editor. Preservar schemaVersion 4, versionCode 101 e metadados GitHub Manager.

- v0.1.101: não fixar versionName/versionCode em testes Android (usar BuildConfig); conferir mudanças antigas da Home no histórico de AppReleaseNotes, não em current.features. O workflow 85 teve 343 testes, 2 falhas em HomeAboutVersionContractTest.
- v0.1.101: ao mudar de versão, sempre sincronizar github-manager.json, app_identity.json, VERSION, Gradle, Home/Sobre, Novidades, CI, docs e nome do ZIP. A checagem de versão deve usar metadados reais, não string antiga fixada no validador.

- v0.1.102: tela Narração com IA permite diagnóstico manual da consulta Voices API com resposta sanitizada, sem persistir chave, transcrição, URL de credenciais ou resposta HTTP bruta. Falha do filtro pt-BR com HTTP 400/422 pode recorrer à listagem geral; não repetir em 401/403/429. Testes JVM com transporte simulado; testar em Android e com API real antes de afirmar carregamento corrigido. VersionCode 103, versão 0.1.102; preservar seleção/geração com confirmação e schemaVersion 4.

- v0.1.103: confirmar voz no seletor apenas atualiza o rascunho em memória, fecha os diálogos e volta ao editor; a prévia retoma a reprodução no cursor salvo. Não sintetizar, baixar nem inserir faixa nessa ação. `GeminiNarrationDraft` acompanha o projeto durante a sessão para preservar voz e texto quando a tela Áudio for recomposta. Cancelar não muda a voz. O seletor usa linha inteiramente clicável com rádio alinhado para não cortar o início do nome. `schemaVersion=4` e 5 APKs Release preservados; versionCode 104, metadados GitHub Manager sincronizados; validar Android real.

- v0.1.104: manter verificação de atualizações segura e diagnósticos categorizados (DNS, SSL, HTTP), sem incluir tokens, URL de conexão ou corpo de respostas nos erros visíveis; oferecer abertura manual das Releases para verificar repo público. Consulta continua automática com janela anti-flood; nunca baixar ou instalar sem confirmação. Sincronizar todos os metadados e versionCode.

- v0.1.105: prévia de Animar Imagens deve ler a foto real em proporção original sem usar `loadThumbnail` quadrado no painel principal, respeitar EXIF e limitar memória (lados longos até 1920 px), oferecer qualidade Rápida/Equilibrada/Alta e zoom de inspeção. Ajustes da prévia não alteram `ImageAnimationOptions` nem o MP4, e a composição com fundo escurecido permanece fiel ao exportador. Não adicionar campo ao schema do rascunho por causa da qualidade temporária da prévia. VersionCode 106 e metadados sincronizados.

- v0.1.106: escolher vozes apresenta uma única janela (ocultar a narração atrás do seletor), lista compacta com busca sem acentos, filtros por gênero somente quando `gender` é fornecido pela API e detalhes expansíveis sem tradução inventada da descrição oficial. Cancelar não altera a voz; confirmar retorna ao vídeo preservando o rascunho, sem síntese nem inclusão de áudio. Manter testes `GeminiVoiceCompactPickerTest` e `tools/test_voice_picker_contract.py`; validar visual de nomes extensos em Android. VersionCode 107 e GitHub Manager sincronizados.

- v0.1.107: filtro de gênero/pesquisa não pode confirmar uma voz previamente marcada, mas não visível na lista. `RadioButton` e linha devem permitir selecionar; escolha só pode ser confirmada se pertence ao resultado filtrado. O teste de amostra no seletor usa ID da voz marcada, sem aplicar a escolha antes de Confirmar, e pede autorização de cota se não estiver em cache. Preservar retorno ao vídeo sem TTS automático, versionCode 108 e metadados GitHub Manager. Testar voz feminina real e áudio Android antes de declarar timbre resolvido.

- v0.1.108: Extrair áudio de vídeo fica recolhido ao abrir a tela Áudio, salvo quando importação externa chega; manter ferramentas e formatos ao expandir, desabilitar recolhimento durante extração.
- v0.1.108: após confirmar **Adicionar à timeline** de narração Gemini, salvar o projeto antes de voltar ao editor. Só navegar se persistência retornar sucesso; preservar o editor e exibir aviso em caso de falha. Confirmar voz sozinho não chama a API nem insere faixa. Preservar schemaVersion 4 e versionCode 109.

- v0.1.109: confirmar uma voz no seletor volta à janela de narração, sem sair do editor nem chamar a API. Gerar e usar requer consentimento explícito para síntese e inserção; ao salvar com sucesso, fecha a janela Gemini e permanece na tela Áudio para conferir a faixa. Não duplicar URI na timeline; em falha ao salvar, manter WAV durável para tentar inserção sem nova síntese. Sem preflight GET /models que interrompa síntese válida.
- v0.1.109: botão Ouvir mixagem no topo da tela Áudio sincroniza original, música e faixas extras para prévia (não exporta nem modifica volumes). Botão Volume da prévia ao lado do Play afeta temporariamente todos os players no editor, incluindo PiP, mas nunca altera Clip.volume, AudioTrack.volume, Overlay.volume ou ExportEngine. `schemaVersion=4`, 5 APKs, versionCode 110 e todos os metadados sincronizados. Exigir build Android e teste no aparelho para validar áudio real.

- v0.1.110: tela Áudio mantém ação fixa "Salvar e voltar ao vídeo" após os painéis roláveis. Ela só navega após `write(changed)` bem-sucedido; exportação em andamento desabilita a ação e corte rascunho exige Salvar corte ou Cancelar antes. Persistência e falhas devem ser verificadas em aparelho.
- v0.1.110: títulos numéricos automáticos dos vídeos podem ter rótulos de exibição legíveis, sem alterar `Clip.title`; cartões e avisos de tela podem ser compactados sem modificar níveis da mixagem, schemaVersion 4 ou ExportEngine. versionCode 111; sincronizar GitHub Manager e CI.

- v0.1.111: manter as duas modalidades de TTS (contínua e por trechos). Trechos temporais preservam `SubtitleCue.startMs` e não usam cursor para posicionamento; cada WAV mantém a duração real. No modo temporal, revisão bloqueia áudio que exceda o projeto, solicita concordância para sobreposições e somente insere após salvar uma única cópia do projeto, sem truncagem automática. Confirmar cotas antes de cada lote de até 12 falas; em falha, preservar WAVs já válidos e reutilizar trechos inalterados. Nunca sobrescrever legendas nem mudar `schemaVersion=4`. Validar Gemini e preview/exportação em APK real antes de afirmar fidelidade.

- v0.1.112: recurso de referência sonora só orienta manualmente o tempo da narração Gemini por trecho. Usa vídeo, faixas já adicionadas ou arquivo SAF local. Nunca envie áudio de referência ao TTS, nunca prometa alinhamento automático ou cópia da voz sem suporte/consentimento; mantenha aprovação explícita e não altere os horários das legendas originais. Revisão deve usar inícios ajustados, detectar fim do projeto e sobreposição. Salvamento de WAVs continua independente da posição e evita repetir cota. `schemaVersion=4` mantido.

- v0.1.113: análise do áudio de referência é heurística de energia RMS (atividade sonora, NÃO detecção garantida de voz). Sem rede, sem upload e sob demanda apenas do trecho escolhido (até 15 s), com timeout e cancelamento. Música e efeitos podem causar falsos positivos; sugerir início somente próximo à legenda, nunca alterar o projeto sem “Usar sugestão” e “Aplicar horários”. Preservar demais recursos, WAVs, faixas, schemaVersion 4 e versionamento GitHub Manager.

- v0.1.114: Comparar A/B usa somente player local para escuta do áudio original do vídeo e do WAV Gemini; não modifica faixas, volume nem exportação. Metas de duração são instruções aproximadas, nunca edição real de PCM; conservar duração medida do WAV para revisão. Refazer uma fala exige confirmação e uma única nova chamada por toque, mantendo o WAV antigo em caso de erro e substituindo somente a referência do trecho após salvar o novo arquivo. Preservar schemaVersion 4 e validar em Android real.

- v0.1.115: gerar checkpoint durável por projeto da narração sincronizada (sem chaves/tokens), gravando após cada WAV válido antes da próxima solicitação. Restaurar somente quando o projeto/legendas e o SHA-256 do WAV são compatíveis; não refazer chamadas automaticamente. Confirmar cota para retomar, trabalhar em lotes de até 12, impedir reaproveitamento de WAVs truncados e preservar schemaVersion 4 e os controles de mixagem.

- v0.1.116: janela Gemini mantém geração/retomada visível em rodapé fixo com diagnóstico explícito de bloqueio. Editar uma única fala por vez, paginar até 12 legendas e navegar uma fala por vez na referência sonora. Não deixar a confirmação de chamadas paga oculta nem alterar a mixagem/legendas ao navegar. Preservar checkpoint dos WAVs, validação de tempo e versão sequencial.

- v0.1.117: tela VideoSavedDialog é compartilhada por Exportar e Animar Imagens. Exibir miniatura local e resumo técnico com detalhes recolhidos; não executar geração automaticamente. O botão Gemini exige consentimento e só transmite texto de contexto conhecido (título/legendas/assunto informado), nunca MP4, áudio, quadros, URIs nem chave. Validar 5 hashtags distintas, exatamente 100 caracteres no máximo incluindo quebra de linha, sem emojis/emoticons antes de Copiar/Compartilhar legenda. Preservar modo manual sem API, schemaVersion 4 e versionamento seq. Build e teste real continuam pendentes.

- v0.1.118: `app/src/androidTest/assets/export_smoke_16x9.mp4` é fixture sintético H.264/AAC usado somente por testes; não incluir em `src/main` nem remover faixas de áudio do teste. `ExportPipelineSmokeAndroidTest` deve verificar exportação Media3 com recorte/legenda/áudio e limpar URI do MediaStore após teste. O CI compila os fontes de AndroidTest e executa todos os `tools/test_*.py`; compilação NÃO executa o smoke test em aparelho. Preservar cinco APKs Release, assinatura, schemaVersion 4 e versionamento. Não declarar exportação validada antes de rodar o instrumentado com hardware compatível.

- v0.1.119: o editor desenha o último PiP por cima; Media3 desenha a primeira entrada de vídeo por cima, portanto `ExportLayerOrder.media3TopFirst` inverte SOMENTE a ordem das entradas de composição, jamais o projeto salvo. Quando há PiP, `Composition.Builder.setEffects` aplica legendas/marca d'água depois do compositor, sobre as janelas. Sem PiP, conservar texto por clipe. `SubtitlePreviewPolicy.firstAt` escolhe a primeira legenda não vazia como o exportador. `TransitionEffects.motionAt` é a única regra para zoom/pan no editor e no Media3. Validar em APK real com dois PiPs sobrepostos, legendas sobre PiP, cortes sequenciais, vídeos 9:16 e transições; smoke Android compilado não é teste executado. Não afirmar fidelidade total de cor/som, pois prévia tonal continua aproximada. Schema 4, 5 APKs e versionCode sequencial preservados.


- v0.1.120: cinco módulos Media3 (ExoPlayer/UI/Transformer/Effect/Common) na mesma versão estável 1.11.1. Nunca habilitar MP4 edit-list trim sem considerar risco de expor quadros ocultos; trim optimization só pode ser discutido para single-asset MP4 sem efeitos e com contrato de qualidade preservado. `ExportQualityReport` separa tempo real de codificação e cópia MediaStore (relógio monotônico) e não promete aceleração sem benchmark. `GalleryVideoSaver` usa blocos de 256 KiB e deve conservar contagem integral, `IS_PENDING` e rollback. CI precisa validar Media3, sem alegar build ou teste Android até execução real. VersionCode 121, schemaVersion 4, cinco APKs mantidos.

- v0.1.121: o CI100 falhou em `:app:compileDebugAndroidTestKotlin` por `import androidx.compose.ui.test.assertExists` inexistente. `assertExists()` é membro da interação semântica; não importar o nome top-level. Preservar `HomeAboutPreviewAndroidTest`, rodar `tools/test_ci100_compose_import_contract.py` no loop do CI e confirmar o Gradle completo antes de afirmar que APKs Release foram gerados. VersionCode 122, schemaVersion 4, Media3 1.11.1, cinco APKs e assinatura inalterados.

- v0.1.122: GeminiVideoCaptionClient só lista modelos sob ação explícita via /v1beta/models com chave local existente; filtrar generateContent, não assumir que listagem garante schema JSON. Geração sob consentimento prévio, passando somente texto e o modelo local validado. Usar resposta JSON estruturada, validação 5 hashtags únicas e <=100 caracteres sem emoji e NÃO repetir automaticamente chamadas que possam consumir cota. Não transmitir chave, MP4, áudio, frames ou URI. Seleção local preserva a chave cifrada e não altera o fluxo TTS. Compilação Android e geração real exigem validação CI/em aparelho. VersionCode 123, schemaVersion 4, cinco APKs.

- v0.1.123: `VideoProject.publicationDraft` guarda descrição/hashtags editáveis (inclusive parciais) no JSON schemaVersion 4 e backups. Campo opcional, nunca incluir chave Gemini ou dados do MP4. Salvar após pausa e ao fechar; erro não pode descartar alterações. A ferramenta Descrição do editor permite revisitar sem reexportar; copiar/compartilhar só com texto validado (5 hashtags únicas, até 100 caracteres, sem emoji). Animar Imagens só associa rascunho ao projeto quando usuário escolhe editar. Não afirmar teste Android sem Gradle e aparelho. VersionCode 124.

- v0.1.124: exportação Original é default; as opções Shorts/Reels/TikTok são apenas presets offline 9:16 e não fazem upload. Vertical FIT preserva conteúdo com barras; CENTER_CROP elimina bordas de forma centralizada e exige aviso, sem deslocamento de foco automático. Não mudar projetos/backup para armazenar escolha de exportação, nem afetar o editor ao alternar destinos. PiP e legendas seguem coordenadas normalizadas da saída; verificar com mídia 16:9 e 9:16 em hardware real. Compacta é sugestão e Alta/Máxima continuam disponíveis. Resolução solicitada pode diferir da real; informar no relatório. SchemaVersion 4, Media3 1.11.1, ABI e assinaturas mantidos. versionCode 125.

- v0.1.125: os 12 presets embutidos de legendas permanecem. `SubtitleUserPresets` armazena apenas atributos visuais, nunca texto, IDs/timing/posições ou cores por palavra; biblioteca privada por dispositivo (até 20, nomes únicos), sem migração do schemaVersion 4. `SubtitleUserPresetPanel` aplica só ao rascunho, salvar a legenda é explícito, e Editar todas usa confirmação e desfazer existentes. Gravação local verificada, falha não pode sobrescrever biblioteca corrompida. Bibliotecas pessoais não são incluídas automaticamente nos backups JSON de projetos. VersionCode 126, Media3 e cinco APKs Release preservados; exigir build Android/testes reais.

- v0.1.126: Marca d'água permanece não destrutiva, usa `SubtitleOverlayOnFrame` para arrastar na prévia e `TextWatermark.toSubtitle` com fonte/contorno/sombra opcionais, opacidade 0–100%, sem alterar schemaVersion 4. Perfil de marca em SharedPreferences privada só é aplicado explicitamente. Ferramenta Flow da Home funciona sem importar vídeo e mantém até 30 conjuntos locais (não entram no backup de vídeos); Flow dentro do editor guarda contexto/cenas opcionais em `VideoProject.flowPromptDraft` e no backup JSON. Prompt-base único fica em preferências locais, 12 cenas por conjunto, um prompt por geração, sem duração ou orientação no texto. Refinamento Gemini exige consentimento, envia somente cena+contexto textual e pede revisão, sem uploads de mídia ou chamadas automáticas. Não afirmar fidelidade de MP4 nem build Android sem teste real. VersionCode 127, cinco APKs, Media3 1.11.1.

- v0.1.127 (CI105): `VideoProject` é classe pública e contém `flowPromptDraft: FlowPromptDraft?`; o modelo `FlowPromptDraft` também deve permanecer público, sob pena de erro do compilador Kotlin (`public function exposes its internal parameter type`). Preserve `FlowPromptPolicy` interno, JSON schemaVersion 4, testes `test_ci105_flow_visibility_contract.py`, Media3 e cinco APKs. versionCode 128. Não afirmar build Android sem execução real.

- v0.1.128: ExportScreen possui painel principal compacto, ícones para destinos e opções, ajuda com exemplos de FIT vs CENTER_CROP, prévia expansível usando PlayerView Media3 e guias apenas visuais; rodapé com resumo e botão Salvar permanece fora do verticalScroll. A resolução não repete o bitrate; bitrate deve ser controlado exclusivamente pelo preset de compressão. Não adicionar upload ou crop com deslocamento implícito. Validação visual, contraste e exportação real dependem de teste Android. VersionCode 129, Media3 1.11.1, schemaVersion 4 e 5 APKs preservados.

- v0.1.129: HomePrimaryActions continua sendo componente único compartilhado entre a Home e a prévia de Sobre (preview=true, com ações desabilitadas). Três atalhos azuis e iguais numa única linha: Novo projeto -> onCreate, Animar fotos -> onAnimate, Prompts Flow -> onFlow; não introduzir novo destino, chamada de rede ou projeto automático. MainHome tem cabeçalho compacto, Edições recentes e Ver todos via onTab("projects") apenas quando há projetos; lista vazia não deve simular projetos. Preservar schemaVersion=4, Media3 1.11.1, cinco APKs do CI e versionCode 130. Validar Android real em telas estreitas e fontes ampliadas.

- v0.1.130: módulo GeminiCredentialStore agora aceita até oito credenciais AES-256-GCM com IDs de projeto informados pelo usuário, preserva o formato legado `ciphertext` e não inclui chaves em backups, logs ou projetos. Configurações permite adicionar/selecionar/renomear/excluir/testar a ativa; importação/exportação legadas agem na ativa. Nunca copiar segredo para builds/repositório.
- Failover Gemini é OPT-IN, só em HTTP 429, uma tentativa por projeto distinto com ID preenchido, sem repetir no mesmo projeto, com pausa local de 10 min e sem atividade em segundo plano. Não reintentar 401/402/403/500; 429 não prova esgotamento de crédito, pois há quotas RPM/TPM/RPD. Não afirmar que IDs de projeto foram verificados via Google. Os módulos TTS, transcrição, geração de descrição e Flow usam a mesma política. Testar todas as chamadas no Android; não confundir PSI com compilação Gradle.

- v0.1.131: registrar metadados reais retornados pelo Gemini apenas via `GeminiUsageLedger`, por projeto informado/modelo/operação/tentativa, sem prompt/chave/mídia ou resposta bruta; nunca somar componentes ao total oficial. Ausência de contagem não significa 0. `GeminiUsagePolicy` deve manter valores ausentes como null; armazenar até 500 eventos e 90 dias; exclusão manual não pode apagar chaves/projetos.
- Antes de chamar IA, avisar consumo; projeção local de texto é faixa aproximada (não preço). `countTokens` apenas após ação explícita e só mede tokens de entrada. Áudio TTS/ASR tem saída variável; não mostrar "créditos restantes" ou preços inferidos sem integração de cobrança oficial. Failover registra por projeto efetivamente tentado, não por chave inicialmente selecionada. Preservar consentimentos, schemaVersion=4, versão sequencial, 5 APKs e testes reais pendentes.

- v0.1.132 (CI110): não remover `import androidx.compose.foundation.horizontalScroll` de `GeminiUsageUi.kt` enquanto o painel usar `Modifier.horizontalScroll`; `GeminiVideoCaptionClient.countInput` é expressão `withContext(Dispatchers.IO)` e deve usar `return@withContext` ou expressão final, nunca `return` sem rótulo. A regressão preventiva `tools/test_ci110_gemini_compilation_contract.py` faz parte do loop do CI. Preservar lógica de tokens, consentimento, chaves, falhas 429, schema 4 e cinco APKs. VersionCode 133; build Android ainda pendente.

- v0.1.133: legenda em lote pode copiar cores de palavras EXPLICITAMENTE e somente por correspondência lexical/ocorrência, nunca por índice de frases distintas. Defaults da cópia de cores permanecem desligados; grupos Estilo/Animação/Posição independentes; texto, IDs, tempos e `wordTimings` preservados. `SubtitleStyledSample` não deve substituir texto vazio por amostra fictícia. 9 novos efeitos (IDs conhecidos) e 10 presets somam 19 animações/22 modelos; usar `SubtitleAnimations.frame` no Compose e no Media3, inclusive `slideX`. Prévia demo vs duração real, pausar/reiniciar. `schemaVersion=4`, versionCode 134; aguardar build Android e inspeção do MP4 real antes de alegar fidelidade completa.

- v0.1.134: sincronização por palavra deve ser manual, jamais afirmar detecção de áudio a partir de distribuição proporcional. Não mudar horários reconhecidos até ação explícita de edição; `SubtitleWordTimingEditorPolicy.previewCue` escala horários ABSOLUTOS para os 3 s da prévia e para a duração real. Limite UI de 40 palavras, no mínimo 60 ms por palavra para distribuição. Preservar schemaVersion=4, texto, IDs, cor, posição, Media3 1.11.1 e cinco APKs no CI; build Android e MP4 ainda não verificados. versionCode 135.

- v0.1.135 (CI113): testes de estilos nunca devem presumir que `SubtitleStyles.presets.last()` é um preset específico. Selecionar pelo nome estável e manter regressão para todas as aparências sem alterar texto, IDs, horários, posição ou tamanho. A falha CI113 foi `SubtitleStylesTest.presetOnlyChangesAppearance` após o catálogo crescer para 22 estilos; código principal compilou, mas `:app:testDebugUnitTest` falhou. `schemaVersion=4`, Media3 1.11.1 e 5 APKs permanecem. versionCode 136; exigir validação do GitHub Actions.

- v0.1.136: variantes de karaoke apenas estilo na palavra ativa (pulso de cor, negrito, sublinhado), usando horários absolutos já salvos ou distribuição apenas para prévia. Manter `SubtitleAnimations.Frame` como fonte única para Compose e `TimedSubtitleOverlay`; atualizar chave de cache quando mudar fase ou aparência. Preservar schemaVersion=4, 5 APKs Release, versionCode 137, legados e não declarar fidelidade audiovisual sem Android real.

- v0.1.138 (CI115): contratos históricos de funcionalidades devem validar versão mínima em vez de exigir o versionName/versionCode da release na qual foram criados. A versão **atual** deve continuar sincronizada por `tools/check_version_sync.py`, aplicado no CI e no empacotamento. Sem alterações em legendas, áudio, Media3, schemaVersion 4, segredos e cinco variantes Release. Executar Gradle/Android no CI antes de afirmar APK aprovado.

- v0.1.139: editor passa a ter o atalho Vozes IA no carrossel e uma faixa Vozes separada de Áudio; a geração Gemini TTS usa somente texto da legenda após confirmação, não altera legendas, persiste WAVs validados com SHA-256 para reutilizar sem nova chamada e permite ouvir antes de inserir. `AudioTrack.kind=gemini_voice` e metadados opcionais por `subtitleId` conservam schemaVersion 4 e o exportador. Repor voz não corta o WAV, recusa extrapolar duração total do projeto e avisa sobre ultrapassar intervalos e sobreposições. Fluxo de áudio tradicional e gerador avançado permanecem. VersionCode 140; exigir CI Android, testes de consumo real, backup e compatibilidade em aparelho.

- v0.1.140 (CI117): o ZIP v0.1.139 foi entregue sem o diretório oculto `.github`, deixando `workflow.VERSION` em 0.1.138 na importação do código. Para TODA entrega futura usar exclusivamente `python3 tools/package_source.py --output /mnt/data/NOME.zip`, jamais um laço que ignore diretórios ocultos. O empacotador deve conter `.github/workflows/android-apk.yml`, validar o ZIP extraído e manter Gradle, workflow, metadados, Sobre/Novidades sincronizados. Regressão `tools/test_ci117_source_bundle_contract.py`. Esta correção só muda infraestrutura/versionamento; não afirmar compilação Gradle nem APKs aprovados sem CI.

- v0.1.141 (CI118): `VoiceIaPolicyTest.insertAndReplaceKeepOnlyOneVoiceWithoutTouchingMusic` falhou em `VoiceIaPolicy.merge` na JVM (456 testes, 1 falha), porque `GeminiAudioFiles.uri()` chamava `android.net.Uri.fromFile()` no mockable android.jar. Manter geração de URI `file:///...` via `java.net.URI` (JDK puro), compatível com JVM e Android, codificando espaço/acento. Preservar substituição da voz sem alterar faixa de música, caminho persistido, legenda e schemaVersion=4. JUnit cobre URI de arquivo Unicode; não afirmar APK pronto antes do próximo CI. VersionCode 142 e cinco APKs Release previstos.

- v0.1.142: a tela Vozes IA reutiliza `InlineVideoPreview(aspect)` de Legendas para manter a geometria, sem expor edição de texto ou posição nessa ferramenta; tempos mostrados em décimos usando `formatPipMs`, sem reescrever milissegundos das legendas. Cabeçalho compacto mantém Buscar vozes, Lite/Flash e Voz geral; linha abaixo apresenta Humores/estilos existentes e Gerar todas, sem botão Voz para todas duplicado. Aplicar voz/estilo em lote sempre confirma antes de alterar escolhas individuais e nunca chama Gemini até Gerar. Aviso `VoiceIaDisplayPolicy` indica quando o WAV passa do fim da legenda, sem cortar o áudio. `schemaVersion=4`, versionCode 143, cinco APKs no CI. Não afirmar build/export real sem Gradle/Android.

- v0.1.143: na Vozes IA, manter seis controles em uma barra única (Busca somente ícone com acessibilidade, modelo, voz geral, estilo, Gerar e Inserir). Evitar botões em forma de pílula no cabeçalho e cartões; preservar dados técnicos, legendas somente leitura, prévia, timeline e confirmações de cota. Diálogos de vozes/estilos alfabetizados por pt-BR com limite de altura e seleção atual; não mudar metadados da API. versionCode=144, schemaVersion=4, cinco APKs no CI. Build Android e teste físico ainda pendentes.

- v0.1.144: nova sincronização de Vozes IA calcula duração disponível pelo menor entre fim da legenda, início da próxima e fim do projeto, sem modificar legendas. O ajuste WAV offline é explícito, para 1,00×–1,25×, guarda original sem sobrescrevê-lo e deve oferecer escuta antes da troca na timeline; regenerações adicionais requerem confirmação de cota Gemini, metas de duração são aproximadas e nenhuma chamada é repetida automaticamente. Filtros de voz usam somente gênero/pitch retornados pela API, nunca inferência pelo nome; nomes amigáveis são só UI. SchemaVersion 4, músicas e cinco APKs Release preservados. Build e qualidade sonora física ainda pendentes.

- v0.1.145: somente a janela de seleção de vozes Gemini em Vozes IA foi redesenhada; manter Dialog com `usePlatformDefaultWidth=false`, filtros em linhas sem rolagem horizontal, seleção atual e pesquisa/limpar. Metadados de gênero/pitch sempre vêm da API, sem inventar. `versionCode 146`; schemaVersion 4 e demais fluxos do app intactos. Build Compose/Android e teste de rotação/tamanho de fonte no aparelho ainda necessários.

- v0.1.146: apenas UI da página Google Gemini. Seis ações de credencial em uma barra única, com alvos de toque >=48 dp e rolagem horizontal em largura insuficiente; nunca cortar o último item. Preservar confirmações de importação, cópia, exportação, remoção e teste real TTS, além de chave protegida sem revelar valor salvo no campo. Segurança/chaves/uso podem expandir, mas não omitir modelo, tokens, erros 429 ou histórico local. Contadores são eventos locais, sem representar saldo ou custo Google. Dados, contrato API, schemaVersion 4 e geração de cinco APKs preservados. Build Compose, acessibilidade e layout precisam ser testados no aparelho.

- v0.1.147: opções de saída 360/480/720/1080 no ExportScreen, SocialExportPolicy, ExportTaskCoordinator e VideoExportQuality; bitrates especificados por resolução/preset, 480p vertical arredondado para dimensão par, relatório mede saída real. Indicador deve mostrar somente progresso real do Media3; fases de preparar/salvar são indeterminadas e a velocidade varia. Tela final mostra três ações (Gerar descrição, Gerar com IA, Compartilhar); descrição/hashtags, copiar, modelo e consentimento Gemini ficam em pop-up; manter salvamento de rascunho, três ações secundárias e privacidade textual. Não alterar schemaVersion 4 nem cinco APKs; rodar CI/MP4 real para validar dimensões, áudio e UI.

- v0.1.148: tela Google Gemini separa status, campo protegido, ferramentas e histórico em cartões. Seis ações permanecem na barra com alvo >=48 dp e confirmação para copiar/exportar/remover. Múltiplas chaves têm cartões compactos e cadastro/edição dentro de `Dialog` com campos roláveis; não revelar chave armazenada, não registrar segredos. Não introduzir alternância automática sem confirmação, nem inferir saldo de créditos/tokens ausentes. Preservar schemaVersion=4, testes Android e 5 APKs Release no CI.

- v0.1.149 (CI125): em `GeminiSettingsUi.kt`, NÃO utilizar `Icons.Default.LockOutline`: símbolo não encontrado pelo compilador Kotlin no conjunto de ícones da configuração Compose atual. Usar `Icons.Default.Lock` para credencial protegida; verificar símbolos Material no Gradle antes de considerar build validado. O workflow 125 aprovou validações Python mas falhou em `compileDebugKotlin` e `compileReleaseKotlin`. VersionCode 150, schemaVersion 4, cinco APKs no CI preservados.

- CI126 (v0.1.150): os testes JUnit de exportação devem aceitar 360p/480p/720p/1080p e rejeitar resoluções fora da lista; não reintroduzir 480p como inválida. Alterações de resoluções exigem atualizar UI, ExportTaskCoordinator, testes JVM, testes de contrato, bitrate e documentação conjuntamente.

- v0.1.151: estimativas Gemini não são créditos/saldo. Configurar manualmente RPM, TPM de entrada e RPD por projeto/modelo com IDs reais; calcular por histórico local e função, mínimo de 5 amostras para média. Nunca atribuir dados antigos de “Projeto não informado” retroativamente, nem duplicar cota quando duas chaves pertencem ao mesmo projeto. Evitar reenvio de geração após falhas de rede ambíguas. Failover permanece opt-in para erros 429 e projetos distintos, agora pausando por modelo. Preservar chaves AES-GCM e schemaVersion=4, excluir limites e histórico do backup. Validar Gradle/Android em CI e projeto real antes de declarar saldo ou disponibilidade.

- v0.1.152 / CI128: a API GitHub Releases rejeita notas acima de 125000 caracteres. Preservar README/CHANGELOG/RELEASE_NOTES históricos, publicar somente resumo da versão atual via `tools/release_notes_for_github.py` (limite 80000 bytes UTF-8), e atualizar notas também quando a Release já existe. Manter os 5 APKs e seus checksums; não confundir falha de publicação com falha de build.

- v0.1.153: favoritos de vozes Gemini são preferências locais de ID público, independentes de chaves/credenciais; dar controle de estrela e filtro em mesmo seletor geral e individual. Salvar o nome público para reabrir com rótulo amigável, mas sempre enviar ID original ao Gemini. Progresso percentual conta apenas WAVs totalmente gerados em lote; uma única chamada TTS usa indicador indeterminado, porque a API não transmite percentual. Não alterar legenda, schemaVersion 4, áudio original ou lógica de cotas/failover. Build Android e teste visual reais continuam pendentes.

- v0.1.154: `GeminiQuotaForecast` agora distingue projeção da janela imediata RPM/TPM (`remainingNow`) de RPD diário no Pacífico (`remainingToday`); o campo legado `remainingByLocalLimits` representa apenas capacidade imediata e não é saldo diário. Não contabilizar chaves do mesmo projeto como cotas independentes, nem interpretar ausência de tokens como zero. O `GeminiLocalPacing` só espera RPM configurado na geração INTERATIVA de Vozes IA e interrompe quando RPD local manual atingido; espera é cancelável e não ocorre em background. `VoiceIaBatchPlanner` contabiliza WAVs existentes e compatíveis para evitar chamadas desnecessárias; áudio e legenda nunca são alterados implicitamente. Manter schemaVersion=4, cinco APKs e segurança das credenciais. Validar JUnit/Android real antes de declarar geração Gemini aprovada.

- v0.1.155: fila VoiceIa persistida com AtomicFile por projeto. Nenhum texto de legenda, chave Gemini, resposta ou mídia no manifesto; somente fingerprint e parâmetros públicos. Gravar IN_FLIGHT antes da chamada e READY apenas após salvar WAV/draft; ao reabrir IN_FLIGHT sem WAV válido exige REVIEW manual. Retomar PENDING e repetir REVIEW somente após confirmação explícita; nunca reiniciar automaticamente nem assumir que falha de rede não consumiu cota. Permitir descartar manifesto sem apagar WAVs/timeline e invalidar cues alterados. Limite de 500 itens e 1 MiB por manifesto. Não alterar schemaVersion 4, 5 APKs no CI, nem oferecer serviço em segundo plano. Build Android e testes reais pendentes.

- v0.1.156: checkpoints privados e atômicos por projeto/tarefa para legendas e descrição Gemini; a transcrição armazena apenas as legendas geradas, nunca mídia, prompt bruto ou chave. Resultado READY restaurável somente após toque explícito, fingerprint da mídia/cortes/áudios e prazo máximo de 7 dias. Em interrupção, IN_FLIGHT vira REVIEW; nunca repetir automaticamente geração incerta. Descrição salva rascunho local e tenta gravar no projeto, sem alterar MP4; recuperação após abertura usa mesmo vídeo/contexto/modelo. O painel de consumo agrupa por operação e classifica falhas por HTTP, sem estimar saldo oficial. Preservar schemaVersion 4, cinco APKs e controles de chave. Compilação Android e testes reais pendentes.

- v0.1.157: preço manual USD/1M é informação LOCAL por projeto e modelo, jamais cotação oficial; só calcular custo quando evento "ok" tem tokens de entrada E saída, e exibir quantidade não precificável. Eventos anteriores sem latência permanecem desconhecidos; medir tempo de chamada com relógio monotônico sem registrar prompts/mídia/chaves. Gráficos usam somente histórico local de até 500 eventos/90 dias; não inferir créditos, saldo real ou preço de cache/modalidades não registradas. Preservar schemaVersion 4, recuperação/fila, cinco APKs e CI; build Android e testes físicos ainda necessários.

- v0.1.158: Gemini Batch é uma ferramenta opcional EXCLUSIVAMENTE para TEXTO com 2 a 8 solicitações inline, plano pago reconhecido e consentimento por envio. Não implementar TTS/áudio/MP4 de forma implícita. Registrar estado REVIEW atomicamente antes do POST; nunca retry/alternância automática de projeto por incerteza, nem expor chave ou prompts no histórico. Apenas ID remoto, modelo, perfil, projeto e contagem ficam em SharedPreferences privada excluída de backup. Status e resultados inline são recuperados MANUALMENTE. API Batch tem cotas separadas, pode levar 24h e não garante preço para todos modelos. Preservar schemaVersion 4, cinco APKs e testes CI/Android reais.

- v0.1.159: Batch de texto vinculado às cenas Flow selecionadas, somente 2–8 por job, com consentimento/custo explícitos. Manter SHA-256 por cena+contexto+modo e identificador local, sem texto/segredo no registro; salvar REVIEW antes do envio e nunca repetir POST automaticamente. Leitura oficial do REST `output.inlinedResponses.inlinedResponses[]`; só oferecer aplicação sob revisão manual e fingerprint compatível, nunca se a cena tiver mudado. Permitir localizar/vincular jobs incertos somente com confirmação. Preservar Flow original, suporte standalone, schemaVersion=4, cinco APKs e testes Android pendentes.

- v0.1.160: painel de consumo apresenta resumo, modelos já usados e configurações unificadas. Explicações e gráficos detalhados são sob demanda. Preços de referência datados não significam leitura de cobrança nem escolha automática de plano; gratuito requer confirmação. Barra de sucesso = sucesso/tentativas. Preservar cotas manuais, Keystore, notas de Release e workflow dos cinco APKs.

- v0.1.161: o Estúdio de Cenas usa `FlowStudioStorage` separado do `VideoProject`/`FlowPromptDraft` e preserva `schemaVersion=4`. A tela antiga permanece em Avançado como `FlowLegacyPromptScreen`, inclusive refinamento individual/Batch. Nunca sobrescrever rascunho corrompido. Antes de qualquer `generateContent` (história, cenas, imagem), requerer confirmação; imagem escolhe modelo da listagem sob demanda da chave, envia somente referências escolhidas e solicita `aspectRatio=9:16`. Preço exibido é referência parcial datada, não cobrança. `FileProvider` expõe somente a pasta privada `flow_studio_v1`. ZIP SAF não exporta URI privada, chave ou vídeo. Confirmação de continuidade/Flow editável não é garantida. Manter cinco APKs, versionCode 162. Build Android real, SAF e teste com chave autorizada pendentes se não executados.

- v0.1.162: Estúdio usa roteiro guiado com campos detalhados recolhidos; manter geração Gemini sob consentimento por chamada e "Surpreenda-me" local sem gasto. Exibir operação ativa e progresso indeterminado; cancelamento não garante ausência de consumo. Cenas mantêm `dialogue` legado e adicionam `dialogueLines` (speaker/speech) e `durationSeconds` (estimativa para organização, nunca inserir no texto do prompt Flow). Preservar `schemaVersion=4`, catálogo e editor Flow legado, cinco APKs Release no CI. Build Android, layout e chamadas reais continuam pendentes até validação.

- v0.1.163: cada StudioScene corresponde a exatamente uma geração de clipe Flow; criação manual sem prévia aprovação de StudioStory, preservando o mesmo schema local v1 e VideoProject schemaVersion=4. Não gerar vídeo automaticamente, não inserir duração/proporção no prompt. Imagem e prompt são opções independentes, sempre sob consentimento antes de chamadas pagas.
- Seleção manual da chave Gemini é global para novas operações; fluxo Estúdio (texto, imagem e listagem de imagem) deve compartilhar GeminiCredentialStore e política GeminiKeyFailover apenas para HTTP 429 e com opt-in, entre IDs de projetos distintos. Erro 503, 408, rede, 4xx, JSON inválido ou resultado incerto jamais dispara nova geração. Histórico de consumo registra chave realmente tentada sem segredos. Não confundir falha de quota com problema de rede ou presumir cotas/cobrança.
- Compatibilidade: preservar editor Flow legado, SAF, fichas, vídeos vinculados, backups, cinco APKs Release, versionCode 164 e documentação. Validar build CI e Android real antes de afirmar integração Gemini verificada.

- v0.1.164: o Wizard principal do Estúdio usa 5 etapas Estilo → Personagens → Cenários → Cenas → Flow, com criação guiada e parâmetros opcionais recolhidos. `FlowStudioDraft` preserva schema 1, mas grava `wizardVersion=2`: mapas antigos 0→0, 1→3, 2→4; não sobrescrever rascunho corrompido. Não remover o editor manual antigo. `StudioReferenceLibrary` guarda imagens pessoais e fichas de personagens/cenários em armazenamento privado do aplicativo; biblioteca global sobrevive à exclusão do projeto, e copiar para história cria uma ficha independente com referência de imagem compartilhada. Imagem da galeria opcional, validada até 12 MB, sem permissões invasivas nem envio automático. Sugestões locais não usam API; enriquecer com Gemini somente após confirmação, registrar consumo e exigir revisão antes de aplicar. Cada cena continua correspondendo a UM clipe do Flow, com prompt próprio sem duração ou orientação, e a imagem não é requisito para copiar prompt. Exportar imagens de referência no ZIP sem chaves e sem URI privada. Atualizar versionCode 165 e cinco APKs Release, validar Gradle e Android antes de alegar funcionalidade real.

- v0.1.165: `SocialStore` mantém contas sociais APENAS como cadastros locais sem OAuth e publicações com confirmação manual, separado de `VideoProject` schemaVersion=4. Destinos Facebook Página e Perfil são independentes. Publicar nas redes após exportação ou Animar Imagens é fluxo assistido via ACTION_SEND/SAF, um destino por vez: chooser aberto NUNCA significa postagem publicada. Não duplicar automaticamente vídeo+conta; status CONFIRMED_MANUALLY requer declaração explícita. Métricas sem API são somente lançamentos MANUAIS, nunca estimar números automáticos. Não coletar credenciais sociais nem afirmar autenticação; Central de APIs contém links e exporta somente nomes e tipos de redes de cadastros, sem tokens ou vídeos. AtomicFile não deve sobrescrever catálogo corrompido, nem permitir URI file:// em publicação. Manter Gemini/Keystore, Editor e Wizard inalterados, versionCode 166, cinco APKs Release no CI. Instrumentação Android, SAF/compartilhamento e visual em aparelho ficam pendentes até execução real.

- v0.1.166: fase YouTube OAuth via Google Play Services AuthorizationClient, escopos youtube.upload/youtube.readonly somente após ação. Não guardar nem exportar token OAuth; somente ID público de canal no catálogo local. YouTube envia só após autorização, conferência do canal, privacidade escolhida e gravação atômica de UPLOAD_REVIEW ANTES de qualquer POST; CONFIRMED_BY_API somente após resposta com videoId válido. Falha incerta nunca reinicia upload nem marca publicado. Sessão de upload não é persistida nesta fase; verificar YouTube Studio antes de qualquer novo envio. Métricas youtube_api só via consulta autorizada em vídeo já confirmado, sem confundir manuais. Campos novos compatíveis com schema social 1 e schemaVideo 4; demais redes permanecem assistidas. versionCode 167, 5 APKs Release, não afirmar build Android sem CI.

- v0.1.167: Meta Página e TikTok são opcionais, em modo avançado com TOKEN OAuth temporário providenciado pelo usuário (nunca salvar, exportar, logar ou embutir client_secret), sem alegar login OAuth nativo. Meta: verificar Página vinculada (ID público opcional em schema social 1), consentimento, START/upload/FINISH de Reel; TikTok: consultar creator_info atual, mostrar privacidade e interações, permitir marcar conteúdo gerado por IA, iniciar FILE_UPLOAD em partes e consultar status por publish_id. Nunca equiparar FINISH Meta ou `publish_id` TikTok a publicação pública. Gravar UPLOAD_REVIEW atomicamente antes de qualquer solicitação de publicação; após transferência explicitamente aceita, usar REMOTE_SUBMITTED sem URL. Resultado incerto nunca permite retry automático, status remoto não confirmado vira revisão manual. Facebook Perfil/Kwai continuam manuais; preservar schemaVersion=4, YouTube OAuth anterior, Gemini, Wizard, 5 APKs Release; versionCode 168. Testes de API real/Android somente quando comprovados.

- v0.1.168: login Meta usa SDK oficial com App ID e Client Token públicos via CI, NUNCA App Secret; OAuth de usuário no SDK, Pages via `/me/accounts`, apenas IDs públicos persistidos em SocialStore. Tokens de Página exclusivamente em memória da sessão e jamais em backup/log/UI/JSON. Solicitar `pages_manage_posts` separadamente; somente Page token da Página vinculada e autorizada pode ser usado em envio confirmado, com UPLOAD_REVIEW pré-POST e sem reenvio após incerteza. `Facebook Perfil` continua assistido. TikTok: sem backend próprio HTTPS e verificação de assinatura/domínio não existe troca segura de code/token; NÃO inventar login nem colocar client_secret no APK. Preservar modo temporário TikTok e Meta, YouTube, Gemini, Wizard, schema 4, 5 APKs, versionCode 169. CI e testes Android reais ainda necessários.

- v0.1.169: fotos entram na faixa principal do editor como Clip(isImage=true,imageMimeType=...), nunca PiP nem MP4 intermediário. Seleção SAF com grant persistido, limites 24 MiB/24 MP, duração 1..30s e posição (início/antes/depois/final) sob confirmação. MediaItem.setImageDurationMs para player e Transformer, EditedMediaItem.setFrameRate(30) para exportação. Imagens não possuem áudio original: extração/ASR saltam foto preservando offsets; faixas de áudio vinculadas a Clip seguem ID, elementos globais posteriores avançam no tempo ao inserir ou redimensionar imagem. Projeto JSON schemaVersion 4 e default vídeo legados intactos. VersionName 0.1.169, versionCode 170, 5 APKs Release. Compilação e MP4 precisam teste no CI/aparelho antes de garantia.

- v0.1.170 (CI143): `ClipMediaItems.playback` deve declarar `@androidx.annotation.OptIn(UnstableApi::class)` localmente antes de chamar `MediaItem.Builder.setImageDurationMs`. Não suprimir `UnsafeOptInUsageError` nem desativar lint; o erro do workflow 143 ocorreu apesar de `:app:assembleRelease` ter passado. Conservar a imagem na timeline, JSON schemaVersion=4 e 5 APKs. Versão 0.1.170 / versionCode 171.

- v0.1.171: Cortar e unir é um editor visual de uma tela, com preview amplo, régua de miniaturas, toque e arrasto para buscar, alças roxas para aparar e amarelas para selecionar a exclusão. Dividir, Aparar e Remover ficam visíveis; Pronto retorna ao editor. Remoção interna deve separar trechos sem alterar mídia original, preservar transições e clip-audio, corrigir tempos globais de legendas e PiP, solicitar confirmação e nunca deixar projeto sem clipes. Ajuste preciso, mover, excluir um clipe e refazer ficam em Mais. Undo/redo de até 15 ações. Preservar projetos schemaVersion=4, fotos, Meta, Gemini, Flow, cinco APKs, Media3 OptIn da 0.1.170, versionName 0.1.171/versionCode 172. Ainda executar CI e testes reais no Android.

- v0.1.172: editor tem timeline única com faixas de Vídeo, Imagem, PiP, Áudio, Vozes e Legenda em escala temporal comum; fotos são CLIP isImage no projeto principal, nunca um segundo overlay no render. Mantenha ações de transição, seleção, arrasto do áudio global e edição dos clipes. Imagem usa DeviceMediaBrowser/GalleryScope.IMAGES_ONLY com SAF alternativo e cópia privada via FileProvider antes de inserir; não destruir arquivos originais nem invalidar projetos legados.
- v0.1.172: DiagnosticRecorder.api contém somente serviço, operação controlada, modelo público validado, HTTP, categoria, latência e tokens realmente retornados, nunca chave, token, URL, prompt, corpo HTTP ou ID privado. Pistas ACTION project_saved são amostradas somente no LOG, não no salvamento do projeto. Preservar schemaVersion=4, 5 APKs, versão 0.1.172/versionCode 173. Testes Gradle/Android são obrigatórios antes de afirmar APK validado.

- v0.1.173: ao validar fotos com `BitmapFactory.Options(inJustDecodeBounds=true)`, `decodeStream` retorna `null` normalmente mesmo quando dimensões foram lidas. Verificar separadamente o retorno de `openInputStream`; aceitar imagens pelas dimensões positivas e limites definidos, nunca pelo `Bitmap?` retornado. Diagnóstico `image_import` de 05/11/2026 confirmou duas falhas em `ImageClipImport.inspect`. Teste Android com JPG/PNG e imagem corrompida é obrigatório no CI/aparelho; preservar cópia durável `FileProvider`, galeria integrada, schemaVersion=4, 5 APKs e versionName 0.1.173/versionCode 174.

- v0.1.174: timeline principal é editável em gestos com seleção por toque, centro para mover/reordenar e bordas para aparar. Salvar ao soltar; Zoom 1–8× e histórico de 15 estados. Clipes Vídeo/Imagem permanecem sequenciais sem lacunas: mover reordena, duração usa fonte original; imagens permitem 1s..15min. PiP e áudio/voz não vinculados podem mover/aparar respeitando fonte/projeto. Áudio vinculado não pode ser desancorado silenciosamente. Não permitir PiP novo colidindo sem autorização.
- `Overlay.sourceStartMs` opcional default 0 preserva JSON schemaVersion=4 e deve orientar **ambos** player PiP e as sequências de vídeo/áudio no exportador, bem como painel PiP e mídia substituída. Não esquecer opt-in Media3 nas chamadas. Cues contidas acompanham clipe reordenado; cues atravessadas mantêm horários e exigem aviso. Continuar respeitando galeria integrada, diagnóstico seguro, cinco APKs CI, Keystore e projetos antigos.
- Não declarar gestos, compilação ou sincronismo audiovisual comprovados antes de Android/CI. Testar fontes curtas, PiP movido/aparado, retomada dos projetos, áudio e legendas.

- v0.1.174 (complemento): não alterar início/fim do recorte enquanto áudio/legenda/PiP inteiramente contidos forem descartados sem aviso; bloquear e pedir movimentação prévia. Durante arrasto, pausar reprodução e suspender atualização automática do cursor. Encaixe opcional 350ms, desligável; alterações da timeline geram 1 snapshot por gesto, nunca por frame.

- v0.1.175: o componente TimeDigitsField jamais deve limpar o horário automaticamente no onFocusChanged; selecionar o valor existente e permitir edição com botão Aplicar, preservando a validação numérica e o cursor. Não reintroduzir `digits = ""` no foco.
- PiP da v0.1.175: modo de enquadramento opcional `Overlay.fitMode` (fit/fill) assume fit em JSON legado, sem migração de schemaVersion 4. Geometria única na prévia/colisões/exportação; limites de escala 5%-150%, sem margem fixa. Modo Preencher recorta sem deformar; PiPs que colidem precisam aprovação como antes. Nunca apagar `sourceStartMs`, `opacity` ou `overlapWith`.
- Linha do tempo: só linhas com conteúdo e Vídeo base, porém menu Adicionar deve permitir TODOS os tipos; esconder não altera dados/exportação. Cursor acompanha linhas exibidas, sem altura fixa de seis faixas.
- Transições: manter nomes legados e os cálculos Media3; seis efeitos iniciais são os existentes e os outros ficam em Ver todos. Não alegar dissolvência real ou virada 3D; tais efeitos exigem outro processamento e teste físico.
- Editor de imagem de fundo com zoom/recorte livre continua planejado. Validar build Kotlin/Compose, Lint Media3 e MP4 no CI/Android antes de chamar nova geometria de comprovada.

- v0.1.176: imagens da faixa principal ganham `Clip.imageFrameMode` (`fit`/`fill`), `imageZoom` (1–3), `imagePanX/Y` (-1..1) com defaults seguros em JSON legado e schemaVersion 4 preservado. `ImageFraming.resolve` é fonte única da matriz Compose/Media3; proibir crop/deslocamento aplicado silenciosamente em fotos antigas. Edição é rascunho até Salvar, com opção Cancelar e desfazer; arquivo de foto original nunca modificado.
- v0.1.176: a prévia usa aspecto do primeiro vídeo do projeto ou 9:16 se só há fotos. A exportação vertical com transformação de foto já explicitada não deve sofrer crop global adicional. Para destinos que não usam o mesmo aspecto da prévia, avisar limitação e testar em dispositivo.
- v0.1.176: Media3 Transformer 1.11.1 NÃO suporta `crossfading video or audio tracks` em Composition; manter transições anteriores e não declarar dissolvência real/virada 3D como implementadas. Verificar Lint, CI e MP4 real antes de considerar fidelidade certificada.
