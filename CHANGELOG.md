# ALStudio · versão 0.1.527 — Movimento na transição

Base 0.1.526. Novo interruptor por junção, desligado por padrão: usa o vídeo que sobrou fora do corte durante a transição, em vez de quadro parado. A faixa de apoio continua sem áudio e a duração do projeto não muda. O trecho usado pode mostrar algo que foi cortado. Sem sobra, o quadro continua parado. Projetos antigos abrem com a opção desligada. SDK 36, versionCode 528, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.526 — Corte mais limpo

Base 0.1.525. Removido o botão Ver resultado, porque o play já reproduz a parte mantida. A lista de trechos passa a usar o mesmo formato de tempo da tela. SDK 36, versionCode 527, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.525 — Corte mais fácil de entender

Base 0.1.524. Botões renomeados (Começar aqui, Terminar aqui, Separar em 2, Apagar um pedaço, Ver resultado, Salvar), tempos em segundos, instrução e dica quando não dá para separar, velocidade e repetição no menu. SDK 36, versionCode 526, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.524 — Corte mais preciso

Base 0.1.523. Na tela de corte, os passos de 1 s deram lugar a 0,1 s, e os botões de quadro passam a mostrar o nome. Segurar qualquer um repete o passo após 400 ms. SDK 36, versionCode 525, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.523 — Botões maiores na exportação

Base 0.1.522. Opções com 92 dp de altura e ícone de 40 dp em cima do texto; teste e engasgos com 88 dp; mais espaço entre as seções. A tela continua rolando em aparelhos menores. SDK 36, versionCode 524, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.522 — Ícones na exportação

Base 0.1.521. A seção recolhível saiu e as opções ficam à mostra, com ícones em qualidade, formato, tamanho, volume, teste e engasgos. O diagnóstico do último MP4 continua sob um botão. SDK 36, versionCode 523, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.521 — Exportação simplificada

Base 0.1.520. A tela mostra nome, qualidade, formato e tamanho estimado em MB. Compressão, volume, teste de trecho, engasgos e diagnóstico ficam em Opções avançadas. 720p passa a ser o padrão, inclusive para quem tinha 1080p salvo; a escolha em Configurações continua valendo depois. SDK 36, versionCode 522, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.520 — Efeitos em cards

Base 0.1.519. Os botões de efeito viraram cards retangulares em rolagem lateral, cada um com miniatura animada usando as cenas da junção. A exportação não mudou. SDK 36, versionCode 521, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.519 — Dissolver com zoom

Base 0.1.518. Nova transição que mistura as cenas com aproximação de até 6%, sem abrir bordas, com o mesmo cálculo na animação e na exportação. Duração inicial de 500 ms. Legendas, marca d'água e PiP não são ampliados. SDK 36, versionCode 520, sem novas dependências. Compilação do APK e teste no aparelho pendentes.

# ALStudio · versão 0.1.518 — Painel de transição simplificado

Base 0.1.517. A prévia renderizada deu lugar a uma animação com o último e o primeiro quadro das cenas, usando o mesmo cálculo de movimento e mistura da exportação. Saíram os formatos de saída, o som e os controles duplicados. A exportação dos efeitos não mudou. SDK 36, versionCode 519, sem novas dependências. Compilação e teste no aparelho pendentes.

# ALStudio · versão 0.1.517 — Telas padronizadas

Base 0.1.516. Cabeçalho comum (com subtítulo e ações) em Diagnóstico, Áudio do clipe, Descrição e hashtags, Central de Vozes, Vozes IA, Exportação, Configurações de canais, Compartilhar arquivos e Abrir no ALStudio. Compartilhar arquivos e Músicas usam o tema e os formatos do aplicativo, preservando AMOLED. Margens laterais de 16 dp. SDK 36, versionCode 518, sem novas dependências. Compilação e teste visual no aparelho pendentes.

# ALStudio · versão 0.1.516 — Diagnóstico de encerramentos

Base 0.1.515. O registro PROCESS_EXIT passa a informar o estado do processo (foreground, foreground_service, visible, background), a memória RSS em MB e o horário real do encerramento. Somente dados técnicos, sem mídia ou texto do usuário. SDK 36, versionCode 517, sem novas dependências. Compilação e teste no aparelho pendentes.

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

# ALStudio · versão 0.1.435 — Canais compactos e miniaturas automáticas

Base exclusiva 0.1.434. Refina a central de Canais com foco em densidade e leitura rápida: a visão geral do canal passa a mostrar inscritos, visualizações e publicações na mesma linha; publicações recentes exibem miniaturas automáticas e acesso direto aos detalhes; a lista de vídeos inicia com miniaturas ligadas e cabeçalho mais compacto; a tela de detalhes tenta carregar a miniatura automaticamente e permite nova tentativa só quando falhar. Comentários e Analytics permanecem manuais, com texto mais claro deixando explícito que não atualizam sozinhos após a configuração. Sincronização automática do canal continua restrita aos totais públicos já vinculados, preservando separação entre dados públicos, privados e históricos locais. SDK 36, versionCode 436, sem dependências novas nem alteração das credenciais. Próxima rodada: revisão fina da UX restante de Canais e correções surgidas após uso real.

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

# ALStudio 0.1.313 (2026-11-18)

- Ao receber HTTP 404, 429 ou 503 na geração do Transcribe, tente uma vez o Gemini 3.5 Flash-Lite com a chave ativa. Não peça um modelo mais pesado, não troque o perfil e não repita uploads.
- O modo alternativo transcreve áudio e estima horários por frase. O app rejeita respostas inválidas, sinaliza a aproximação e mantém revisão antes de aplicar.
- O teste em Serviços e APIs mostra qual modelo funcionou. Vosk segue disponível offline.

Validação em [docs/VALIDATION_0.1.313.md](docs/VALIDATION_0.1.313.md).

# ALStudio 0.1.312 (2026-11-18)
 
- Defina o Gemini 3.5 Transcribe como padrão nas legendas automáticas em **Serviços e APIs → Gemini**. O Vosk continua disponível e o envio ao Gemini ainda exige confirmação.
- Teste a chave com uma amostra de voz incluída no app e exporte o relatório se houver falha. O modo de teste não usa seu vídeo nem seu microfone.
- Áudio WAV pequeno pode ir diretamente na requisição de transcrição. Arquivos maiores continuam pelo upload dedicado.

Validação em [docs/VALIDATION_0.1.312.md](docs/VALIDATION_0.1.312.md).

# ALStudio 0.1.311 (2026-11-18)

- **Gemini:** troca limitada para modelo compatível em revisão, descrição, roteiro, análise visual, voz avulsa e casos confirmados de modelo ausente antes de criar um lote. Não reenvia automaticamente pedidos de resultado incerto.
- **Diagnóstico:** mostra quando outro modelo é tentado e exporta relatório local sem chave, texto nem mídia. Transcrição com horários não troca de modalidade.

Validação em [docs/VALIDATION_0.1.311.md](docs/VALIDATION_0.1.311.md).

# ALStudio 0.1.310 (2026-11-18)

- **Uma linha:** a prévia, a galeria e o MP4 usam o mesmo desenho para cada legenda. Frases longas encolhem sem virar duas linhas. Em horários sobrepostos, só uma legenda aparece.
- **Diálogos:** SRT e TXT lado a lado. Revisão de português mostra as ações principais e os erros com mais clareza, sem alterar as opções do Gemini.

Validação em [docs/VALIDATION_0.1.310.md](docs/VALIDATION_0.1.310.md).

# ALStudio 0.1.309 (2026-11-18)

- **Sincronia do MP4:** legendas, palavras animadas e marca de texto usam o horário do quadro já convertido pelo Media3. Não somar de novo a duração da abertura ou dos clipes anteriores.
- Projetos, áudio, visual das legendas e arquivos SRT/TXT não são modificados.

Validação em [docs/VALIDATION_0.1.309.md](docs/VALIDATION_0.1.309.md).

# ALStudio 0.1.308 (2026-11-18)

- **Legendas:** SRT usa o tipo SubRip no seletor Android e tem opção de salvamento direto em Downloads. TXT passa a incluir os mesmos horários.
- **Revisar português:** após HTTP 503, oferece nova tentativa ou outro modelo mediante toque. Copiar as legendas com horários não usa a API.

# ALStudio 0.1.307 (2026-11-17)

- **Legenda:** revisão de português com Gemini, diferenças selecionáveis e desfazer. Envia apenas texto, mantém os horários da fala e não altera nada sem confirmação.
- **Online:** pedido REST atualizado, erro com etapa/código e ajuda compacta. O diagnóstico registra apenas categorias e números.
- **Exportação e Transição:** alternar proporção não reduz bitrate. Atalho 1080p / 28 Mb/s e medidas reais do MP4. Prévia curta para corte simples e tempos máximos separados para renderização e reprodução.

# ALStudio 0.1.306 (2026-11-17)

- **Build 262:** o teste de regressão separa o padrão de 14 sp ao importar SRT do modelo karaokê rosa de 20 sp, contorno 4 e sombra 1.
- O estilo novo, a lista de cinco modelos e o ajuste de voz da versão anterior foram preservados.

# ALStudio 0.1.305 (2026-11-17)

- **Legendas:** só cinco modelos de fábrica, sem limitar a lista de falas. Atalhos de Nova, Automáticas e Personagens nas barras de ícones.
- **Karaokê rosa:** letras maiores e pesadas, contorno negro e tarja rosa na palavra ativa. Estilos já salvos não são migrados.
- **Vozes IA:** tentativa local de encaixar o áudio no tempo da legenda, sem nova chamada ao Gemini. “Inserir” conta só versões ainda não colocadas na timeline.

# ALStudio 0.1.304 (2026-11-17)

- **Legendas:** cinco por página, com busca e timeline integrais. Importar SRT, exportar, editar todas, estilos por personagem e apagar todas ficam em uma faixa de ícones.
- **Vozes IA:** a inserção de falas geradas limita a 10% o volume original dos clipes de vídeo que cruzam essas falas. Música, outras faixas, legendas e arquivos originais continuam intactos.
- **Não mostrar novamente:** opcional nas confirmações de prévia e inserção. Preferência local e reversível. Não elimina validações, não inicia requisições sozinho e não remove a confirmação de exclusão.

# ALStudio 0.1.303 (2026-11-17)

- **Áudios do aparelho:** uma lista pesquisável, com os arquivos mais recentes primeiro, sem precisar abrir pastas.
- O novo seletor aparece no áudio do clipe, nas faixas, na música, no editor de áudio, nas referências de voz e no reparo de áudio. O seletor da clonagem destaca somente WAVs na lista.
- **Procurar arquivos** permanece disponível para nuvem, arquivos não indexados e quando o Android não concede permissão. Os originais não são alterados.

# ALStudio 0.1.302 (2026-11-17)

- **Polly:** teste de conexão usa apenas o filtro de idioma principal pt-BR, sem o parâmetro opcional de vozes bilíngues. Paginação mantém o token codificado.
- Respostas de erro exibem apenas status, código reconhecido e orientação local, sem chaves, tokens ou texto bruto devolvido pela AWS.

# ALStudio 0.1.301 (2026-11-17)

- **Amazon Polly em português:** credenciais em um cartão, opções avançadas recolhíveis e testes logo abaixo das chaves.
- **Testar conexão** consulta as vozes pt-BR sem sintetizar áudio. **Testar voz** pede confirmação do consumo estimado e reproduz o MP3 se a AWS responder.
- Testes funcionam com as chaves preenchidas antes de salvar ou com as credenciais já salvas. O armazenamento protegido, os limites locais e o histórico continuam disponíveis.

# ALStudio 0.1.300 (2026-11-17)

- **Entrada de logo e fotos PiP:** as imagens das camadas superiores passam a ser desenhadas sobre o quadro já composto. A entrada atrasada do logo não cria uma trilha de vídeo extra.
- Intervalo, posição, tamanho, opacidade e ordem das camadas preservados. Vídeos PiP e fotos abaixo deles mantêm o método anterior.
- Áudio, transições, FPS configurado e diagnóstico de engasgos não foram alterados.

# ALStudio 0.1.299 (2026-11-17)

- **Analisar engasgos:** aparece na tela de exportação e no painel de vídeo salvo. Compare até cinco segundos de um clipe com o MP4 e com um teste isolado do mesmo trecho.
- **Relatório local:** identifica padrões em que um quadro volta na sequência. Distingue repetição normal por conversão de FPS e sinaliza quando a amostra é inconclusiva.
- O teste fica no cache e é apagado ao terminar. Não altera o projeto, o MP4 selecionado, áudio, transições ou exportação normal.

# ALStudio 0.1.298 (2026-11-17)

- **Timeline:** régua de 48 dp e alça maior. Toque para ir até um ponto ou arraste para revisar. Durante o gesto, a prévia pausa e o horário aparece junto da alça. As pistas mantêm os gestos de edição.
- **Diagnóstico local:** distingue fotos da faixa principal, imagem de PiP e vídeo de PiP. Registra falhas de abertura, decodificação e reprodução nos respectivos fluxos. Na transição, diferencia planejamento, quadros de apoio, renderização e reprodução.
- Projetos, mídia original, esquema de dados e assinatura preservados.

# ALStudio 0.1.297 (2026-11-17)

- **Transições:** Corte direto, Dissolver, Empurrão lateral e Fade preto. Aplicar a todos fica ao lado do botão de som. Efeitos antigos em projetos existentes continuam sendo renderizados.
- **Diálogo:** o lado de apoio de Dissolver e Empurrão usa um quadro junto ao corte quando a mídia tem áudio, para não exibir movimento de fala deslocado fora do trecho principal. Não altera a posição do áudio, os trechos nem a duração da montagem.
- **Build 253:** atualizados os quatro testes de legenda que ainda exigiam a contagem anterior à inclusão de Uma palavra por vez.

# ALStudio 0.1.296 (2026-11-17)

- Removidos Estúdio de Cenas e Animar Imagens, incluindo telas, atalhos, rotas e código exclusivo. A galeria de fotos do editor, legendas, marca d’água, exportação e Estúdio de Voz continuam.
- A atualização não apaga vídeos, projetos ou arquivos antigos. Rascunhos exclusivos dos módulos removidos podem permanecer no aparelho, mas não abrem mais no app. Metadados legados embutidos em projetos do editor continuam no JSON.

# ALStudio 0.1.295 (2026-11-17)

- **Legendas:** novo estilo Uma palavra por vez, sem tarja ou caixa alta automática. Usa horários individuais; quando não existem, mostra que a sincronia é estimada. Karaokê e efeitos legados mantidos.
- **Prévias:** a legenda ao vivo usa a posição real do player. O loop da junção mantém narração, música e tempos originais da montagem. Original, 9:16 Ajustar e 9:16 Preencher estão disponíveis. A renderização da prévia de junção pode levar mais tempo em projetos longos.
- **Projetos:** quatro ações na saída do editor. Rascunho cria um projeto independente com nome escolhido. Cópias privadas acessíveis podem ser reutilizadas entre projetos, sem o aviso de sucesso repetitivo.
- **Diagnóstico e atualização:** botões na mesma linha, notas da atualização com versões puladas quando disponíveis, eventos de prévia e transcrição sem conteúdo pessoal. Mensagem do instalador não aparece durante o download.

# ALStudio 0.1.294 (2026-11-17)

- Corrigido o erro de inferência de tipos no workflow 250 durante a compilação Kotlin Debug e Release. O planejador compara o nome do efeito com a lista de efeitos, não com a lista de junções que está construindo.
- Mantidos Dissolver, Empurrão lateral, os efeitos anteriores, a prévia renderizada e os horários existentes. Adicionado teste de projeto com efeito legado e moderno em junções consecutivas.

# ALStudio 0.1.293 (2026-11-17)

- **Transições:** o marcador entre clipes abre um painel inferior com Dissolver, Empurrão lateral nos dois sentidos, Corte direto e Fade preto. Os efeitos legados ficam em Mais efeitos.
- **Prévia da junção:** vídeo temporário local em loop, renderizado pelo exportador, com opção de ouvir o som dos clipes. Até 1,1 s de contexto por lado. Não publica nem salva na galeria.
- **Relógio preservado:** a transição não desloca legendas, PiP, narração ou música. Usa sobras da fonte quando disponíveis e quadros de apoio nos lados sem folga. A composição com duas fontes sai em SDR.

# ALStudio 0.1.292 (2026-11-17)

- **Cortar vídeo:** Marcar início e Marcar fim na tela principal, com alças e duração da parte mantida. A régua usa o intervalo do clipe atual, inclusive se já foi cortado antes.
- **Prévia:** reproduz uma vez só a seleção. Navegação aproximada por quadro substitui os pulos grandes. A prévia não altera a mídia.
- **Edição:** Dividir aqui permanece como ação secundária. Remover trecho só aparece depois de selecionar o intervalo a retirar. Pronto aplica as marcações sem regravar os originais.

# ALStudio 0.1.291 (2026-11-17)

- **Editor sem módulo social:** retirados aba Redes, contas, métricas, histórico integrado, botão Publicar vídeo e integrações de envio e autenticação.
- **IA e voz:** Google Gemini, Amazon Polly e ElevenLabs continuam acessíveis. Legendas, sincronia labial, dublagem e Estúdio de Voz não foram removidos.
- **Exportação local:** Original e Vertical 9:16 continuam. Abrir ou compartilhar pelo Android não usa integração de rede social do app. Descrições e hashtags continuam como dados locais do projeto.

# ALStudio 0.1.290 (2026-11-17)

- **Linha do tempo:** pistas preenchidas no topo e pistas vazias compactas com atalhos abaixo. Música vazia vai para a última posição. A ordem usa somente as alterações aplicadas, sem mudar durante a edição de um clipe.
- **Espaçamento:** régua e margens mais compactas. Em telas baixas a área de pistas permite rolar, sem alterar o enquadramento da prévia.
- **Velocidade:** um único botão reúne as opções da prévia, sem mudar a exportação.

# ALStudio 0.1.289 (2026-11-17)

- **Linha do tempo:** horário atual/total, zoom, encaixe e histórico reunidos acima da régua. O horário abre um painel inferior com campo Ir para e atalhos Início e Fim. Ir para não muda a duração nem o histórico do projeto.
- **Ferramentas:** Vídeo e Foto abrem a galeria pela barra inferior rolável. O menu Adicionar saiu do cabeçalho. PiP continua em Camadas e os atalhos nas próprias faixas permanecem.
- **Tela estreita:** encaixe e, se necessário, zoom passam a Mais opções. Desfazer e Refazer ficam acessíveis diretamente.

# ALStudio 0.1.288 (2026-11-17)

- **Legendas automáticas:** escolha Offline · Vosk ou Online · Gemini nos cards. Um painel reúne fonte, intervalo, progresso e revisão. A explicação longa pode ser lembrada, mas o botão de envio do áudio continua explícito.
- **Fonte e sincronia:** use o áudio dos clipes ou uma faixa de narração no tempo original do projeto. Preserve os tempos do karaokê ao revisar pontuação e maiúsculas. Palavras alteradas ficam marcadas para revisão.
- **Revisão por trecho:** ouça a fonte, veja o clipe e a legenda, confira os tempos pelo áudio ou revise os quadros da boca. Refaça um intervalo sem descartar as demais legendas. A recuperação Gemini não exige nova transcrição.

# ALStudio 0.1.287 (2026-11-17)

- **Sincronia labial** em Legendas → Automáticas. A consulta opcional ao Gemini envia apenas quadros amostrados da faixa principal, mediante ação explícita. Revise até quatro legendas por análise, compare quadros e aceite somente as sugestões que quiser.
- **Proteção de sincronia:** pequenos ajustes no início e fim da legenda não mexem no áudio, no texto, nos estilos nem no tempo de cada palavra do karaokê. Incerteza, fotos, transições e sobreposições não viram ajustes automáticos. Desfazer restaura a edição em lote.

# ALStudio 0.1.286 (2026-11-17)

- **Estúdio de Voz:** interpretação Automática por padrão, com sugestão local de tom e amostra curta opcional. IA do roteiro usa um modelo Gemini de texto separado do modelo/voz TTS, mediante confirmação. O roteiro só é trocado ao aceitar a proposta.
- **Tempo:** previsão conservadora arredondada para cima, em segundos ou minutos. Mostra o tempo medido no WAV ao concluir.
- **Narração por cenas:** janelas de 7 s, 10 s ou dos clipes. Cada trecho fica salvo antes da próxima chamada. Retomar processa só pendências. Trechos maiores que a janela podem ser refeitos, e a montagem local preserva os inícios sem cortar a fala.
- **Cota:** indica progresso parcial, distingue limite diário configurado no app de 429 genérico e só anuncia cota diária Gemini mediante identificação na resposta.

# ALStudio 0.1.285 (2026-11-17)

- **Linha do tempo:** vídeo, imagem e PiP em 34 dp, áudio/música/vozes em 28 dp e legendas em 24 dp. Ícones menores com nomes, transições marcadas no corte e texto da legenda quando selecionada.
- **Música:** faixa visível mesmo vazia. Toque no áudio avulso e em **Mover para Música** para preservar início, recorte e volume sem criar outra cópia. Requer confirmação se já houver música e suporta Desfazer.
- **Régua:** termina no fim do projeto. Se o último clipe selecionado tiver material para alongar, **Estender final** revela temporariamente o espaço para puxar a borda direita.

# ALStudio 0.1.284 (2026-11-17)

- **CI 241:** ajusta o teste de equivalência entre SRT e legenda clássica para usar a importação real e o padrão 14, removendo o valor 12 usado equivocadamente no cenário de padrão.
- **Regressão:** confirma que o tamanho 12 continua funcionando quando escolhido de forma explícita. Não muda o comportamento do editor, os dados dos projetos ou a assinatura dos APKs.

# ALStudio 0.1.283 (2026-11-17)

- **Tamanho:** 14 como padrão de novas legendas manuais, SRT, Vosk e Gemini. Ajustes manuais e tamanho de legendas salvas são preservados.
- **Prévia:** Compacta, Ampliada e Como vai exportar. O modo em tela cheia usa o exportador real, com MP4 temporário privado, escolha Original/Vertical, Play/Pausa e barra de posição.
- **SRT:** importar com horários originais ou conferir a fala do vídeo/uma faixa de áudio com Vosk ou Gemini. A importação preserva o texto e os trechos sem correspondência confiável. O uso online é explícito.
- **Karaokê:** estilos novos com contorno 2 e sombra 0. Espessura e deslocamento de sombra do karaokê passam a ser relativos ao tamanho das letras na prévia e no MP4.

# ALStudio 0.1.282 (2026-11-17)

- **Música:** opção própria na barra do editor e em Linha do tempo → Adicionar. O pop-up usa o mesmo fluxo do Áudio, com escolha, início, alcance, volume e confirmação. A faixa musical é única e separada de Áudio e Vozes IA.
- **Posição e mixagem:** a nova música toca uma vez, até onde couber no projeto. Músicas antigas configuradas para repetir desde o início continuam assim se o arquivo e a posição forem mantidos. A prévia e a exportação respeitam a posição.
- **Linha do tempo:** faixas de 44 dp (antes 52 dp) e régua de 26 dp. Os gestos das demais faixas e o zoom continuam disponíveis. Para reposicionar a música, toque nela e edite o início.

# ALStudio 0.1.281 (2026-11-17)

- **PiP:** seletores em uma linha com o botão de adicionar. Painel em lista para posição, tamanho, duração e opacidade, com uma seção por vez. Mídia e som do PiP de vídeo no menu de opções.
- **Prévia de Camadas:** ocupa a altura livre sem cortar o quadro. Ampliação mantém os controles de reprodução e dá mais espaço ao vídeo.
- **Marca d’água:** paleta de cores, entrada hexadecimal opcional e seis fontes com amostra do próprio texto. Estilo recolhe tamanho, opacidade, contorno, sombra e padrões.
- **Duração da marca:** projeto inteiro ou clipe específico. O vínculo acompanha o clipe ao ser reordenado. Projetos antigos continuam com a marca no projeto inteiro.

# ALStudio 0.1.280 (2026-11-17)

- **Áudio no editor:** escolha um arquivo, confira duração e alcance, informe o início e ajuste o volume. A faixa toca sem reiniciar entre clipes. Se o projeto acabar antes do áudio, o pop-up avisa quanto cabe. O arquivo original é preservado.
- **Vozes IA:** permanece separada, com geração por legenda. A revisão em lote identifica legendas cujas falas não couberam.
- **Camadas:** marca d’água com prévia e painéis de Texto, Posição, Tamanho e Aparência. Os atalhos do PiP deixam margem de 4% do lado menor do quadro quando houver espaço. Arraste e projetos existentes mantêm suas regras.
- **Rascunho interrompido:** Descartar rascunho à esquerda e Recuperar edição à direita, na mesma linha.

# ALStudio 0.1.279 (2026-11-17)

- Barra do editor: Cortar, Transição, Legendas, Áudio, Vozes IA e **Camadas** (PiP + Marca d'água em abas); o atalho solo de Marca d'água saiu da barra. Os dados do projeto não mudam (overlays e textWatermark continuam separados).
- Música (navegador de áudios do aparelho) fica para a próxima versão; nenhum botão sem função foi adicionado.

# ALStudio 0.1.278 (2026-11-17)

- Correção de CI: `FrameSnapshotProject` referenciava `VideoExportQuality`, que não entra na compilação isolada de `test_frame_snapshot_project_266` (kotlinc no CI): "unresolved reference 'VideoExportQuality'". `snapshotTier` agora vive em `FrameSnapshotTiming`, sem dependências.
- O contrato 276 passou a proibir `VideoExportQuality` em `FrameSnapshotProject.kt`. Teste kotlinc não roda no ambiente local; foi validado só pelo CI.

# ALStudio 0.1.277 (2026-11-17)

- Exportar: só 720p e 1080p na interface (o coordenador segue aceitando 360p/480p de projetos antigos, que abrem em 720p); sem "Detalhes e compatibilidade"; estimativa por projeto e por minuto no rodapé.
- Destino virou Formato: Original ou Vertical 9:16 (Shorts, Reels e TikTok eram idênticos no código); a prévia de enquadramento só aparece no formato vertical.
- Ordem: Resolução, Compressão, Formato, resumo de áudio/legendas. Compilação Android pendente.

# ALStudio 0.1.276 (2026-11-17)

- Print (botão de câmera): o quadro composto (PiP, legenda, marca d'água) usa `snapshotTier` (480/720/1080, sem perder detalhe) — antes resoluções como 540p/576p não tinham bitrate e o print falhava.
- Quadro composto renderizado com perfil Máxima e keyframes a cada 0,5 s para o quadro pedido não cair em quadro P comprimido.
- `VideoFrameSaver` extrai em ARGB_8888 (API 30+). Compilação Android e teste físico pendentes.

# ALStudio 0.1.275 (2026-11-16)

- `SubtitleTimingRefiner.refineWords`: cada palavra (karaokê) é ajustada às bordas reais de fala em janela de ±120 ms; tudo-ou-nada por legenda (mantém o original se ficar incoerente).
- Novo "Ajustar sincronia" (Legendas > Automáticas): `SubtitleGlobalShift` move todas as legendas e tempos de palavra por ±50/100/500 ms (até ±5 s), limitado ao vídeo, com desfazer em lote.
- Mensagem de desfazer em lote agora é genérica. Compilação Android e teste físico ainda pendentes.

# ALStudio 0.1.274 (2026-11-16)

- Legendas Gemini: o WAV enviado ao ASR agora é alinhado aos timestamps do contêiner (preenche início tardio e lacunas com silêncio) e a reamostragem usa média por grupo; antes a fala podia parecer mais cedo no áudio enviado.
- Novo `SubtitleTimingRefiner`: estima deslocamento global (até ±600 ms) e ajusta início/fim de cada legenda ao começo/fim real de fala no WAV; sem ganho claro, nada é alterado. Textos e ordem preservados.
- Vozes IA liberada sem legendas (`VoiceIaFreeScript`): uma fala por linha a partir do cursor; legendas do projeto não são criadas nem alteradas.
- Ajuste de fala: remove silêncio das pontas e usa WSOLA no lugar de OLA simples; limite de aceleração segue 1,25×.
- Compilação Gradle/Android e teste físico com Gemini real ainda dependem do CI e de aparelho.

# ALStudio 0.1.273 (2026-11-10)

- Corrigido o workflow 230: `ExportPipelineSmokeAndroidTest.kt` usava `assertEquals` sem importar `org.junit.Assert.assertEquals`, quebrando `:app:compileDebugAndroidTestKotlin`.
- Corrigido o travamento do workflow 229 em `test_export_audio_subtitle_271_review.py`: o contrato deixou de comparar versão fixa.
- Publicação: retirados os botões redundantes de envio; confirmação única dos canais selecionados, com checagem de duplicidade/status anterior.
- Uploads YouTube sequenciais, com OAuth independente e validação de ID antes de cada envio; erros de autorização não desaparecem no topo de um formulário oculto.
- Progresso por canal com bytes confirmados da API, percentual, taxa suavizada e tempo restante aproximado; resultado final inclui link Studio e status específico.
- Último relatório privado via AtomicFile, sem OAuth, tokens ou URI recuperável; uploads incertos não são repetidos automaticamente.
- Outras redes mantêm confirmação individual necessária via API ou compartilhamento. Fonte sem novos serviços de background; mantenha a tela ativa enquanto envia.
- Testes unitários/contratos e CI ainda precisam de build Android e upload real para validação final.

# ALStudio v0.1.272 — ElevenLabs integrada às configurações

- Nova entrada ElevenLabs na Central de Integrações com chave própria protegida por Android Keystore, operações de salvar/colar/copiar/mostrar/importar/remover e ajuda oficial.
- Teste não oneroso da autorização da chave via GET /v1/user e catálogo paginado GET /v2/voices. O teste de usuário pode exigir escopo específico; HTTP 403 não comprova chave inválida.
- Prévia MP3 opcional com voz da conta e confirmação explícita antes de gerar via ElevenLabs TTS. Reprodução e exportação SAF, sem alterar projetos ou integrar automaticamente ao estúdio de narração.
- Proteção contra redirects e respostas excessivas, sem retry de POST, limitação de texto e exclusão do segredo de backup. Testes locais e instrumentados de rede reais seguem etapas separadas.

# ALStudio 0.1.271 (2026-11-10)

- Revisado o detector de áudio necessário no MP4: PiP vídeo sem faixa sonora não exige áudio no exportado; a origem PiP é consultada por `MediaExtractor` antes de criar a faixa adicional.
- O controle de volume não é mais tratado como evidência de áudio no arquivo PiP; faixa de som só é adicionada quando existe na origem e está habilitada.
- Corrigidos avisos de legendas que começam antes de zero, mas seguem visíveis no primeiro quadro. Sobreposições usam início visível a partir de 0 ms.
- Testes Kotlin e Android instrumentado para esses casos, fixture de MP4 sem áudio e validação estrutural. Build Android e teste de audição/legendas reais permanecem pendentes.
- Versão 0.1.271/versionCode 272, preservando schema e integrações anteriores.

# ALStudio 0.1.270 (2026-11-10)

- Corrigida a inclusão de trilhas extras silenciadas e música de volume zero na composição de exportação.
- Recortes de áudio passam por `ExportAudioPolicy.window` com duração real verificada, início da fonte, posição na timeline e lacunas. Falha de metadados não gera corte silencioso de 1000 ms.
- `ExportMp4Inspector` verifica contêiner temporário e arquivo publicado; em falha após cópia, remove o destino do MediaStore, informa erro e preserva mídia original.
- Diagnóstico do MP4 mostra faixa de áudio encontrada ou ausente e duração medida; não infere volume nem qualidade sonora.
- Avisos prévios de colisões/tempos de legendas e contagem das faixas com som na tela de exportação; prévia esclarece suas limitações.
- Novos testes Kotlin, instrumentado e contrato Python. Versão 0.1.270/versionCode 271; build Android e validação visual/sonora em dispositivo seguem pendentes.

# ALStudio 0.1.269 (2026-11-09)

- Editor de Áudio: integrado `DeviceMediaBrowser` com `GalleryScope.VIDEOS`, seleção única e importação pela galeria visual. OpenDocument permanece em Arquivos do Android; áudios comuns continuam usando o seletor de áudio.
- Menu de clipe: o botão de adicionar/editar áudio vinculado voltou a ficar visível imediatamente, sem expandir Editar. `ClipAudioScreen` e associação ao ID do clipe foram preservados.
- Controles Duplicar/Antes/Depois/Volume permanecem no submenu Editar; toque abre menu e arrastar permanece independente.
- Criado contrato de regressão para galeria exclusiva de vídeos, opções de clipe e gestos da linha do tempo.
- Gradle, CI, metadados e notas atualizados para 0.1.269/versionCode 270. Build Android completo e teste físico pendentes.

# ALStudio 0.1.268 (2026-11-09)

- CI 225: corrigido o teste `FrameSnapshotTimingTest.nearEndNeverExceedsOriginal` que exigia `frameAtMs == 500` mesmo quando a janela de renderização é deslocada para trás perto do fim do clipe.
- Adicionadas regressões Kotlin/JVM para fim de clipes longos, fontes curtas e solicitações fora do intervalo, mantendo o frame sempre dentro dos limites.
- Sem mudanças no motor Media3, em arquivos de projeto, no esquema de dados ou na exportação de vídeos.
- Versionamento atualizado para 0.1.268/versionCode 269; build Android completo continua sujeito ao workflow.

# ALStudio 0.1.267 (2026-11-09)

- CI 224: corrigido o contrato legado de clipes de imagem que falhava por exigir uma expressão `.apply` em linha única, apesar de a regra `clip.isImage -> setFrameRate(30)` ainda existir no builder do Media3.
- O teste verifica agora de modo tolerante a quebras de linha a configuração da trilha principal e a remoção opcional de áudio de snapshots, protegendo ambos os comportamentos.
- Não há alterações no motor de exportação, captura, linha do tempo, vídeos originais ou dados de projetos.
- Sincronizados Gradle, versionCode 268, workflow, documentação e notas. Compilação Android continua pendente do próximo CI.

# ALStudio 0.1.266 (2026-11-09)

- Bug reproduzido no diagnóstico: `ERROR_CODE_MUXING_TIMEOUT` ao salvar quadro por composição Media3 de trecho de 260 ms. Quadro simples agora usa extração nativa da fonte, sem recodificar ou gerar vídeo temporário.
- Composição para PiP/legendas com janela de até 1,6 segundos, áudio removido e watchdog de 30 segundos exclusivo para snapshots; falha oferece PNG original sem camadas somente mediante confirmação.
- Toque curto em clipe principal da timeline abre ações Cortar, Editar e Excluir. Botão Editar permanente removido. Arrastar o clipe e as alças preservados sem abrir ações durante o gesto.
- Documentação, versão 0.1.266/versionCode 267 e workflow do GitHub Actions atualizados. Testes reais do PNG com camadas no dispositivo ainda são necessários.

# ALStudio 0.1.265 (2026-11-09)

- Captura de quadro reformulada: renderização curta pelo ExportEngine/Media3, evitando bordas, a faixa inferior da interface e a perda de nitidez causada pelo tamanho do preview.
- Extração da imagem final do MP4 temporário na resolução da fonte (limitada a 1080 no lado menor), com PiP, legendas, animações de texto e marca d’água recalculadas no instante escolhido.
- Sem criar MP4 público intermediário; grava somente PNG em Imagens/ALStudio, com cleanup e erro explícito em transição cruzada. Funciona offline.
- Testes direcionados da linha de tempo, recorte e pacote; necessidade de build Android e teste com vídeos 9:16 e PiP continua registrada.

# ALStudio 0.1.264 (2026-11-09)

- CI 221: corrigida referência não resolvida de `Surface` no arquivo `ProjectDraftUi.kt` importando o componente Material 3 necessário.
- Evitados erros Kotlin secundários de chamadas `@Composable` fora de contexto decorrentes do componente não resolvido.
- Novo contrato automatizado para garantir que os diálogos de recuperação e limpeza de rascunho importem `Surface` corretamente.
- Versão 0.1.264/versionCode 265 sincronizada em Gradle, workflow, app identity, notas e empacotador; funcionalidades anteriores preservadas.

# ALStudio 0.1.263 (2026-11-09)

- Atualizado contrato legado de atualização para aceitar o rótulo responsivo “Reiniciar download” da versão anterior, mantendo as verificações de pausa, retomada e parada.
- Editor de Áudio com linha de reprodução desenhada sobre a onda e atualizada pela posição real do ExoPlayer.
- Toque na onda permite buscar dentro dos limites da seleção, preservando o ajuste independente das alças de início/fim.
- Nova opção de carregar um vídeo e editar diretamente a faixa de áudio. Player não decodifica vídeo na ferramenta e exportador continua removendo vídeo e produzindo apenas M4A/AAC.
- Tratamento específico de vídeo sem áudio compatível e testes de limites de cursor/seek; versões Android e workflow sincronizados (0.1.263/264).

# ALStudio 0.1.262 (2026-11-09)

- Melhorado o design dos pop-ups de atualização disponível, recuperação de edição interrompida e criação de novo projeto, com melhor hierarquia visual e apoio textual.
- Tela Atualizações: os botões de ação do download agora usam layout responsivo em telas estreitas, evitando que o texto de reiniciar ultrapasse o contorno do botão.
- Ajustado o rótulo para “Reiniciar download” ou “Reiniciar”, conforme o espaço, preservando o comportamento manual do download.
- Versionamento, workflow, notas e metadados sincronizados para 0.1.262/versionCode 263.

# ALStudio 0.1.261 (2026-11-09)

- CI 218: contrato da navegação para ferramentas rápidas atualizado após inclusão do Editor de Áudio, preservando as rotas anteriores.
- Fotografia do quadro agora usa captura da prévia renderizada com PixelCopy, evitando salvar apenas o frame bruto enquanto legendas e PiP aparecem no editor. A resolução será a da prévia, e requer validação visual no Android.
- Cortar vídeo: interrupção no final do trecho, sem reiniciar automaticamente; novo toque em reproduzir pode reiniciar a seleção.
- Testes do helper de fim de reprodução, validação de captura e contrato de CI; Gradle Android completo permanece pendente.

# ALStudio 0.1.260 (2026-11-09)

- Novo módulo Editar áudio independente em Home, mantendo Extrair áudio e Dividir vídeo.
- Seleção de trecho e reprodução delimitada; onda real decodificada em streaming e ajustes finos.
- Exportação M4A/AAC offline via Media3/SAF, cancelamento, exclusão confirmada de arquivo incompleto e proteção do original.
- Testes de intervalo, Home, rota, pacote e validação Kotlin; build Android físico ainda pendente.

# ALStudio 0.1.259 (2026-11-09)

- Redesigned Texto para Voz as Estúdio de Voz, com editor compacto, botão de colar, estimativa de duração identificada, voz selecionada com apelido, estilos rápidos, idioma e opções técnicas recolhidas.
- Biblioteca de WAVs com nome e favorito locais, voz, trecho de identificação e duração medida em novas narrações; arquivos antigos compatíveis, sem metadados inventados. Excluir remove somente WAV/sidecar associado após confirmação.
- Rascunho privado opcional (salvar/restaurar/apagar por ação), preservando texto em memória entre telas; sem novas chamadas de rede e sem registrar texto em diagnósticos.
- Quando existe projeto aberto, adição explícita do WAV à timeline por cópia protegida, com verificação de duração, sem alteração do projeto se a operação falhar.
- Integração Gemini, cota, cancelamento e SAF anteriores preservados. Testes sintáticos, contratos e Kotlin/JVM locais; build Android e teste no aparelho pendentes.
- Workflow/Gradle/README/AGENTS/RELEASE_NOTES/metadados sincronizados em v0.1.259/versionCode 260.

# ALStudio 0.1.258 (2026-11-09)

- CI 215: corrigida a referência `.last` no `Pair<Int, Int>` da paginação da Central de Vozes. A interface usa `.second`, como definido por `GeminiVoicePaging.range()`.
- Regressão para verificar o contrato da tela e as faixas da paginação em Kotlin/JVM sem dependências Android.
- Versionamento e workflow sincronizados em v0.1.258/versionCode 259; preservados catálogo Gemini, filtros, vozes renomeadas, prévias offline, cinco APKs e os demais recursos.
- Compilação Gradle/Android e testes no aparelho ainda pendentes de execução no GitHub Actions.

# ALStudio 0.1.257 (2026-11-09)

- Central de Vozes: 50 resultados por página, controles anterior/próxima no alto e após os cartões; pesquisa, classificação e filtros continuam sobre o catálogo inteiro.
- Adicionados filtros rápidos de favoritas, português BR, masculino/feminino e vozes com prévia histórica; diálogo avançado permanece.
- Botões Renomear, Favoritar, Ouvir/Gerar prévia e Detalhes alinhados na mesma linha, com comparação A/B preservada.
- Pesquisa normalizada em índice lembrado, debounce de 180 ms e filtro/ordenação memorizados para reduzir trabalho durante recomposições.
- Diagnóstico opt-in agregado da Central: abertura, leitura do cache, cálculo de filtros, troca de página e uma amostragem curta de intervalos entre callbacks de quadro, sem coletar nome/áudio/pesquisa ou alegar ANR.
- Nenhuma modificação nas APIs, no armazenamento de tokens, na importação de projetos, no cache WAV ou na cobrança/geração de voz Gemini. Testes Android ainda necessários.

# ALStudio 0.1.256 (2026-11-09)

- Correção do CI 213: `horizontalScroll` agora tem o import correto do Compose em Texto para Voz.
- Ao atualizar canal do YouTube sem conta associada, solicitar escolha inicial de conta e salvar automaticamente o e-mail validado após confirmar o ID do canal pela API.
- Novos vínculos YouTube persistem a conta verificada no cadastro, dispensando digitação manual. Canais associados utilizam `setAccount` e somente youtube.readonly na consulta normal.
- Não altera token em disco, esquema do SocialStore, projetos, Meta, vozes ou mecanismo de upload. Sem garantia de ausência de consentimento Google após revogação.
- Testes estáticos e regressões; CI Android real e confirmação OAuth em duas contas ainda pendentes.

# ALStudio 0.1.255 (2026-11-09)

- Central de Vozes: botão Renomear junto de cada voz; nomes locais persistentes, sem alterar IDs ou histórico.
- Text-to-speech: orientação padrão de português brasileiro em chamadas Gemini, com seleção automática opcional nas prévias e em Texto para Voz.
- Cache de prévias versionado para preservar comparação fiel ao idioma; arquivos antigos continuam no histórico offline.
- Sem servidor adicional, novas chamadas automáticas ou mudanças nos projetos. Testes completos do Android e áudio real ainda pendentes.

# ALStudio 0.1.254 (2026-11-09)

- Contas de canais YouTube agora têm associação explícita e validada pela API com e-mail Google; tokens ficam só na RAM.
- Atualizações, métricas e status usam apenas `youtube.readonly` e `setAccount` quando a associação existe, sem `SELECT_ACCOUNT` repetitivo.
- Publicação pede `youtube.upload` somente depois de confirmação do usuário e confirma o ID do canal antes de enviar.
- Canais antigos permanecem cadastrados no schema social 1; uma associação inicial por canal é necessária.
- Preservados histórico, ferramentas, vozes, Facebook, cinco APKs e workflow sincronizado. Build Android/Google OAuth físico pendente.

# ALStudio · v0.1.253 — Correção CI 210: workflow no ZIP

- Corrigida a distribuição do código-fonte: o pacote da v0.1.252 omitiu `.github/workflows/android-apk.yml`. Ao importar o ZIP, o workflow permaneceu na versão 0.1.251 e a checagem de versionamento falhou antes da compilação Android.
- Workflow sincronizado com Gradle, `VERSION`, notas, metadados e empacotador de APKs em 0.1.253/versionCode 254.
- Adicionado teste de regressão que gera um ZIP real pelo empacotador oficial, verifica presença do workflow e reconstrói a validação a partir do ZIP extraído.
- Sem mudanças nos módulos de edição, legendas, atualizações, vozes ou redes sociais. Compilação Android ainda pendente do GitHub Actions.

# ALStudio 0.1.252 (2026-11-09)

- CI 209: corrigida referência inexistente `Icons.Default.InfoOutline` na confirmação de exportação para o ícone Compose `Icons.Default.Info`, já usado no aplicativo.
- Incluído contrato automático para impedir a volta da referência inválida e preservar a mensagem informativa da confirmação.
- Versões sincronizadas em Gradle, CI, GitHub Manager, aplicativo, documentação e pacotes: 0.1.252/versionCode 253.
- Mantidos projetos, mídias, vozes, bibliotecas sociais, Media3 e cinco APKs Release. Build Android completo pendente no próximo workflow.

# ALStudio 0.1.251 (2026-11-09)

- Corrigido teste obsoleto `test_about_whatsnew_207_contract.py` que bloqueou o workflow 208 antes do Gradle; passa a validar a remoção intencional do item Novidades e do histórico na tela pós-atualização, preservando a abertura após update.
- Testes Meta 250 e Atualizações 201 deixam de exigir versões e elementos de interface removidos, preservando segurança e controles de atualização.
- Mantidos código de produção, esquemas de projetos, assinatura, cinco APKs e integrações anteriores.
- Validações locais não equivalem a build Android ou teste de comportamento real.

# ALStudio 0.1.250 (2026-11-09)

- Página Redes: alternância entre YouTube e Facebook · Páginas, mantendo a grade de vídeos do YouTube intacta.
- Consulta manual de posts da Página que a Meta retorna com anexo de vídeo; filtros por Página, busca local, paginação e miniaturas restritas à CDN. Não promete listar todos os Reels nem apresenta métricas não fornecidas.
- Permissão de leitura independente da permissão de publicar, tokens só na RAM, checagem da Página autorizada a cada consulta. Nenhum schema modificado, sem postagem automática.
- Testes de parser/links, sintaxe Kotlin, regressões, ZIP e versionamento; build Android e acesso real à Meta ainda exigem validação.


- Redes Sociais: novo cartão principal azul para publicar vídeos, hierarquia de cabeçalho mais clara e espaçamento revisado.
- Visão geral: filtros compactos por canal, métricas com ícones e valores legíveis sem alterar as fontes de dados oficiais.
- Vídeos publicados: cartões com cantos arredondados, thumbnails 16:9, selo YouTube, identificação do canal e visualizações em destaque, dois por linha.
- Busca e erros: resultados de pesquisa com fundo e alvos mais claros, aviso quando não há resultados, estados vazios de canal e vídeo mais orientativos.
- Sem alteração de endpoints, banco, credenciais, fluxo de publicação, cotas ou suporte de plataforma. Facebook permanece futuro na lista remota.
- v0.1.249/versionCode 250; compilar CI e revisar aparência em aparelho antes de considerar APK validado.

# ALStudio 0.1.248 (2026-11-09)

- Redes: catálogo YouTube renderizado com cartões em duas colunas, miniaturas reais de host validado, cache de memória limitado e visualizações em destaque.
- Pesquisa: lupa ao lado de Vídeos publicados, janela central com filtro por título/canal sobre dados já carregados; atualizar vira ícone.
- Contas: painel de inclusão, vínculo e autorização movido para Configurações > Minhas contas e canais; aba Redes reduz duplicação.
- Publicação: visualização do único vídeo selecionado em miniatura, tocar abre prévia no player do sistema; X remove arquivo para nova seleção. Preserva multipublicação explícita.
- Exportação e upload YouTube: diálogos personalizados com hierarquia de ações, sem envio automático; histórico retirado da tela Novidades após atualização.
- Compatibilidade: metadados de miniatura opcionais no cache atual, sem alterar esquema de projetos ou catálogo social; plataforma Facebook futura não é considerada implementada.
- v0.1.248/versionCode 249; CI Android e validação visual no aparelho pendentes.

# ALStudio 0.1.247 (2026-11-09)

- Vozes Google: histórico offline de prévias associado ao ID real da voz em armazenamento privado; lista mesmo quando a frase, o modelo ou o estilo atual diferem dos usados na geração.
- Central: contagem de amostras por voz; acesso pela ficha, dois filtros distintos (prévia atual vs qualquer amostra indexada), reprodução, parar e exportar WAV pelo Storage Access Framework sem custos de API.
- Exclusão individual de WAV com confirmação, sem alterar favoritos, catálogo, outras prévias, mídia do projeto ou credenciais. Falhas de exportação não removem a fonte.
- Identidade de prévia congelada antes da chamada: evita guardar a geração de um modelo/frase com hash de outro perfil se a configuração mudar durante a suspensão.
- Sem inferência de propriedades que não constam do índice histórico; sem envio de texto, caminho de arquivo ou tokens no diagnóstico.
- AndroidTest do histórico e contrato Python de regressão incluídos; preservados cinco APKs, esquema 4, assinatura, narrativas externas/Coqui/Chatterbox.
- Código-fonte 0.1.247/versionCode 248. Build Android Media3, instrumentação e aparelhos físicos pendentes.

# ALStudio 0.1.246 (2026-11-09)

- Importação de imagem: valida dimensões por BitmapFactory e identifica MIME pelos bytes decodificados; admite provedores sem MIME ou SIZE válidos; bloqueia conteúdos não suportados sem confiar apenas na declaração do provedor.
- Cópia privada: verifica cancelamento durante blocos de 32 KiB e antes da publicação do arquivo; mantém rollback de .partial e cópia final em falha.
- Erros: importação diferencia arquivos inacessíveis/permissões e usa textos estáticos sem revelar mensagens arbitrárias de provedores; cancelamentos não geram toasts enganosos.
- Recuperação: aviso com botão Reparar mídias leva ao fluxo já existente; evita repetir aviso para o mesmo projeto na sessão. As cópias provisórias de foto são descartadas quando salvar o vínculo falhar.
- Diagnóstico: evento MEDIA com contagem agregada de mídias inacessíveis, sem URI, nome ou conteúdo; categorias genéricas de erros da importação e fallback de leitura por stream em provedores virtuais.
- Mantidos schema 4, editor, legendas rosa, atualizador, exportação, vozes e cinco APKs Release. Versão-fonte 0.1.246/versionCode 247. CI/Gradle e aparelhos físicos pendentes.

# ALStudio 0.1.245 (2026-11-09)

- GitHub Updates: pausa retém APK parcial, retomada condicional com validação HTTP 206 Content-Range e SHA-256 do arquivo inteiro, parada descarta parcial, reinício manual gera transferência limpa. UI informa progresso/velocidade e estado.
- Legendas: fonte proporcional à largura do quadro (mesma referência 280) na prévia Compose e exportação Media3; área de texto ajustada para 90% sem limite físico fixo em dp. Verificação visual de exportação real pendente.
- Exportação: campo nome sem extensão, normalização `.mp4` apenas no arquivo, confirmação com bitrate solicitado e tamanho estimado; progresso redesenhado em três etapas, tela Vídeo salvo simplificada com assistir, compartilhar, descrição e gerar com IA. Removido atalho Descrição duplicado do editor.
- Ajustes: Geral descreve qualidade como valor inicial substituível e esclarece mídia privada; diagnóstico amostra toques, registra download, exportação e motivo de saída anterior no Android 11+ quando disponível, sem informações sensíveis.
- Mantidos projetos schema 4, Voizes IA Coqui/Chatterbox, publicação e cinco variantes previstas. v0.1.245/versionCode 246; execução Android Gradle e testes no dispositivo pendentes.

# ALStudio 0.1.244 (2026-11-09)

- Atualizado teste legado de Texto para Voz que ainda esperava `ItemCard`, removido na 0.1.243; o contrato agora cobre `HomeActionTile` e navegação preservada.

- Corrigido erro de compilação Kotlin `Unresolved reference 'drawBehind'` e `drawRoundRect` apontado no workflow 203: import `drawBehind` movido de `androidx.compose.foundation` para `androidx.compose.ui.draw` em `SubtitleKaraokeBadge.kt`, sem alterar a aparência, a animação ou o tempo das legendas.
- Criado teste de regressão CI203 para detectar retorno do import inválido e garantir a presença do efeito na prévia e galeria. Mantidos sete atalhos horizontais e renomeação da versão 0.1.243, vozes clonadas Coqui/Chatterbox, projetos e cinco APKs previstos.
- Versão 0.1.244/versionCode 245 sincronizada em Gradle, CI, metadados, Novidades e documentação. A compilação Android completa permanece pendente de CI.

# ALStudio 0.1.243 (2026-11-09)

- Home: sete ações em uma única faixa azul rolável; removidas as seções de Vozes Google, Texto para Voz, Dividir vídeo e Extrair áudio abaixo da faixa. Os destinos foram preservados.
- Edições recentes e Projetos: adicionada ação Renomear com diálogo, validação de nome não vazio e máximo de 80 caracteres. Gravação por ID diretamente sobre o cadastro persistido, sem modificar clipes, legendas, áudios nem demais atributos; tratamento de falhas sem perda de dados.
- Testes e contratos atualizados para a nova estrutura, com regressões para título isolado, ID e falhas na renomeação. Sincronização v0.1.243/versionCode 244 em CI, identidade, documentação, notas de release e Novidades. Compilação Android e UI reais requerem execução no workflow/aparelho.

# ALStudio 0.1.242 (2026-11-08)

- Novo destaque rosa arredondado atrás da palavra falada, com texto branco maiúsculo, contorno preto e sombra, baseado no vídeo de referência do usuário.
- Adicionado preset destacado na galeria, animação `karaoke_badge`, renderer Compose/Media3 e modo de aparência automático padrão **Rosa do vídeo**. Novas legendas manuais também usam este visual; estilos existentes não são modificados.
- Utiliza `wordTimings` reais quando presentes; caso contrário, usa aproximação uniforme e informa a limitação. Não há migração de esquema nem download de fonte externa.
- Novos testes de tempo/JSON e contrato de integração, sincronização v0.1.242/versionCode 243, cinco APKs Release e sistema Coqui/Chatterbox preservados. Compilação Android real e revisão da aparência em aparelho pendentes.

# ALStudio 0.1.241 (2026-11-08)

- Biblioteca global de vozes clonadas: referência WAV privada, autorização de uso, Chatterbox Multilingual V3 e Coqui XTTS-v2, IDs persistentes por personagem/fala em campos opcionais do schema 4.
- Interface Vozes IA: gerar e inserir uma fala manualmente via serviço HTTPS Python, com segurança dos arquivos e sem substituir áudio em falha. Serviço e instruções em `tools/voice_bridge/`.
- Regressão antiga v193 atualizada, corrigindo as duas falhas do workflow 201. Sem alterar a composição de cinco APKs, assinatura, credenciais, filas Gemini/Polly.
- Testes sintáticos e estruturais executados; build Gradle/Android físico e inferência com pesos reais ainda pendentes.

# ALStudio 0.1.240 (2026-11-08)

- Personagem com voz definida agora prevalece na geração por fala; ajustes de humor continuam individuais. Escolhas antigas de voz por fala são limpas somente ao definir uma voz fixa para aquele personagem, sem apagar arquivos.
- Barra principal usa Personagens quando existem personagens; com personagens, a lista de falas oferece humor e menu de ações, não troca individual de voz.
- Toque simples abre menu por fala com opção de importar áudio externo WAV/MP3/M4A/AAC/OGG até 64 MiB, validado e copiado para pasta privada antes de vincular à timeline, sem chamadas Gemini. Os áudios externos inseridos são excluídos de gerações em lote por padrão.
- Lembrete de faltas ganha X e continua mostrando progresso independente. Atualizados 0.1.240/versionCode 241, CI, documentação e testes; build Android real pendente.

# ALStudio 0.1.239 (2026-11-08)

- Importação de vídeo, áudio e imagem passa a criar cópia protegida somente no armazenamento privado (`filesDir/project_media_v1/<projeto>/`), com FileProvider, arquivo `.partial`, verificação de tamanho, sincronização e finalização atômica. Não indexa novas mídias do projeto no MediaStore/Galeria.
- Compatibilidade preservada com URIs das cópias públicas anteriores; nenhuma exclusão ou migração destrutiva, e vídeos exportados permanecem públicos.
- Correção CI199: `SocialYouTubeLibraryAggregate.loadedChannelCount` volta a contar apenas canais com vídeos carregados; estatísticas oficiais continuam distintas.
- Sincronizados versionName 0.1.239/versionCode 240, novidades, CI, metadados e testes. Compilação Android e testes instrumentados ainda necessários.

# ALStudio 0.1.238 (2026-11-08)

- Redes: faixa de canais horizontal Todos/individual, métricas oficiais de visualizações, vídeos e inscritos, remoção do cartão Desempenho sem dados e ajuda no topo.
- Lista única de vídeos carregados de todos os canais junto dos uploads confirmados pelo app, deduplicados pelo ID YouTube. Histórico local permanece recolhido para registros pendentes e ações técnicas.
- Busca manual por canal ou Atualizar canais, reutilização de tokens em RAM após verificação de identidade, sem forçar escolha de conta a cada página.
- Cache local privado preserva a última consulta sem guardar tokens; dados exibem a última atualização e não são considerados atuais automaticamente.
- Metadados atualizados para 0.1.238/versionCode 239. Compilação Android e teste com canais reais pendentes.

# ALStudio 0.1.237 (2026-11-08)

- Editor: removida repetição automática de todos os clipes ao chegar ao final da prévia.
- Player do editor pausa nos eventos ON_PAUSE/ON_STOP, evitando som em segundo plano ao minimizar ou trocar de app; ao retornar, a reprodução permanece pausada.
- Botão Play, após o fim do último clipe, busca o início do projeto antes de reproduzir; retorno interno automático agora respeita Activity no estado RESUMED.
- Versão 0.1.237/versionCode 238, CI, metadados e Novidades sincronizados. Compilação Android/validação em aparelho pendentes.

# ALStudio 0.1.236 (2026-11-08)

- Corrigido o teste de regressão do YouTube que interrompia o workflow 196 por exigir o antigo texto "Carregar mais vídeos antigos" após a UI passar a ter paginação por canal.
- O contrato agora verifica a lista agregada de múltiplos canais, visualizações dos vídeos, OAuth por canal, histórico local separado e limite de 300 itens por canal, sem alterar a funcionalidade existente.
- Sincronizados versionName 0.1.236, versionCode 237, CI, metadados, Novidades e pacote-fonte. Build Android permanece pendente até nova execução do workflow.

# ALStudio 0.1.235 (2026-11-08)

- Redes Sociais agora mostra as contas em quadrinhos lado a lado para economizar espaço, preservando verificar/vincular/remover dentro do cartão expandível.
- Biblioteca de vídeos do YouTube passa a exibir visualizações por vídeo e agrega, em uma única lista, os vídeos já carregados de todos os canais consultados na sessão.
- Resumo da biblioteca mostra canais carregados, total de vídeos e soma de visualizações conhecidas; carregar mais continua por canal selecionado, sem busca automática global.
- Versão 0.1.235/versionCode 236 e documentação/Novidades sincronizados. Build Android e teste real no aparelho permanecem pendentes.

# ALStudio 0.1.234 (2026-11-08)

- Central de Vozes: **Teste cego** escolhe voluntariamente duas prévias WAV já armazenadas com o texto/modelo/estilo atual. Reproduz como 1 e 2 sem mostrar nomes; a identidade é revelada quando o usuário avalia ou escolhe revelar. Sem geração ou consumo de API no teste.
- Prioriza pares de vozes ainda não avaliados e evita repetir o último quando houver alternativas; depois da avaliação, mantém os recursos já existentes de apelido, favoritos e seleção A/B manual.
- Corrigida a regra de agrupamento de vozes **Parecidas**: avaliações explícitas **Diferentes** impedem ocultações contraditórias, mesmo transitivamente. É opinião auditiva, nunca prova de identidade acústica.
- Versão 0.1.234/versionCode 235 e documentação/CI sincronizados. Compilação Android e escuta real permanecem pendentes.

# ALStudio 0.1.233 (2026-11-08)

- Central Gemini: botões A/B diretos nos cartões e avaliação local subjetiva **Parecidas/Diferentes** por par, com opção de ocultar similares manuais mantendo favoritas quando possível. Não há reconhecimento de voz nem deduplicação automática de áudio.
- Nova consulta voluntária do catálogo geral de vozes (`GET /v1beta/voices` sem filtro `pt-BR`) para explorar outros idiomas. Combina entradas sem eliminar as já salvas, até o limite local de 500; favoritos, apelidos, prévias e IDs originais preservados.
- Filtro por `pt-BR` catalogado e avisos de idioma não garantido; geração de WAV continua exigindo confirmação e permite repetir a mesma frase/modelo no comparador.
- Versão 0.1.233/versionCode 234, cinco APKs e documentação sincronizados. Testes estáticos/JVM não substituem build Android nem validação de pronúncia real.

# ALStudio 0.1.232 (2026-11-08)

- Amazon Polly em Central de APIs e Contas: credenciais AWS protegidas, região e token de sessão opcional, importação/exportação confirmadas, copiar/colar/mostrar, teste DescribeVoices pt-BR, teste SynthesizeSpeech MP3, reprodução e exportação de áudio.
- Assinatura AWS SigV4 sem chave no APK, host fixo por região, HTTPS sem redirects, respostas com limite e nenhum retry automático após falha.
- Registro isolado da Gemini: x-amzn-RequestCharacters quando disponível, tarifa bruta estimada em USD e limites locais opcionais diário/mensal, CSV sem texto ou segredos. Fracassos não são contados como custo zero nem cobrança real.
- Versão 0.1.232/versionCode 233, CI e metadados sincronizados. Compilação Android e teste AWS real ainda pendentes.

# ALStudio 0.1.231 (2026-11-08)

- Central de Vozes com topo respeitando status bar, cabeçalho compacto e opções de armazenamento/modelo/prévia em janela dedicada.
- Filtros dinâmicos de idioma, sotaque, finalidade e personalidade por valores reais da API, além de gênero, altura, favoritas e prévias offline. Lista carregada progressivamente (30 vozes por lote, sem chamada de rede).
- Apelidos locais por voz, preservando nome original e `voice.id` para TTS; pesquisa por apelidos e uso do apelido no módulo independente Texto para Voz.
- Comparador manual A/B sem inferência automática de timbre; dois botões para ouvir o mesmo texto/modelo/estilo. Amostras curta, padrão e personalizada com cache separado por texto e compatibilidade com WAVs padrão já salvos.
- Sem alteração do schema de projetos (4), da API de publicação social, da assinatura Android e dos cinco APKs. A geração Gemini segue sempre com confirmação explícita do consumo; build Android e teste de som reais pendentes.

# ALStudio 0.1.230 (2026-11-07)

- Correção CI191: import do `BackHandler` no módulo independente Texto para Voz agora usa `androidx.activity.compose.BackHandler` (o pacote exigido pela versão do AndroidX utilizada), resolvendo a referência indefinida encontrada em Debug e Release.
- Novo contrato de regressão impede importações incorretas do `BackHandler` em telas Compose. Sem alterações de API Gemini, contagem de tokens, reprodução WAV, autenticação, projetos ou outros módulos.
- VersionName 0.1.230, versionCode 231, cinco APKs do workflow e documentação sincronizados. Compilação Android integral e teste real de voz pendentes de execução no CI e aparelho.

# ALStudio 0.1.229 (2026-11-07)

- Nova ferramenta **Texto para Voz** na Home, independente do editor e de projetos. Reutiliza seleção da Central de Vozes, modelos Gemini e presets de interpretação, chave e controle de consumo já existentes.
- Campo de texto com limite compatível com o cliente, caracteres e tokens estimados rotulados como aproximação; confirmação explícita antes de enviar ao Google, sem geração automática. Exibe tokens efetivamente informados na resposta quando disponíveis.
- Biblioteca local isolada de WAVs, reprodução, exportação pelo seletor de arquivos do Android e exclusão com confirmação. Rascunho mantido em memória ao abrir as configurações, sem armazenar texto em disco.
- Projeto 4, editor de vídeo, social/OAuth e assinatura inalterados. Testes estáticos/JVM e Android completo devem ser validados separadamente.

# ALStudio 0.1.228 (2026-11-07)

- Redes Sociais: seção recolhível **Vídeos do YouTube**, busca manual dos uploads antigos por canal com OAuth, paginação de 20 vídeos e filtro local de títulos. O usuário pode abrir o vídeo no YouTube.
- Confere o ID do canal autenticado antes de cada busca e página posterior; URLs são montadas apenas com IDs validados, sem salvar tokens nem misturar vídeos remotos ao histórico local de publicações.
- Histórico de envios do aplicativo renomeado para diferenciá-lo da biblioteca do YouTube; filtros compactos em uma linha rolável e informações de processamento não consultadas não ocupam todos os cartões.
- VersionName 0.1.228/versionCode 229, documentação e metadados sincronizados; schema do projeto e do catálogo preservados. Build Android e verificação remota real pendentes.

# ALStudio 0.1.227 (2026-11-07)
- Refatoração sem mudança de schema: telas Redes e Publicar, diálogos e exportação pública das contas em arquivos separados, mantendo os mesmos pontos de navegação e regras OAuth.
- Cards de contas compactos com ações recolhidas, vínculos verificados somente quando realmente consultados. Histórico com detalhes e operações secundárias recolhidos; alertas sobre resultado incerto permanecem visíveis.
- Regressões v227 adicionadas, testes legados atualizados para os módulos de origem; preservados assinatura, cinco APKs, catálogo social 1 e projeto schema 4.
- Sem build Android nem teste de UI física nesta entrega; validar no CI e em aparelho.

# ALStudio 0.1.226 (2026-11-07)

- Histórico de publicações modularizado em `SocialPublicationHistoryUi.kt`, com filtros, título real e ações condicionais ao estado.
- Consulta explícita de `videos.list` para processamento e privacidade do YouTube, após conferir o canal OAuth. Persistência opcional no catálogo social 1, sem tokens nem migrações.
- Upload recebido, público/privado e envio sem confirmação permanecem estados diferentes; não há retry automático.
- Regressões adicionadas para filtros, serialização de estado e isolamento da consulta; compilação Android e teste real permanecem pendentes.

# ALStudio 0.1.225 (2026-11-07)
- Saída da exportação com botão principal **Publicar vídeo** e opções de descrição/IA e compartilhamento manual sem excesso de cartões.
- Publicar vídeo: título editável separado do nome do MP4, privacidade visível no formulário e etapa Preparar eliminada para um único canal YouTube. Operações para várias redes seguem separadas.
- Progresso de upload ativo distinguido do estado persistido de resultado sem confirmação; conclusão de recebimento por ID da API em diálogo compacto com acesso ao Studio; sem reenvio automático.
- Estado do canal salvo passa a informar que nova autorização poderá ser necessária para publicar; preservadas contas múltiplas e conferência do ID Google.
- Exportação consulta metadados de rotação e dimensões do MP4 salvo fora da thread principal, quando disponíveis, para mostrar dimensões de exibição.
- Catálogo social schema 1 mantém leitura dos registros antigos por campo `title` opcional, sem migrar projeto schema 4, tokens ou vídeos existentes.
- Contratos/testes de regressão atualizados. Compilação Gradle e teste físico de upload/rotacão pendentes.

# ALStudio 0.1.224 (2026-11-07)
- Confirmação de canal YouTube e Página Facebook redesenhada com cartão compacto, identificação visual, nome e ID públicos, aviso resumido de privacidade e ações lado a lado.
- Novo `SocialIdentifiedAccountDialog.kt` compartilhado entre Central de Integrações e Redes; também utilizado para vincular cadastros antigos, sem duplicar regras de salvamento.
- Mantidos o OAuth, seleção de várias contas, prevenção de duplicatas, token fora do catálogo, schema de projeto 4, catálogo social 1 e APKs assinados. Teste de contrato v224; build Android e visual em dispositivo pendentes.

# ALStudio 0.1.223 (2026-11-07)
- Redes: adicionar canal YouTube ou Página Facebook pela API, sem cadastro de nome manual, com confirmação dos IDs e proteção contra duplicação; opção manual preservada para Kwai/TikTok/Facebook Perfil e Página avançada.
- Autorização Google: seleção explícita da conta para adicionar outros canais e conferência do ID na publicação; nenhum token OAuth entra no catálogo local ou backup.
- Central de Integrações: conexão YouTube passa a salvar canal real mediante confirmação; Meta permite cadastrar Página consultada diretamente. Identificadores e status visíveis na aba Redes, sem prometer sessão persistente.
- Diagnóstico YouTube: mensagens para 401, 403 (cota, API desligada, permissões) e 429 interpretam apenas códigos conhecidos e não exibem corpo bruto/segredos.
- Testes novos de destinos independentes, deduplicação, parsing 403 e contratos estruturais. `schemaVersion` de projetos 4 e catálogo social 1 mantidos. Build Android, OAuth real e Meta ainda pendentes.

# ALStudio · v0.1.222 — Correção CI184 do painel Melhorar voz
- Corrigida a falha de compilação Kotlin Debug/Release do workflow 184 na `VoiceTonePanel.kt` (linhas 201–202). Uso de `ModalBottomSheet` e `rememberModalBottomSheetState` anotado com `@OptIn(ExperimentalMaterial3Api::class)` no composable responsável.
- Adicionado teste de regressão específico para garantir a anotação e manter o painel funcional. Sem alterar presets, DSP, exportação, esquemas de projetos ou segredos.
- Atualizados versão 0.1.222/versionCode 223, Novidades, documentação, workflow, pacotes e metadados. Gradle/Android e teste físico ainda pendentes de execução no CI.

# ALStudio · v0.1.221 — Painel de voz simplificado
- Reorganizado Melhorar voz para mostrar informações essenciais e botões com pop-ups próprios: Estilo, Ajustes de intensidade/compressão/ganho, Equalizador de 4 bandas, Limpeza e Meus ajustes.
- Corrigido corte do preset Desligado na rolagem horizontal; textos longos de mídia truncados corretamente, painéis com rolagem vertical limitada e layout responsivo em duas ações por linha.
- Preview A/B, armazenamento de perfis, cópia para vídeos com confirmação, processamento offline, schemaVersion 4 e originais preservados. Nenhuma mudança em parâmetros DSP. versionName 0.1.221/versionCode 222; compilação Android e teste no aparelho pendentes.

# ALStudio · v0.1.220 — Aperfeiçoamento do tratamento de voz
- Áudio > Melhorar voz: presets mais perceptíveis e Estúdio; EQ com graves/corpo/clareza/brilho (±6 dB), compressão e compensação de ganho, expander opcional e suavização de sibilância.
- Alternância A/B preserva o ponto da faixa. Três perfis locais persistidos por SharedPreferences e ação de copiar somente para clipes de vídeo mediante confirmação.
- DSP offline com estados por canal, limitador suave de pico de amostra (não true peak) e sem RNNoise; nenhum áudio é sobrescrito. Campos opcionais em `voiceTone` mantêm compatibilidade com schema 4. VersionName 0.1.220/versionCode 221; cinco APKs Release e fluxos existentes preservados.
- Testes sintáticos e estruturais não substituem build Gradle, testes físicos ou validação auditiva.

# ALStudio · v0.1.219 — Voz natural e equalizador por faixa
- Nova área compacta **Áudio > Melhorar voz**, com seleção de vídeo/áudio, presets Natural/Encorpada/Clara, intensidade, EQ avançado por graves/corpo/clareza e comparação entre original e tratada.
- Efeito não destrutivo por fonte: filtros IIR, compressão suave e limitador PCM na exportação Media3 e prévia isolada, sem APIs externas. Música e outros sons não são alterados automaticamente; faixa que mistura voz e música continua misturada.
- Persistência opcional `voiceTone` em Clip e AudioTrack, preservando schemaVersion 4 e o formato legado. Versão 0.1.219/versionCode 220, documentação, CI e Novidades sincronizados. Build Android e avaliação auditiva em aparelho pendentes.

# ALStudio · v0.1.218 — Correção do workflow 180
- O workflow 180 falhou na etapa de testes Python antes de compilar Android porque `tools/test_social_youtube_166_contract.py` exigia a variável legada `testBusy` em `SocialScreens.kt`, removida durante a separação da Central na v217.
- O contrato agora verifica a ação de upload com `youtubeBusy` em Redes e a autorização/teste real via `SocialIntegrationsUi.kt`. Incluído `tools/test_ci180_youtube_integration_contract.py` com verificações de canal vinculado, revisão de upload e OAuth sem persistência de token.
- Contrato da Central v217 passa a aceitar versões subsequentes, preservando seus requisitos funcionais. Versão 0.1.218/versionCode 219; sem mudança em dados ou serviços. Build e uso Android ainda a validar.

# ALStudio · v0.1.217 — Integrações simplificadas
- Substituição dos cartões longos da Central de APIs por lista compacta de serviços e telas individuais de conexão.
- Guias de obtenção/configuração, etapas para usuário e desenvolvedor e URLs oficiais; identificação clara de chave de API, OAuth e modo manual.
- Ação real de autorização/teste YouTube, consulta Meta quando configurada e teste temporário de Meta/TikTok oculto em opções avançadas. Nenhuma promessa de login TikTok concluído.
- Aba Redes com ação principal em destaque, métricas recolhíveis, Meta mostrada somente para Páginas cadastradas, preservando fluxos de compartilhamento, publicação, histórico e catálogo local.
- v0.1.217/versionCode 218; compilação Android completa e validação em aparelhos ainda pendentes.

# ALStudio · versão 0.1.216 — revisão da divisão (versionCode 217)
## 0.1.216 (versionCode 217) · Cancelamento e seleção de duração
- Cópia do MP4 para a galeria interrompe gravação por blocos quando recebe cancelamento, retirando item parcial pendente do MediaStore; callbacks atrasados não alteram o estado de uma nova tarefa.
- Os grupos Segundos e Minutos lembram a última duração escolhida quando alternados; o tempo personalizado empilha campos em aparelhos estreitos ou fonte grande.
- Mantidos presets de redes sociais e duração personalizada, 180 partes, Media3, modos de áudio, telas de execução e resultado. Ainda não há validação física/Gradle.

# ALStudio · versão 0.1.215 — durações para redes sociais (versionCode 216)
## 0.1.215 (versionCode 216) · Cortes rápidos, em minutos e personalizados
- Seleção de duração em grupos Segundos, Minutos e Personalizado, mantendo 9,5 s e 10 s e acrescentando 30 s, 60 s, 1 min, 1min05s, 2 min, 2min59s, 3 min, 4 min e 8 min.
- Duração personalizada com horas, minutos e segundos, validação de 1 segundo a 23h59min59s; prévia da divisão exibe horários precisos, inclusive frações, e limita a no máximo 180 partes por execução.
- Preservados motor Media3, modos de áudio, cancelamento, arquivos de saída, telas cheias de execução e resultado e mídia original. Textos sobre redes sociais não prometem monetização. Ainda exige compilação e validação Android.

# ALStudio · versão 0.1.214 — revisão da extração M4A (versionCode 215)
## 0.1.214 (versionCode 215) · Saídas incompletas e exclusão segura
- Revisão de `AudioExtractionEngine` e do fluxo em tela cheia: sucesso continua dependendo do fechamento da gravação do M4A; cancelamento e erro não exibem saída como concluída.
- Se o destino SAF criado ficou vazio ou parcial, Resultado agora oferece ação voluntária **Excluir M4A incompleto** com confirmação explícita, aguardando o encerramento do worker de cópia antes da exclusão. Erros do provedor de arquivos são exibidos ao usuário; nenhuma exclusão automática.
- Bloqueio de Nova extração/Concluído durante uma exclusão em andamento; mantidos modo de divisão, editor, galeria, media3, schema e versões anteriores. Validação física pendente.

# ALStudio · versão 0.1.213 — extrair áudio em tela cheia (versionCode 214)
## 0.1.213 (versionCode 214) · Execução e resultado do áudio
- Após selecionar um vídeo com faixa de áudio e escolher o destino SAF, a extração abre uma tela dedicada com informações da origem e fases reais: extraindo faixa de áudio e salvando M4A.
- Cancelar solicita confirmação e invalida callbacks antigos, mesmo se o salvamento estiver em execução. A tela final apresenta sucesso com abertura do M4A realmente concluído, ou informa falha/cancelamento sem anunciar arquivo incompleto como concluído.
- O salvamento continua sob escolha do usuário; arquivos de origem e etapas de divisão de vídeo permanecem intactos. Não simular percentuais Media3.
- Testes estáticos de regressão e sintaxe Kotlin não substituem CI Gradle/Lint nem teste em aparelho.

# ALStudio · versão 0.1.212 — divisão com acompanhamento e resultados (versionCode 213)
## 0.1.212 (versionCode 213) · Processo separado da configuração
- Ao iniciar a divisão, a tela de configuração é substituída por acompanhamento em tela inteira: parte em andamento, etapa real (cortar MP4, salvar, extrair M4A), contador de partes efetivamente concluídas e botão Cancelar com confirmação.
- Ao concluir ou interromper, uma tela de resultado mostra apenas MP4/M4A publicados com sucesso no MediaStore; cada arquivo pode ser aberto individualmente, com acesso aos destinos Filmes e Música. Botões Concluído e Nova divisão.
- Não exibir percentuais inventados para o Media3; barra representa somente partes concluídas, nunca o avanço da parte atual. Preservados vídeos originais, 9,5/10 s, áudio, 180 partes, cancelamento e funcionamento sem projeto.
- Testes estáticos e PSI são verificações parciais. Build Android/Lint e testes com arquivos reais ainda necessários.

# ALStudio · versão 0.1.211 — acessibilidade e telas pequenas (versionCode 212)
## 0.1.211 (versionCode 212) · Dividir vídeo responsivo e acessível
- Seleção de 9,5/10 segundos empilha automaticamente em largura útil pequena ou com fonte ampliada, mantendo cartões com área de toque suficiente.
- Estado selecionado/não selecionado comunicado aos leitores de tela nas opções de duração e áudio; mensagens relevantes usam aviso de alteração acessível.
- Cabeçalho evita corte de texto na ampliação; progresso usa etapa e parte atual sem inventar percentual.
- Motor Media3, configurações, armazenamento, cancelamento e as cinco variantes de APK mantidos. Build Android, lint e validação em dispositivos pendentes.

# ALStudio · versão 0.1.210 — tela Dividir vídeo renovada (versionCode 211)
## 0.1.210 (versionCode 211) · Dividir vídeo com interface por etapas
- Vídeo de origem destacado com nome, duração, indicação de áudio e botão de troca diretamente no cartão.
- Duração de 9,5 ou 10 segundos escolhida em cartões laterais; três opções de áudio com seleção visível e explicações. Opções indisponíveis indicadas sem ativação incorreta.
- Prévia recolhível apresenta contagem estimada e intervalos, sem aumentar a tela quando ainda não há mídia selecionada.
- Ação de dividir e destino ficam no rodapé fixo; progresso/cancelamento, erro e conclusão continuam acessíveis. A extração rápida também recebe o padrão visual consistente.
- Não foram alterados processamento, limite de 180 partes, Media3, fluxos de importação, cópia, exportação, banco do projeto, assinatura nem cinco APKs Release. Compilação Android e teste visual em aparelho pendentes.

# ALStudio · versão 0.1.209 — ferramentas fora da edição (versionCode 210)

## 0.1.209 (versionCode 210) · Barra do editor específica para edição
- Removidos **Animar imagens** e **Prompt Flow** da barra horizontal do editor, pois são módulos independentes e não operações da timeline.
- Animar fotos e Estúdio de Cenas (Flow) continuam acessíveis pela tela inicial. Cortar, Transição, Legendas, Áudio, Marca d'água, Vozes IA e Descrição continuam na barra.
- Testes de contratos legados atualizados e novo teste de regressão para impedir retorno das duas ações à barra. Nenhum projeto, mídia ou rotina de exportação foi modificado.
- Compilação Gradle, Lint e funcionamento físico ainda precisam ser confirmados no CI/aparelho.

# ALStudio · versão 0.1.208 — CI172: teste de imagens atualizado (versionCode 209)

## 0.1.208 (versionCode 209) · Teste de regressão compatível com novo editor
- Corrigido `tools/test_main_image_clip_169_contract.py`, cujo contrato antigo exigia o botão Imagem diretamente na barra inferior, removido intencionalmente em 0.1.206.
- A verificação agora garante que `EditorScreen` passa `onAddImage` para `UnifiedEditorTimeline` e que a opção Imagem permanece no menu Adicionar; também rejeita o retorno do atalho duplicado.
- Nenhuma mudança no comportamento de inserção, dados, cópias de mídias, exportação, assinatura ou atualização automática das novidades.
- CI 172 interrompeu a validação local antes do Gradle; compilar e testar no GitHub Actions continua pendente.

# ALStudio · versão 0.1.207 — editor, mídia e Sobre (versionCode 208)

## 0.1.207 (versionCode 208) · Sobre e Novidades
- Um único destaque de mudança em Sobre, identificação Adriedson Lemos, Pix com copiar e abertura do link GitHub configurado no build; histórico exclusivo em Novidades.
- Novidades sobe para o topo das Configurações; `WhatsNewSeenStore`, `forWhatsNew`, histórico e botão Continuar foram preservados.

## 0.1.206 (versionCode 207) · Ferramentas de edição
- Salvar fixo no topo, Reparar mídias no menu; barra inferior sem duplicatas de Vídeo/Imagem/PiP; Animar imagens em segundo lugar.
- O menu Adicionar da timeline mantém todas as inserções. Voltar de Animar imagens retorna ao editor quando o módulo foi aberto por um projeto.

## 0.1.205 (versionCode 206) · Proteção das mídias
- Cópias automáticas antes de usar mídias importadas no projeto, via MediaStore com `IS_PENDING`/rollback e caminho privado em Android 8/9.
- Reutilização de cópia existente com verificação de acesso, proteção ao abrir projetos antigos, sem sobrescrever rascunhos modificados durante a cópia.
- Imagens principais já possuíam cópia durável privada e continuam protegidas; novas imagens PiP usam MediaStore.
- Projetos mantêm `schemaVersion=4`, dados antigos, exportação e autenticação; sem apagar originais nem limpar mídias automaticamente.
- Pendentes compilação Gradle, instrumentação e testes com armazenamento baixo/mídias longas.

## 0.1.204 (versionCode 205) — Subtitle Studio: movimentos suaves
- Cinco animações temporais novas com entrada/saída em curvas suaves: `soft_pop`, `cinematic`, `soft_fade`, `impact` e `glide`.
- Núcleo de curvas e limites no módulo Kotlin `:subtitle-core`, usado pelos mesmos quadros de `SubtitleAnimations.frame` que abastecem prévia e exportação MP4.
- Oito estilos principais agora combinam aparência e movimento moderno; 25 presets anteriores, 22 animações legadas e serialização permanecem disponíveis.
- Contratos/JUnit cobrindo velocidade, duração curta, determinismo, valores finitos e persistência. Verificar Gradle, Lint e MP4 reais no CI/aparelho antes de afirmar equivalência visual total.

## 0.1.203 (versionCode 204) — CI169: contrato da tipografia
- Corrigido o teste `SubtitleTypographyTest.fontsAreLocalAndUnknownFallsBack`, que ainda esperava três famílias apesar da inclusão de Cursiva na 0.1.202.
- Adicionados testes para normalização da fonte Cursiva, rejeição segura de URL remota e persistência pelo JSON do projeto.
- Sem alterar a fonte disponível no app, a renderização Compose/Media3, as legendas, o schemaVersion 4 ou os cinco APKs previstos.
- O CI169 passou pela compilação Kotlin mas falhou em 1/636 testes; a confirmação definitiva exige reexecutar o workflow.

## 0.1.202 (versionCode 203) — Subtitle Studio
- Oito estilos de apresentação no início da galeria, com antigos presets acessíveis em uma opção separada. Efeitos recomendados primeiro; efeitos anteriores recolhidos.
- Formatação visual Original / MAIÚSCULAS / minúsculas persistida por legenda, personagem ou projeto. Texto para SRT e Gemini não é reescrito.
- Adicionado módulo Kotlin `:subtitle-core`, independente do Android, para transformação de texto com locale pt-BR, reutilizado na prévia e exportação. Família cursiva do sistema adicionada sem baixar fontes externas.
- Preservados schemaVersion 4, estilos existentes, fila de vozes e cinco APKs. Gradle/Lint e testes reais de exportação pendentes.

## 0.1.201 (versionCode 202) — Atualizações e Novidades mais compactas
- Novidades na primeira abertura mostra somente a versão instalada; histórico completo continua acessível ao tocar em Ver histórico.
- Sobre destaca as três últimas versões e permite consultar versões antigas por opção, sem lista interminável ao abrir.
- Atualizações mostra porcentagem, velocidade recente (MiB/s), quantidade transferida e tempo restante aproximado quando houver dados; interface usa ALStudioShapes e evita ações duplicadas.
- Regras de segurança mantidas: descarga manual, verificação SHA-256, pacote/versão, confirmação Android e preservação de projetos. Build Android/Lint completos pendentes.

## 0.1.200 (versionCode 201) — Padronização visual ampliada
- Estúdio de Cenas Flow e assistentes: botões principais com `ALStudioShapes.button`, preservando funções e diálogos.
- Central de Vozes, Vozes IA, personagens, sincronização de palavras e configurações Gemini: cartões e janelas com cantos padronizados.
- Corte, Exportação, Vídeo salvo, Home, Animação de imagens e painéis inferiores: geometrias mais uniformes e discretas, sem alteração de lógica ou formato dos vídeos.
- Incluído teste de contrato visual para barrar regressões nos componentes compartilhados. Compilação e teste em aparelho pendentes.

## 0.1.199 (versionCode 200) — Padronização visual, PiP e áudio
- Escala `ALStudioShapes` aplicada ao tema Compose e telas principais para botões, cartões, diálogos e painéis com cantos discretos. Janela Salvar edição compactada sem alterar operações.
- PiP com prévia vertical compacta inicial (250 dp) e botão Ampliar/Reduzir, ações compactas e ajuda recolhível. Geometria e composição preservadas.
- Áudio com reprodução Play/Pausa por faixa adicional e música, player isolado compartilhado e parada ao ouvir mixagem, corte ou outra faixa. Controles e textos redundantes recolhidos; extração avançada preservada.
- Regressão de contratos e versionamento atualizados; build Android e testes em aparelho ainda precisam ser executados.

# ALStudio · versão 0.1.199 — Galeria integrada para vídeos

## v0.1.198 · versionCode 199
- Corrigida seleção inicial de vídeos em **Dividir vídeo** e **Extrair áudio**: agora abre a galeria integrada com miniaturas, pastas, busca e atualização, usando o mesmo navegador de Criar projeto/Inserir imagem.
- O seletor Android Files fica como alternativa no ícone de pasta e quando a permissão da galeria não estiver disponível. Fonte e projetos não são alterados até ação explícita.
- Voltar fecha o navegador e preserva a ferramenta; mantém importação de vídeo por URI, modos de áudio e processamento de 9,5/10 segundos. Novo teste de contrato de galeria e rotas.
- VersionName 0.1.198 / versionCode 199; schemaVersion 4, cinco APKs Release, assinatura e demais módulos preservados. Build Android/Lint precisam ser validados no CI.

# ALStudio · versão 0.1.197 — Correção CI163 Media3 Lint

## v0.1.197 · versionCode 198
- Corrigida a falha `UnsafeOptInUsageError` do workflow Gerar APK 163: `AudioExtractionEngine` agora faz opt-in local nas APIs instáveis Media3, sem repassar o requisito para `QuickVideoToolsScreen`.
- Incluído teste contra regressão do uso indevido de `@UnstableApi` no extrator; Lint não foi desativado.
- Atalhos Dividir vídeo/Extrair áudio, Media3, fluxo de salvamento, projetos e assinatura preservados. O Lint e APK completos precisam ser confirmados no GitHub Actions.

# ALStudio · versão 0.1.196 — Ferramentas rápidas para Flow

## v0.1.196 · versionCode 197
- Novo atalho **Dividir vídeo** na Home: 9,5 ou 10 segundos, MP4 por parte e último trecho preservado.
- Modos de áudio: manter original, remover ou extrair também M4A por parte (Android 10+).
- Novo atalho **Extrair áudio** na Home reutiliza AudioExtractionEngine e SAF.
- Processamento sequencial com cancelamento, nomes únicos por sessão, limite de 180 partes e galeria por IS_PENDING.
- Novos testes de segmentação e contratos, docs e versionamento alinhados.
- Build/Media3 real, qualidade de cortes e compatibilidade com formatos diversos ainda exigem validação em CI/aparelho.

# ALStudio · versão 0.1.195 — Correção CI161

## v0.1.195 · versionCode 196
- Corrigidos os erros Kotlin `Unresolved reference 'height'` em `ProjectDraftUi.kt`, nas duas referências usadas pelo diálogo de saída com três botões horizontais.
- Incluído import `androidx.compose.foundation.layout.height` e novo teste de regressão verificando o contrato do layout Compose.
- Fluxos de exportação/retorno, inserir vídeo/imagem, estilos, vozes Gemini, cache e dados do projeto permanecem inalterados. O Android completo deve ser recompilado no CI.

# ALStudio · versão 0.1.194 — Exportação, retorno e inserção de mídias

## v0.1.194 · versionCode 195
- Exportação: botão Concluir substitui Fechar e só retorna à Home depois do commit do projeto. Se o commit falhar, permanece no editor/exportação sem apagar o MP4 salvo.
- Saída: modal com três ações e ícones em linha (Salvar/Descartar/Continuar); Salvar como cópia separado para projetos existentes.
- Vídeo +: após seleção de um ou vários vídeos, confirmar Início/Antes/Depois/Final; sem alterar projeto antes do consentimento. Inserção temporal reusa ImageClipPolicy, deslocando legendas, tempos por palavra, sobreposições e áudios desvinculados dos clipes quando posteriores; áudio ligado a clipe mantém vínculo.
- Imagem: seleção das mesmas quatro posições lado a lado, título Inserir imagem, duração mantida.
- Barra inferior finita e mais compacta: cartão 56 dp, ícone 48 dp, espaçamento 4 dp, padding 8 dp.
- Testes de contrato para navegação e UI, JUnit para inserção de vídeos e sincronização. Integrações anteriores preservadas; Android completo pendente no CI.

# ALStudio · versão 0.1.193 — Vozes IA Compacta

## v0.1.193 · versionCode 194
- Simplificação do painel Vozes IA: cada fala mostra texto compacto, personagem, estado real do WAV e somente os três ícones Ouvir/Gerar, Tom e Voz. Cards não expandem com botões grandes.
- Ações antigas permanecem acessíveis no toque prolongado: Inserir/Substituir faixa, Refazer com confirmação Gemini, Ajustar WAV, Restaurar original e Excluir faixa com confirmação.
- Barra com prontas/total, barra de progresso, restantes e botões globais. Personagens e detalhes da fila/revisão ficam recolhidos, com acesso explícito.
- Novo aviso uma vez por retorno, somente após geração iniciada, para pendências de WAV; não gerar antes de confirmação. Se há fila antiga, abrir revisão em vez de substituí-la ou repetir chamada incerta.
- Regras puras `VoiceIaCompactPolicy` e testes JUnit/contratos de UI. Manter schemaVersion 4, personagens, Central, cache e API sem mudanças.

# ALStudio · versão 0.1.192 — Estilos por Personagem e Editor

## v0.1.192 · versionCode 193
- Tela Legendas: menu Mais > Estilos por personagem, reutilizando o editor de estilo em lote; perfil visual persistido no projeto por speakerId, aplicado somente às falas do personagem, com exceções individuais e restauração explícita da herança.
- A mesma legenda materializada é usada pelo Compose e exportador Media3; IDs, textos, horários e tempos por palavra são preservados na alteração visual.
- Rolagem: salvar/cancelar uma edição não reposiciona a lista; acompanhar a reprodução continua sendo opção do usuário.
- Vozes IA somente abre quando o projeto contém legenda válida; Central de Vozes e Narração permanecem independentes.
- Menu inferior do editor é finito, sem repetição infinita. Playlist atualiza ao mudar duração de imagem; diagnóstico de reprodução ainda depende de teste Android real.
- Novos testes JUnit para herança de estilo, exceções, JSON legado e atribuição; regressões Python e parser Kotlin não substituem Gradle completo.

# ALStudio · versão 0.1.191 — Correção CI157

## v0.1.191 · versionCode 192
- Corrigido teste JUnit obsoleto que exigia mudar o ID da prévia ao trocar de chave Gemini, contrariando a regra vigente da Central de Vozes 0.1.190.
- Testes agora comprovam que a mesma voz/modelo/interpretação/frase reutilizam o WAV mesmo com outra credencial, e que mudanças em modelo, voz ou tom geram IDs diferentes.
- Sem alteração do comportamento TTS, da segurança das credenciais, do catálogo, de arquivos WAV ou de projetos.
- Build Android completo e testes no aparelho dependem de uma nova execução do GitHub Actions.

# ALStudio · versão 0.1.190 — Central de Vozes Google

## v0.1.190 · versionCode 191
- Central acessível na Home, no editor Vozes IA e na Narração. Seleção de voz para personagem/fala continua sem solicitar síntese.
- Catálogo JSON local é reutilizado em todas as telas e mantido em falhas, com atualizar manualmente e opção de atualização automática (desativada inicialmente).
- Prévia unificada com a frase fixa: "Olá! Este é o ALStudio. Aqui você corta vídeos, edita cenas e cria novas histórias. Fácil, não é? Agora... vamos ouvir esta voz!". Armazenada em `filesDir` por ID de modelo, voz, estilo e frase. Prévia existente reproduz sem API; primeira geração exige confirmação de cota.
- Limites 50/100/250 MB configuráveis, LRU com prioridade para não favoritas, apagar prévias somente por ação explícita; catálogo e favoritos permanecem.
- Vozes IA simplificada: barra Central/Tom/Gerar/Inserir, vozes dos personagens persistem e herança por legenda preservada. Narração reaproveita mesmo catálogo e amostras; sem alterações automáticas em projetos.
- Testes estruturais, Kotlin PSI e testes de identidade de prévia; sem alegar build Android completo sem GitHub Actions.

# ALStudio · versão 0.1.189 — Interpretação por personagem e revisão de vozes

## v0.1.189 · versionCode 190
- **Interpretação por personagem:** salva preferências de estilo para cada personagem, herdadas por suas falas. Permite exceções por fala, herança/restauração e interpretação geral persistida, sem apagar vozes já selecionadas.
- **Teste de combinação:** novo botão para gerar uma amostra curta após consentimento explícito sobre consumo de cota Gemini. O WAV de teste vai para cache temporário e não é inserido na timeline nem nos rascunhos.
- **Revisão do lote:** mostra prontas, pendentes, sem voz, áudio incompatível com escolhas atuais, sinais de sincronização e fila incerta; detalhamento por personagem e sem personagem.
- **Geração seletiva:** solicitar falas pendentes de um personagem pelo cartão, ou apenas pendentes do filtro ativo no painel de revisão. Diálogo de confirmação de chamadas permanece obrigatório.
- **Segurança de retomada:** compara voz, modelo e interpretação antes de retomar ou reutilizar WAVs, marcando itens divergentes como STALE sem tentar automaticamente; arquivos existentes intactos.
- **Compatibilidade:** `voiceIaVoices` adiciona campos opcionais `defaultStyle`/`speakerStyles`/`cueStyles`, preservando JSON schemaVersion=4, Gradle e demais fluxos.
- **Validação:** testes estruturais e Kotlin isolado, não substituem build Gradle nem testes físicos Android.

# ALStudio · versão 0.1.188 — Voz Gemini por personagem

## v0.1.188 · versionCode 189
- **Personagens:** atribuição local de uma voz Gemini por personagem reutilizando o ID já cadastrado em Legendas, persistida no projeto, com exceção por legenda e opção de herdar/remover. Preferência por voz geral continua consentida.
- **Interface:** faixa horizontal de personagens, filtro e busca compactos, cartões com ícones e cor do personagem, prévia reduzida com botão de ampliar. Lista filtrada não altera a fila total.
- **Fila segura:** itens de voz incompatível passam a STALE; WAVs ficam preservados e não são feitas chamadas automáticas por alteração de personagem.
- **Legendas:** geração automática permite visual clássico (mesmo estilo inicial SRT) ou Karaokê IA; mantém dados temporais, IDs e marcações por palavra. Sem alterar arquivos importados.
- **Compatibilidade:** `voiceIaVoices` opcional em `VideoProject`, `schemaVersion=4`, versionamento, cinco APKs, rascunhos e backups preservados.
- **Pendente:** confirmar compilação e instrumentação Android no CI e testar UI/performance em dispositivos físicos.

# ALStudio · versão 0.1.187 — Correção de compilação do CI154

## v0.1.187 · versionCode 188
- **Build AndroidTest:** removido o import incorreto de `assertDoesNotExist` em `HomeAboutPreviewAndroidTest.kt`, que impedia `:app:compileDebugAndroidTestKotlin`. As asserções de ausência continuam ativas.
- **Prevenção de regressão:** verificação de código-fonte para imports incorretos das asserções Compose em testes instrumentados.
- **Versionamento:** sincronizados Gradle, CI, empacotador dos cinco APKs, Sobre/Novidades, manifesto GitHub Manager e documentação. Sem alterações em recursos do editor ou formato dos projetos.
- **Pendente:** confirmar `:app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:lintDebug :app:assembleRelease` no GitHub Actions e testes Android físicos.

# ALStudio · versão 0.1.186 — Salvamento e atualizações mais diretos

## v0.1.186 · versionCode 187
- **Sobre:** somente Verificar atualizações como ação principal; removidos os botões Ver novidades e Testar visual da Home do Sobre.
- **Configurações:** removido o cartão independente de Atualizações pelo GitHub. A tela fica vinculada ao Sobre.
- **Atualizador:** não oferece campo para repositório manual; usa a origem pública definida no APK pelo CI. Histórico de Releases limitado a 20 por consulta, com capacidade de leitura de até 8 milhões de caracteres.
- **Atualização no aplicativo:** mantém confirmação, download interno com SHA-256, validação do pacote e abertura do instalador do Android; não há download/instalação silenciosos.
- **Salvar projeto:** diálogo curto e vertical com alternativas claras para não persistir projetos indesejados. Mantido Salvar cópia, restauração e rascunhos temporários.
- **Testes:** contratos de navegação/segurança e casos de resposta excessiva; build completo Android e instalação física ainda pendentes.

- **Legendas automáticas:** removidas descrições duplicadas e títulos de passos sem utilidade, substituídos por estado curto e ajuda `?`; duração e limite de 10 minutos preservados.
- **Gemini:** confirmação curta com informação essencial de consentimento sobre envio de áudio ao Google e risco de uso de cota/cobrança. Detalhes de estimativa, cache e cotas continuam consultáveis sem segunda chamada.
- **Personagens:** diálogo sob medida, botões de seleção compactos e ajuda contextual; associação só muda após toque explícito.
- **Revisão de IA:** o texto explicativo de diarização passou para `?`, sem presumir nomes reais nem mudar as cores exportadas.
- Projetos `schemaVersion=4`, backups, modelo Vosk, Gemini, cinco APKs e funções anteriores preservados. Build Android não testado localmente.

# ALStudio · versão 0.1.184 — Interface de Legendas compacta
- Barra superior do player combina Linha do tempo, ajuda, controles, Seguir e Ampliar; remove resumo de horário e mensagem de reprodução redundantes.
- Zoom 1×/2×/4× agora fica em menu junto ao progresso, sem linha exclusiva.
- Filtro de personagem em menu com opção Gerenciar personagens; timeline continua com todas as falas, atenuando as não filtradas. Selecionar bloco fora do filtro restaura visualização de todas as legendas.
- Salvar, Desfazer, Buscar e Mais em cabeçalho compacto; Mais reúne Importar, Exportar, Editar todas e Apagar todas com confirmação. Nova e Automáticas ficam visíveis.
- Toque manual na lista desativa acompanhamento automático e mantém seleção; reativação pelo ícone. Prévia compacta limitada a 190 dp para aumentar área da lista.
- Preservados IDs/horários/cores, projetos legados schemaVersion 4, Vosk/Gemini e CI 5 APKs; build Android e testes físicos pendentes.

# ALStudio · versão 0.1.183 — Diarização Gemini revisável
- Gemini 3.5 Transcribe pode solicitar diarização (`mode.diarization_mode=speaker`) junto com marcações por palavra, opt-in e na mesma solicitação de transcrição.
- Parser associa `word_info.speaker` a IDs provisórios únicos por execução, separa legendas na mudança de voz e deixa sem identidade quando a API não identifica; não adivinha nomes.
- Nova revisão permite criar personagens locais por voz, renomear, vincular a personagem existente ou deixar sem atribuição; a confirmação aplica todos os vínculos atomicamente ao rascunho.
- Checkpoint de transcrição preserva os rótulos provisórios para revisão após interrupção; compatibilidade legado `schemaVersion=4` e versionCode 184.
- Identificação infalível e reconhecimento facial NÃO implementados; CI Android e validação com resposta real Gemini pendentes.

# ALStudio · versão 0.1.182 — Legendas por personagem e revisão compacta
- Adicionado cadastro local de até 16 personagens com nome/cor, associação manual por legenda, filtros, indicação na lista/timeline e aplicação opcional de cor com confirmação.
- Prévia da tela Legendas inicia compacta e pode ser ampliada; zoom 1×/2×/4×, faixa de legendas com cor por personagem, distinção entre legenda ativa e selecionada e lista com acompanhamento opcional.
- Controles secundários recolhidos em Mais ferramentas para reservar altura para a revisão. Projetos antigos e `schemaVersion=4` preservados; versionCode 183.
- Reconhecimento automático de locutores NÃO incluído; compilação Android e testes de MP4 no aparelho pendentes.

# ALStudio · versão 0.1.181 — Legendas com prévia e faixa de vídeo

- Corrigida prévia preta quando não existe legenda selecionada; player Media3 sempre disponível com clipes do projeto.
- Linha do tempo virtualizada passa a exibir faixa de vídeo/foto e faixa de legendas, com cursor e miniaturas sob demanda.
- O vídeo pode ser navegado pela faixa ou barra de progresso; Nova usa o horário atual e mantém limites do projeto.
- Adicionados testes de limites entre clipes e contratos de UI; `versionCode 182`, sem alterar `schemaVersion=4`.

# ALStudio · versão 0.1.180 — Correção do instalador Vosk

- Novo `VoskArchiveInstaller` puro Kotlin/JVM valida ZIP completo com CRC, limites de 4.000 entradas e 300 MiB de extração, proteção contra Zip Slip/duplicação, estrutura compatível com modelo português oficial e instalação transacional após validação.
- Mantém modelo já funcional; substitui apenas pasta incompleta após conferir o novo pacote e restaura instalação anterior em caso de interrupção detectada.
- `VoskInstallFeedback` define categorias de erro e mensagens seguras, sem revelar URIs nem detalhes de arquivo. Diagnóstico local recebe código de falha controlado.
- `VoskArchiveInstallerTest` cobre ZIP oficial, pasta extra, raiz, modelo moderno, ZIP inválido/errado/inseguro, limite de expansão e restauração.
- 0.1.180/versionCode 181; `schemaVersion=4` e cinco APKs Release preservados. Gradle/Android real pendente.

# ALStudio · versão 0.1.179 — Sessões temporárias e saída confirmada

- `ProjectDraftSession` mantém edições em memória até confirmação. `EditorProjectViewModel` separa `stage`, `commit`, `commitCopy` e `finishWithoutSaving`; novas importações não criam projeto permanente silenciosamente.
- Voltar do editor pergunta Salvar, Salvar cópia (existente), Descartar ou Continuar. Projeto sem mudanças sai sem confirmação.
- `ProjectDraftRecoveryStore` registra sessão em arquivo privado com AtomicFile/sha256 e solicita escolha para recuperação após interrupção; não substitui versão salva modificada.
- Histórico automático somente após confirmação, tela de backup com tamanho/pasta e limpeza explícita de backups órfãos. Versão 0.1.179/versionCode 180, `schemaVersion=4`.
- Sem build Gradle/Android local; validar no CI e dispositivo físico.

# ALStudio · versão 0.1.178 — Recuperação de mídias inacessíveis

- Adicionada tela `ProjectMediaRepairScreen` no editor com lista de vídeos, fotos, PiPs, música e vozes inacessíveis, sem registrar URI privada no diagnóstico.
- Seleção por `OpenDocument`: verifica MIME, leitura, duração em relação ao recorte, permissão SAF persistida para vídeo/áudio e cópia privada para foto.
- `ProjectMediaRelink.replace()` troca somente a referência do item por ID e URI original, rejeitando seleções atrasadas; preserva cortes, duração, ordem, legendas, PiP e schema JSON 4.
- Nova rota `media_repair` e testes Kotlin/JUnit de referências e proteção de estado. VersionName 0.1.178 e versionCode 179 sincronizados no Gradle, README, RELEASE_NOTES, sobre/novidades, CI e metadados.
- Testes locais são estruturais/isolados; CI Android e validação física continuam pendentes.

# ALStudio · versão 0.1.177 — Correção JUnit do PiP (workflow 147)

- Corrigida a expectativa desatualizada em `OverlayEditorLogicTest.acceptsSmallAndManualPercentages`: após a ampliação do PiP para 150%, **91% é válido**.
- Adicionadas verificações explícitas de 90%, 91%, 100%, 150% e rejeição de 151%, mantendo também a rejeição de 0%.
- Nenhuma alteração no algoritmo de PiP, no exportador Media3, no formato de projetos (`schemaVersion=4`) ou nos arquivos de mídia.
- Workflow 147: compilação Kotlin Debug/Release aprovou; 554 testes unitários foram executados, 1 falhou por contrato antigo; esta correção aguarda nova execução do Gradle em CI.
- Versões do Gradle/CI, workflow, README, RELEASE_NOTES, Sobre/Novidades, metadados e empacotador atualizados para 0.1.177 / versionCode 178.

# ALStudio · versão 0.1.176 — Enquadramento livre de fotos no editor

- Adicionado editor visual de foto na faixa principal, com Ajustar/Preencher, zoom, arrasto, centralizar, confirmar/cancelar e seleção preservada.
- Foto mantém quatro novos parâmetros opcionais no JSON (`imageFrameMode`, `imageZoom`, `imagePanX`, `imagePanY`) e é aplicada pela matriz de transformação tanto na prévia como nas sequências Media3 durante a exportação.
- Adicionado cálculo puro de geometria com limites de deslocamento e proteção contra números não finitos. Fotos de projetos legados permanecem em modo Ajustar e zoom 1×.
- Incluídos testes de contrato e JUnit (default legado, preenchimento de aspecto, limites de pan e JSON) e verificação sintática.
- Preservados schemaVersion 4, PiPs, legendas, áudio, transições existentes, cinco APKs Release e integrações de APIs.
- Não há suporte comprovado a crossfade ou virada 3D; compilação e execução no Android ainda são pendentes.

# ALStudio · versão 0.1.175 — Editor de tempo, layout e PiP mais flexível

- Corrigido campo de tempo compartilhado: foco não limpa os dígitos; permite seleção e alteração parcial antes de salvar.
- Aumentado limite de escala PiP de 90% para 150%, removida margem obrigatória e mantida proporção; novas opções de enquadramento Ajustar/Preencher e campo `Overlay.fitMode` opcional com default `fit`.
- Prévia e compositor Media3 usam a mesma função de geometria normalizada; colisões entre PiPs continuam exigindo aprovação.
- Ocultadas faixas de timeline sem conteúdo, mantendo o acesso por menu Adicionar e o cursor sincronizado.
- Seis efeitos reais já existentes reorganizados em cartões visuais; os demais preservados em Ver todos, sem reivindicar dissolvência real.
- Acrescentados testes unitários de geometria, bordas, zoom, fallback e persistência, além de teste de contrato visual; schemaVersion=4, cinco APKs Release e integrações existentes mantidas.
- Pendências: fotos da faixa principal em modo livre, dissolvência verdadeiramente sobreposta, compilação Gradle/Android e testes físicos da prévia/exportação.

# ALStudio · versão 0.1.174 — Edição gestual direta na timeline

- Encaixe magnético opcional (até 350 ms de um ponto existente), pausa da prévia durante arrasto e alerta quando um recorte descartaria legenda, PiP ou áudio totalmente contido no trecho.
- Adicionadas seleção sem navegação, alças visuais, arrasto horizontal de imagens, vídeos, PiPs, áudio, vozes independentes e legendas, com commit único ao soltar.
- Adicionado zoom 1×/2×/4×/8×, espaço extra após o vídeo para alongar fotos e desfazer/refazer para alterações gestuais.
- `TimelineDirectEdit` centraliza limites: recortes de vídeo e áudio respeitam a fonte e mínimo de 250ms; foto principal permite 1s até 15min; PiP não ultrapassa o projeto e bloqueia novas colisões não aprovadas.
- Campo opcional `Overlay.sourceStartMs` (default 0) persiste o recorte pela esquerda e passa para a prévia e exportação Media3 do vídeo/áudio PiP, preservando schemaVersion 4.
- Ao reordenar clipes principais, elementos totalmente contidos acompanham o clipe, elementos que atravessam bordas mantêm horários e provocam aviso para revisão.
- Mantidos gallery/SAF da 0.1.173, APIs, diagnósticos, funções avançadas, cinco variantes Release. Android/Media3 real permanece pendente.

# ALStudio · versão 0.1.173 — Importação de imagens da galeria

- Corrigida a exceção de `image_import` em `StaticImageClip.kt`, identificada no diagnóstico de 05/11/2026 e reproduzida por vídeo: `BitmapFactory.decodeStream` devolve `null` quando `inJustDecodeBounds=true`, sem indicar erro.
- `openInputStream` é verificado separadamente e os limites de pixel/tamanho continuam validados pelas dimensões de `BitmapFactory.Options`.
- Teste Android para JPG/PNG válidos e entrada JPEG corrompida; contrato Python para impedir regresso do operador Elvis sobre `decodeStream`.
- Mantidos schemaVersion=4, 5 APKs, APIs, projetos e todas as mudanças da 0.1.172.

# ALStudio · versão 0.1.172 — Linha do tempo unificada, importação e diagnóstico

- Unificadas as pistas do editor com cursor de reprodução comum e faixa visual dedicada a fotos (fotos ainda são clipes principais no render, não overlays extras).
- Atalho Imagem usa DeviceMediaBrowser, o mesmo da seleção de Vídeo e PiP, com alternativa SAF; fotos selecionadas são copiadas para armazenamento privado e lidas via FileProvider.
- Eventos API tipados (serviço/ação/modelo público/HTTP/categoria/latência/consumo informado), sem credenciais nem texto da solicitação; menos eventos de salvamento de projetos no relatório.
- Protegido indicador de progresso de Animar Imagens e ampliada classificação de arquivo ausente/modelo inválido. Correções históricas de Vosk/Media3 permanecem pendentes de confirmação no aparelho.
- Compatibilidade de VideoProject schemaVersion=4, Estúdio, Gemini, redes sociais, backups e cinco APKs mantida.

# Histórico de alterações — ALStudio 0.1.171

- **Editor de cortes simplificado:** prévia ocupando o espaço superior, uma régua visual com 12 miniaturas, cursor arrastável e ações grandes Dividir, Aparar, Remover. Ação Pronto retorna ao editor principal; ajuste preciso, mover, excluir clipe e refazer ficam no menu secundário.
- **Recorte visual:** alças roxas escolhem o que manter; alças amarelas escolhem o que remover. A remoção do intervalo pede confirmação, divide a mídia sem regravar o original, remonta a sequência, mantém a transição na borda final e ajusta horários globais de legendas e PiP.
- **Segurança e compatibilidade:** undo/redo de até 15 passos em memória, mínimo de 250 ms por trecho, proibição de apagar o único clipe inteiro e persistência em schemaVersion 4. Áudio vinculado a clipe mantém referências; MP4 final ainda depende de validação real.
- **Regressão:** testes do núcleo e controle visual adicionados. Sintaxe e estrutura verificáveis localmente; CI Gradle e teste no Android são obrigatórios antes de declarar funcionamento aprovado.

# Histórico de alterações — ALStudio 0.1.170

- **Correção CI143:** `StaticImageClip.kt` declara `@androidx.annotation.OptIn(UnstableApi::class)` na função `ClipMediaItems.playback`, que chama `MediaItem.Builder.setImageDurationMs`. Corrige especificamente `UnsafeOptInUsageError` encontrado em `:app:lintDebug` do workflow **Gerar APK 143** (0.1.169).
- **Sem mascarar diagnósticos:** lint permanece ativo, sem baseline, supressões globais ou `abortOnError=false`.
- **Compatibilidade:** a função Imagem/Capa 0.1.169, editor, projeto JSON schemaVersion 4, Estúdio, Gemini, Redes Sociais e cinco APKs Release são preservados. Versão 0.1.170, versionCode 171.
- **Validação:** execução local do contrato para opt-in, testes estruturais e sincronização; compilação Gradle/Lint e teste do MP4 no aparelho ainda precisam ser executados na nova versão.

# Histórico de alterações — ALStudio 0.1.169

- **Fotos como clipes principais:** no editor, a opção **Imagem** abre o seletor do Android (SAF), valida JPG/PNG/WebP/HEIC/HEIF/BMP, limita arquivo a 24 MiB e imagem a 24 megapixels, permite definir de 1 a 30 segundos e inserir como capa no início, antes/depois do trecho selecionado ou no fim, sem alterar arquivo original.
- **Prévia/edição:** foto na mesma faixa Vídeo dos demais clipes, com rótulo próprio e miniatura; tocar nela abre opções para alterar duração, duplicar, mover ou excluir. Prévia Media3 usa `MediaItem.Builder.setImageDurationMs`; captura de quadro de origem fica desabilitada em foto. Tela Duração usa amostragem de bitmap em IO.
- **Exportação real via Media3 Transformer:** imagem via `EditedMediaItem.Builder.setFrameRate(30)` com duração configurada, mantidos efeitos de vídeo e áudio de fundo. Extrator e reconhecimento de fala ignoram trechos de foto sem áudio, mas preservam a duração no deslocamento das legendas. **Falta testar MP4 e sincronismo em Android real; testes estruturais não substituem build**.
- **Sincronização:** ao inserir/resimensionar uma foto, os elementos com tempo absoluto posteriores (legendas com tempo por palavra, PiPs e áudio extra global) avançam junto com os clipes. Trilhas de áudio vinculadas a ID de clipe seguem o deslocamento automaticamente. Música global mantém início no zero. Elementos cujo intervalo cruza o ponto de inserção podem exigir revisão manual.
- **Compatibilidade:** `Clip.isImage` e `imageMimeType` opcionais no JSON (defaults para vídeo), schemaVersion 4 mantido. Preservar projetos legados, recursos do Estúdio, Gemini, Redes Sociais, cinco APKs Release e versionCode 170. Fotos dependem da permissão de leitura SAF ainda válida; arquivo movido/excluído fora do app precisará ser relocalizado.

# Histórico de alterações — ALStudio 0.1.168

- **Meta oficial, sem App Secret:** cliente Facebook Login SDK 19.0.0, autorização pelo Android sob toque, consulta `/me/accounts` e vinculação visual da Página cadastrada. Os IDs são públicos e persistidos; tokens de Página ficam apenas em memória e a sessão do usuário é gerida pelo SDK. A ação "Desconectar Meta" revoga a sessão local do SDK, sem excluir as fichas do ALStudio.
- **Publicação com sessão Meta:** autorização separada de `pages_manage_posts` para publicar; se a permissão existir e a Página estiver autorizada na sessão, dispensa colagem do token temporário no diálogo, ainda exigindo confirmação e estado UPLOAD_REVIEW antes do primeiro POST. Modo de token manual preservado como alternativa.
- **Configuração da Meta:** `META_APP_ID` e `META_CLIENT_TOKEN` opcionais no workflow, validados como IDs públicos no Gradle. Sem valores, o botão de login fica desabilitado e a publicação assistida continua disponível. App Secret é proibido no APK. Registre os hashes reais da assinatura Android e solicite revisão de `pages_show_list`, `pages_read_engagement`, `pages_manage_posts` nos produtos Meta. Não declarar produção habilitada sem aprovação.
- **TikTok:** central explica que Login Kit exige domínio verificado com HTTPS, certificado de assinatura e um backend próprio para troca de código por tokens, sem armazenar `client_secret` no cliente. A chave pública `TIKTOK_CLIENT_KEY` é opcional e não realiza login sozinha. Modo avançado de token temporário e status continuam disponíveis; OAuth TikTok integrado ainda pendente.
- **Compatibilidade:** não muda schema social 1 nem VideoProject schema 4, Editor, Gemini, Wizard ou o OAuth YouTube. Mantém 5 APKs Release e versionCode 169. A presença do SDK adiciona dependência a validar no CI; build, login, publish e visual Android real não foram executados localmente.

# Histórico de alterações — ALStudio 0.1.167

- **Facebook Página:** vínculo de ID público confirmado pela Graph API v26.0 usando um token OAuth de Página inserido apenas para aquela sessão; START → upload binário → FINISH de Reel, cada envio exige consentimento e a conta deve corresponder à Página vinculada. Recebimento da API não garante processamento/público.
- **TikTok:** consulta oficial `creator_info` antes do envio para mostrar identidade, opções de privacidade e restrições de interação; seleção consciente, marcação opcional de conteúdo criado com IA, upload `FILE_UPLOAD` dividido em blocos, e consulta manual do status via `publish_id`.
- **Segurança:** o token OAuth é inserido no modo avançado, não persistido nem exportado; não há App Secret no APK, nem troca automática de tokens ou reenvio silencioso. A conexão não é login OAuth integrado, e o usuário deve obter token autorizado externamente. `UPLOAD_REVIEW` é gravado antes de qualquer POST; falha incerta exige inspeção da plataforma. `REMOTE_SUBMITTED` NÃO é confirmação de publicação pública.
- **Contas e compatibilidade:** perfil pessoal Facebook e Kwai permanecem manuais. `remotePageId` opcional não altera o schema social 1 nem `VideoProject` schemaVersion 4. Migração de cadastros 0.1.165/166, Gemini, Editor, Wizard e YouTube preservados. Metadados, fluxo de cinco APKs Release e versionCode 168 sincronizados.
- **Configuração externa:** Meta exige permissões aprovadas `pages_manage_posts`, `pages_read_engagement`/`pages_show_list`; TikTok exige `video.publish` e auditoria para visibilidade pública. No modo atual, tokens são fornecidos por ação, NÃO existe autenticação persistente nem OAuth integrado Meta/TikTok. Não publicar sem permissões reais.
- **Limites e testes:** nenhum token real, publicação real ou build Android foi validado nesta sessão; o cliente inclui testes de contrato, parser Kotlin, testes instrumentados pendentes e checagens de integridade do pacote. Upload depende de disponibilidade do serviço, formatos aceitos e rede estável; nunca presumir vídeo publicado.

# Histórico de alterações — ALStudio 0.1.166

- **YouTube OAuth:** integração opcional com o AuthorizationClient do Google Play services (escopos `youtube.upload` e `youtube.readonly`). Vincular ID público do canal depois de consulta real e confirmação; nenhum token salvo/exportado.
- **Enviar ao YouTube:** botão por publicação preparada, confirmação individual, privacidade Privado/Não listado/Público (privado por padrão), inicialização de sessão recuperável e envio em blocos de 1 MiB. Sem envio automático de múltiplos destinos nem repetição cega após falha.
- **Status e métricas:** registrar `UPLOAD_REVIEW` antes do POST e `CONFIRMED_BY_API` somente quando API confirmar ID de vídeo. Atualizar métricas sob demanda com origem `youtube_api`, sem misturar valores manuais.
- **Compatibilidade:** campos novos opcionais em contas/publicações/métricas; JSON social ainda schema 1, projetos de vídeo `schemaVersion=4` e biblioteca do Estúdio preservados. Meta, TikTok e Kwai mantêm compartilhamento assistido; sem prometer upload automático.
- **Configuração externa necessária:** habilitar a YouTube Data API v3 e cadastrar OAuth Android com package `alsistemas.alstudio` + SHA-1 da assinatura realmente usada; Google Play services no aparelho. Requer consentimento da conta e cotas do projeto Google Cloud.
- **Limites:** uploads acontecem com a tela de publicação ativa. Após interromper a sessão ou erro inconclusivo, o app exige verificação manual no YouTube Studio; nesta versão não persiste URI sensível de retomada. Build Android, OAuth real, compatibilidade de API e upload com conta autorizada ainda não foram executados localmente.

# Histórico de alterações — ALStudio 0.1.165

- **Redes Sociais:** nova aba no rodapé da Home, de Projetos e de Ajustes com cadastro local independente de TikTok, YouTube, Kwai, Facebook Página e Facebook Perfil. O cadastro não significa que a conta está autenticada.
- **Após exportação:** opção Publicar nas redes para o exportador tradicional e Animar Imagens. Escolha do MP4 pelo SAF, múltiplos destinos, descrição/hashtags comuns, compartilhamento manual individual e histórico persistente. Abrir o seletor não confirma postagem.
- **Histórico e métricas:** estados preparada/compartilhamento aberto/publicação confirmada manualmente; ligação por vídeo e destino; visualizações, curtidas, comentários e compartilhamentos apenas quando informados. Nunca confundir números manuais com dados oficiais.
- **Central de APIs e Contas:** acesso às chaves Gemini existentes, links oficiais de desenvolvedor e exportação/importação SAF de cadastros sem credenciais, URLs ou tokens. Testes de API e uploads diretos dependem de OAuth/permissões oficiais, ainda não implementados.
- **Segurança:** catálogo JSON privado com AtomicFile, preservação de arquivo corrompido, verificação de URLs HTTPS, sem tocar em VideoProject schemaVersion 4 e sem criar serviços/contas falsas. Nenhum envio de vídeo ou chamada de rede automática.
- **Validação:** verificações estruturais/PSI e instrumentados incluídos. Build Android/execução de OAuth e publicação real permanecem pendentes de ambiente e credenciais autorizadas. Detalhes em `docs/VALIDATION_0.1.165.md`.

# Histórico de alterações — ALStudio 0.1.164

- **Wizard em cinco etapas:** novo projeto abre primeiro o estilo visual; depois personagens, cenários, montagem dos clipes e exportação para Flow. Cada tela foca uma tarefa, com navegação e autosave.
- **Sugestões imediatas sem API:** alienígena, pessoa, animal, fruta, robô, objeto animado e cenários. Fichas com nome e aparência em destaque; roupa, voz e objetos opcionais.
- **Biblioteca entre histórias:** personagens, cenários e estilos podem ser salvos e reutilizados; imagem opcional da galeria com cópia privada. Exportação ZIP inclui referências importadas.
- **Gemini opcional:** enriquecer individualmente personagem ou cenário após confirmação, com revisão antes de aplicar; sem chamadas pagas automáticas.
- **Cena = clipe:** editor oferece personagens cadastrados e seleção de quem fala; imagem inicial opcional, prompt preparável sem IA. Compatibilidade dos rascunhos v1 e projetos de vídeo schemaVersion=4.
- **Validação:** testes locais estáticos e de integridade não substituem build Android/uso real das APIs; ver `docs/VALIDATION_0.1.164.md`.

# Histórico de alterações — ALStudio 0.1.163

- **Cada cena é um clipe:** o fluxo agora permite criar Cena 1, Cena 2 etc. manualmente, sem história obrigatória; cada uma tem ação, fala, câmera, sons, imagem inicial e prompt próprios.
- **Gemini opcional:** pode sugerir história/cenas, aprimorar um único clipe, gerar imagem vertical ou deixar o usuário preparar localmente o prompt em inglês, sem cobrança.
- **Chave compartilhada:** seleção da credencial em Configurações aplica-se às novas chamadas de IA; Estúdio de texto, imagem e listagem de imagens agora respeitam alternância 429 por projetos distintos quando habilitada.
- **Limites:** não repetir 503, timeout, erros de autorização ou respostas incertas; modelo de outro projeto não é automaticamente trocado. Testes Android e chamadas reais seguem pendentes.

# ALStudio · versão 0.1.162 (05/11/2026)
- **Estúdio de Cenas mais simples:** apenas a ideia na entrada, com opções de duração/estilo/gênero recolhidas, resumo legível de título/sinopse/roteiro e campos detalhados sob demanda. "Surpreenda-me" fornece sugestão local imediata e explica que não usa Gemini.
- **Cenas inteligentes:** Gemini solicita falas por personagem e duração estimada por cena; cartões mostram cena, personagens, falas, câmera, sons e ações sem longos formulários. Edição estruturada de falas, menu de ferramentas e um botão principal por vez.
- **Progresso visível:** operação ativa aparece junto a indicador indeterminado e controle de cancelamento Gemini, com aviso sobre eventual consumo incerto. Exportação/importação mostram tarefa em curso.
- **Compatibilidade:** preserva rascunhos anteriores, formatos de vídeo `schemaVersion=4`, editor manual, controle de Gemini, credenciais e SAF. Testes de compilação Android e chamadas reais com chave ainda necessários. Consulte `docs/VALIDATION_0.1.162.md`.

# ALStudio · versão 0.1.161 (05/11/2026)
- **Estúdio de Cenas:** etapas História → Cenas → Exportar para Flow, com geração de roteiros/cenas por Gemini somente após consentimento e revisão antes de aplicar. Duração, estilo, gênero, roteiro existente e rascunhos recuperáveis.
- **Cenas e continuidade:** fichas persistentes de personagens e cenários, estado inicial/final, reordenação/duplicação/exclusão, edição por seção, geração de roteiro individual, importação de quadro final, visualização de imagens e associação manual de vídeos.
- **Imagem Gemini:** seleção após consulta `models.list` com a chave ativa, solicitação `generateContent` só para IMAGEM, proporção 9:16, confirmação explícita com custo verificável parcial ou aviso de custo desconhecido; importação, salvamento, regeneração e compartilhamento Android/Flow.
- **Exportação e compatibilidade:** ZIP SAF com imagens por cena, prompts UTF-8, roteiro, fichas e ordem; editor manual de Flow e refinamento em lote existentes permanecem em Avançado. `schemaVersion=4` e projetos legados preservados. Chamadas pagas e integração com Flow não testadas sem chave/autorização. Consultar `docs/VALIDATION_0.1.161.md`.

# ALStudio · versão 0.1.160 (05/11/2026)
- **Consumo mais compacto:** resumo de chamadas/tokens/429, custos e resultados por função; gráficos e detalhes técnicos recolhidos. Ajuda contextual `?` e uma linha por modelo utilizado, sem mostrar por padrão três modelos inativos.
- **Configuração unificada:** limites RPM/TPM/RPD e preços USD/1M numa janela por projeto/modelo. Estado do plano pago/gratuito escolhido pelo usuário; `0 USD` exige confirmação explícita de gratuidade daquela operação.
- **Referências oficiais datadas:** botão de preencher sugestão para Gemini 3.8 TTS, 3.5 Transcribe e TTS 2.5 compatíveis; dados consultados em 05/11/2026 na documentação de preços, com vigência e controle de frescor; nunca atualizar valores ou assumir plano via API. Modelos não cadastrados exigem valores manuais.
- **Gráficos corrigidos:** a barra de sucesso representa sucessos/tentativas, não volume relativo. Não altera históricos, chaves AES-GCM, cotas, recuperação, lotes, vídeo nem schemaVersion=4. Validação: `docs/VALIDATION_0.1.160.md`.

# ALStudio · versão 0.1.159 (05/11/2026)
- **Prompts Flow + Gemini Batch:** integração opcional dentro da tela Flow (projetos de vídeo e conjuntos locais). Seleciona 2–8 cenas não vazias por envio, modelo de TEXTO compatível, chave/projeto existente, confirmação de possível cobrança e consentimento explícito por envio. Contexto e cena textual são enviados; estilo-base, vídeo, áudio, imagem e credenciais NÃO entram nos prompts.
- **Acompanhamento e revisão:** job `batches/...` fica associado ao identificador local do Flow, números das cenas, modelo, projeto, perfil e SHA-256 do estado original; não persiste texto ou resultados do Gemini. Consulta estado manualmente e oferece revisão individual; só aplica se o resultado é válido e a cena/contexto não mudaram. Preserva original quando houve alteração.
- **Evita duplicidade:** checkpoint REVIEW é salvo antes do POST; jamais reenvia automaticamente após erro ou desconexão. Permite listar jobs do perfil e vincular manualmente um identificador remoto a envio incerto com confirmação. Bloqueia o mesmo conjunto de cenas enquanto há job potencialmente ativo.
- **Parsing REST Batch:** corrige leitura do envelope oficial `output.inlinedResponses.inlinedResponses` e reconhece falhas por item; mantém o uso anterior do Batch genérico. Sem geração TTS, upload de mídia, serviço em segundo plano, estimativa de saldo oficial ou aplicação automática.
- **Validação:** ver `docs/VALIDATION_0.1.159.md`. Preservar schemaVersion=4, 5 APKs Release, histórico e dados anteriores.

# ALStudio · versão 0.1.158 (05/11/2026)
- **Gemini Batch TEXTO opcional:** ferramenta expansível na página de Google Gemini. Envia de 2 a 8 pedidos curtos independentes, com escolha explícita de modelo de texto e aceite de possível cobrança do plano pago; nenhum job é criado ao abrir a tela. Só usa uma chave/projeto selecionado, sem failover, retry ou processamento local em segundo plano.
- **Gerenciamento seguro de jobs:** registra ANTES do POST um marcador de envio incerto para evitar duplicações em perda de conexão; após sucesso, guarda `batches/...`, projeto, perfil, modelo, estado e quantidade. Consultas são manuais; permite recuperar um job pelo identificador quando foi criado externamente, consultar estado e selecionar/copiar resultados inline. O registro local pode ser ocultado sem cancelar job remoto.
- **Privacidade:** prompts e respostas não são persistidos, apenas metadados privados de jobs (`gemini_batch_local_v1` fora dos backups). Falta de ID remoto exige revisão; nunca reenvia automaticamente. Texto enviado ao Google somente após confirmação; não altera WAVs, timeline, legendas nem MP4.
- **Limites reais:** API Batch tem cotas separadas, é assíncrona, pode levar até 24 h e a redução anunciada de preço depende do modelo/plano; o ALStudio não afirma saldo ou custo oficial. Não é Batch TTS e não sintetiza vozes desta tela.
- **Validação:** ver `docs/VALIDATION_0.1.158.md` para testes executados e pendências. Manter schemaVersion 4, cinco APKs Release e ferramentas anteriores.

# ALStudio · versão 0.1.157 (05/11/2026)
- **Consumo Gemini:** painel com gráfico compacto por função e tendência diária (até sete dias visíveis), sucesso/erro e latência média REAL de chamadas registradas por TTS, legendas e descrição/Flow. Nenhum tempo é simulado para operações anteriores.
- **Tarifas manuais opcionais:** campos separados de USD/1 milhão tokens de entrada e saída por projeto/modelo; só somar operações com ambos os valores de uso informados pela API. Não é saldo oficial, fatura nem cálculo garantido de custo para modalidade, cache ou nível diferente.
- **Estimativa antes do lote:** após cinco gerações comparáveis com tokens completos e tarifa informada, exibe custo local aproximado e identifica amostras insuficientes. Nunca altera modelo, chave ou cota da API.
- **Privacidade:** sem guardar prompts, WAVs ou chaves no histórico; preços ficam em preferências privadas, fora do backup do projeto; schemaVersion 4, fluxo de exportação e cinco APKs preservados.
- **Validação:** testes Kotlin/JVM + contratos Python e análise sintática. Compilação Android, preços reais e aparência no dispositivo ainda precisam de CI/teste físico.

# ALStudio · versão 0.1.156 (05/11/2026)
- **Transcrição Gemini:** snapshot durável de até 1 MiB por projeto, válido por até 7 dias e somente para a mesma mídia/cortes/áudios. Restaurar gera rascunho para revisão, sem aplicar legendas nem refazer a API.
- **Descrição para publicar:** salvar resultado em cache privado e também tentar persistir no projeto; restaurar sem nova chamada apenas após ação do usuário.
- **Interrupções:** status IN_FLIGHT vira REVIEW após reinício; erro/cancelamento após iniciar chamada não causa repetição automática. Dados de áudio, URI, chave e prompt não entram no manifesto; rascunho recuperável contém somente o texto já produzido.
- **Consumo Gemini:** erros classificados por tipo e contagem de sucesso/falhas por operação. Histórico local não é saldo oficial.
- 0.1.156 / versionCode 157, schemaVersion 4, cinco APKs Release no CI mantidos. Compilação Android e testes físicos ainda pendentes.

# ALStudio · versão 0.1.155 (05/11/2026)
- **Vozes IA:** fila local persistente para gerar lotes com confirmação de cota, retomada manual e sem serviço em segundo plano. O registro contém IDs, fingerprints e opções de voz, não a chave nem o texto das legendas.
- Cada pedido registra **em andamento** antes da chamada Gemini e **concluído** somente depois do WAV salvo; ao reabrir, pedidos em andamento sem WAV verificado exigem revisão explícita para não repetir cobranças involuntariamente.
- Ações compactas Retomar, Revisar e Descartar fila. Alterações de legenda invalidam as pendências correspondentes. WAVs e timeline permanecem intactos após descartar o planejamento.
- Rascunhos e fila com limite de 500 falas e até 1 MiB por manifesto para suportar vídeos longos. Sem alteração do schemaVersion=4, credenciais, exportação ou limites da API.
- Regressões Kotlin/JVM e Python incluídas. Android/Compose, reinício real de processo e geração Gemini precisam de validação no GitHub Actions/aparelho.

# ALStudio · versão 0.1.154 (05/11/2026)
- **Consumo Gemini:** agora e hoje (horário do Pacífico) aparecem separadamente; RPM, TPM de entrada e RPD mantêm significados próprios. Mostrar tempo aproximado até abrir a próxima janela RPM, quando há dados locais suficientes.
- **Vozes IA:** planeja quantas chamadas novas são necessárias, contando WAVs existentes e válidos apenas quando a configuração da fala coincide. Arquivos concluídos permanecem disponíveis para retomar após interrupções.
- **Ritmo RPM interativo:** respeita o limite manual por projeto e modelo ao gerar lotes, aguardando a janela seguinte com opção de cancelar; limite diário local informado é verificado antes da chamada. Sem limites configurados, mantém operação anterior.
- Não consulta saldo oficial; não soma chaves do mesmo projeto nem repete chamadas ambíguas; não altera exportação, credenciais, legendas, mídias ou schemaVersion 4.
- Testes Kotlin/JVM e contratos locais incluídos; compilação Android/fluxo Gemini real dependem de CI e testes físicos.

# ALStudio · versão 0.1.153 (05/11/2026)
## v0.1.153 — Vozes Gemini favoritas e progresso real
- Estrela para adicionar/remover vozes favoritas, com filtro e persistência local entre projetos, sem guardar chaves.
- Nome público amigável da voz geral aparece na barra e fica em cache local para reabertura da tela.
- Porcentagem por falas efetivamente concluídas, com spinner individual; nunca exibir progresso interno fictício da API TTS.
- Mantidos legenda somente leitura, cópia de WAV, sem mudança em schemaVersion 4 ou uso de cota.


## CI128 — Notas de publicação corrigidas
- O workflow 128 concluiu Gradle, testes unitários, Lint, assinatura e verificação de cinco APKs v0.1.151, mas o GitHub devolveu HTTP 422 porque RELEASE_NOTES.md tinha mais de 125.000 caracteres.
- `tools/release_notes_for_github.py` publica somente o resumo da versão atual (máximo 80 KiB UTF-8), preservando as notas históricas em `RELEASE_NOTES.md` e `CHANGELOG.md`.
- Release existente recebe atualização das notas além dos APKs, garantindo reexecução idempotente do workflow.
- Não foram alterados geração Gemini, dados de projetos, quotas, editor, conteúdo da mídia nem assinatura.

# ALStudio · versão 0.1.151 (05/11/2026)

## 0.1.151 — Central inteligente de consumo e fallback Gemini
- Métricas por operação (narração, legendas, descrição, Flow), modelo e projeto conhecido; médias de tokens totais e entrada somente com 5 ou mais medições reais, sem estimar tokens ausentes como zero.
- Limites opcionais e manuais por projeto/modelo: RPM, TPM de entrada e RPD. Previsão local conservadora, observando o mínimo das dimensões disponíveis, uso apenas neste aparelho e dia do Pacífico; jamais saldo oficial de créditos/custos.
- Painel Gemini mostra modelos, médias e configura limites em diálogo próprio. Em geração, indica média e projeção quando há dados; Vozes IA considera a quantidade de falas.
- Failover de erro 429 continua opt-in e restrito a outros projetos autorizados distintos; pausa temporária passa a ser por projeto e modelo, com proteção legada para pausas antigas. 401/403/erros de rede ambíguos não disparam novas gerações silenciosas.
- Preferências de limites excluídas do backup assim como chaves e histórico; não guarda prompts, mídia ou tokens de acesso. Sem alterar schemaVersion=4.
- Testes JVM e validação Android/Google API necessários antes de publicar e assegurar fidelidade no aparelho.

# ALStudio · versão 0.1.150 (05/11/2026)

## 0.1.150 — Corrigir teste JUnit desatualizado (workflow 126)
- O workflow 126 compilou Kotlin Debug/Release e os testes Android, mas `:app:testDebugUnitTest` falhou com 465/466 testes aprovados.
- O teste `invalidResolutionOrFileNameAreRejected` rejeitava indevidamente 480p, disponível desde 0.1.147; agora recusa apenas valores inválidos (-1, 0, 240 e 2160).
- Novo teste JUnit garante aceitação explícita de 360p, 480p, 720p e 1080p. Teste Python cruza as listas da UI, do coordenador e do JUnit.
- Versão, workflow, About/Novidades, release e metadados sincronizados; não houve alteração no motor de exportação ou esquema do projeto.
- Build Android completo, lint, cinco APKs e testes no aparelho ainda pendentes de nova execução CI.

# ALStudio · versão 0.1.149 (05/11/2026)

## 0.1.149 — Corrigir compilação após redesenho Gemini (CI125)
- Workflow 125 falhou em `:app:compileDebugKotlin` e `:app:compileReleaseKotlin`: referência `Icons.Default.LockOutline` indisponível em `GeminiSettingsUi.kt:130`.
- Usado o ícone Material `Icons.Default.Lock`, conservando o painel e o sentido de credencial protegida.
- Adicionado teste de regressão para o ícone incompatível e mantidos testes das telas Gemini, confirmação de operações sensíveis e proteção de segredos.
- Versionamento sincronizado para `0.1.149`/`150`; compilação Android e cinco APKs seguem pendentes de execução no CI.

# ALStudio · versão 0.1.148 (05/11/2026)

## 0.1.148 — Novo visual de Gemini e gerenciamento de credenciais
- Configuração Gemini separa status de conexão, campo da chave e ferramentas em superfícies compactas com ícones. Preserva a barra única de 6 ações com área de toque 56dp e rolagem em largura insuficiente; confirmar ao copiar, exportar, remover e testar TTS.
- Gerenciador de chaves usa cartões menores com selo ATIVA, máscara e ID de projeto, ações Usar/Editar/Excluir e cadastro/edição em Dialog próprio com rolagem, sem exibir chave persistida. Mantém máximo de 8, exigência de projetos distintos na alternância 429, confirmação e teste sem geração.
- Histórico de Consumo da IA com cabeçalho destacado, cartões de métricas e últimas operações com estados visuais. Contagens continuam limitadas a dados locais da API; valores sem medição não viram zero, custos/créditos permanecem indisponíveis.
- Nenhuma modificação em GeminiCredentialStore, consumo da API, modelos, engine, exportação Media3 ou schemaVersion do projeto. Necessário build e teste visual Android para confirmar ergonomia.

# ALStudio · versão 0.1.147 (04/11/2026)

## 0.1.147 — Exportação de vídeo e publicação mais organizadas
- Destino com ícones ampliados e resolução em quatro opções (360p, 480p, 720p, 1080p); perfis H.264 independentes e dimensões verticais pares para reduzir falhas de codificação. O encoder pode ajustar a saída real, que segue conferida no relatório de qualidade.
- Indicador mantém percentual fornecido pelo Transformer/Media3, com aviso de progresso não linear. Fases de preparação e gravação na galeria permanecem indeterminadas, sem inventar porcentagens nem conclusão antecipada.
- Tela final de vídeo salvo mostra capa, nome, dimensões e três ações: Gerar descrição, Gerar com IA e Compartilhar. Entradas manuais, 5 hashtags, copiar, modelo Gemini, aviso de dados enviados e confirmação de custo/cota migrados para popup contextual rolável.
- Mantidos rascunhos, consentimento explícito, compartilhamento opcional de texto válido, abrir vídeo, voltar ao editor, detalhes técnicos e compatibilidade do MP4. Não há upload de áudio/vídeo à Gemini.

# ALStudio · versão 0.1.146 (04/11/2026)

## 0.1.146 — Configuração Gemini compacta
- Atalhos Colar, Copiar, Importar, Exportar, Obter e Remover numa barra única de seis itens, com rótulos e ícones acessíveis. Para larguras muito pequenas, habilita rolagem lateral sem cortar botões.
- Campo protegido permanece vazio após salvar; copiar/exportar/remover continuam protegidos por confirmação e mantêm a semântica anterior. Testar TTS e Salvar/Atualizar permanecem separados.
- Privacidade, chaves extras e consumo organizados em cartões com cantos discretos; 24h/7d/30d e métricas reais com possibilidade de expandir modelos e últimas operações.
- Consumo continua local, e 429 não significa automaticamente saldo esgotado. Sem mudanças no esquema dos projetos, nas APIs ou no processamento de áudio.

# ALStudio · versão 0.1.145 (04/11/2026)

## 0.1.145 — Seletor de vozes Gemini redesenhado
- Diálogo quase na largura total do dispositivo, com dimensões limitadas também para tablets e altura útil para a lista.
- Filtros distribuídos igualmente em linhas fixas; sem rolagem horizontal ou opção Agudas cortada. Filtro N/D = altura não informada pela API.
- Busca com limpar, contagem e limpar filtros, listagem com cartões compactos e seleção atual marcada. Ordenação numérica natural de vozes enumeradas (2 antes de 10).
- Sem mudanças em geração, áudio, credenciais, legendas, exportação e contratos do projeto.


- **Vozes IA:** assistente verifica fim da legenda, próxima fala e fim do projeto; oferece derivação offline em WAV (até 1,25×, com pré-escuta recomendada), ou regeneração Gemini com orientação aproximada, sem cortes silenciosos nem edição automática das legendas.
- **Catálogo e UI:** pesquisa e filtros combináveis por gênero e altura declarados, nomes amigáveis dos IDs conhecidos, ações compactas; dados originais e WAV anterior preservados.
- **Compatibilidade:** rascunho antigo continua legível, sem mudança no JSON principal/schemaVersion 4; uso de API exige confirmação e a exportação só utiliza WAV ajustado após Inserir/Trocar.

# ALStudio · versão 0.1.143 (04/11/2026)

## Vozes IA: barra única de seis ações e seletores organizados

- Ações **Buscar**, **Lite/Flash**, **Voz**, **Humor**, **Gerar N** e **Inserir N** reunidas em uma linha; botões retangulares compactos (40 dp, raio 8 dp), com descrição acessível completa e sem perder os contadores.
- Modelo Lite/Flash agora usa o mesmo estilo de botão; controles dos cartões individuais também ganharam cantos discretos, preservando textos, informações técnicas, prévia e timeline.
- Diálogos de vozes e estilos ordenados alfabeticamente em português; lista interna rolável limitada a 310/320 dp, seleção atual marcada e título compacto. Todas as opções originais permanecem disponíveis.
- Rótulos curtos aparecem somente na interface. Nenhum texto, estilo Gemini, áudio, chave ou duração do projeto é alterado por essa revisão.
- Testes locais e validação estrutural não substituem compilação Gradle nem teste no celular.

# ALStudio · versão 0.1.142 (04/11/2026)

## Vozes IA: interface compacta e escolhas gerais

- **Buscar vozes**, seletor de modelo **Lite/Flash** e **Voz geral** reorganizados na mesma barra da ferramenta Vozes IA. Escolher uma voz geral pede confirmação antes de substituir as escolhas individuais e não aciona a API.
- Botão **Humor** junto a **Gerar todas**, com os estilos existentes do Gemini (Humorística, Sarcástica, Neutra etc.) aplicáveis em lote mediante confirmação. Cada legenda continua permitindo escolha individual de voz e estilo.
- Removido **Voz para todas** da linha de geração. Cartões menores, texto recolhido em uma linha, seletores compactos e ações **Gerar/Refazer**, **Ouvir** e **Inserir/Substituir** preservadas.
- Prévia da tela Vozes IA agora reutiliza `InlineVideoPreview`, a geometria adaptativa da tela Legendas, sem editar posição, texto, tamanho ou tempos salvos. Horários em décimos (`00:00.5`) e sinalização em décimos para WAV que ultrapassa a janela original da legenda.
- Novo `VoiceIaDisplayPolicy` com testes JVM para ultrapassagens e arredondamento visual; nova regressão estática do layout e das decisões de confirmação. Áudio tradicional, timeline Vozes, Gemini TTS, schemaVersion 4, Media3 e cinco saídas Release preservados.
- A compilação Android, o fluxo Gemini real e a reprodução/exportação precisam ser confirmados no GitHub Actions e em aparelho. Não há APK gerado nesta entrega de fonte.

# ALStudio · versão 0.1.141 (04/11/2026)

## Correção CI118 — teste unitário de Vozes IA

- O GitHub Actions 118 compilou Kotlin Debug/Release e executou 456 testes unitários, mas a etapa `:app:testDebugUnitTest` falhou em um teste: `VoiceIaPolicyTest.insertAndReplaceKeepOnlyOneVoiceWithoutTouchingMusic`, na chamada de `VoiceIaPolicy.merge` (linha 24).
- A geração da URI do WAV usava `android.net.Uri.fromFile()` dentro do código chamado pelo teste JVM. A API do Android não é implementada no mockable `android.jar` usado por testes locais; o método foi substituído por `java.net.URI` padrão, preservando URIs `file:///...` e percent-encoding de espaços e caracteres acentuados.
- Regressão JUnit adicionada para URI de arquivo local sem Android, incluindo nomes com espaços e acentos; testes existentes continuam verificando inserção/substituição de voz e preservação de faixas tradicionais.
- Sem alterações no contrato da Gemini, chave, legendas, motor de exportação ou esquema de projetos. Código-fonte v0.1.141 com `versionCode=142` e workflow sincronizado.
- A execução integral de Gradle, lint, publicação dos cinco APKs e testes reais de reprodução/exportação continuam pendentes do GitHub Actions.

# ALStudio · versão 0.1.140 (04/11/2026)

## Correção do workflow 117 — inclusão do GitHub Actions no ZIP

- A entrega do código-fonte v0.1.139 foi empacotada sem o diretório oculto `.github`, deixando o workflow antigo (`VERSION=0.1.138`) no repositório após a atualização. O teste `check_version_sync.py` impediu a compilação ainda na validação inicial.
- O pacote desta versão inclui explicitamente `.github/workflows/android-apk.yml`, agora com `VERSION=0.1.140` e `VERSION_CODE=141`, em sincronia com Gradle, `VERSION`, metadados, Sobre/Novidades e empacotador de APKs.
- O ZIP é criado por `python3 tools/package_source.py --output <arquivo.zip>`, que verifica arquivos indispensáveis, executa `validate_source.py` sobre conteúdo extraído e rejeita ZIPs incompletos. Novo contrato protege a presença do workflow nesse empacotamento.
- Sem alterações no código funcional de Vozes IA, áudio, legendas ou exportação. A compilação Android, os cinco APKs Release e testes em aparelho ainda dependem do próximo GitHub Actions.

# ALStudio · versão 0.1.139 (04/11/2026)

## Vozes IA por legenda e trilha de voz separada

- Atalho **Vozes IA** no carrossel do editor, entre Áudio e Transição; tela própria com prévia do vídeo e legendas carregadas automaticamente do projeto, somente leitura.
- Consulta manual do catálogo de vozes Gemini, escolha individual por legenda, estilos de interpretação, modelo, aplicação da mesma voz a todas as falas, geração e escuta de WAV antes da inserção.
- Botões **Gerar**, **Refazer**, **Gerar todas**, **Ouvir**, **Inserir/Substituir** e **Excluir faixa**. Confirmação explícita antes de chamadas com possível consumo de cota; lotes internos de até 12 e cancelamento entre chamadas.
- Rascunhos dos WAVs gravados em armazenamento interno durável, com SHA-256 e impressão digital da legenda, para reabrir sem regenerar falas idênticas. Sem transcrever, enviar mídia nem editar legendas originais.
- **Vozes** aparece como faixa própria no editor com gesto para mover e toque para reabrir Vozes IA. Todas as faixas continuam em `audioTracks` para manter a prévia, a mixagem e o exportador anteriores; metadados opcionais distinguem vozes de faixas tradicionais mantendo JSON `schemaVersion=4`.
- Inserção só ocorre após confirmação, sem recortar WAV; alerta quando áudio ultrapassa a duração da legenda ou sobrepõe outra voz; bloqueia inserção fora do projeto.
- Tela Áudio tradicional continua disponível para música, efeitos, extração e narração contínua/avançada. Recurso de imagens na timeline não foi incluído nesta versão.
- O CI/Gradle e a reprodução/exportação reais no Android ainda precisam ser validados. Sem APK produzido neste ambiente.

# ALStudio · versão 0.1.138 (04/11/2026)

## Correção CI115 — teste de karaokê com versionamento dinâmico

- O workflow 115 falhou antes do Gradle em `tools/test_subtitle_karaoke_136_contract.py`: o teste da versão 0.1.136 ainda exigia exatamente `version=='0.1.136' and code==137` quando a versão do aplicativo já era 0.1.137/138.
- O contrato histórico continua verificando os efeitos de karaokê, a prévia e a exportação, mas agora exige somente a versão mínima em que o recurso nasceu (`>= 0.1.136`, `versionCode >= 137`) e chama `check_version_sync.check()` para confirmar sincronização da versão atual.
- Novo contrato `tools/test_ci115_karaoke_version_contract.py` detecta essa regressão e bloqueia outros contratos históricos do mesmo formato com versão fixa.
- Sem alteração no renderizador, no editor de legendas, no Media3, no formato JSON (schemaVersion 4), nas credenciais ou na assinatura. A geração dos cinco APKs ainda requer CI Android.

# ALStudio · versão 0.1.137 (04/11/2026)

## Legendas · barra mais compacta e menos repetição

- O comando **Desfazer** saiu da área entre os blocos de ação e a lista de legendas. Agora fica na mesma linha de **Salvar**, **Apagar todas** e **Buscar**, usando ícone de retorno para liberar espaço vertical.
- A informação de tempo selecionado foi reduzida para um único resumo acima da timeline: **Legenda: início – fim**. O tempo duplicado ao lado dos controles do player foi removido.
- A faixa **Linha do tempo** ficou mais próxima da prévia do vídeo, com cabeçalho mais compacto e ajuda menor, melhorando a leitura da tela.
- O comportamento de desfazer continua cobrindo remoção total de legendas e a última edição em lote, sem alterar projetos antigos, posições, efeitos, Media3 ou o formato JSON atual.
- Novo contrato `tools/test_subtitle_actions_137_contract.py` verifica a presença do atalho Desfazer na barra principal e previne o retorno do tempo duplicado na barra do player. Build Android completo e teste manual da ergonomia ainda dependem do próximo GitHub Actions.

# ALStudio · versão 0.1.136 (04/11/2026)

## Novos destaques por palavra nas legendas

- Três opções na categoria Texto: **Pulso de cor**, **Palavra forte** e **Sublinhar palavra**. São variantes do karaokê existente, compatíveis com a sincronização manual da v0.1.134 e horários reconhecidos previamente.
- O pulso é uma **animação de cor quantizada**, sem mudar tamanho ou posição dos caracteres. Palavra forte usa negrito e Sublinhar palavra usa sublinhado apenas na palavra ativa. Três novos modelos prontos somam **25 estilos e 22 animações**.
- `SubtitleAnimations.Frame` descreve o destaque em um único lugar. Prévia Compose, miniaturas de estilos e MP4 Media3 aplicam os mesmos intervalos, cores e opções de negrito/sublinhado; a chave do bitmap inclui a fase do pulso e os atributos do `SubtitleCue` para evitar imagem desatualizada.
- Sem horários individuais, o efeito distribui o tempo por palavra apenas como estimativa e **não altera** o projeto automaticamente. `schemaVersion=4`, IDs, textos, áudio, posição e horários já salvos permanecem intactos.
- Novos testes JVM `SubtitleKaraokeAccentsTest` e contrato Python `test_subtitle_karaoke_136_contract.py`; testes locais não substituem build Android, comparação visual de prévia/MP4 e sincronização real com áudio.

# ALStudio · versão 0.1.135 (04/11/2026)

## Correção do workflow 113 — testes de presets de legendas

- O teste `SubtitleStylesTest.presetOnlyChangesAppearance` usava `presets.last()`, que antes era o modelo **Etiqueta**. Após a inclusão de 10 presets na v0.1.133, o último passou a ser **Ritmo rosa**, mas as expectativas de cores do teste permaneceram as de Etiqueta.
- O teste agora localiza **Etiqueta** pelo nome e verifica suas propriedades sem depender da ordem da galeria.
- Nova regressão JVM percorre todos os 22 modelos em ordem inversa e verifica que aplicar aparência não altera ID, texto, horários, posição ou tamanho. Novo contrato `tools/test_ci113_subtitle_preset_contract.py` também detecta testes dependentes da ordem.
- **Sem alteração no código de produção:** os 22 estilos, 19 animações, sincronização por palavra, formato JSON v4 e exportador Media3 permanecem intactos.
- No workflow 113, `compileDebugKotlin`, `compileReleaseKotlin` e `compileDebugAndroidTestKotlin` passaram; `:app:testDebugUnitTest` falhou em 1 de 448 testes e interrompeu o build antes de gerar os cinco APKs. A compilação e execução completa da v0.1.135 requer novo GitHub Actions.

## Versão 0.1.134 · versionCode 135 (04/11/2026)
- Adicionado ajuste manual das fronteiras das palavras, com distribuição opcional e marcadamente estimada, seleção e passos de 100 ms.
- Corrigida prévia do karaokê: escalonamento dos horários absolutos ao mostrar demonstração de três segundos, sem inventar reconhecimento de áudio.
- Adicionados testes Kotlin e contrato CI; versionamento e documentação sincronizados, JSON schema 4 e Media3 preservados. Build Android e conferência MP4 ainda pendentes.

## Versão 0.1.133 · versionCode 134 (04/11/2026)
- Corrigida cópia em lote de cores por palavra usando correspondência por palavra e ocorrência; opção desligada por padrão. Grupos e desfazer agora comunicam o conteúdo alterado.
- Corrigido texto fictício da prévia em quadros vazios; pausar/reiniciar/demo versus duração de cada legenda.
- Nove animações e dez modelos de aparência extras, categorizados, com deslocamento horizontal calculado pelo mesmo `SubtitleAnimations.frame` da prévia e do overlay Media3.
- Adicionados testes de regressão Kotlin e estáticos; compilação Android e teste em aparelho ainda pendentes.
- Versão/CI/metadados sincronizados; schema JSON 4, assinatura e cinco APKs Release previstos preservados.

## Versão 0.1.132 · versionCode 133 (04/11/2026)

- **Correção workflow 110:** adicionado o import `androidx.compose.foundation.horizontalScroll` em `GeminiUsageUi.kt`, resolvendo `Unresolved reference horizontalScroll` nas tarefas Debug/Release.
- **Correção Kotlin:** alterado o retorno de `countInput` em `GeminiVideoCaptionClient.kt` para `return@withContext`, evitando `return is prohibited here` na consulta opcional `models.countTokens`.
- **Regressão preventiva:** `tools/test_ci110_gemini_compilation_contract.py` verifica essas duas construções e sua preservação nas próximas versões; executado automaticamente pelo loop de contratos do CI.
- **Preservação:** sem mudanças na contagem de tokens, gerenciamento de chaves, alternância de projetos, histórico Gemini, exportação, `schemaVersion=4`, Media3 1.11.1 ou assinatura dos cinco APKs.
- **Validação:** contratos locais e verificações Kotlin executados; build Android completo da versão corrigida precisa ser repetido no GitHub Actions.

## Versão 0.1.131 · versionCode 132 (04/11/2026)

- **Medição real:** descrição e Flow (`usageMetadata` de `generateContent`), narração e transcrição (`usage` de `interactions`) agora registram, quando informados, entrada, saída, raciocínio, cache e total oficial; total nunca é somado novamente aos subtotais.
- **Painel Gemini:** Configurações > Google Gemini > Consumo da IA, com 24 horas / 7 dias / 30 dias, histórico por projeto informado e modelo, registros sem medição, 429 e limpeza confirmada. Até 500 registros dos últimos 90 dias, somente neste aparelho.
- **Previsão acessível:** avisos breves antes de gerar descrições, Flow, TTS e legendas; para texto, faixa de estimativa local; para áudio, duração informativa, sem inventar tokens ou custos. Após geração, total real apresentado quando fornecido.
- **Contagem mais precisa opcional:** botões `Conferir tokens de entrada` em descrição/Flow usam `models.countTokens` somente sob ação expressa; não gera resposta, não prevê saída e não alterna projetos automaticamente. Erro de consulta não bloqueia geração.
- **Limitações e privacidade:** sem saldo de créditos ou custo estimado sem dados oficiais do plano; API 429 indica limite e não prova saldo esgotado. Histórico não armazena conteúdo, chave, URL, WAV ou resposta bruta. Continua com Media3 1.11.1 e schemaVersion 4.
- **Validação:** testes unitários e contratos adicionados. Não considerar build Android nem uso da API real aprovados até execução no CI e aparelho com chave autorizada.

## Versão 0.1.130 · versionCode 131 (04/11/2026)

- **Múltiplas chaves Gemini:** até oito credenciais AES-GCM/Android Keystore, cada uma com nome, identificador do projeto Google Cloud, seleção de ativa, edição e exclusão confirmada.
- **Alternância opcional:** após erro HTTP 429 RESOURCE_EXHAUSTED, pausa o projeto por dez minutos e tenta, no máximo uma vez por outro projeto identificado e não pausado, sem retentar erro de cobrança, autenticação ou indisponibilidade. Exige consentimento explícito.
- **APIs conectadas:** narração TTS, transcrição de legendas, geração de descrições e refinamento de cenas Flow utilizam o mesmo gerenciador; a operação autorizada pelo usuário não roda em segundo plano.
- **Limites e segurança:** as cotas são por projeto Google Cloud e não por chave; cadastrar duas chaves do mesmo projeto NÃO duplica cotas. O app não cria contas nem projetos e não garante créditos. IDs são informados pelo usuário e não são comprovados automaticamente; usar apenas projetos autorizados, respeitando termos e orçamento. O backup do Android exclui credenciais.
- **Compatibilidade:** chave única anterior preservada; nenhuma modificação nos vídeos, projetos ou sistema Media3. Faltam Gradle/Android CI e teste com projetos reais distintos antes de declarar a alternância operacional.


- **Home compacta:** três cartões azuis uniformes lado a lado com ícones; atalhos renomeados para Novo projeto, Animar fotos e Prompts Flow. Os mesmos callbacks anteriores são mantidos.
- **Projetos recentes:** cabeçalho mais leve, cartão para lista vazia e Ver todos quando houver projetos. Sem alterar persistência nem excluir dados.
- **Prévia de Sobre:** continua compartilhando `HomePrimaryActions` com `preview=true`, impedindo ações na demonstração. Testes instrumentados da Home e novo contrato Python atualizados.
- **Compatibilidade:** versionCode 130, schemaVersion 4, Media3 1.11.1, workflow de cinco APKs e assinatura preservados. Validação estática não substitui build Android nem inspeção visual em aparelhos de tela estreita.

## Versão 0.1.128 · versionCode 129 (04/11/2026)

- **Exportação repaginada:** ícones, grupos de destino/enquadramento/resolução/compressão compactos, botão Salvar fixo e estimativa do tamanho do projeto no rodapé.
- **Ajuda visível:** exemplos desenhados para Mostrar tudo e Preencher, aviso de corte central, guias para legendas e regiões ilustrativas ocupadas por interfaces; guias não exportadas.
- **Prévia opcional com mídia real:** painel expansível usa PlayerView FIT/ZOOM já existente; elementos da composição são aproximados e exigem verificação do MP4 final.
- **Sem mudança do exportador:** preserva Media3 1.11.1, Original padrão, 9:16, cinco APKs Release e schemaVersion 4.
- **Validação:** testes estáticos e de contrato locais; build e comparação visual em dispositivo pendentes.

## Versão 0.1.127 · versionCode 128 (04/11/2026)

- **Correção CI105:** `FlowPromptDraft` deixa de ser `internal` para compatibilidade com a propriedade pública `VideoProject.flowPromptDraft`; o erro do compilador Kotlin `public function exposes its internal parameter type` foi registrado nos logs Debug e Release.
- **Teste preventivo:** `tools/test_ci105_flow_visibility_contract.py` verifica a assinatura pública e a persistência JSON. A execução automática já ocorre no laço de `tools/test_*.py` do GitHub Actions.
- **Sem alterações no editor/exportador:** preservados marca d'água, prompts Flow, media3 1.11.1, schemaVersion 4, assinatura e cinco saídas Release por ABI.
- **Validação:** verificações de código/contratos locais; compilação Android real da versão corrigida e testes físicos permanecem pendentes.

## Versão 0.1.126 · versionCode 127 (04/11/2026)

- **Marca d'água reformulada:** arrastar texto na prévia, nove posições rápidas, botões +/- para tamanho e opacidade (0–100%), guias opcionais, cores, três fontes locais, contorno e sombra. Remover exige confirmação. A posição e aparência seguem o mesmo `SubtitleCue` da prévia/exportação.
- **Modelo de marca reutilizável:** salvar/carregar configurações em preferências locais privadas; nenhum projeto antigo recebe marca automaticamente. Campos opcionais permanecem compatíveis com JSON `schemaVersion=4`.
- **Prompts Flow:** acesso pela tela inicial sem vídeo importado (até 30 conjuntos locais independentes) e pelo editor de vídeo. Estilo-base 3D fixo editável por aparelho, contexto comum e até 12 cenas separadas por conjunto, com modo texto→vídeo ou transformação de referência. Cada cena tem prompt próprio para copiar; configuração 9:16 é feita no Google Flow.
- **Gemini opcional:** apenas após confirmação envia descrição e contexto textual da cena usando a chave local existente; não envia MP4, frames, áudio, URI ou prompt-base. Mostra sugestão para revisão antes de substituir o texto. Não repete chamadas automaticamente.
- **Compatibilidade:** `VideoProject.flowPromptDraft` opcional em projetos e backups JSON, schema 4 preservado. Conjuntos avulsos de Flow e estilos-base permanecem nas preferências do aparelho e não integram backup de vídeos. Media3 1.11.1, 5 APKs Release e demais ferramentas mantidos.
- **Validação:** testes de contrato/estrutura e sintaxe do código; ainda pendentes build Android real, teste visual da marca d'água e chamadas Gemini com chave válida.

## Versão 0.1.125 · versionCode 126 (04/11/2026)

- **Etapa 7 — modelos pessoais de legendas:** a galeria preexistente de 12 estilos foi mantida. Agora é possível salvar uma combinação personalizada de fonte, tamanho, cor, fundo, contorno, sombra, alinhamento, espaçamento, destaque e animação, reutilizável em outros projetos.
- **Biblioteca local:** até 20 modelos com nome único (até 32 caracteres), renomear e excluir com confirmação. Os estilos são armazenados em SharedPreferences privadas com gravação verificada; erros não apagam automaticamente a biblioteca anterior.
- **Aplicação segura:** escolher um modelo altera apenas o rascunho visual; Salvar legenda confirma alterações individuais. O fluxo já existente Editar todas continua aplicando estilo/animação em lote com confirmação e desfazer. Modelos não armazenam nem substituem texto, IDs, tempos, posição ou cores específicas de palavras.
- **Compatibilidade:** não modifica JSON/backup dos projetos (`schemaVersion=4`), Media3 1.11.1, exportador, assinatura, cinco APKs e seleção de redes sociais. A biblioteca é local ao dispositivo, não incluída nos backups de projetos.
- **Testes:** `SubtitleUserPresetTest.kt` e `tools/test_subtitle_user_presets_contract.py` cobrem isolamento de texto, serialização, nomes duplicados e aplicação. O Gradle/Android e a prévia/exportação visual real ainda precisam ser validados em aparelho.

## Versão 0.1.124 · versionCode 125 (04/11/2026)

- **Etapa 6 — perfis sociais opcionais:** Exportar oferece Original, Shorts, Reels e TikTok. Original permanece selecionado por padrão e não modifica o fluxo antigo. Os perfis sociais solicitam resolução fixa 9:16 (720×1280 ou 1080×1920) via `Presentation.createForWidthAndHeight`, preservando MP4 H.264/AAC e o ajuste manual de bitrate.
- **Enquadramento consciente:** Mostrar tudo usa `LAYOUT_SCALE_TO_FIT` (pode gerar barras); Preencher tela usa `LAYOUT_SCALE_TO_FIT_WITH_CROP` (corte central, pode perder conteúdo lateral/superior/inferior). Não distorce a imagem nem realiza rastreamento automático de pessoas. A prévia usa FIT/ZOOM e exibe guias ilustrativas opcionais, não incorporadas ao vídeo.
- **Compressão:** ao escolher perfil social, sugere a taxa Compacta já existente (5 Mb/s em 720p, 10 Mb/s em 1080p); o usuário pode selecionar Alta/Máxima. São parâmetros solicitados ao encoder, não requisitos garantidos de cada rede.
- **Diagnóstico:** `ExportQualityReport` compara largura/altura exatas solicitadas para perfis verticais e mostra a rede selecionada. Preservados PiPs, legendas, marca d'água, áudio, backup, schemaVersion 4 e a exportação sem rede.
- **Testes:** novas regras puras `SocialExportPolicyTest`, contrato `tools/test_social_export_contract.py` e cenários instrumentados de FIT/CROP com fonte 16:9, ainda não executados em Android. Compilação Gradle e fidelidade visual/áudio em aparelho permanecem pendentes.

## Versão 0.1.123 · versionCode 124 (04/11/2026)

- **Etapa 5 — descrição persistente por projeto:** novo `VideoProject.publicationDraft` armazena somente textos, inclusive rascunhos incompletos, em JSON local; exportação/importação do backup preserva automaticamente o campo. Sem migrar schemaVersion 4; projetos antigos leem campo ausente como `null`.
- **Tela "Vídeo salvo":** recupera rascunho anterior, salva alterações automaticamente após 650 ms de inatividade, e sincroniza ao fechar/voltar ao editor. Falhas de armazenamento são apresentadas e impedem fechar com alterações não salvas.
- **Editor → Descrição:** tela independente para revisar, editar, copiar e salvar sem reexportação e sem enviar chamadas Gemini. Cópia continua restrita a descrição + exatamente cinco hashtags distintas, dentro de 100 caracteres, sem emojis.
- **Animar imagens:** ao escolher "Editar com áudio, legendas e PiP", o rascunho digitado é transferido para o projeto criado/atualizado. Ao apenas fechar a exportação avulsa não há projeto ao qual associar o texto.
- Criados `ProjectPublicationDraftTest.kt` e `tools/test_publication_draft_contract.py` para serialização, backups, compatibilidade legada e ligação de UI. Build completo Android e teste no aparelho ainda pendentes.
- Media3 1.11.1, Gemini, arquivos de vídeo, cinco variantes Release e assinatura não foram modificados.

## Versão 0.1.122 · versionCode 123 (04/11/2026)

- **Etapa 4 — descrições com Gemini:** consulta voluntária de modelos via `GET /v1beta/models`, filtrando `supportedGenerationMethods=generateContent` e removendo famílias TTS/live/imagem/embedding. Listagem depende da chave configurada e não realiza geração de conteúdo nem expõe contexto; não garante suporte a JSON até a primeira geração.
- **Modelo selecionável:** campo na tela Vídeo salvo, atualização manual da lista, escolha persistida apenas em preferências privadas locais. Em instalação antiga mantém `gemini-2.5-flash` até o usuário consultar e selecionar outro; nenhuma escolha é imposta sem consultar a chave.
- **JSON estruturado:** `generationConfig.responseJsonSchema` para frase e exatamente cinco hashtags; mantém validação local rígida de 100 caracteres, cinco hashtags distintas e proibição de emojis/emoticons. Respostas inválidas são rejeitadas, sem tentar chamadas adicionais automaticamente.
- **Erros e privacidade:** respostas de rede com tamanho limitado, mensagem contextual por HTTP (401/403, 404, 429, 5xx) sem vazar corpos completos, token, prompts ou chave. Consentimento permanece antes de enviar texto; nunca enviar MP4, quadros, URI ou áudio.
- Incluídos testes `GeminiCaptionModelPolicyTest.kt` e `tools/test_gemini_caption_models_contract.py`. Build Gradle completo, teste com chave real, rede e API Gemini em aparelho **pendentes**; nenhuma cota foi consumida nesta implementação.
- Preservados Media3 1.11.1, schemaVersion 4, cinco APKs Release e assinatura.

## Versão 0.1.121 · versionCode 122 (03/11/2026)

- **Correção do workflow 100:** removido o import top-level `androidx.compose.ui.test.assertExists` em `HomeAboutPreviewAndroidTest.kt`. O método `.assertExists()` permanece nas interações semânticas do Compose; não altera os testes nem a UI.
- Adicionada proteção `tools/test_ci100_compose_import_contract.py`, executada pelo loop de regressão do CI, para impedir a reintrodução desse import inválido nos testes Android.
- Compilação do código principal, os demais avisos de ícones obsoletos e o Media3 1.11.1 não causaram a falha mostrada nos logs. As cinco variantes de Release e a assinatura continuam configuradas, mas ainda exigem um build completo bem-sucedido.
- Sem modificações no exportador, projetos, vídeos, IA, permissões ou `schemaVersion=4`.

## Versão 0.1.120 · versionCode 121 (03/11/2026)

- **Etapa 3 — Media3 estável:** migrados juntos `media3-exoplayer`, `media3-ui`, `media3-transformer`, `media3-effect` e `media3-common` de 1.10.1 para 1.11.1, sem dependências alpha. Mantidos compileSdk/targetSdk 36 e Kotlin/AGP atuais.
- **Medição da velocidade:** tempo real de processamento e tempo de cópia MediaStore medidos separadamente via `SystemClock.elapsedRealtime`. Fator estimado (duração do vídeo / tempo de processamento) aparece apenas quando ambas as medidas são positivas. Não inventar ganho de velocidade.
- **Cópia local mais econômica em chamadas:** `GalleryVideoSaver` usa blocos de 256 KiB em vez de 8 KiB por operação; mesma verificação de bytes, pendência MediaStore e rollback.
- **Cortes rápidos:** não habilitada a otimização experimental indiscriminadamente. O fluxo aplica redimensionamento, bitrate escolhido, áudio, legendas e PiP, frequentemente incompatíveis com trim otimizado. MP4 edit-list também pode reter conteúdo que o usuário pensou ter apagado. É necessário criar futuramente modo de corte simples, elegibilidade restrita e testes em aparelhos antes de usar essa opção.
- **Testes:** contrato Python para versão alinhada, tempos medidos e proteção contra edição experimental; JUnit para exibição de métricas. Compilação completa, lint, smoke Android real e benchmark antes/depois pendentes.
- `schemaVersion=4`, cinco APKs, assinatura persistente, efeitos, legendas, PiP, narração, projetos legados e arquivos originais preservados.

## Versão 0.1.119 · versionCode 120 (03/11/2026)

- **Etapa 2 — fidelidade entre prévia e MP4:** quando há PiP, legendas e marca d'água agora são efeitos da composição inteira, aplicados após o compositor de vídeo (`Composition.Builder.setEffects`), mantendo-os acima das janelas PiP. Sem PiP, permanece o processamento anterior por clipe.
- **Ordem de sobreposição PiP:** normalização da lista de camadas para compensar a regra Media3 (primeira entrada no topo) em relação ao Compose (última camada desenhada no topo), sem alterar a ordem gravada no projeto.
- **Prévia de transições:** zoom cinematográfico, recuo suave e pan usam a mesma curva temporal (`TransitionEffects.motionAt`) na prévia e no `ClipMotionTransitionEffect` do exportador; camadas PiP/legendas permanecem independentes do movimento do vídeo principal.
- **Legendas vazias/sobrepostas:** editor e exportador escolhem a primeira legenda não vazia no instante, evitando que uma legenda em branco esconda outra. Sobreposições válidas ainda requerem inspeção visual.
- **Testes:** JUnit para ordem das camadas, seleção de legenda e curvas de movimento; smoke Android complementar com composição PiP + legenda; verificações estáticas para impedir regressões.
- **Limites:** prévia de efeitos sépia/preto-e-branco e tonalidades ainda é aproximada; compilação Gradle, smoke test Android real e comparação quadro a quadro/áudio continuam pendentes. Não afirmar fidelidade integral sem esses testes.
- `schemaVersion=4`, cinco variantes de APK Release, exportação 720p/1080p, assinatura, imagens, TTS, Gemini e arquivos originais preservados.

## Versão 0.1.118 · versionCode 119 (03/11/2026)

- **Etapa 1 — testes de exportação:** incluído MP4 de teste H.264/AAC de 1,6 segundo (320×180, ~29 KiB) somente nos assets do AndroidTest; fixture real reproduzível e validável por `ffprobe`.
- Incluído `ExportPipelineSmokeAndroidTest`: testa a exportação Media3 com recorte, áudio e legenda, aguarda confirmação de gravação no MediaStore e confere faixas de vídeo/áudio, resolução, duração e abertura do MP4; apaga arquivos temporários e saída de teste ao terminar.
- **CI:** todos os contratos Python `tools/test_*.py` e as verificações de compatibilidade Kotlin/Media3 agora são executados em cada build; `compileDebugAndroidTestKotlin` compila testes instrumentados, mas não os executa.
- **Limite da validação:** testes Python/estrutura executados localmente. Compilação Gradle/Android e execução do teste MP4 em aparelho/emulador ainda pendentes, portanto não afirmar que a exportação real está aprovada.
- Editor, Gemini, MP4 do usuário, schemaVersion=4, chaves e assinatura preservados. Não foi adicionado serviço nem envio de mídia.

## Versão 0.1.117 · versionCode 118 (03/11/2026)

- A confirmação **Vídeo salvo** foi redesenhada: estado compacto, miniatura quando o Android fornecer, nome e qualidade em resumo, pasta de destino, compartilhamento prioritário e opções Abrir/Voltar/Fechar. Informações técnicas ficam recolhidas por padrão.
- Campos **Descrição** e **5 hashtags** editáveis, contador do total (até 100 caracteres com quebra de linha), sem emojis/emoticons, hashtags distintas, validação antes de Copiar ou incluir a legenda no compartilhamento.
- Botão opcional **Gerar descrição com IA** reutiliza a chave Gemini já configurada. Mostra o contexto textual e exige confirmação explícita antes da requisição; envia somente assunto/legendas selecionados, nunca vídeo ou áudio. Não fabrica conteúdo se não houver contexto. Pode consumir cota; sem chave, mantém a edição manual.
- Geração no endpoint `models/gemini-2.5-flash:generateContent` com resposta JSON validada, cinco hashtags exatas e corte conservador da descrição ao limite de 100 caracteres. Erros de rede, cota e formatação informados sem mostrar credenciais.
- Mantido o mesmo diálogo nos fluxos **Exportar vídeo** e **Animar Imagens**, sem alteração de `schemaVersion=4`, MP4, timeline, assinatura ou workflow de cinco APKs.
- **Validação:** contratos locais e testes Kotlin de política de publicação. Ainda pendentes build Android completo, chamadas Gemini reais, teste de miniatura, layout e compartilhamento em aparelhos.

## Versão 0.1.116 · versionCode 117 (03/11/2026)

- Interface **Narração Gemini**: remove dezenas de campos de texto simultâneos e exibe uma única fala editável por vez, com navegação anterior/próxima, preservando os textos e horários originais.
- **Gerar falas/Retomar/Revisar** permanece fixo no rodapé da janela, visível sem percorrer toda a rolagem. Quando desabilitado, explica se falta voz, consulta ao catálogo, texto, espaço disponível ou um lote válido (máximo de 12).
- Importação de legendas paginada em grupos de 12: exibe apenas uma página, com navegação, seleção da página corrente e confirmação manual. Não altera automaticamente os demais trechos.
- **Áudio como referência**: apenas uma fala ativa na análise e nos comandos Ir à legenda/Marcar aqui; Anterior/Próxima substituem os três controles repetidos em cada linha. O processamento continua local e sob demanda.
- Preserva checkpoint SHA-256, cache de WAV, estilos e confirmação antes das requisições ao Gemini. Não altera `schemaVersion=4`.
- **Testes pendentes**: build Android completo, interação real em celular, geração de voz, consumo de cota, análise de MP4 e exportação.

## Versão 0.1.115 · versionCode 116 (03/11/2026)

- Checkpoint privado por projeto para **narração sincronizada**: armazena rascunho de trechos, modelo, voz, estilo, horários corrigidos, metas de duração e caminho/medida/digest SHA-256 de WAVs já gerados. Não registra a chave Gemini e não envia arquivos à rede.
- Após reinício do aplicativo, reabre o lote somente se projeto e horários das legendas ainda forem compatíveis. Cada WAV é verificado contra o digest salvo; ausência, corrupção ou alteração de origem impedem reutilização silenciosa.
- Após cada síntese de um trecho e gravação íntegra do WAV, registra o checkpoint **antes de solicitar o próximo trecho**. Falha/cancelamento pode deixar chamada de API já contabilizada, mas trechos concluídos são reutilizados. Não há novas chamadas automáticas.
- Importador de legendas seleciona até **12 falas por lote**, com botão "Próximas 12"; a ação "Retomar (N)" mostra quantas chamadas faltam e exige autorização. Nenhuma alteração de formato de projeto (`schemaVersion=4`).
- **Pendências de validação:** Gradle/Android completo, morte do processo durante a geração, restauração real de WAVs, transições de lotes e MP4 exportado.

## Versão 0.1.114 · versionCode 115 (03/11/2026)

- Na narração sincronizada, cada WAV preparado tem **Comparar A/B**: ouvir o som original do vídeo na janela correspondente e ouvir o WAV Gemini separadamente. Player local, sem efeito sobre o projeto ou exportação.
- Nova **meta de duração** individual, com ajustes de 250 ms, enviada como orientação opcional de ritmo na regeneração. A API não garante duração exata: sempre comparar com a duração medida do WAV, sem cortar ou fazer time-stretch implícito.
- **Refazer fala** faz uma solicitação Gemini apenas para o segmento escolhido, com confirmação de possível cota. O WAV anterior só deixa de ser usado após novo áudio válido e salvo; falhas preservam os anteriores.
- Diagnóstico de áudio abaixo de 250 ms separado de ultrapassar o fim do projeto, evitando orientação incorreta durante a revisão.
- Mantidas revisão de sobreposição/excesso do vídeo, reutilização das legendas, alinhamento de referência sem upload, schemaVersion 4 e mixagem existente. **Pendências:** compilação Gradle/Android, áudio real da API e teste da prévia/exportação em aparelhos.

## Versão 0.1.113 · versionCode 114 (03/11/2026)

- Referência de áudio agora inclui análise local sob demanda (Android MediaExtractor/MediaCodec) de até 15 segundos em torno da fala selecionada e forma de onda por energia RMS.
- Mostra regiões de atividade sonora e um possível começo próximo da legenda. Música/efeitos também podem produzir picos; não é reconhecimento de fala nem alinhamento por palavra. Sugestões são opcionais e dependem de duas ações explícitas: **Usar sugestão** no rascunho e **Aplicar horários**.
- Processamento limitado em tempo, fora da thread principal, cancelável, sem enviar áudio ao Gemini ou modificar os arquivos originais. Suporta referência do vídeo, faixas existentes e arquivo SAF conforme disponibilidade do decoder.
- `schemaVersion=4` preservado, sem nova transcrição nem geração de voz automática. **Pendente:** compilação Android/CI e testes em aparelhos com mídias reais, formatos variados e vídeos com vários clipes.

## Versão 0.1.112 · versionCode 113 (03/11/2026)

- Na geração por trechos, novo botão **Usar áudio como referência de tempo**: ouvir o vídeo do projeto, uma faixa adicional ou importar áudio local pelo seletor Android.
- Marcação manual dos inícios de falas usando o tempo da referência, com offset ajustável para arquivo externo, revisão e confirmação. Preserva horários/textos das legendas; nenhum processamento de reconhecimento novo ou upload do áudio.
- Os horários de voz confirmados entram na revisão de conflitos e são gravados nas faixas Gemini, mantendo os WAVs já gerados, sem cortar silenciosamente nem mudar `schemaVersion=4`.
- **Limite:** não é alinhamento automático por voz; a API TTS normal recebe apenas texto. Replicação de timbre exige recurso separado, consentimento e autorização; não foi ativada.
- **Pendente:** compilar Android no GitHub Actions e testar referência sonora/Media3 e exportação real em aparelho.

## Versão 0.1.111 · versionCode 112 (03/11/2026)

- **Reutilizar legendas:** modo Sincronizada por trechos ou Contínua. O modo temporal preserva os instantes de cada legenda, permite edição individual sem alterar o texto original e exige confirmação antes das chamadas Gemini.
- Até 12 falas por geração; cada fala usa uma chamada TTS. Em falha/cancelamento, os WAVs já gravados são mantidos e as falas inalteradas não são solicitadas novamente nesta sessão.
- Antes da inserção, revisão mostra a duração real de cada WAV, conflitos com legendas/vozes seguintes e excedentes do fim do vídeo. Excedente final bloqueia a inclusão; sobreposições dentro do vídeo exigem aprovação expressa. Nenhum áudio é cortado automaticamente.
- Faixas sincronizadas são salvas em uma única atualização do projeto após aprovação. Sem mudanças no JSON/schemaVersion 4, nos clipes, legendas ou exportador; a narração contínua permanece disponível e também não é mais truncada silenciosamente.
- **Pendente:** compilação Android completa, teste com Gemini real, sincronização de preview/exportação no aparelho e interrupções do Android.

## Versão 0.1.110 · versionCode 111 (03/11/2026)

- Novo botão fixo **Salvar e voltar ao vídeo** na tela Áudio; persistência é confirmada antes da navegação, impedindo saída quando falha, durante extração ou com corte ainda não aplicado.
- Mixagem com títulos mais legíveis para arquivos de vídeo com nomes numéricos gerados automaticamente, cartões mais compactos e avisos dispensáveis, mantendo volumes e títulos originais intactos no projeto.
- Pré-escuta, edição das faixas, extração e narração Gemini preservadas; esquema do projeto continua versão 4.
- Testes locais e validação de ZIP não substituem build Android nem teste visual/áudio em aparelho.

## Versão 0.1.109 · versionCode 110 (03/11/2026)

- Corrigida a navegação da narração Gemini mostrada no vídeo de teste: confirmar a voz mantém a janela de geração aberta; após consentir com a chamada de IA, uma resposta WAV válida é gravada e adicionada à tela Áudio, sem navegação automática. Falhas de gravação preservam o WAV para nova tentativa sem repetir a síntese.
- Adicionado botão **Ouvir mixagem** no topo da tela Áudio para conferir o som original do vídeo e as faixas sincronizadas. A reprodução não muda o projeto.
- Novo botão de **Volume da prévia** junto ao Play na tela do editor, com ajuste de 0% a 100% para clipes, música, faixas adicionais e áudio dos PiPs. Não altera a mixagem persistida nem o MP4.
- A confirmação de geração esclarece custo/cota e inclusão; removida a solicitação GET desnecessária de validação do modelo, sem repetição automática de chamadas. Preservado schemaVersion 4, cinco APKs por arquitetura e versionCode 110.
- Verificações locais de sintaxe e contratos não substituem compilação Gradle/Android nem chamada Gemini com chave real.

## Versão 0.1.108 · versionCode 109 (03/11/2026)

- A ferramenta **Extrair áudio de vídeo** inicia recolhida, com título e seta para abrir/fechar; mantém origem, pré-escuta, formato e opções Salvar/Salvar e usar. Ao importar um vídeo externo pela galeria, o painel abre para continuar a extração.
- Após gerar uma narração Gemini e confirmar **Adicionar à timeline**, o projeto é persistido antes de voltar ao editor de vídeo. Falha ao salvar mantém o editor de Áudio aberto e informa o problema; não há inclusão silenciosa.
- Confirmar apenas a escolha da voz continua retornando ao editor sem gerar nem adicionar áudio. Salvamento em arquivo externo (Salvar áudio) permanece independente.
- `schemaVersion=4` mantido, versionCode 109, GitHub Manager/Gradle/CI sincronizados. Compilação Android e teste físico pendentes.

## Versão 0.1.107 · versionCode 108 (02/11/2026)

- Seleção de voz agora é invalidada quando pesquisa ou filtro escondem a voz anterior, prevenindo confirmar voz masculina sob filtro Femininas (e vice-versa).
- O RadioButton é acionável, o cartão exibe estado selecionado e a confirmação exige uma voz da lista visível.
- Nova amostra opcional dentro do seletor; respeita a voz marcada, cache por voz/modelo/estilo, consentimento de cota, e não troca a voz confirmada se o usuário cancelar.
- Testes para seleção feminina versus escolha masculina anterior, busca, retorno ao editor, versão e metadados.
- Compilação Gradle/Android e teste de timbre com chave real pendentes.

## Versão 0.1.106 · versionCode 107 (02/11/2026)

- Seletor de vozes enxuto, pesquisa por nome/ID/perfil e filtros de gênero sem adivinhar características não informadas.
- Metadados e descrição original agora ficam recolhidos em Detalhes, reduzindo truncamento e excesso de textos em inglês na lista principal.
- Corrigida a sobreposição visual de diálogos Narração/Escolher voz: uma única janela por vez. Confirmar retorna ao vídeo sem chamadas TTS; cancelar não altera a voz.
- Testes JVM de filtros/resumo e contrato estático de seleção; versionCode 107, metadados GitHub Manager, workflow e documentação sincronizados.
- Gradle Android e teste visual no aparelho ainda pendentes.

## Versão 0.1.105 · versionCode 106 (02/11/2026)

- Corrige imagem pouco nítida em **Animar Imagens**: substitui miniatura quadrada 640 × 640 por decodificação proporcional com rotação/espelhamento EXIF e redimensionamento sem ampliação artificial.
- Painel de prévia maior e opção Ampliar; mantém a composição de fundo escurecido e imagem inteira já adotada pelo MP4.
- Qualidade da prévia em 3 níveis independentes da exportação. Adiciona testes de proporção/amostragem e checagem de regressão no validador.
- `schemaVersion` de projetos e contrato do rascunho Animar Imagens permanecem iguais; compilação Android e teste visual real pendentes.

## Versão 0.1.104 · versionCode 105 (02/11/2026)

- Consulta ao GitHub: mensagens seguras de erro para DNS, timeout, TLS/SSL, conexão, HTTP 401/403/404/429/5xx e resposta inválida. A exceção original não é exposta.
- A tela Atualizações oferece **Abrir Releases no navegador** quando a API não pode ser consultada; consulta automática permanece sem token e requer repositório público.
- Testes de regressão do diagnóstico e fallback; preservada confirmação antes de baixar ou instalar, verificação SHA-256 e assinatura Android.
- Build Android físico e teste com repositório real ainda pendentes.

## 0.1.103 · versionCode 104 (02/11/2026)

- **Navegação:** Confirmar voz → fechar seletor e gerador → editor com vídeo reproduzindo a partir do cursor existente. Não chama TTS nem altera faixas nesse ato.
- **Estado:** voz, texto, modelo, estilos e catálogo retidos durante a sessão de edição do projeto, mesmo ao trocar entre Áudio e editor.
- **Interface:** listagem de vozes com linhas clicáveis alinhadas e marcador de seleção.
- **Segurança/controle:** geração e inserção na timeline continuam exigindo confirmação explícita. Selecionar voz não modifica vídeo.
- **Regressão:** testes unitários de seleção + validação estrutural de navegação e consistência de versão. Build Android pendente.

## 0.1.102 · versionCode 103 (02/11/2026)

- Adicionado painel de Diagnóstico do catálogo de vozes com teste manual, motivo seguro de falha, estágio pt-BR/geral e contagem sem enviar texto ou chave.
- Busca pt-BR vazia ou com HTTP 400/422 tenta catálogo geral; erros 401/403/429 são reportados sem fallback automático. Parser, paginação e reporte testáveis com respostas simuladas.
- Versão sincronizada com Gradle, GitHub Manager, Home/Sobre, Novidades e CI. Teste Android real pendente.

## v0.1.101 — 02/11/2026 (versionCode 102)

- **Correção workflow 85:** dos 343 testes de unidade, `HomeAboutVersionContractTest` falhava por comparar o AppReleaseNotes com 0.1.99/100 fixos enquanto o app estava em 0.1.100/101 e por procurar a prévia da Home somente em `current.features`.
- **Verificação dinâmica:** agora os testes conferem `BuildConfig.VERSION_NAME` e `VERSION_CODE`; a busca por documentação da Home percorre todas as notas retidas (sem pedir que funcionalidades antigas sejam novidades da versão atual).
- **Prevenção:** `tools/test_version_sync.py` e as principais asserções de versão de `tools/validate_source.py` derivam a versão do Gradle. Incluído contrato de teste no validador para prevenir regressão CI85.
- **Sincronização:** v0.1.101/versionCode 102 no Gradle, workflow, AppReleaseNotes, VERSION, GitHub Manager, pacote e notas.
- **Limite:** testes Kotlin isolados e validação estrutural não equivalem a Gradle/Android completo. Reexecutar CI para confirmar 343+ testes, Lint e os cinco APKs Release.

## v0.1.100 — 02/11/2026 (versionCode 101)

- Consulta a Releases do GitHub na abertura do app (inclusive pré-lançamentos publicados pelo workflow), somente quando há repositório configurado via CI ou Configurações. Sem download em segundo plano.
- Configurações → Atualizações pelo GitHub: repositório, verificar agora, changelog, download manual, SHA-256, conferência do APK e instalação explicitamente autorizada pelo usuário e Android.
- Metadados do GitHub Manager, workflow, Gradle, Sobre/Novidades, scripts e validação em sincronia. `schemaVersion=4` preservado.
- Sem Android SDK local, compilação e teste físico pendentes.

## 0.1.99 (versionCode 100) — 2026-11-01
- A tela Sobre oferece prévia somente leitura de elementos reais da Home para conferir alterações visuais sem iniciar ações.
- Uma única fonte de versão é usada na Home e em Sobre; teste UI instrumentado cobre a comparação e ausência de efeitos colaterais na prévia.
- Metadados reconhecidos pelo GitHub Manager (`github-manager.json`, `app_identity.json`, `VERSION`) agora acompanham o versionamento do Android e são checados automaticamente.

## v0.1.98 (versionCode 99) · 01/11/2026

- **Correção do workflow Gerar APK ALStudio 83:** o ZIP da v0.1.97 estava incompleto e não incluía `app/build.gradle.kts`, `build.gradle.kts` e `settings.gradle.kts`. A etapa de validação parava com `FileNotFoundError` antes de compilar Kotlin/Android.
- **Empacotamento corrigido:** os três scripts Gradle retornaram ao pacote de código-fonte. Incluído `tools/package_source.py` para gerar futuros ZIPs, verificar todos os arquivos críticos e validar o conteúdo após extração temporária.
- **Preservação funcional:** importação de legendas com confirmação, escolha de voz, cache, estilos e editor permanecem sem mudanças de funcionamento; `schemaVersion=4` mantido.
- **Versionamento:** `versionName=0.1.98`, `versionCode=99`, workflows e nomenclatura dos cinco APKs sincronizados.
- **Limite da verificação:** o pacote pode ser validado estruturalmente; a execução de `:app:testDebugUnitTest :app:lintDebug :app:assembleRelease` ainda depende de ambiente Android/CI, assim como testes em dispositivo.

## v0.1.97 (versionCode 98) · 01/11/2026

- **Áudio → Gerar por IA → Reutilizar legendas**: permite reaproveitar exclusivamente os textos de legendas já salvas no projeto, independentemente da origem offline, Gemini ou manual. Nenhuma nova transcrição, upload ou chamada à API é feita ao importar.
- **Revisão obrigatória**: lista os trechos com horários, permite marcar/desmarcar, mostra quantidade e caracteres. Texto acima de 4.000 caracteres bloqueia a importação, sem cortes silenciosos. A confirmação informa se substituirá o texto editável atual; legendas originais permanecem intactas.
- **Voz manual**: abrir narração não busca catálogo automaticamente; “Consultar” faz a consulta após ação explícita. A lista não escolhe automaticamente a primeira voz; escolher voz exige “Confirmar voz”. Gerar áudio conserva a confirmação de possível consumo da API.
- **Confirmação da timeline**: adicionar o WAV gerado abre diálogo com horário inicial, duração e eventual corte no fim do projeto. A faixa só é incluída depois de confirmar; mídia/legendas originais não são modificadas.
- **Limites**: nesta fase o texto é agrupado em um rascunho de narração; geração e sincronização por trecho/múltiplos falantes continuam planejadas, não implementadas. `schemaVersion=4`; versão `0.1.97`, `versionCode=98`, cinco APKs no CI. Build e teste Android real pendentes.

## v0.1.96 (versionCode 97) · 01/11/2026

- Narração Gemini: 16 estilos de interpretação, mantendo os cinco anteriores, com rótulos em português e instruções em `speech_metadata.style`.
- Ajustes avançados opcionais: ritmo, expressividade emocional e altura/entonação em cinco níveis cada, restauráveis aos valores naturais. Não prometem m/s, Hz ou intensidade acústica exata.
- Uma instrução composta é usada tanto na amostra quanto na geração definitiva; cache considera a instrução completa. Presets antigos com ajustes naturais mantêm a mesma chave de cache da v0.1.95.
- Preserva texto narrado literalmente, autorização explícita antes de solicitar serviço, vozes/IDs, histórico de amostras, edição offline e `schemaVersion=4`.
- Compilação completa Android e validação da fidelidade dos estilos no aparelho ainda pendentes.

## v0.1.95 (versionCode 96) · 01/11/2026

- Catálogo Gemini: nomes traduzidos para expressões conhecidas, preservando nome original e ID técnico; características só aparecem quando fornecidas pela API. Busca cobre tradução, nome, ID e metadados.
- Ouvir amostra: lê primeiro do cache interno, com chave derivada criptograficamente da conta, modelo, voz, estilo e frase fixa. A primeira síntese continua exigindo confirmação e pode consumir cota; reutilizações não fazem nova chamada.
- Cache WAV privado: validação de formato, limite de 24 amostras / 12 MiB, expiração após 30 dias sem uso e limpeza automática possível pelo Android. Amostras não são anexadas aos projetos.
- A API de catálogo não fornece `sample_audio` para vozes predefinidas; não é apropriado assumir acesso direto às prévias existentes no site do Google.
- Não modifica estilos de narração nem a reprodução de legendas; `schemaVersion=4` mantido.

## v0.1.94 (versionCode 95) · 01/11/2026

- **Legendas — reprodução contínua:** selecionando uma legenda, a prévia começa naquele instante, mas o Play não pausa mais em `endMs` da legenda. O Media3 continua pelos clipes seguintes até `STATE_ENDED` ou pausa manual. Ao reproduzir novamente após o fim, começa no início do projeto.
- **Legenda no tempo real:** enquanto reproduz, as legendas exibidas acompanham o relógio da timeline, incluindo legendas seguintes, lacunas sem texto e sobreposições; a seleção de edição permanece independente. Ao pausar, a legenda selecionada volta a ser editável; o botão Reiniciar legenda volta ao início da seleção.
- **Áudio — atalhos sem duplicação:** a primeira seção agora contém Escolher áudio e Gerar por IA lado a lado. Extrair áudio de vídeo mantém sua seção separada e suas opções de origem/formato/salvamento.
- **Compatibilidade:** sem mudanças na API Gemini, vozes, cotas, exportação, mídia ou schemaVersion 4. A v0.1.95 fica reservada para melhorias de catálogo/prévias.
- **Validação:** teste novo para intervalos consecutivos, lacunas, sobreposições e fim. Build Android, lint e ensaio de reprodução real devem ser confirmados via CI/aparelho antes de anunciar APK.

## v0.1.93 (versionCode 94) · 01/11/2026

- **Prévia fixa:** o exemplo animado das legendas fica fora da área rolável dos diálogos Editar legenda e Editar todas; permanece visível enquanto navega pelas opções. A prévia principal da tela de legendas já era fixa acima da lista.
- **Formatação compacta:** negrito, itálico e tamanho ficam em uma única barra; botões de −/+ alteram 2 sp por toque, respeitando 12–48 sp. Presets animados horizontais passam de 158 para 142 dp de largura e 64 dp de quadro.
- **Opções sob demanda:** cores por palavra, posição (horizontal/vertical) e efeitos avançados (fonte, alinhamento, contorno, sombra e espaçamento) recolhíveis. Nenhuma função foi removida.
- **Editar todas:** caixas de seleção verticais substituídas por três chips finitos Estilo/Animação/Posição, com a mesma confirmação e preservação dos textos e tempos.
- **Segurança e compatibilidade:** nenhum campo persistido ou motor de legendas foi alterado; mantém schemaVersion 4. Não mexe em áudio, cache nem na API Gemini.
- **Pendente:** Gradle/Android Lint e validação visual em aparelho; testes locais não confirmam pixels nem exportação MP4.

## v0.1.92 (versionCode 93) · 01/11/2026

- **CI 77:** `:app:lintDebug` reprovou por `Range` em `SubtitleAudioCache.kt:57`, pois `Cursor.getColumnIndex()` pode devolver `-1`.
- **Correção:** o índice de data de modificação passa por verificação `>= 0`, com tratamento de coluna `NULL`, antes da leitura com `Cursor.getLong()`. A ausência de metadados continua usando `-1L`, sem invalidar o cache ou mascarar a falha.
- **Regressão:** `tools/validate_source.py` verifica a condição segura e a ausência de acesso `getLong(getColumnIndex(...))`. Sem desativar Android Lint.
- **Versão:** Gradle, CI dos cinco APKs Release, empacotamento, Sobre/Novidades, README e documentação sincronizados em 0.1.92/93. A v0.1.91 compilou Debug/Release, passou pelos testes unitários e gerou `assembleRelease` nos logs; a publicação foi bloqueada por `lintDebug`.
- **Pendente:** executar novamente CI para confirmar o Lint e publicar os APKs. Nenhum teste físico de legendas/exportação foi efetuado nesta correção.

## v0.1.91 (versionCode 92) · 01/11/2026

- Opções visuais de legendas organizadas em rolagem horizontal finita, inclusive cores, fontes, alinhamentos e animações. Galeria de 12 cartões compactos animados.
- Escolha de modelo também define uma animação real; adicionados Bounce, Pulsar e Zoom reverso à prévia e exportação baseadas em SubtitleAnimations.frame.
- Novas transcrições Vosk/Gemini usam tamanho inicial de 20 sp em lugar de 30 sp. Controle 12–30 sp na revisão antes de aplicar; legendas antigas inalteradas.
- Áudio WAV reutilizável em cache privado para chamadas Gemini equivalentes, com hash de clipes/cortes, verificação de comprimento, retenção máxima de 3 horas e limpeza limitada. Nova chamada de API continua necessária.
- Ajuda de posicionamento movida para ícone na linha do tempo; menos texto persistente na tela.
- Build Gradle/Android e testes de exportação e API em dispositivo pendentes.

## v0.1.90 (versionCode 91) · 01/11/2026

- Corrigido o teste de presets: o deslocamento de sombra personalizado é preservado quando um modelo não define sombra; modelos com sombra explícita continuam aplicando seu próprio valor.
- Barra da tela Legendas em grade 2×3 com cantos 8 dp; importar SRT, exportar SRT/TXT (SAF) e apagar todas as legendas após confirmação, com opção Desfazer.
- Gemini ASR opcional pela chave protegida já salva nas Configurações: extrai WAV temporário da ordem de clipes/cortes, pede consentimento antes do envio, usa Interactions API Gemini 3.5 Transcribe com tempos por palavra e permite revisar antes de aplicar. Requer internet e pode consumir cota/cobrança.
- Limite de 10 min; o modo Vosk offline segue independente, e projetos existentes continuam com schemaVersion=4.
- Verificar compilação/limites de API, sincronismo e exportação no Android físico antes de declarar funcionamento confirmado.

## [0.1.89] - 2026-11-01

- Nova galeria visual com 12 estilos de legendas e recursos de personalização de cores por palavra.
- Anotações de tempo por palavra do Vosk preservadas no JSON; karaokê usa tempos observados e mantém fallback para legendas sem tempos individuais.
- Texto itálico e cores de palavra compartilhadas entre prévia e renderização MP4.
- Corrigido o destino do botão Voltar da ferramenta Animar Imagens, com proteção de rascunhos não salvos.
- Próximo versionCode = 90; testes Gradle e dispositivos ainda pendentes.

## [0.1.88] - 2026-11-01

- Salvamento de projetos: histórico de cópias locais automáticas com intervalos de 15 s, 30 s, 1, 2 ou 5 minutos, sem duplicar conteúdo e com retenção de 3/5/10 versões.
- Configurações > Salvamento e segurança: escolher frequência, quantidade de cópias, pasta SAF externa, exportar/importar JSON íntegro SHA-256 e confirmar restauração.
- O cadastro do projeto continua salvo a cada edição; cópias históricas são uma proteção adicional. Ao restaurar, o app tenta salvar o estado atual antes de substituí-lo.
- Indicador de mídias não acessíveis ao abrir um projeto. Backup JSON não copia vídeos/fotos/músicas; o MP4 exportado permanece em Filmes/ALStudio, não Downloads.
- Não foi acrescentado backup em nuvem nem alteração ao esquema JSON 4. A recuperação após limpar dados/desinstalar requer arquivo exportado ou pasta externa acessível.

## v0.1.87 (versionCode 88) · 01/11/2026

- **Animar Imagens:** cinco padrões de câmera (automático, aproximar, afastar, panorâmica horizontal e vertical) aplicados pela mesma função de quadro à prévia e ao Media3; mantendo a opção `auto` em rascunhos antigos.
- **Interface de Animar Imagens:** configurações organizadas em painel inferior rolável; reprodução guiada por tempo real de quadros; toque para inspecionar foto na sequência; cabeçalho “Rascunho” diferenciado de “Gerar MP4”.
- **Prévia:** fundo da própria foto ampliado e escurecido, foto principal sem corte, e transformação sobre toda a composição; ainda é prévia aproximada, sujeita a diferença em transições e hardware.
- **Rascunhos e exportação:** novo campo opcional `motion` no JSON sem perder a leitura dos rascunhos antigos; mantém renderização H.264 offline, duração e formato, sem alterar projetos de vídeo ou `schemaVersion=4`.
- **Validação:** código e testes locais; renderização e comparação visual no Android físico permanecem pendentes.

## v0.1.86 (versionCode 87) · 01/11/2026

- **Correção do workflow Gerar APK 72:** `:app:lintDebug` reprovou com 2 erros `UnsafeOptInUsageError` no `VideoEffects.kt`, ao acessar `TextOverlay.TEXT_SIZE_PIXELS` nos spans de contorno e sombra.
- **Correção localizada:** `@androidx.annotation.OptIn(UnstableApi::class)` nas duas classes, preservando o dimensionamento e estilo das legendas e sem suprimir inspeções do Android Lint.
- **Prevenção de regressão:** verificação estrutural de ambos os opt-ins e da importação correta, com teste específico; metadados de versão e workflow sincronizados.
- **CI 72 confirmado nos logs:** compilação Debug/Release e `:app:assembleRelease` executadas; bloqueio no Lint impediu a publicação dos cinco APKs.
- **Pendente:** repetir o workflow integral de Gradle (`testDebugUnitTest`, `lintDebug`, `assembleRelease`) e verificar geração/publicação dos APKs.

## v0.1.85 (versionCode 86) · 01/11/2026

- **Correção do workflow Gerar APK 71:** `WhatsNewReleaseNotesTest.reorderingOrChangingACaptionChangesTheFingerprint` falhava porque a versão 0.1.84 contém uma única novidade e a lista invertida é igual à original (288 de 289 testes passaram).
- **Teste corrigido, regra de produto preservada:** reordenação agora é verificada com duas novidades artificiais apenas no teste; um novo teste garante que uma novidade isolada tem a mesma impressão digital quando invertida, mas mudanças no texto alteram a impressão digital. Sem adicionar itens artificiais na interface.
- **Confirmado no CI 71:** `compileDebugKotlin` e `compileReleaseKotlin` concluíram com avisos não impeditivos. Publicação dos cinco APKs interrompida nos testes; não houve falha de assinatura identificada.
- **Compatibilidade:** nenhum comportamento do exportador, Media3, Gemini, legendas, PiP ou `schemaVersion 4` alterado. Assinatura e workflow mantidos.
- **Pendente:** executar o workflow completo para confirmar todos os testes, lint e geração de cinco APKs na versão 0.1.85.

## v0.1.84 (versionCode 85) · 01/11/2026

- **Correção do workflow Gerar APK 70:** compilação Debug e Release falharam em `ExportEngine.kt` (linhas 177 e 179) porque `start()` era pública e expunha `ExportBitratePreset` e `ExportQualityReport`, que são tipos internos.
- **Ajuste mínimo:** `ExportEngine.start` passou a `internal fun start`; mantém tipos, parâmetros, callbacks, bitrates, resolução e comportamento de exportação sem mudanças.
- **Regressão:** verificador estrutural agora exige visibilidade compatível nos três símbolos. A validação de sintaxe e o teste isolado do compilador Kotlin não substituem o build Android completo.
- **Preservados:** cinco APKs Release via GitHub Actions, Secrets de assinatura, schemaVersion 4, PiP, Gemini, legendas e projetos.
- **Pendente:** executar workflow para confirmar `compileDebugKotlin`, `compileReleaseKotlin`, testes/lint e publicação dos cinco APKs.

## v0.1.83 (versionCode 84) · 01/11/2026

- **Revisão crítica de v0.1.81 e v0.1.82:** confirmados o uso de `Presentation.createForShortSide`, ordem de redimensionamento antes das legendas e propagação de bitrate. O Media3 pode ignorar parâmetros solicitados; sem testes Android, a melhora visual ainda não está comprovada.
- **Correção de espaço:** a reserva do MP4 temporário e da cópia MediaStore deixa de truncar projetos acima de 24 horas. Cálculos em Long agora saturam em vez de transbordar; estimativa MiB satura em `Int.MAX_VALUE` para durações extremas.
- **Mensagens:** falta de espaço indica o perfil real (Compacta/Alta/Máxima), sem afirmar que toda exportação usa Alta.
- **Regressões:** adicionados testes de duração >24h, saturação e equivalência de reserva para um minuto; preservados os demais 15 testes locais de exportação.
- **Pendente:** teste Gradle/JUnit completo, exportação em aparelho com legendas/PiP, medição de taxa e resolução no MP4, desempenho e comparação após publicação.

## v0.1.82 (versionCode 83) · 01/11/2026

- **Três perfis selecionáveis de bitrate de vídeo:** Compacta, Alta (padrão anterior) e Máxima. Valores solicitados em 720p: 5/8/12 Mb/s; em 1080p: 10/18/28 Mb/s. O encoder pode ajustar o valor e maior bitrate não restaura detalhes perdidos no arquivo-fonte.
- **Estimativas e reserva de espaço coerentes com a escolha:** o tamanho esperado por minuto e o teste preventivo de armazenamento agora usam o perfil selecionado, inclusive na prevenção de falta de espaço para MP4 temporário e cópia na galeria.
- **Aviso de reescala da origem:** consulta dimensões dos clipes em segundo plano e avisa quando o lado menor do vídeo de origem é inferior à resolução escolhida. Não apresenta resolução inventada quando o arquivo não fornece metadados.
- **Tamanho previsto para o projeto:** exibe estimativa aproximada de MiB para a duração total e o perfil selecionado, além da referência por minuto.
- **Quadros-chave:** solicita ao codificador H.264 intervalo de 2 segundos, com fallback do Media3; não afirmar GOP obtido sem verificar o MP4.
- **Relatório de exportação:** diferencia bitrate solicitado e medido, identifica o perfil e fornece nota contextual quando a taxa medida ficar abaixo de metade do alvo. Taxa baixa pode refletir cenas simples, não é diagnóstico definitivo de degradação visual.
- **Compatibilidade:** preserva 720p/1080p pelo lado menor, texto renderizado depois de dimensionar, PiP, legendas, áudio, Gemini, Vosk, `schemaVersion=4`, cinco APKs Release, assinatura e Secrets. Não altera o motor de animações de imagens.
- **Validação pendente:** build Android Gradle e teste físico de MP4 nos três perfis, com legendas e PiP; conferir bitrate e intervalos de quadros-chave no arquivo final antes de afirmar entrega do encoder.

## v0.1.81 (versionCode 82) · 01/11/2026

- **Nitidez de legenda no MP4:** reordena os efeitos do Media3 para normalizar o lado menor do clipe (720 ou 1080 px) ANTES de renderizar legendas e marca d’água, evitando ampliar uma camada de texto rasterizada na resolução menor da fonte. Corrige especialmente exportações verticais 9:16: o modo 1080p passa a solicitar 1080×1920, em vez de cerca de 608×1080. O ajuste de tamanho e posições continua usando o mesmo schema 4. A prévia Compose e o MP4 ainda exigem teste visual no aparelho.
- **Contorno/sombra:** usa tamanho tipográfico consistente com o RelativeSizeSpan no renderizador Media3, evitando dupla multiplicação de escala no desenho dos efeitos.
- **Diagnóstico real do arquivo exportado:** resolução, bitrate de vídeo, quadros por segundo médios estimados, tamanho, codec e alerta quando a altura obtida for diferente da solicitada. Valores indisponíveis são informados como tais, sem estimativa falsa; a confirmação só aparece após o MediaStore salvar.
- **Segurança e estabilidade:** não altera Gemini, PiP, áudio, projeto, assinatura, cinco saídas de APK nem o `schemaVersion=4`. Mantém fallback do encoder para compatibilidade com diferentes aparelhos.
- **Verificações pendentes:** compilação Gradle Android, teste de PiP e legendas em MP4 de 720/1080 e comparação com a publicação nas redes sociais. A imagem publicada não permite diagnosticar sozinha qual etapa gerou a perda de nitidez.

## v0.1.80 (versionCode 81) · 31/10/2026

- **Correção do workflow Gerar APK 67:** falha unitária `SubtitleExportSizingTest.longWordNeverExceedsFrameAndNoNaN` causada por escala mínima de 48% para uma palavra que precisava de redução maior. A tarefa `:app:testDebugUnitTest` interrompia a Release após 270/271 aprovações.
- **Ajuste responsivo de legendas:** `SubtitleAutoFit.factor` agora aplica piso de 48% apenas à redução causada pelo comprimento total da frase; uma palavra isolada pode exigir redução adicional para caber dentro da margem horizontal do quadro, tanto no Compose como no exportador Media3.
- **Escala na exportação:** removido piso absoluto de 0,01 em `SubtitleExportSizing.relativeFontSize`, que poderia reintroduzir corte em casos extremos. Textos, tempos, posição das legendas e esquema de projetos permanecem inalterados.
- **Regressão:** dois novos testes JUnit cobrem palavra longa, limite visual de frases e medidas extremas; execução isolada por runner compatível JUnit: 11/11 aprovados, inclusive o teste que falhou no CI. Compilação Android/Gradle completa ainda pendente.
- **Compatibilidade:** sem alterações nos recursos de PiP, Gemini TTS, Vosk, mediação de áudio, exportação, assinatura ou cinco ABIs. `schemaVersion=4` mantido.

## v0.1.79 (versionCode 80) · 31/10/2026

- **Legendas:** novas legendas iniciam em 92% da altura do quadro (margem inferior de aproximadamente 8%); projeto legado mantém posição individual já salva. Atalho Rodapé · 8% e slider vertical no editor de Estilo, aplicáveis também em lote (posição apenas com confirmação explícita).
- **Textos extensos:** autoajuste do tamanho visual proporcional às larguras medidas do texto e da maior palavra, mirando cerca de 3 linhas sem truncar as falas. A mesma regra é usada na prévia Compose e no bitmap exportado Media3, sem modificar o texto original. Conferir fidelidade de tipografia em aparelho.
- **PiP:** slider 0–100% de opacidade por camada (imagem/vídeo), preservado no JSON esquema 4; prévia TextureView/Compose e exportação via compositor Media3 com alfa. Projetos antigos usam 100%.
- **Captura:** tocar na câmera pausa o player ANTES de fixar o tempo de captura; PNG continua sendo do vídeo original sem PiP/legendas. O indicador mostra o instante capturado e o vídeo permanece pausado.
- **Timeline:** rótulos dos vídeos compactos (Clipe 1, 2…), sem alterar títulos reais dos arquivos nem referências persistidas.
- **Compatibilidade:** exportação, assinatura, cinco APKs do workflow, edição offline, Gemini TTS e schemaVersion 4 preservados. Compilação Android e testes visuais/MP4 reais pendentes.

## v0.1.78 (versionCode 79) · 31/10/2026

- **Legendas → Salvar:** persiste o projeto e retorna ao editor de vídeo do mesmo projeto, não à página inicial. Se a gravação falhar, permanece nas legendas e mostra o erro existente.
- **Editar todas:** ação ao lado do SRT, painel global com abas Estilo/Animação, ajustes avançados recolhidos, confirmação de alteração e botão Desfazer (apenas enquanto o lote atual ainda corresponder ao projeto). Preserva textos, IDs e horários.
- **Edição individual:** mantém texto e tempos e reorganiza os controles visuais; sliders com margens e ações no rodapé do diálogo. Prévia simulada do estilo, com animação do conteúdo e sem mudança de mídia.
- **Reconhecimento Vosk:** relatório do estágio de carregamento do modelo (indeterminado), progresso baseado nos timestamps decodificados por clipe (0–98%), organização dos resultados e cronômetro real. Não estima tempo restante nem inventa progresso durante a abertura do modelo.
- **Compatibilidade:** Vosk offline, SAF/SRT, Media3, Gemini TTS, exportação, assinatura e `schemaVersion=4` preservados. Build Android e validação da aparência/performance em dispositivo físico pendentes.

## v0.1.77 (versionCode 78) · 31/10/2026

- O gerenciamento Gemini passou do formulário embutido para Configurações > Google Gemini, com navegação de retorno a Configurações ou Áudio, botões organizados 2×3 e teste/Salvar separados.
- A Narração com IA não expande mais a tela Áudio: diálogo modal adaptável com rolagem interna, fechamento impedido durante geração e seletor de vozes pesquisável por nome/código da API com LazyColumn.
- Mantidos avisos de possível consumo de cota, confirmação, cancelamento, geração WAV, timeline e armazenamento existentes. A descrição original em inglês da voz não ocupa mais o formulário.
- Adicionados testes de pesquisa de vozes e rotas. Não houve migração de projeto; `schemaVersion=4` mantido.
- Verificações locais não substituem compilação Gradle, teste com Gemini real ou exame da aparência em dispositivo físico.

## v0.1.76 (versionCode 77) · 31/10/2026

- Integração opcional do Gemini TTS via `/v1beta/interactions`: geração WAV, modelos Flash/Lite 3.8, vozes consultadas na conta, estilo estruturado e prévia gerada com aviso de cota.
- Nova seção em Configurações com chaves AES-256-GCM no Android Keystore, SAF, pré-visualização mascarada, confirmação de cópia/exportação/remoção e teste de serviço TTS efetivo.
- Faixa Gemini persistida como `AudioTrack` padrão para corte, volume, timeline e composição Media3; schemaVersion 4 preservado. Suporte WAV precisa de validação física na exportação final.
- Tratamento de falhas de rede/cota/autorização, limite de resposta, validação de RIFF, arquivo temporário atômico, cancelamento sem retry automático e mensagens de privacidade.
- Testes unitários da importação, WAV, classificação de erros e serialização, além da validação estrutural; build Android pendente neste ambiente.

## v0.1.75 (versionCode 76) · 31/10/2026

- Adicionada tela Áudio do clipe (importar via SAF, pré-escuta, volume, aplicar/remover). Vínculo opcional por ID e âncora na fonte; prévia e MP4 usam a posição resolvida dinamicamente.
- Preservados schemaVersion=4, trilhas antigas e arquivos originais. Build Android completo pendente.

## v0.1.74 (versionCode 75) · 31/10/2026

- **Tela Áudio redesenhada:** três cartões com Mixagem do projeto, Adicionar áudio e Extrair áudio de vídeo, mantendo seleção SAF, volume original, trilhas, música legada, corte, confirmação de exclusão, pré-escuta e exportação M4A/MP4 AAC.
- **Controles compactos:** ações de origem Projeto inteiro/Clipe atual/Vídeo externo, seleção de galeria e arquivos para vídeo, formatos e salvar/salvar e usar. Rótulos de arquivo resumidos apenas para exibição, sem alterar títulos persistidos.
- **Fluxo real preservado:** ao escolher áudio, o app já o adiciona ao projeto; a tela não mostra botão fictício para aplicá-lo novamente. O seletor de áudio continua SAF, sem copiar URIs transitórias.
- **Compatibilidade:** `schemaVersion=4`, mídias, PiP, legendas, Vosk, captura de quadros e exportação inalterados. Testes Android/CI e aparência no aparelho pendentes.

## v0.1.73 (versionCode 74) · 31/10/2026

- **Velocidade da prévia:** botões − e + percorrem 14 valores entre 0,1× e 6×, com seleção direta ao tocar no valor e restauração para 1×. Apenas prévia; não altera a exportação nem o tempo do projeto.
- **Controles de quadro:** os comandos ±5 s e os quatro botões de ajuste fino foram substituídos por quadro anterior/próximo (busca por tempo aproximado). Eles pausam o player e utilizam FPS nominal do clipe quando disponível, com fallback estimado de 30 FPS.
- **Limitação:** Media3 não garante salto exato entre quadros nem desempenho em 0,1× ou 6× em qualquer aparelho; conferir em testes físicos e com vídeo de FPS variável.
- **Compatibilidade:** botão de câmera PNG, MediaStore, PiP, legendas, formatos de projeto `schemaVersion=4`, Vosk e parâmetros de exportação preservados.
- **Testes:** controles de velocidade e cálculo temporal em JVM, validador e análise sintática; build Android/CI pendente.

## v0.1.72 (versionCode 73) · 31/10/2026

- **Prévia com velocidades extras:** menu compacto em grade, agora de 0,25× até 5× (incluindo 2,5×, 3×, 4× e 5×). A velocidade altera apenas a reprodução, nunca o MP4.
- **Capturar quadro do vídeo:** ícone de câmera ao lado da velocidade extrai o quadro original na posição da timeline, respeitando cortes e limites entre clipes. Salva PNG em `Pictures/ALStudio` pela galeria do Android 10+.
- **Qualidade e privacidade:** extração local em IO, sem capturar botões da interface; o PNG representa o vídeo de origem, sem PiP, legenda ou transições sobrepostas. Salvar outro quadro não altera o projeto nem os arquivos de vídeo.
- **Falhas seguras:** erro explícito quando a URI perdeu permissão ou o quadro não é extraível; MediaStore apaga entradas parciais; bloqueio de toques repetidos durante a gravação. Em Android 8/9, pasta externa específica do aplicativo é usada.
- **Testes:** novos casos de instante original, cortes, fronteiras, nomes de arquivos e velocidades. Build Android/CI e captura real em aparelho ainda pendentes. `schemaVersion=4` preservado.

## v0.1.71 (versionCode 72) · 31/10/2026

- **Correção de status do Vosk:** a 0.1.70 deixava a última etapa `Descompactando e verificando o modelo...` visível mesmo depois de `installed=true`, devido à mensagem `stage` persistida na tela. Agora o estado transitório é limpo na conclusão e nunca exibido quando o modelo já está instalado.
- **Teste de regressão:** quatro casos JVM distinguem instalação reconhecida, operação em curso, falha e cancelamento. Orientação para testar a transcrição real após instalar.
- **Preservação:** nenhuma alteração no modelo Vosk, arquivos instalados, projetos (`schemaVersion=4`), editor ou exportador. Os três botões continuam na mesma linha quando o modelo não está instalado.
- **Pendente:** confirmação em APK Android e execução real do Vosk nativo; a detecção de arquivos não comprova transcrição funcional.

## v0.1.70 (versionCode 71) · 31/10/2026

- **Causa comprovada pelo diagnóstico, vídeo e ZIP real:** `vosk-model-small-pt-0.3.zip` contém `final.mdl`, `mfcc.conf` e grafos na raiz (layout Vosk legado). O instalador 0.1.69 exigia exclusivamente `am/final.mdl` + `conf/model.conf`, rejeitando o arquivo oficial em `extractAndInstall`.
- **Correção:** `VoskModelLayout` identifica modelos legados e modernos, exigindo modelo acústico, configuração MFCC e grafo não vazios. Os caminhos nativos são preservados, sem alterar estrutura original nem criar configuração artificial. Mesma validação para download interno, importação SAF e detecção de modelo instalado.
- **Interface:** três botões de instalação em uma única linha (Baixar, Navegador, Importar ZIP), com ícones e rótulos compactos. Cancelamento e progresso continuam separados.
- **Testes:** três novos casos de layout; inspeção do arquivo ZIP real enviado; validador estrutural atualizado. Sem build Android completo/teste do Vosk nativo em aparelho nesta entrega.
- **Compatibilidade:** `schemaVersion=4`, dados de projetos, PiP, exportação e reconhecimento offline mantidos.

## v0.1.69 (versionCode 70) · 31/10/2026

- **Vosk:** alternativa ao download interno: abrir o endereço oficial no navegador e importar o ZIP com seletor Android (SAF), sem extração manual.
- **Instalação:** regras de tamanho, verificação de arquivos essenciais, descompactação com bloqueio de caminhos inseguros, limpeza de arquivos temporários e exclusão mútua entre instalações.
- **Progresso:** bytes reais recebidos e percentual quando o servidor informa tamanho; indicador indeterminado quando não informa.
- **Erros:** diferenciar timeout, falha de DNS, HTTP inválido e ZIP incorreto, sem alegar que a falha original no aparelho foi reproduzida.
- **Preservação:** transcrição offline, `schemaVersion=4`, projetos, PiP e qualidade de exportação inalterados.
- **Validação:** parser Kotlin, regras isoladas de progresso e estrutura de projeto; download real, build Android e uso com Vosk dependem de testes no dispositivo/CI.

## v0.1.68 (versionCode 69) · 31/10/2026
- **Novidades na primeira abertura:** uma tela visual apresenta as atualizações e aparece automaticamente somente se houver mudanças ainda não vistas. A confirmação é armazenada localmente por assinatura do conteúdo das notas, não apenas por número de versão.
- **Informações sincronizadas:** `AppReleaseNotes` é a fonte única usada por `Sobre` e `Novidades`, incluindo as atualizações recentes. Removido o texto antigo da tela Sobre e corrigida a exibição do `versionCode`.
- **Acesso manual:** Configurações > Novidades e Sobre > Ver novidades permitem consultar a lista sem forçar nova abertura automática. Ao tocar em Continuar ou Voltar, a leitura é registrada.
- **Regressões:** testes verificam identidade das listas, reapresentação apenas após novidades reais, restauração da rota e retorno correto. `schemaVersion=4`, vídeos, projetos, exportação, PiP e Vosk preservados.
- **Pendente:** build Gradle/Android, teste no aparelho, rotação e conferência visual da tela nos temas claro e AMOLED.

## v0.1.67 (versionCode 68) · 31/10/2026

- Tela inicial: lixeira direta por projeto e ação de excluir todos com confirmação da quantidade completa; exclusão atômica e sem apagar vídeos originais/MP4s exportados.
- Criação de projeto pede nome antes de selecionar os vídeos; o nome persistido é usado como sugestão do MP4 (sanitização de nome inválido) e continua editável em Exportar.
- Galeria: a busca grande virou uma lupa opcional no cabeçalho; aba única Vídeos/Imagens não aparece quando o filtro já fixa esse tipo; filtros de pasta e SAF continuam acessíveis.
- Legendas automáticas: configuração/instalação Vosk transferida para Configurações > Reconhecimento de voz, com progresso numérico percentual, etapas de verificação/extração, cancelamento e mensagens de erro. Link oficial preservado, teste de download físico pendente.
- PiP: seletor de aplicação temporal aos clipes reais do projeto, projeto inteiro ou cursor ao final; vídeos PiP não são estendidos além da duração original sem suporte de loop. Dois campos compactos e uma única barra de intervalo substituem sliders duplicados.
- Testes e validador ampliados. `schemaVersion=4` preservado. Compilação Android e validação em dispositivo pendentes.

## v0.1.66 (versionCode 67) · 30/10/2026

- **Rascunhos seguros do Animar Imagens:** codec separado valida URIs e opções e distingue primeira execução, rascunho íntegro, backup recuperável e cadastro danificado.
- **Backup consistente:** antes de salvar, a última versão JSON válida permanece como backup; se ambas as cópias estiverem danificadas, a gravação é bloqueada até o usuário confirmar um reinício explícito. Não apaga imagens originais.
- **Permissões e fotos indisponíveis:** verificação de leitura local em `Dispatchers.IO` antes da exportação; referências sem acesso permanecem no rascunho, são comunicadas na tela e só são removidas por ação explícita.
- **Testes de regressão:** novos casos para formato anterior, JSON inválido, ordem, preservação do backup e acesso a fotos. Acessos persistentes do SAF continuam solicitados pelo seletor Android.
- `schemaVersion=4` preservado, sem mudanças no Media3, bitrate ou no catálogo de projetos. Build Android completo, testes JUnit Gradle e testes reais de permissão no aparelho ainda pendentes.

## v0.1.65 (versionCode 66) · 30/10/2026

- **Persistência e recuperação de projetos:** o cadastro de projetos agora distingue uma instalação nova de uma chave principal ausente/corrompida. A cópia de segurança é examinada antes de assumir que não há projetos.
- **Escrita protegida:** o backup recebe somente o último JSON previamente validado; IDs em branco ou duplicados não podem ser persistidos. Dados ilegíveis continuam bloqueando gravações destrutivas.
- **Aviso de armazenamento:** o aplicativo informa quando recuperou o backup ou quando ambas as cópias estão ilegíveis. Não apresenta um erro de leitura silenciosamente como se os projetos tivessem sido excluídos.
- **Falhas de salvamento:** a interface informa o erro e não executa automaticamente o comando de voltar para a tela inicial quando a gravação falha; a exclusão também informa erro sem esconder a falha do usuário.
- `schemaVersion=4` preservado. Nenhuma migração de projetos nem alteração nos motores de exportação. Compilação Android completa e testes físicos permanecem pendentes.

## v0.1.64 (versionCode 65) · 30/10/2026

### Refatoração de reprodução e timeline
- Introduzido `TimelinePlaybackCoordinator` com coordenadas globais e locais reutilizáveis.
- Centralizados os caminhos de seek do editor e da prévia, com avanço/retrocesso entre clipes.
- Arrasto do slider protegido contra a atualização periódica que causava saltos no cursor.
- `EditorPlaybackViewModel` retém apenas velocidade da prévia e ID do projeto; player permanece sob ciclo de vida da tela.
- `Player.Listener` notifica imediatamente play/pause; a posição recuperada é aplicada após preparar a fila de mídias.
- Novos testes JVM para bordas e restauração de estado.
- Build Android, CI integral e testes reais pendentes.

## v0.1.63 (versionCode 64) · 30/10/2026
- **Animar Imagens modularizado:** `ImageAnimationTaskViewModel` assume o motor Media3, progresso, cancelamento e confirmação do MP4; a interface só apresenta estados e opções.
- **Reaproveitamento:** mesmo `ExportTaskCoordinator` do exportador principal com tickets de tentativas, fases PREPARING/RENDERING/SAVING e progresso numérico somente quando o Transformer o informa.
- **Concorrência:** instância própria de `ImageAnimationEngine` para cada tentativa, para impedir que a limpeza de um preparo cancelado remova arquivos de outra tentativa. A limpeza durante decodificação é adiada até terminar a operação atual.
- **Rotação:** ViewModel mantém a exportação durante recriação da Activity e as opções visuais são salváveis com valores simples; não recupera trabalho após morte do processo.
- **Compatibilidade:** animação continua offline, PNG temporário sem perdas, H.264 720p/1080p, limite de 80 imagens, formato `schemaVersion=4`, integração com editor e cinco APKs por ABI preservados.
- **Pendente:** build Android Gradle/CI, testes de rotação, cancelamento, salvamento e qualidade MP4 em dispositivo físico. Testes unitários da máquina de estados não provam processamento real.

## v0.1.62 (versionCode 63) · 30/10/2026
- Extraiu estado e motor de exportação da composição para `ExportTaskViewModel` com `viewModelScope`.
- Criou `ExportTaskCoordinator` puro para andamento, sucesso, falha, cancelamento, identificação de tentativa, tempo e progresso.
- Ignora callbacks de tentativas antigas e bloqueia cancelamento após iniciar cópia para a galeria.
- Tornou a cópia `GalleryVideoSaver` indivisível em relação ao cancelamento; limpeza e notificação do resultado no dispatcher principal.
- Testes Kotlin/JVM para fases, cancelamento, progresso não inventado, falhas e callbacks atrasados.
- Preserva schema 4, H.264/AAC, bitrates e demais funções. Compilação Android, lint e testes reais de exportação pendentes.

## v0.1.61 (versionCode 62) · 30/10/2026
- **Refatoração incremental de arquitetura:** `EditorProjectViewModel` passa a manter a lista de projetos, o projeto ativo e a ID de sessão durante a recriação da interface. A `MainActivity` apenas consome snapshots e encaminha comandos.
- **Restauração limitada e segura:** `SavedStateHandle` recebe somente o ID do projeto. Ao recriar o ViewModel após perda do processo, a versão atual do projeto é carregada novamente de `ProjectStore`. Não serializa JSON, mídia, bitmaps ou jobs no Bundle.
- **Operações testáveis:** `ProjectSessionCoordinator` encapsula carregar, salvar, abrir, excluir e anexar clipes. Snapshots são publicados apenas depois que o repositório conclui a operação. Projeto excluído/inexistente volta a ID vazia, sem criar dados fictícios.
- **Compatibilidade:** `schemaVersion=4`, regras PiP, legendas, importação cancelável, qualidade H.264/AAC da 0.1.56 e cinco APKs por ABI preservados.
- **Validação:** testes isolados do coordenador e análise estática/sintática; build Android completo, lint Gradle e testes em aparelho ainda exigem CI. Não afirmar retomada de importação/exportação após morte de processo.

## v0.1.60 (versionCode 61) · 30/10/2026
- **Refatoração do ciclo de vida das importações:** novo `MediaTaskCoordinator`, independente de Activity/Context, que coordena vídeos, áudio e PiP usando o escopo Compose existente. Encerramento da composição cancela a leitura pendente; não é um serviço em segundo plano nem um ViewModel persistente.
- **Cancelar importação:** diálogo da leitura de metadados oferece cancelamento, liberando a interface imediatamente. As leituras no Android continuam cooperativas: operações bloqueantes do sistema podem terminar posteriormente, mas seu resultado cancelado não deve ser aplicado.
- **Troca de destino segura:** ao mudar projeto, tela ou ferramenta, a tarefa antiga é cancelada. Tickets únicos impedem que um `finally` de tarefa cancelada libere outra importação iniciada em seguida, inclusive da mesma categoria.
- **Tratamento de falhas:** cancelamentos não são reportados como erros; falhas reais mantêm diagnóstico e mensagem genérica. As escritas do projeto continuam no dispatcher principal após a leitura de metadados em IO.
- **Compatibilidade:** schemaVersion 4, projetos, Media3 e qualidade solicitada de exportação (720p/8 Mb/s; 1080p/18 Mb/s) inalterados.
- **Verificações:** cinco testes Kotlin/JVM isolados da camada de tarefas passaram, incluindo cancelamento, reentrada e erro real. Testes Gradle/Android completos e validação em aparelho ainda pendentes.

## v0.1.59 (versionCode 60) · 30/10/2026
- **Refatoração de tarefas de mídia:** `MediaImportTasks.kt` concentra as consultas a metadados de vídeo, áudio e PiP em `Dispatchers.IO`; evita que os seletores SAF bloqueiem a thread principal com leitura de duração e nomes.
- **Concorrência e destino:** `MediaTaskGate` permite apenas uma importação ativa; `MediaTaskOrigin` rejeita resultados quando projeto, tela ou ferramenta já mudaram. Áudio e PiP conferem ainda o projeto em memória antes de salvar.
- **Importação inválida:** o PiP não recebe duração fictícia quando os metadados não puderem ser verificados, e não é inserido quando a posição não tem espaço restante no vídeo.
- **Interface mais enxuta:** removidos imports obsoletos de `MainActivity.kt`; o estado de importação apresenta diálogo único e continua restrito ao escopo de corrotinas do Compose.
- **Compatibilidade:** sem mudanças em `schemaVersion=4`, projetos, formatos de mídia, permissões, exportadores ou opções de 720p/1080p e bitrate da v0.1.56.
- **Validação:** testes unitários novos para exclusão mútua e rejeição de resultados tardios, compilação Kotlin/JVM isolada incluindo o adaptador com corrotinas, validação estrutural e integridade do ZIP. Gradle/Android completo, regressão de UI e qualidade real do MP4 continuam pendentes.

## v0.1.58 (versionCode 59) · 30/10/2026
- **Correção do workflow 51:** adicionados em `MainActivity.kt` os imports `kotlinx.coroutines.launch` e `kotlinx.coroutines.CancellationException`, ausentes na importação de vídeos assíncrona da v0.1.57.
- **Compilação:** resolve as referências não encontradas que bloquearam `:app:compileDebugKotlin` e `:app:compileReleaseKotlin`. O erro de uso de `withContext` fora da coroutine era consequência da referência `launch` não resolvida.
- **Prevenção de regressão:** `tools/validate_source.py` verifica a presença única desses imports, `Dispatchers.IO`, `withContext` e a propagação de `CancellationException`.
- **Compatibilidade:** mantidos `schemaVersion=4`, bitrates/qualidade da v0.1.56, importação assíncrona e os controles atuais de projeto, sem mudar interfaces ou exigir novas permissões.
- **Validação:** inspeção dos logs do workflow 51, validação estrutural, sintaxe Kotlin e compilação isolada de API de corrotinas; Gradle/Android completo e testes em aparelho permanecem a confirmar.

## v0.1.57 (versionCode 58) · 30/10/2026
- **Correção do workflow 50:** teste `EditorWorkspaceStateTest.deletedSelectionsAreRevalidatedAgainstPersistedProject` corrigido: dois clipes possuem uma junção de índice **0**, não 1. Testes adicionais cobrem zero, um, dois e três clipes e revalidação após exclusão.
- **Transições robustas:** `TransitionBoundaryPolicy` centraliza o limite de junções; a prévia usa índice validado mesmo quando o projeto muda mantendo o ID. O editor atualiza a seleção na alteração do projeto, não apenas do identificador.
- **Importação responsiva:** metadados de vídeos importados são consultados em `Dispatchers.IO`; a interface mostra progresso indeterminado, impede duas importações concorrentes e descarta resultado atrasado se o projeto ativo mudou.
- **Mídia inválida:** novas importações usam duração verificada (0 quando indisponível), evitando criar clipes fictícios de 1 segundo. Fallback legado de outros fluxos permanece por compatibilidade.
- **Compatibilidade:** `schemaVersion=4` preservado, qualidade de exportação da 0.1.56 mantida, versionName/versionCode, documentação e workflow sincronizados.
- **Validação:** parser Kotlin, verificação estrutural e execução de testes JVM isolados; Gradle/Android completo e reprodução/exportação reais dependem de CI/aparelho.

## v0.1.56 (versionCode 57) · 30/10/2026
- Exportação de projetos: H.264 com bitrate solicitado de 8 Mb/s (720p) ou 18 Mb/s (1080p), AAC 192 kb/s e fallback do codec mantido.
- Qualidade padrão de novos usuários: 1080p; configurações existentes do usuário são preservadas.
- Animação de imagens: PNG temporário sem perdas (antes JPEG 94), mesmo bitrate de H.264, checagem estimada de espaço para MP4 temporário, cópia MediaStore e imagens preparadas.
- Interface de exportação informa bitrate solicitado e espaço estimado (não garantidos); registro técnico inclui bitrate real reportado pelo Media3.
- Resolução de origem não é recuperada por upscale. Pendente: compilação Android, teste no aparelho e comparação visual objetiva com MP4 da 0.1.55.

## v0.1.55 (versionCode 56) · 30/10/2026
- **Operações de projeto reutilizáveis:** `ProjectController` e `ProjectRepository` separam carregar, abrir por ID, salvar, criar/estender e excluir do código de interface. Atualização do estado acontece somente depois de `save/delete` no armazenamento; o backup e o JSON `schemaVersion=4` continuam em `ProjectStore`.
- **PiP desacoplado:** `OverlayOperations` concentra inserção sequencial, limite de quatro camadas, substituição por ID, cálculo de colisões, autorização explícita para sobrepor e remoção/seleção seguinte. A Activity mantém avisos, confirmação e chamadas de gravação.
- **Importações compartilhadas:** `MediaImportController` unifica consultas locais de metadados e pedidos de permissão SAF. `MediaImportRules` trata seleção única de imagens (máximo 80), clipes válidos e faixa de áudio dentro do projeto; entrada pela galeria e documentos utiliza o mesmo fluxo.
- **Testes e limites:** adicionados testes JUnit de projetos, PiP e importação, validação estrutural e compilação Kotlin/JVM isolada de regras. Não houve build Gradle/Android nem teste de exportação ou interface em aparelho.
- Documentação: `docs/ARQUITETURA_REFATORACAO_0.1.55.md` e `docs/VALIDATION_0.1.55.md`.

## v0.1.54 (versionCode 55) · 30/10/2026
- **Continuação da refatoração:** `EditorWorkspaceState` agora utiliza `rememberSaveable` e salva uma representação compacta (rota, seleções e posição), sem incluir JSON, vídeos ou fotos no `SavedStateRegistry`.
- **Projeto por ID:** o projeto ativo é localizado novamente no `ProjectStore` após recriação da Activity; IDs removidos e posições fora da duração são normalizados, sem alterar a estrutura `schemaVersion=4`.
- **Navegação reutilizável:** `EditorNavigation` concentra rotas, ação Voltar e tratamento de restauração sem projeto. O retorno entre ferramentas mantém as mesmas regras da versão anterior.
- **Fluxos de seleção:** origem/ação da galeria, destino de animação, URIs selecionadas de imagens (máximo 80) e vídeo para extração são salvos quando o Android fornece estado de instância.
- **Testes:** novos testes JUnit para snapshot, restauração sem projeto, seleções inválidas e navegação. Testes Gradle/Android e rotação física ainda pendentes; exportação e transcrição em andamento não são retomadas automaticamente.
- Documentação: `docs/ARQUITETURA_REFATORACAO_0.1.54.md` e `docs/VALIDATION_0.1.54.md`.

## v0.1.53 (versionCode 54) · 30/10/2026
- **Refatoração de base:** `MainActivity.kt` reduzida à inicialização/coordenação. Telas do editor, cortes, áudio, PiP, transições, legendas, exportação, marca d'água e timeline extraídas para arquivos Kotlin dedicados, sem mudar os fluxos visuais.
- **Estado compartilhado:** `EditorWorkspaceState` concentra navegação e seleções transitórias de clipes, PiPs, áudio, legendas e posição. Rascunhos e projetos continuam em seus armazenamentos próprios; não foi adicionada restauração automática de processo.
- **Exportação reutilizável:** `GalleryVideoSaver` publica MP4s de ambos os motores no MediaStore e só devolve a URI após concluir a cópia; elimina implementação duplicada e remove o item parcial ao falhar.
- **Segurança dos projetos:** `ProjectCollectionCodec` e `ProjectStore` preservam cópia anterior válida e bloqueiam `save/delete` se o cadastro e a cópia estiverem ilegíveis, evitando substituir dados por lista vazia. JSON de projetos continua `schemaVersion=4`.
- **Verificações:** validador estrutural atualizado e testes unitários acrescentados para codec/recuperação; sintaxe Kotlin inspecionada. Build Android/Gradle, testes unitários completos e verificação de MP4 em aparelho permanecem pendentes.
- Veja `docs/ARQUITETURA_REFATORACAO_0.1.53.md` e `docs/VALIDATION_0.1.53.md`.

## v0.1.52 (versionCode 53) · 30/10/2026
- **Animar Imagens:** controles padronizados e compactos; botão Salvar edição no cabeçalho para persistir fotos e configurações como rascunho local.
- Ao voltar, alterações não salvas geram confirmação; importações e reordenação preservadas. Voltar não permanece desativado após finalização.
- Tela de vídeo salvo reutilizada do editor principal, com Abrir, Compartilhar, Editar com áudio/legendas/PiP e Fechar; MP4 gerado continua sendo adicionado como clipe editável normal.
- Nova regra testável de alterações de rascunho e validação estrutural ampliada. Sem migração dos projetos existentes, sem dependências adicionais e sem envio de mídia à nuvem.
- Build Android e testes físicos ainda pendentes.

## v0.1.51 (versionCode 52) · 30/10/2026
- Animar Imagens: corrigido o NPE do `LinearProgressIndicator` removendo `progress!!` e usando percentual imutável limitado a 0–100%, barra indeterminada quando ausente.
- Prévia com área compacta de 238 dp e proporção preservada, cartões menores, nomes curtos e controles **Ajustes/Animar** lado a lado.
- Alça de arrastar reposiciona a foto durante o gesto e permite rolagem nas bordas, mantendo botões subir/descer/remover e ordem da galeria.
- Identidade ALStudio no progresso, mantendo Media3 apenas no código e nos diagnósticos.
- Novo teste unitário do progresso; compilação Android, exportação MP4 e testes de gesto no aparelho ainda pendentes.

## v0.1.50 (versionCode 51) · 30/10/2026
- **Animar Imagens offline** no menu inicial e nas ferramentas do editor: seleção múltipla na galeria, reordenação por arrasto e setas, movimentos de câmera automáticos, prévia e exportação MP4 H.264 com Media3.
- Ajustes opcionais de intensidade, duração (3/5/8s), formato (9:16/16:9/1:1), 720p/1080p e transições (corte/preto/branco/auto). Padrões: 5s, 9:16, 720p, 30 FPS.
- Salvamento no MediaStore, cancelamento, progresso quando disponível, posterior inclusão na timeline com áudio e efeitos; sem rede ou novo modelo.
- Segurança: cópias temporárias, fotos originais preservadas, sem alegação de animação corporal por IA ou paralaxe 2.5D. Veja `docs/ANIMAR_IMAGENS.md`.
- Compatibilidade: projetos antigos e schemaVersion 4 preservados. Compilação e testes de exportação no Android pendentes.

## v0.1.49 (versionCode 50) · 27/10/2026
- **Legendas automáticas offline (Vosk)**: nova tela acessível em Legendas → Auto; tutorial integrado, download opcional do modelo pequeno de português (~31 MB) no site oficial, decodificação de áudio dos vídeos, respeito a cortes e tempo de projeto, prévia/revisão individual antes de aplicar. Limite inicial de 10 minutos por operação; sem upload de áudio. Modelo extraído com proteção contra caminhos inválidos e limite de tamanho. A qualidade do reconhecimento depende da fala e do ruído; compilação e teste em Android ainda pendentes.
- **Transições de movimento**: Zoom cinematográfico, Recuo suave e Deslocamento lateral são efeitos de transformação por quadro Media3, acompanhados de prévia ilustrada. Não são crossfade nem dissolvência real entre clipes.
- **Projetos**: miniatura do primeiro quadro por projeto (com fallback) e confirmação explícita antes de excluir; vídeos originais não são apagados.
- Compatibilidade: schemaVersion 4 preservado; versionCode 50 e release dos cinco APKs pelo workflow. Não declarar APK/ASR testado até build real e teste em aparelho.

## v0.1.48 (versionCode 49) · 27/10/2026
- **Marca d'água em texto:** novo cartão no carrossel inferior do editor, com tela de edição própria, prévia do vídeo, texto até 80 caracteres, três cores, tamanho 12–36 e opacidade de 10% a 100%.
- Nove posições no quadro, usando coordenadas normalizadas do vídeo. **Aplicar** salva no projeto e volta ao editor; **Remover** apaga só a marca, sem tocar no texto das legendas ou nos arquivos originais.
- A marca ocupa a duração inteira do projeto, em camada separada das legendas SRT/animadas. A prévia do editor, a prévia de exportação e o Media3 Transformer receberam a mesma camada; projetos antigos sem `textWatermark` continuam válidos no schemaVersion 4.
- **Legendas automáticas:** estudadas as alternativas offline (whisper.cpp, Vosk) e online, mas transcrição automática ainda não foi implementada nesta versão. Exige decodificação de áudio, marcação temporal, escolha do modelo, revisão e controle de desempenho.
- Testes Kotlin isolados e validação estrutural incluídos. Compilação Android completa e conferência de MP4 em aparelho permanecem pendentes.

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

## v0.1.45 (versionCode 46) · 27/10/2026
- Exportação em tela cheia ao iniciar “Salvar vídeo”, com etapa Preparando/Processando/Salvando, nome do MP4, qualidade e cronômetro.
- Percentual vem de `Transformer.getProgress` somente quando disponível; indicador indeterminado nos demais estados. Sem ETA fictícia.
- Confirmação de cancelamento antes de descartar o MP4 parcial; o projeto e as mídias originais são preservados. Ao copiar para a galeria, o cancelamento é bloqueado para não interromper a gravação.
- Mantida a confirmação em tela cheia **Vídeo salvo!** somente após finalizar o MediaStore. Exportação não foi validada fisicamente neste ambiente.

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
- Exportação de legendas: `TimedSubtitleOverlay` respeita largura máxima de 90% do quadro, com quebras de linha automáticas e tamanho em proporção à largura real do vídeo, em vez de bitmap horizontal ilimitado. Preserve tamanho, posição, efeitos e tempos originais do projeto.
- `TextOverlay.getBitmap` substituído por StaticLayout com largura controlada e cache por quadro; legenda sem texto continua transparente, protegida contra imagem 0×0.
- Sucesso de exportação em tela cheia, somente após salvar no MediaStore, com Abrir, Compartilhar, Voltar ao editor e Fechar; falhas continuam detalhadas na tela de exportação.
- Não foi possível realizar exportação MP4 em aparelho neste ambiente; confirmar fidelidade da prévia e os efeitos no vídeo físico, vertical e horizontal.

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
- Corrigida configuração de duração de itens Media3 Transformer: não informar a duração *recortada* como se fosse a duração original da fonte em vídeos, PiPs e áudios. A biblioteca lê a duração intrínseca das mídias.
- Exportação: valida leitura das URIs locais e limites dos cortes antes do processamento, verificando espaço mínimo temporário; em caso de falha apresenta orientação mais específica, código Media3 e detalhe da causa quando disponível (também Logcat).
- Prévia Exportar: exibe legendas existentes com animações e estilo, camadas PiP e fades; anteriormente reproduzia somente o vídeo bruto, confundindo o usuário.
- A prévia ainda não garante fidelidade de áudio/mixagem; conferir o MP4 real depois do build e os códigos retornados no aparelho. "Asset loader error" sem código/causa não basta para diagnóstico definitivo.
- Mantidos projetos e esquema JSON 4, sem alterar arquivos originais. Compilação Gradle, exportação real no aparelho e conferência de legendas/PiPs pendentes.

## v0.1.38 (versionCode 39) · 21/10/2026
- Legendas: novo botão compacto **Salvar** na mesma faixa de **Nova** e **SRT**. Salva projeto editável e retorna à Home, não exporta MP4.
- Pop-up: efeitos de revelação lado a lado em carrossel circular horizontal (itens virtualizados), sem coluna longa; o efeito ativo mantém seleção.
- Áudio: seção **Mixagem** inicialmente recolhida para evitar controles de volume de todos os vídeos; cada faixa adicional exibe título, volume e edição em uma linha e abre o slider só quando solicitado.
- Exclusão de faixa de áudio agora pede confirmação e preserva o arquivo de origem; ao excluir uma faixa em edição o rascunho é fechado.
- Mantidos formato, volume e recorte reais já existentes; `schemaVersion=4` permanece. Validar UI, build Gradle, prévia e MP4 em aparelho.

## v0.1.37 (versionCode 38) · 21/10/2026
- Tela Legendas: editor em diálogo compacto com prévia ilustrativa de estilo, texto, início/fim lado a lado, botão Estilo, Animação, Excluir e Salvar.
- Rascunho local: alterações no pop-up apenas são persistidas ao tocar em Salvar. Cancelar descarta as mudanças do diálogo.
- Novas legendas manuais e de SRT usam tamanho inicial de 12 sp; projeto legado sem atributo continua sendo lido com 22 sp para preservar aparência histórica.
- Aplicar a todas permite escolher aparência, posição e animação de forma independente, com confirmação antes da gravação; não altera textos, horários nem IDs.
- Animações offline: letra por letra, frase por frase, destaque progressivo de palavras, pop/zoom, fade e deslizar, com tempo compartilhado entre prévia Compose e exportação Media3. A sincronização é temporal aproximada dentro de cada legenda, não acompanha a fala automaticamente.
- Preserva schemaVersion 4; as novas propriedades opcionais de animação usam defaults compatíveis. Build Android, testes em dispositivo e fidelidade exata prévia/MP4 ainda pendentes.

## v0.1.36 (versionCode 37) · 20/10/2026
- Correção de compilação do workflow "Gerar APK ALStudio 31": `searchQuery` era acessada no callback de importação SRT antes de ser declarada em `SubtitleScreen`; a declaração do estado foi movida para antes do importador.
- Adicionada verificação estrutural específica para evitar regressão de escopo/ordem no importador SRT. Preservados busca, legendas, prévia adaptativa, exportação e `schemaVersion=4`.
- Logs confirmaram falha em `:app:compileDebugKotlin` e `:app:compileReleaseKotlin` na linha 2926, após a validação estrutural aprovada. Novo build Android, testes e APKs pendentes de execução no GitHub Actions.

## v0.1.35 (versionCode 36) · 20/10/2026
- Prévia Media3 com dimensões proporcionais ao vídeo em Legendas, Cortar e unir, PiP e Exportar. A altura usa limite compatível com a tela, sem barras pretas externas artificiais ou esticar o arquivo.
- Editor principal, PiP e Exportar acompanham a mudança de proporção entre clipes durante a reprodução.
- Legendas: quebra de palavra mitigada medindo a maior palavra e ajustando fonte apenas na prévia; largura e posição do bloco respeitam os limites do quadro real.
- Conteúdo e estilo persistido da legenda não se alteram; schemaVersion 4, comportamento do exportador, SRT e mídia originais preservados.
- Adicionado `AdaptiveVideoLayout.kt` e testes de dimensões/aspect ratio em `AdaptiveVideoLayoutTest.kt`. Compilação Android e verificação de fidelidade no MP4 ainda pendentes.

## v0.1.34 (versionCode 35) · 20/10/2026
- Legendas: busca rápida de texto independente de maiúsculas e acentos, contagem do resultado e indicação clara de busca sem correspondências. A numeração permanece a da lista completa.
- Prévia fixa ganhou botões de navegação para legenda anterior / seguinte, na ordem temporal, com posição do vídeo sincronizada e sem salto circular involuntário.
- Excluir legenda requer confirmação; Cancelar mantém legenda, texto e horários. Após excluir, a seleção avança para um item existente.
- Nova legenda respeita duração do vídeo mesmo no último milissegundo; caso vídeo esteja vazio, o botão de criação é desabilitado.
- Importador SRT rejeita arquivos acima de 250 mil caracteres, evitando importação silenciosamente incompleta.
- Adicionados helper puro `SubtitleListNavigation.kt`, testes JUnit, checks estruturais e documentação. `schemaVersion=4` mantido; compilação Android e testes físicos pendentes.

## v0.1.33 (versionCode 34) · 20/10/2026
- Legendas: prévia do vídeo fixa no topo, com reprodução Media3 restrita ao trecho selecionado e posicionamento por arrasto no próprio quadro.
- Timeline única, horizontal e virtualizada por blocos de 10 segundos. Indicadores utilizam intervalos absolutos, inclusive quando legendas se sobrepõem.
- Lista compacta LazyColumn: só uma legenda expande por vez, com texto, tempos numéricos e ajuste de alças; estilos e posição avançada recolhidos inicialmente.
- Importar SRT, prévia/exportação, IDs e schema 4 continuam compatíveis. Acrescentados testes de janelas temporais.
- Verificações locais de sintaxe/estrutura e lógica; build Android, lint e testes visuais em aparelho pendentes.

## v0.1.32 (versionCode 33) · 20/10/2026
- Cortar e unir: faixa horizontal de trechos com uma miniatura carregada sob demanda por clipe, parte numerada, horários e borda azul na seleção. Toque no cartão para selecionar e rolagem automática até a parte ativa.
- Dividir agora seleciona automaticamente a parte à direita, posicionando o cursor na divisão em milissegundos da fonte. O ponto e ID do trecho ficam gravados nos dados opcionais do projeto, restaurados ao reabrir, sem mudar `schemaVersion=4`.
- Excluir escolhe o trecho vizinho; Desfazer restaura também os dados do último corte; ao dividir, as transições já presentes na fronteira original são preservadas na nova fronteira externa.
- Testes JUnit `TrimTimelineEditTest` para sequência de cortes, seleção, exclusão, transições, JSON legado e pontos inválidos. Compilação Android e inspeção visual em celular continuam pendentes.
- Gradle, workflow, script de cinco APKs, verificador estrutural e tela Sobre sincronizados em 0.1.32 / 33.

## v0.1.31 (versionCode 32) · 20/10/2026
- Ação “Salvar e voltar à Home” retirada de acima das trilhas e convertida em cartão **Salvar** no carrossel de ferramentas do editor.
- Barra inferior com rolagem horizontal cíclica, acessível à esquerda e à direita. Cartões de Cortar, Unir, PiP, Áudio, Transição e Legendas preservados.
- Em Cortar e unir, **Salvar** aparece após Excluir na faixa horizontal rolável, persistindo o corte pendente quando válido e retornando ao início. Erros de intervalo não fazem perder a edição.
- `TrimSaveLogic` criada para tornar a aplicação do corte testável; adicionado `TrimSaveLogicTest` com cenários válidos, inválidos e inalterados.
- `versionName=0.1.31` e `versionCode=32` alinhados ao workflow, script de empacotamento, Sobre e verificador estrutural.
- Sem exportação automática. Gradle/Android CI e validação real de interface ainda pendentes.

## v0.1.30 (versionCode 31) · 19/10/2026
- Corrigido erro real de compilação do workflow 26: `Unresolved reference 'PathJoin'` em `MainActivity.kt:53/2594`. Import e chamada substituídos por `androidx.compose.ui.graphics.StrokeJoin` / `StrokeJoin.Round`.
- Mantidos os efeitos de contorno existentes e todas as funcionalidades da v0.1.29, sem alterar o esquema do projeto.
- Gradle, workflow, script dos cinco APKs, Sobre, verificações estruturais e documentação sincronizados com v0.1.30/versionCode 31.
- Validações locais não substituem `:app:testDebugUnitTest`, `:app:lintDebug` e `:app:assembleRelease`, ainda pendentes em CI.

## v0.1.29 (versionCode 30) · 19/10/2026
- Editor de legendas: sombra de deslocamento diagonal ajustável de 0–6 dp, com opção preta/branca. 0 desativa a sombra.
- Espaçamento adicional entre linhas de 100–160% e alinhamento de parágrafos à esquerda, centralizado ou à direita, preservando projetos antigos.
- Prévia Compose e exportador Media3 atualizados com renderização de sombra por `LineBackgroundSpan`, espaçamento por `LineHeightSpan` e alinhamento por `AlignmentSpan`.
- Persistência JSON por legenda, normalização conservadora de campos e cópia de aparência para todas sem alterar conteúdo, IDs, horários ou coordenadas.
- Testes unitários `SubtitlePresentationTest` incluídos. Build Android completo e comparação visual com MP4 continuam pendentes.

## v0.1.28 (versionCode 29) · 19/10/2026
- Editor de legendas: fonte Moderna, Serifada ou Monoespaçada e contorno ajustável (0–4 dp), preto ou branco.
- Prévia Compose atualizada com traço por baixo do preenchimento e renderização Media3 estendida com `TypefaceSpan` e `LineBackgroundSpan` para contorno por linha.
- Persistência individual em `SubtitleCue`, leitura tolerante a projetos legados e cópia de aparência para todas as legendas sem modificar intervalos e conteúdo.
- Novo `SubtitleTypographyTest`; testes Kotlin/Gradle e comparação visual com MP4 no aparelho ainda pendentes.

## v0.1.27 (versionCode 28) · 19/10/2026
- Adicionados cinco estilos de legenda: Clássico, Destaque, Ciano, Limpo e Etiqueta. A escolha altera apenas a aparência da legenda selecionada.
- Seletor de fundo (sem fundo, suave, escuro ou claro) e controle de negrito, com atualização imediata das prévias no editor e sobre o quadro do vídeo.
- Exportação Media3 usa a cor de fundo individual e a opção de negrito via `SpannableString`/`TextOverlay`, sem alterar tempos, IDs, X/Y ou o arquivo original.
- Botão de copiar aparência para todas as legendas, com confirmação e preservação de texto, posição e intervalos.
- Modelo `SubtitleCue` inclui `backgroundColor` e `bold` opcionais na leitura de JSON, mantendo o fundo escuro e o negrito de projetos anteriores. Schema continua v4.
- Novo `SubtitleStylesTest` com verificações de presets, cópia e leitura JSON legada. Build e renderização real no Android pendentes.

## v0.1.26 (versionCode 27) · 19/10/2026
- Tela principal: blocos individuais na pista de legendas abrem diretamente a legenda selecionada por ID.
- Tela Legendas: faixa individual por texto, inclusive com sobreposição temporal; alça esquerda ajusta início, centro desloca mantendo duração e alça direita ajusta fim.
- Rascunho visual durante o arrasto e persistência apenas ao soltar, preservando texto, X/Y, estilo e JSON legado.
- Limites de projeto e proteção de duração mínima de 100 ms para gestos em trechos normais, respeitando legendas SRT antigas menores que isso.
- Adicionados `SubtitleTimelineEdit` e testes unitários de início, fim, deslocamento, overflow e trechos curtos. Build Android e testes físicos pendentes.

## v0.1.25 (versionCode 26) · 19/10/2026
- Melhorada a precisão de navegação no editor com passos de 100 ms e 1 s, limitados ao intervalo do projeto.
- Legendas posicionadas proporcionalmente ao tamanho do vídeo, sem deslocamentos fixos em dp. Prévia usa a âncora inferior central do exportador.
- Nova miniatura da legenda com arrasto e setas para ajustes de posição de 1%; aplica a posição ao concluir o gesto e mantém sliders existentes.
- Seleção de quadro do clipe correspondente ao tempo da legenda, sem alterar mídia original nem a estrutura JSON.
- Incluídos testes `TimelinePrecisionTest`; compilação Android e fidelidade da exportação ainda pendentes.

## v0.1.24 (versionCode 25) · 19/10/2026
- Timeline principal de áudio agora permite arrastar horizontalmente as faixas extras para alterar o início no projeto, persistindo só ao concluir o gesto.
- Toque em uma faixa seleciona e abre o editor de áudio diretamente nela.
- Editor de áudio com alças de recorte visual: esquerda (ajusta origem e tempo de entrada), centro (move), direita (ajusta fim do arquivo). Prévia dos valores até Salvar corte, preservando Cancelar.
- Lógica `AudioTimelineEdit` com testes Kotlin de limites do arquivo/projeto, duração mínima e conversão pixels/tempo.
- Compatibilidade JSON preservada; áudio legado e exportação não foram modificados nesta versão.
- Verificações locais não substituem Gradle/Android e testes em aparelho.

## v0.1.23 (versionCode 24) · 19/10/2026

- Faixas adicionais com entrada e saída no áudio de origem, posição na timeline, controles numéricos/deslizantes e pré-escuta separada.
- Exportação Media3 e prévia do editor respeitam `sourceStartMs`; projetos antigos permanecem compatíveis com origem em 0 ms.
- Limites de corte conservadores (mínimo de 250 ms) e testes de lógica/serialização adicionados.
- ZIP/validação estrutural: a compilação Android e teste físico desta versão continuam pendentes.

## v0.1.22 (versionCode 23) — 19/10/2026

- Pré-escuta de áudio para clipes individuais e vídeos externos, com reprodução, pausa, reinício e limite de recorte.
- Reprodução temporária isolada da timeline e liberação do player ao sair da tela.
- Pré-escuta de projeto inteiro ainda não implementada. Build Android e testes em aparelho pendentes.

## v0.1.22 (versionCode 23) — 19/10/2026

- Prévia animada de transições usando quadros reais extraídos dos clipes adjacentes, com Fade preto, Fade branco e Corte direto.
- Extração de quadros em IO, sem decodificação contínua ou áudio. A prévia não substitui reprodução/renderização integral.
- Mantidas as cinco variantes de APK e a exportação Media3 existente.
- Build Android e testes em aparelho pendentes.

Correção v0.1.22: o workflow 19 compilou Kotlin Debug/Release, executou testes e lint com sucesso, mas falhou no empacotamento porque tools/package_apks.py ainda esperava 0.1.17/versionCode 17. Constantes sincronizadas para 0.1.22/versionCode 23. Compilação e publicação da nova versão pendentes.

## 0.1.22 (versionCode 23) — 19/10/2026
- Corrigida compilação Kotlin do build 18: chamada de `TimelineRow` para a faixa PiP vazia agora passa explicitamente `onClip`.
- Nenhuma alteração na lógica de exportação ou transições.

Implementação incremental: indicadores de transição clicáveis na timeline, seleção por cartões e botão salvar e voltar à Home. Prévia real de transições ainda pendente.

## 0.1.18 (versionCode 19) — 19/10/2026
- Extração de vídeo externo via SAF e recorte por início/fim.
- Posição X/Y de legendas persistida no projeto e aplicada à exportação.
- Implementação parcial: prévia de transições, indicadores na timeline e menu de ações ainda pendentes.

## 0.1.16 (versionCode 17) — 19/10/2026
- Correção do Lint do build 16: configuração instável do `PlayerView` isolada em função com opt-in AndroidX explícito; removidas chamadas Media3 instáveis de lambdas Compose.
- Configuração de build ABI splits `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` e universal, sem criar variantes Debug para distribuição.
- Correção de distribuição duplicada: o workflow não escuta mais tags criadas na publicação nem publica o mesmo APK como Actions Artifact. Uma Release com cinco APKs nomeados.
- Validação automatizada de cinco saídas Release, metadados de ABI, assinatura, pacote, targetSdk, versionName e versionCode. Atualizados docs e tela Sobre.
- APK/Android Lint ainda dependem de execução no GitHub Actions; testes físicos por arquitetura pendentes.

## 0.1.15 (versionCode 16) — 19/10/2026

- Corrigido build 15: `ModalBottomSheet` e `rememberModalBottomSheetState` exigem `@kotlin.OptIn(ExperimentalMaterial3Api::class)` nos componentes da edição principal e PiP.
- Captura explícita de `maxWidth` no `BoxWithConstraints` de `TimelineRow` para evitar erro Kotlin causado pelo `Row` aninhado.
- Metadados, CI e documentação sincronizados. Nenhuma funcionalidade de edição removida.
- Compilação Android completa permanece pendente.

## 0.1.14 (versionCode 15) — 19/10/2026
- Alinhamento unificado das faixas da timeline (rótulo de 60 dp, margem de 12 dp); blocos retangulares.
- Toque em clipe abre Bottom Sheet compacto: cortar, duplicar, mover, excluir com confirmação e volume individual; prévia passa a seguir volume individual.
- Legendas manuais e importação SRT: campo de texto, horários, cor, tamanho e posição; faixa própria e efeito temporal no exportador.
- Transições independentes por par adjacente: corte direto, fade preto, fade branco (0,25 a 1 s); sem falsa dissolvência ou alteração de duração.
- Áudio: faixas independentes, ajuste de volume e remoção, prévia; extração de áudio do projeto ou clipe em M4A ou MP4 contendo AAC, salvando no SAF, opção salvar e acrescentar à timeline.
- Projeto JSON schemaVersion 4 com migração de campos anteriores e testes de SRT, duração e fades.
- Validações locais de sintaxe e cálculos; build Android, exportação múltipla, mixagem, efeitos GPU e aparelho ainda pendentes.

## 0.1.13 (versionCode 14) — 18/10/2026
- Reprodução em loop automático até pausar: REPEAT_MODE_ONE no clipe de Cortar e unir e REPEAT_MODE_ALL na playlist do editor principal.
- Seletor compacto de velocidade em ambas as telas (0,25× a 2×), alterando somente a prévia; vídeo exportado preserva velocidade original.
- PiPs na prévia do editor recebem a mesma velocidade do vídeo principal, para limitar defasagem durante reprodução acelerada ou lenta.
- Mini tutorial de cinco orientações abaixo dos controles Cortar e unir, incluindo o uso das ferramentas e a diferença entre prévia e exportação.
- Testes novos do catálogo de velocidades, documentação e workflow atualizados. Build Android e teste físico pendentes.

## 0.1.12 (versionCode 13) — 18/10/2026
- Cortar e unir simplificado: miniaturas clicáveis diretamente abaixo da prévia, sem marcador duplo sobre as imagens; único controle fino de cursor separado.
- Campo Tempo move o cursor ao digitar números válidos, com a máscara `mm:ss.d` preservada; sem campo “Ir para”/botões adicionais.
- Início/fim editáveis diretamente, botões de marcação sempre clicáveis com explicação quando o fim não pode ser definido (mínimo 250 ms).
- Dividir, Desfazer, mover antes/depois e Excluir agrupados na mesma linha compacta; desfazer de uma operação também cobre divisão, reordenação e exclusão.
- Mantidos quatro PiPs e edição sem modificar os arquivos originais. Pendente build Gradle e teste físico.

## 0.1.11 (versionCode 12) — 18/10/2026
- Editor Cortar e unir com preview ExoPlayer do clipe, controles de reprodução/seek de 1 segundo e miniaturas amostradas em IO.
- Linha do tempo compacta com marcadores RangeSlider para início/fim e cursor independente; ações Marcar início/Marcar fim; edição em rascunho com Aplicar corte, Desfazer última aplicação, Dividir, Reordenar e Excluir.
- Entrada de horários numérica autoformatada `mm:ss.d` com controle de limite, compartilhada pela busca na prévia e editor PiP.
- Mantidos projeto não destrutivo, múltiplos PiPs e compatibilidade com projetos anteriores. Workflow e documentação sincronizados. Build Android/teste em aparelho pendentes.

## 0.1.10 (versionCode 11) — 18/10/2026
- Bottom Sheet sem alça superior, mantendo botão Fechar; menos margens e espaços na tela PiP e no painel inferior.
- Horários tocáveis: campo digitável de busca na prévia e editor principal; início/fim do PiP com valor digitável, validação e barra preservada.
- Novo PiP começa após o último término existente, sem usar o cursor do vídeo; quando o último já alcançou o fim do projeto, exige confirmação para adicionar em período coincidente.
- Conflitos ESPAÇO+TEMPO têm aviso e opções Reposicionar automaticamente, Manter sobreposição ou Cancelar. Permissões de sobreposição ficam registradas por par de IDs no JSON (schema 3), sem liberar conflitos com futuros PiPs.
- Mantidos quatro PiPs, controles separados de áudio e exportação Media3. Compilação Android e testes no aparelho continuam pendentes.

## 0.1.10 (versionCode 11) — 18/10/2026
- Reorganizadas as ferramentas Posição, Tamanho, Duração e Mídia em **uma única linha** com quatro botões quadrados compactos e ícones.
- Os ajustes agora abrem em **ModalBottomSheet** na borda inferior; aparecem sobre os controles, sem empurrar o vídeo. Altura limitada, rolagem interna, tema do app e fechamento por gesto, toque fora ou botão.
- Mantidos os controles completos (9 posições, tamanho 5–90%/manual, duração e mídia), seleção de até quatro PiPs, áudio independente, anticolisão e compatibilidade de projetos.
- Sincronizados Gradle, tela Sobre, workflow de APK, README, AGENTS, release e validações. Compilação Android e testes físicos pendentes.

## 0.1.8 (versionCode 9) — 18/10/2026
- PiPs múltiplos (até 4) em um projeto, com seleção e edição independentes.
- Interface quadrada expansível na própria tela (Posição/Tamanho/Duração/Mídia); removidos os pop-ups de configuração.
- Motor de colisões espacial e temporal com prioridade para o PiP editado e aviso quando não houver espaço livre.
- Linha do tempo dividida em uma faixa por PiP, posição de início e duração corretas.
- Prévia e composição Media3 das até quatro fontes visuais; áudio independente para cada vídeo PiP.
- Modelo JSON `overlays` e `schemaVersion=2`; leitura automática do campo `pip` dos projetos antigos.
- Documentação/workflow atualizados para 0.1.8 e versionCode 9; APK ainda depende de compilação CI.

## 0.1.7 (versionCode 8) — 18/10/2026
- Corrigida compilação Debug/Release relatada no workflow 7: `PrimaryTabRow` do Material 3 requer `@OptIn(ExperimentalMaterial3Api::class)` na `DeviceMediaBrowser`.
- Preservadas biblioteca de mídia PiP, controles de posição/tamanho/duração e áudio individual do PiP.
- Versionamento e publicação APK sincronizados (Gradle, tela Sobre, workflow, README, release, validador).
- Ainda requer validação de build Android completo no GitHub Actions e testes físicos.

## 0.1.6 (versionCode 7) — 18/10/2026
- Menu compacto para PiP: janelas de Posição (9 atalhos), Tamanho (5% a 90%, slider e entrada manual) e Duração (início/fim e faixa).
- Nova biblioteca local de mídia: abas Imagens/Vídeos, filtros por pasta, miniaturas em grade com espaço reduzido, ícone e tempo dos vídeos. Usa MediaStore, permissões Android e alternativa pelo seletor de arquivos.
- Áudio de vídeo PiP em cartão próprio: silenciar/ativar sem perder volume escolhido; o estado é persistido e respeitado na prévia e na exportação.
- Ajustes de geometria para 5%, testes para entrada manual e serialização do estado mudo, documentação e workflow sequenciais.
- Compilação Android e verificação em aparelho pendentes.

## 0.1.5 (versionCode 6) — 18/10/2026
- PiP com visualização do vídeo principal, posição rápida 3×3, exibição proporcional e tempos de início/fim.
- Corrigida a posição central e limites da área de arrasto, guias centrais e prévia reproduzível.
- Adicionados testes Kotlin da geometria e da janela temporal.
- Workflow e documentação atualizados para ALStudio-v0.1.5.apk.

# Histórico de versões

## 0.1.3 (versionCode 4)
- Opt-in pontual do Media3 UnstableApi no indicador de buffering da prévia, corrigindo falha Lint #3; sem ocultar erros do Lint.

## 0.1.2 (versionCode 3)
- Correção dos imports Media3 no motor de exportação e validador estático.

## 0.1.1 (versionCode 2)
- Atualização do setup Android para remover pacote SDK legado.

## 0.1.0 (versionCode 1)
- Base nativa do ALStudio e telas iniciais do editor.
