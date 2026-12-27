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

# ALStudio · v0.1.313 — Flash-Lite nas legendas

- Ao receber HTTP 404, 429 ou 503 na geração do Transcribe, tente uma vez o Gemini 3.5 Flash-Lite com a chave ativa. Não peça um modelo mais pesado, não troque o perfil e não repita uploads.
- O modo alternativo transcreve áudio e estima horários por frase. O app rejeita respostas inválidas, sinaliza a aproximação e mantém revisão antes de aplicar.
- O teste em Serviços e APIs mostra qual modelo funcionou. Vosk segue disponível offline.

Validação em [docs/VALIDATION_0.1.313.md](docs/VALIDATION_0.1.313.md).

## ALStudio · v0.1.312 — Gemini nas legendas automáticas
 
- Defina o Gemini 3.5 Transcribe como padrão nas legendas automáticas em **Serviços e APIs → Gemini**. O Vosk continua disponível e o envio ao Gemini ainda exige confirmação.
- Teste a chave com uma amostra de voz incluída no app e exporte o relatório se houver falha. O modo de teste não usa seu vídeo nem seu microfone.
- Áudio WAV pequeno pode ir diretamente na requisição de transcrição. Arquivos maiores continuam pelo upload dedicado.

Validação em [docs/VALIDATION_0.1.312.md](docs/VALIDATION_0.1.312.md).

## ALStudio · v0.1.311 — Recuperação Gemini

- **Gemini:** troca limitada para modelo compatível em revisão, descrição, roteiro, análise visual, voz avulsa e casos confirmados de modelo ausente antes de criar um lote. Não reenvia automaticamente pedidos de resultado incerto.
- **Diagnóstico:** mostra quando outro modelo é tentado e exporta relatório local sem chave, texto nem mídia. Transcrição com horários não troca de modalidade.

Validação em [docs/VALIDATION_0.1.311.md](docs/VALIDATION_0.1.311.md).

## ALStudio · v0.1.310 — Legendas em uma linha

- **Uma linha:** a prévia, a galeria e o MP4 usam o mesmo desenho para cada legenda. Frases longas encolhem sem virar duas linhas. Em horários sobrepostos, só uma legenda aparece.
- **Diálogos:** SRT e TXT lado a lado. Revisão de português mostra as ações principais e os erros com mais clareza, sem alterar as opções do Gemini.

Validação em [docs/VALIDATION_0.1.310.md](docs/VALIDATION_0.1.310.md).

## ALStudio · v0.1.309 — Sincronia no MP4

- **Sincronia do MP4:** legendas, palavras animadas e marca de texto usam o horário do quadro já convertido pelo Media3. Não somar de novo a duração da abertura ou dos clipes anteriores.
- Projetos, áudio, visual das legendas e arquivos SRT/TXT não são modificados.

Validação em [docs/VALIDATION_0.1.309.md](docs/VALIDATION_0.1.309.md).

## ALStudio · v0.1.308 — Exportação de legendas

- **Legendas:** SRT usa o tipo SubRip no seletor Android e tem opção de salvamento direto em Downloads. TXT passa a incluir os mesmos horários.
- **Revisar português:** após HTTP 503, oferece nova tentativa ou outro modelo mediante toque. Copiar as legendas com horários não usa a API.

Validação em [docs/VALIDATION_0.1.308.md](docs/VALIDATION_0.1.308.md).

## v0.1.307 — Legendas, nitidez e prévias

- **Legenda:** revisão de português com Gemini, diferenças selecionáveis e desfazer. Envia apenas texto, mantém os horários da fala e não altera nada sem confirmação.
- **Online:** pedido REST atualizado, erro com etapa/código e ajuda compacta. O diagnóstico registra apenas categorias e números.
- **Exportação e Transição:** alternar proporção não reduz bitrate. Atalho 1080p / 28 Mb/s e medidas reais do MP4. Prévia curta para corte simples e tempos máximos separados para renderização e reprodução.

Validação em [docs/VALIDATION_0.1.307.md](docs/VALIDATION_0.1.307.md).

## v0.1.306 — Correção do build 262

- **Build 262:** o teste de regressão separa o padrão de 14 sp ao importar SRT do modelo karaokê rosa de 20 sp, contorno 4 e sombra 1.
- O estilo novo, a lista de cinco modelos e o ajuste de voz da versão anterior foram preservados.

Validação em [docs/VALIDATION_0.1.306.md](docs/VALIDATION_0.1.306.md).

## v0.1.305 — Modelos e encaixe de voz

- **Legendas:** só cinco modelos de fábrica, sem limitar a lista de falas. Atalhos de Nova, Automáticas e Personagens nas barras de ícones.
- **Karaokê rosa:** letras maiores e pesadas, contorno negro e tarja rosa na palavra ativa. Estilos já salvos não são migrados.
- **Vozes IA:** tentativa local de encaixar o áudio no tempo da legenda, sem nova chamada ao Gemini. “Inserir” conta só versões ainda não colocadas na timeline.

Validação em [docs/VALIDATION_0.1.305.md](docs/VALIDATION_0.1.305.md).

## v0.1.304 — Vozes e Legendas

- **Legendas:** cinco por página, com busca e timeline integrais. Importar SRT, exportar, editar todas, estilos por personagem e apagar todas ficam em uma faixa de ícones.
- **Vozes IA:** a inserção de falas geradas limita a 10% o volume original dos clipes de vídeo que cruzam essas falas. Música, outras faixas, legendas e arquivos originais continuam intactos.
- **Não mostrar novamente:** opcional nas confirmações de prévia e inserção. Preferência local e reversível. Não elimina validações, não inicia requisições sozinho e não remove a confirmação de exclusão.

Validação em [docs/VALIDATION_0.1.304.md](docs/VALIDATION_0.1.304.md).

## v0.1.303 — Áudios do aparelho

- **Áudios do aparelho:** uma lista pesquisável, com os arquivos mais recentes primeiro, sem precisar abrir pastas.
- O novo seletor aparece no áudio do clipe, nas faixas, na música, no editor de áudio, nas referências de voz e no reparo de áudio. O seletor da clonagem destaca somente WAVs na lista.
- **Procurar arquivos** permanece disponível para nuvem, arquivos não indexados e quando o Android não concede permissão. Os originais não são alterados.

Validação em [docs/VALIDATION_0.1.303.md](docs/VALIDATION_0.1.303.md).

## v0.1.302 — Consulta do Polly

- **Polly:** teste de conexão usa apenas o filtro de idioma principal pt-BR, sem o parâmetro opcional de vozes bilíngues. Paginação mantém o token codificado.
- Respostas de erro exibem apenas status, código reconhecido e orientação local, sem chaves, tokens ou texto bruto devolvido pela AWS.

Validação em [docs/VALIDATION_0.1.302.md](docs/VALIDATION_0.1.302.md).

## v0.1.301 — Configuração do Polly

- **Amazon Polly em português:** credenciais em um cartão, opções avançadas recolhíveis e testes logo abaixo das chaves.
- **Testar conexão** consulta as vozes pt-BR sem sintetizar áudio. **Testar voz** pede confirmação do consumo estimado e reproduz o MP3 se a AWS responder.
- Testes funcionam com as chaves preenchidas antes de salvar ou com as credenciais já salvas. O armazenamento protegido, os limites locais e o histórico continuam disponíveis.

Validação em [docs/VALIDATION_0.1.301.md](docs/VALIDATION_0.1.301.md).

## v0.1.300 — Entrada de logo e fotos PiP

- **Entrada de logo e fotos PiP:** as imagens das camadas superiores passam a ser desenhadas sobre o quadro já composto. A entrada atrasada do logo não cria uma trilha de vídeo extra.
- Intervalo, posição, tamanho, opacidade e ordem das camadas preservados. Vídeos PiP e fotos abaixo deles mantêm o método anterior.
- Áudio, transições, FPS configurado e diagnóstico de engasgos não foram alterados.

Validação em [docs/VALIDATION_0.1.300.md](docs/VALIDATION_0.1.300.md).

## v0.1.299 — Diagnóstico de engasgos

- **Analisar engasgos:** aparece na tela de exportação e no painel de vídeo salvo. Compare até cinco segundos de um clipe com o MP4 e com um teste isolado do mesmo trecho.
- **Relatório local:** identifica padrões em que um quadro volta na sequência. Distingue repetição normal por conversão de FPS e sinaliza quando a amostra é inconclusiva.
- O teste fica no cache e é apagado ao terminar. Não altera o projeto, o MP4 selecionado, áudio, transições ou exportação normal.

Validação em [docs/VALIDATION_0.1.299.md](docs/VALIDATION_0.1.299.md).

## v0.1.298 — Cursor e diagnóstico

- **Timeline:** régua de 48 dp e alça maior. Toque para ir até um ponto ou arraste para revisar. Durante o gesto, a prévia pausa e o horário aparece junto da alça. As pistas mantêm os gestos de edição.
- **Diagnóstico local:** distingue fotos da faixa principal, imagem de PiP e vídeo de PiP. Registra falhas de abertura, decodificação e reprodução nos respectivos fluxos. Na transição, diferencia planejamento, quadros de apoio, renderização e reprodução.
- Projetos, mídia original, esquema de dados e assinatura preservados.

Validação em [docs/VALIDATION_0.1.298.md](docs/VALIDATION_0.1.298.md).

## v0.1.297 — Transições simplificadas

- **Transições:** Corte direto, Dissolver, Empurrão lateral e Fade preto. Aplicar a todos fica ao lado do botão de som. Efeitos antigos em projetos existentes continuam sendo renderizados.
- **Diálogo:** o lado de apoio de Dissolver e Empurrão usa um quadro junto ao corte quando a mídia tem áudio, para não exibir movimento de fala deslocado fora do trecho principal. Não altera a posição do áudio, os trechos nem a duração da montagem.
- **Build 253:** atualizados os quatro testes de legenda que ainda exigiam a contagem anterior à inclusão de Uma palavra por vez.

Validação em [docs/VALIDATION_0.1.297.md](docs/VALIDATION_0.1.297.md).

## v0.1.296 — Editor sem os módulos de cenas e animação de imagens

- Removidos Estúdio de Cenas e Animar Imagens, incluindo telas, atalhos, rotas e código exclusivo. A galeria de fotos do editor, legendas, marca d’água, exportação e Estúdio de Voz continuam.
- A atualização não apaga vídeos, projetos ou arquivos antigos. Rascunhos exclusivos dos módulos removidos podem permanecer no aparelho, mas não abrem mais no app. Metadados legados embutidos em projetos do editor continuam no JSON.

Validação em [docs/VALIDATION_0.1.296.md](docs/VALIDATION_0.1.296.md).

## v0.1.295 — Legendas e prévias mais precisas

- **Legendas:** novo estilo Uma palavra por vez, sem tarja ou caixa alta automática. Usa horários individuais; quando não existem, mostra que a sincronia é estimada. Karaokê e efeitos legados mantidos.
- **Prévias:** a legenda ao vivo usa a posição real do player. O loop da junção mantém narração, música e tempos originais da montagem. Original, 9:16 Ajustar e 9:16 Preencher estão disponíveis. A renderização da prévia de junção pode levar mais tempo em projetos longos.
- **Projetos:** quatro ações na saída do editor. Rascunho cria um projeto independente com nome escolhido. Cópias privadas acessíveis podem ser reutilizadas entre projetos, sem o aviso de sucesso repetitivo.
- **Diagnóstico e atualização:** botões na mesma linha, notas da atualização com versões puladas quando disponíveis, eventos de prévia e transcrição sem conteúdo pessoal. Mensagem do instalador não aparece durante o download.

Validação e roteiro de teste em [docs/VALIDATION_0.1.295.md](docs/VALIDATION_0.1.295.md).

## v0.1.293–0.1.294 — Transições em vídeo

Dissolver e Empurrão lateral combinam as duas cenas em uma janela ao redor da junção, sem deslocar a montagem. A 0.1.294 corrigiu a compilação.

## v0.1.292 — Corte com início e fim

- **Cortar vídeo:** Marcar início e Marcar fim na tela principal, com alças e duração da parte mantida. A régua usa o intervalo do clipe atual, inclusive se já foi cortado antes.
- **Prévia:** reproduz uma vez só a seleção. Navegação aproximada por quadro substitui os pulos grandes. A prévia não altera a mídia.
- **Edição:** Dividir aqui permanece como ação secundária. Remover trecho só aparece depois de selecionar o intervalo a retirar. Pronto aplica as marcações sem regravar os originais.

# ALStudio · v0.1.291 — Editor sem módulo social

- **Editor sem módulo social:** retirados aba Redes, contas, métricas, histórico integrado, botão Publicar vídeo e integrações de envio e autenticação.
- **IA e voz:** Google Gemini, Amazon Polly e ElevenLabs continuam acessíveis. Legendas, sincronia labial, dublagem e Estúdio de Voz não foram removidos.
- **Exportação local:** Original e Vertical 9:16 continuam. Abrir ou compartilhar pelo Android não usa integração de rede social do app. Descrições e hashtags continuam como dados locais do projeto.

# ALStudio · v0.1.290 — Pistas vazias compactas

- **Linha do tempo:** pistas preenchidas no topo e pistas vazias compactas com atalhos abaixo. Música vazia vai para a última posição. A ordem usa somente as alterações aplicadas, sem mudar durante a edição de um clipe.
- **Espaçamento:** régua e margens mais compactas. Em telas baixas a área de pistas permite rolar, sem alterar o enquadramento da prévia.
- **Velocidade:** um único botão reúne as opções da prévia, sem mudar a exportação.

# ALStudio · v0.1.289 — Barra compacta do editor

- **Linha do tempo:** horário atual/total, zoom, encaixe e histórico reunidos acima da régua. O horário abre um painel inferior com campo Ir para e atalhos Início e Fim. Ir para não muda a duração nem o histórico do projeto.
- **Ferramentas:** Vídeo e Foto abrem a galeria pela barra inferior rolável. O menu Adicionar saiu do cabeçalho. PiP continua em Camadas e os atalhos nas próprias faixas permanecem.
- **Tela estreita:** encaixe e, se necessário, zoom passam a Mais opções. Desfazer e Refazer ficam acessíveis diretamente.

# ALStudio · v0.1.288 — Legendas automáticas em painel

- **Legendas automáticas:** escolha Offline · Vosk ou Online · Gemini nos cards. Um painel reúne fonte, intervalo, progresso e revisão. A explicação longa pode ser lembrada, mas o botão de envio do áudio continua explícito.
- **Fonte e sincronia:** use o áudio dos clipes ou uma faixa de narração no tempo original do projeto. Preserve os tempos do karaokê ao revisar pontuação e maiúsculas. Palavras alteradas ficam marcadas para revisão.
- **Revisão por trecho:** ouça a fonte, veja o clipe e a legenda, confira os tempos pelo áudio ou revise os quadros da boca. Refaça um intervalo sem descartar as demais legendas. A recuperação Gemini não exige nova transcrição.

# ALStudio · v0.1.287 — Sincronia labial das legendas

- **Sincronia labial** em Legendas → Automáticas. A consulta opcional ao Gemini envia apenas quadros amostrados da faixa principal, mediante ação explícita. Revise até quatro legendas por análise, compare quadros e aceite somente as sugestões que quiser.
- **Proteção de sincronia:** pequenos ajustes no início e fim da legenda não mexem no áudio, no texto, nos estilos nem no tempo de cada palavra do karaokê. Incerteza, fotos, transições e sobreposições não viram ajustes automáticos. Desfazer restaura a edição em lote.

# ALStudio · v0.1.286 — Estúdio de Voz

- **Estúdio de Voz:** interpretação Automática por padrão, com sugestão local de tom e amostra curta opcional. IA do roteiro usa um modelo Gemini de texto separado do modelo/voz TTS, mediante confirmação. O roteiro só é trocado ao aceitar a proposta.
- **Tempo:** previsão conservadora arredondada para cima, em segundos ou minutos. Mostra o tempo medido no WAV ao concluir.
- **Narração por cenas:** janelas de 7 s, 10 s ou dos clipes. Cada trecho fica salvo antes da próxima chamada. Retomar processa só pendências. Trechos maiores que a janela podem ser refeitos, e a montagem local preserva os inícios sem cortar a fala.
- **Cota:** indica progresso parcial, distingue limite diário configurado no app de 429 genérico e só anuncia cota diária Gemini mediante identificação na resposta.

# ALStudio · v0.1.285 — Linha do tempo compacta

- **Linha do tempo:** vídeo, imagem e PiP em 34 dp, áudio/música/vozes em 28 dp e legendas em 24 dp. Ícones menores com nomes, transições marcadas no corte e texto da legenda quando selecionada.
- **Música:** faixa visível mesmo vazia. Toque no áudio avulso e em **Mover para Música** para preservar início, recorte e volume sem criar outra cópia. Requer confirmação se já houver música e suporta Desfazer.
- **Régua:** termina no fim do projeto. Se o último clipe selecionado tiver material para alongar, **Estender final** revela temporariamente o espaço para puxar a borda direita.

# ALStudio · v0.1.284 — Correção do build 241

- **CI 241:** ajusta o teste de equivalência entre SRT e legenda clássica para usar a importação real e o padrão 14, removendo o valor 12 usado equivocadamente no cenário de padrão.
- **Regressão:** confirma que o tamanho 12 continua funcionando quando escolhido de forma explícita. Não muda o comportamento do editor, os dados dos projetos ou a assinatura dos APKs.

# ALStudio · v0.1.283 — Legendas e sincronia

- **Tamanho:** 14 como padrão de novas legendas manuais, SRT, Vosk e Gemini. Ajustes manuais e tamanho de legendas salvas são preservados.
- **Prévia:** Compacta, Ampliada e Como vai exportar. O modo em tela cheia usa o exportador real, com MP4 temporário privado, escolha Original/Vertical, Play/Pausa e barra de posição.
- **SRT:** importar com horários originais ou conferir a fala do vídeo/uma faixa de áudio com Vosk ou Gemini. A importação preserva o texto e os trechos sem correspondência confiável. O uso online é explícito.
- **Karaokê:** estilos novos com contorno 2 e sombra 0. Espessura e deslocamento de sombra do karaokê passam a ser relativos ao tamanho das letras na prévia e no MP4.

# ALStudio · v0.1.282 — Música e linha do tempo

- **Música:** opção própria na barra do editor e em Linha do tempo → Adicionar. O pop-up usa o mesmo fluxo do Áudio, com escolha, início, alcance, volume e confirmação. A faixa musical é única e separada de Áudio e Vozes IA.
- **Posição e mixagem:** a nova música toca uma vez, até onde couber no projeto. Músicas antigas configuradas para repetir desde o início continuam assim se o arquivo e a posição forem mantidos. A prévia e a exportação respeitam a posição.
- **Linha do tempo:** faixas de 44 dp (antes 52 dp) e régua de 26 dp. Os gestos das demais faixas e o zoom continuam disponíveis. Para reposicionar a música, toque nela e edite o início.

# ALStudio · v0.1.281 — Camadas compactas

- **PiP:** seletores em uma linha com o botão de adicionar. Painel em lista para posição, tamanho, duração e opacidade, com uma seção por vez. Mídia e som do PiP de vídeo no menu de opções.
- **Prévia de Camadas:** ocupa a altura livre sem cortar o quadro. Ampliação mantém os controles de reprodução e dá mais espaço ao vídeo.
- **Marca d’água:** paleta de cores, entrada hexadecimal opcional e seis fontes com amostra do próprio texto. Estilo recolhe tamanho, opacidade, contorno, sombra e padrões.
- **Duração da marca:** projeto inteiro ou clipe específico. O vínculo acompanha o clipe ao ser reordenado. Projetos antigos continuam com a marca no projeto inteiro.

# ALStudio · v0.1.280 — Áudio e Camadas

- **Áudio no editor:** escolha um arquivo, confira duração e alcance, informe o início e ajuste o volume. A faixa toca sem reiniciar entre clipes. Se o projeto acabar antes do áudio, o pop-up avisa quanto cabe. O arquivo original é preservado.
- **Vozes IA:** permanece separada, com geração por legenda. A revisão em lote identifica legendas cujas falas não couberam.
- **Camadas:** marca d’água com prévia e painéis de Texto, Posição, Tamanho e Aparência. Os atalhos do PiP deixam margem de 4% do lado menor do quadro quando houver espaço. Arraste e projetos existentes mantêm suas regras.
- **Rascunho interrompido:** Descartar rascunho à esquerda e Recuperar edição à direita, na mesma linha.

# ALStudio · v0.1.279 — Camadas (PiP e Marca d'água)

- Publicar vídeo agora usa seleção -> confirmação única -> fila de envios YouTube -> relatório por destino, sem solicitar repetidamente os mesmos botões.
- A tela informa estado de autorização, identidade do canal, percentual confirmado, velocidade e tempo restante estimado; relatório resumido é salvo de forma privada.
- O upload atual é vinculado à tela, exigindo manter o aplicativo aberto: não prometer foreground service, retomada automática ou envio após encerrar o processo.
- Corrigido teste de regressão da v0.1.271 que abortava o workflow 229 ao exigir versionName fixo, apesar da atualização 0.1.272.
- Ainda pendem CI Android real e validação OAuth/upload em dois canais físicos, inclusive em caso de interrupção.

# ALStudio v0.1.272 — Integração ElevenLabs

A Central Integrações e APIs agora inclui ElevenLabs, ao lado de Gemini e Amazon Polly. Permite configurar chave privada no Android, testar acesso e carregar vozes disponíveis, além de gerar prévia MP3 mediante confirmação explícita de consumo potencial de créditos. A configuração não muda automaticamente a narração de projetos existentes. O app exige conexão e chave com permissões compatíveis; nunca compartilhe a chave.

# ALStudio · v0.1.271 — revisão da exportação de PiP e legendas

- A detecção de trilha de áudio do PiP agora consulta a mídia real: o app só adiciona áudio extra para PiPs que efetivamente contêm uma trilha sonora e não estão silenciados.
- Legendas com início anterior a zero e fim posterior a zero são reconhecidas como visíveis; alertas de sobreposição refletem o instante de exibição.
- Mantidas as correções anteriores de exportação. Testes locais não substituem build Android nem reprodução de MP4 com voz e legendas no aparelho.

# ALStudio · v0.1.270 — exportação auditada de áudio e legendas

- Faixas extras e música com volume zero não são processadas; áudio vinculado preserva recorte da fonte e posição na timeline. Durações de áudio não verificáveis produzem aviso explícito, sem usar o fallback histórico de 1 segundo.
- MP4 temporário e MP4 salvo passam por inspeção de contêiner: vídeo, duração positiva e áudio quando explicitamente necessário. Cópia inconsistente é descartada; presença de faixa não comprova áudio audível nem sincronização.
- Tela de exportação mostra quantidade de áudios ativos e alertas de legendas sobrepostas/fora do intervalo. A prévia continua aproximada e não simula a mixagem completa.
- Preservados os arquivos originais, schema 4, captura de quadros, PiP, cinco APKs e assinatura. Testes Android/visual são necessários antes de garantir funcionamento no aparelho.

# ALStudio · v0.1.269 — galeria integrada ao Editor de Áudio e áudio por clipe restaurado

- Editor de Áudio: botão **Importar vídeo** em destaque no topo abre a galeria interna do ALStudio, com apenas vídeos, miniaturas, pastas, busca e seleção única. Seletor de documentos Android permanece como alternativa, e importação de áudio puro é mantida.
- Editor de vídeo: ao tocar no clipe, o menu Cortar/Editar/Excluir mostra diretamente **Adicionar/Editar áudio somente deste clipe**. O botão não fica mais escondido dentro de Editar.
- O submenu Editar conserva Duplicar, Mover antes, Mover depois e Volume do clipe. Segurar e arrastar na linha do tempo continua independente do toque curto.
- A importação e os controles não modificam arquivos originais. Compilação Android e testes físicos ainda são necessários.

# ALStudio · v0.1.268 — CI 225: regressão de captura no fim de clipe

- Workflow 225 concluiu a validação Python e compilou Kotlin, mas um dos 714 testes unitários falhou por expectativa obsoleta do instante relativo da captura próxima ao fim.
- Corrigido `FrameSnapshotTimingTest.nearEndNeverExceedsOriginal` para respeitar o deslocamento da janela de até 1,6 s; adicionados testes de limites temporais, preservando a lógica de produção e a prevenção do timeout Media3.
- Motor de vídeo, screenshots, PiP, clipes, exportação, áudio, credenciais, assinatura e projetos permanecem inalterados.
- Ainda é necessário executar o CI completo para garantir os cinco APKs e testar a captura no aparelho.

# ALStudio · v0.1.267 — CI 224 e teste de exportação de imagens

- A configuração de `setFrameRate(30)` para clipes de imagem permanece no `EditedMediaItem.Builder(item)` do Media3. O contrato de regressão foi atualizado para aceitar a formatação em múltiplas linhas adotada quando o snapshot passou a remover áudio.
- O teste também garante que a remoção de áudio `onRenderedFrame` não elimine os 30 FPS de imagens. Nenhuma função de exportação foi desativada.
- Preservados a captura de PNG, o menu Cortar/Editar/Excluir, a reordenação por arrasto, a edição de áudio, o esquema de projetos e as cinco variantes de APK.
- Código validado localmente; a compilação Android real depende da execução do workflow atualizado.

# ALStudio · v0.1.266 — quadro sem timeout e menu do clipe por toque

- Captura de quadro: vídeo sem PiP, legenda ou marca d'água ativa é extraído diretamente do arquivo original, preservando a resolução e evitando o timeout `ERROR_CODE_MUXING_TIMEOUT` observado com a exportação temporária de 260 ms no aparelho.
- Quadros com camadas continuam usando renderização Media3, com trecho mais longo e sem áudio; caso falhe, o usuário pode optar por salvar apenas o original, com aviso explícito sobre a ausência das camadas.
- Toque no clipe da linha do tempo abre menu com Cortar, Editar e Excluir, sem precisar do botão Editar separado. Pressionar/arrastar mantém a reordenação; alças continuam ajustando início/fim.
- Correção de código e testes locais não substituem compilação e teste real no Android, especialmente na composição com PiP/legendas.

# ALStudio · v0.1.265 — quadro renderizado sem bordas da prévia

- O botão de câmera deixa de copiar os pixels da janela com PixelCopy; cria um trecho temporário de vídeo pelo compositor Media3 e extrai o quadro já composto em resolução de origem até 1080p (lado menor).
- Captura camadas de PiP, legendas e marca d’água com seus tempos relativos, sem incluir margens pretas ou barras da interface; não é um simples upscale da prévia.
- Para transições que exigem dois clipes simultâneos, mostra aviso e pede avançar alguns quadros em vez de criar imagem incoerente. Saída PNG local na galeria; o MP4 temporário é removido.
- Projetos, originais, editor de áudio, TTS e integrações preservados. Compilação Android e comparação visual no aparelho ainda são necessárias.

# ALStudio · v0.1.264 — CI 221: correção de compilação dos pop-ups

- Corrigida a ausência de `import androidx.compose.material3.Surface` em `ProjectDraftUi.kt`, que fazia o workflow 221 falhar em `:app:compileDebugKotlin`.
- Adicionado teste de regressão para impedir que os diálogos usem `Surface` sem o import do Compose Material 3.
- Preservados Editor de Áudio, importação de som de vídeos, cursor na onda sonora, recuperação de rascunhos, dados, assinatura e workflow de cinco APKs.
- Testes estáticos e código-fonte precisam de confirmação pela compilação Android do próximo GitHub Actions.

# ALStudio · v0.1.263 — cursor na onda sonora e edição direta do áudio de vídeo

- Teste legado do atualizador sincronizado com “Reiniciar download”, preservando o controle de pausa e a validação SHA-256.
- Editor de Áudio: cursor de reprodução se desloca visualmente na onda sonora usando posição real do player, com busca por toque respeitando o intervalo escolhido e alças independentes.
- Nova entrada **De vídeo** permite escolher um vídeo pelo seletor Android e editar diretamente sua faixa sonora, sem gerar arquivo temporário adicional; a saída continua M4A/AAC com somente áudio.
- Vídeos sem áudio compatível apresentam mensagem própria. MP3, WAV e M4A já aceitos continuam funcionando; fontes originais são preservadas.
- Compatibilidade dos codecs e fidelidade de cursores/corte dependem de validação com APK e testes reais no Android; sintaxe e testes locais não substituem a compilação completa.

# ALStudio · v0.1.262 — diálogos mais claros e atualização sem botão quebrado

- Pop-ups principais da Home e de Atualizações receberam hierarquia visual melhor, com ícones, mensagens de apoio e destaque para informações temporárias ou seguras.
- O diálogo de Novo projeto ficou mais direto, com explicação curta e campo com orientação; Recuperar edição e Atualização disponível também foram reorganizados.
- Na tela Atualizações, os controles de Pausar, Parar e Reiniciar download se adaptam a telas estreitas para impedir que o texto invada o retângulo do botão.
- Alteração visual e de layout validada localmente; compilação Android completa e teste físico ainda precisam ser confirmados no CI/aparelho.

# ALStudio · v0.1.261 — CI 218, quadro visível e reprodução única

- Atualizado o contrato de navegação para reconhecer o novo Editar áudio sem perder Dividir vídeo/Extrair áudio.
- Botão de câmera salva a composição visível no editor via PixelCopy: vídeo, legendas, PiP e efeitos da prévia. A imagem reflete a resolução exibida na tela, não necessariamente a origem.
- Em Cortar vídeo, a reprodução para ao fim do trecho selecionado e só recomeça após novo toque. Fonte original, recortes e exportação permanecem intactos.
- CI e workflow ainda devem comprovar build Android; PixelCopy e saída PNG precisam de teste no aparelho.

# ALStudio · v0.1.260 — Editor de Áudio independente

- Novo cartão Editar áudio na faixa de atalhos da Home, com seleção de arquivo via Android, forma de onda real em segundo plano quando suportada e recorte com duas alças.
- Prévia somente do trecho selecionado com repetição opcional, ajuste fino de 0,1 s e exportação AAC em M4A no local escolhido via SAF. Arquivo original preservado.
- Sem servidores ou chamadas à internet; duração de áudio e codecs dependem do aparelho. Build Android e validação física pendentes.

# ALStudio · v0.1.259 — Estúdio de Voz reformulado

- Tela Texto para Voz reorganizada como Estúdio de Voz: editor compacto, estimativa de duração, botão de colar, voz e apelido visíveis, estilos rápidos, idioma pt-BR/automático, opções técnicas recolhidas e botão de geração fixo acima da área de navegação/teclado.
- Biblioteca de WAVs agora aceita renomeação, favoritos e metadados opcionais de voz/duração/trecho para novos áudios, preservando gravações antigas. Reprodução, exportação SAF e exclusão com confirmação mantidas.
- Rascunho local gravado apenas a pedido, com restaurar e apagar. Adição confirmada à timeline do projeto aberto copia o WAV para mídia protegida do projeto, sem depender da biblioteca removível.
- Continua sendo necessária a API Gemini para novas sínteses; nenhuma geração automática nem servidor adicional. A integração Android completa depende de GitHub Actions e testes físicos, não comprovados só pelos testes locais.
- ZIP oficial inclui workflow `.github/workflows/android-apk.yml` na versão 0.1.259/versionCode 260.

# ALStudio · v0.1.258 — Correção de compilação da Central de Vozes

- Corrige o CI 215: `GeminiVoicePaging.range()` retorna `Pair<Int, Int>`; a Central agora mostra o último índice usando `second`, não `last`.
- Mantidas as 500 vozes salvas, paginação por 50, filtros, favoritos, históricos WAV, autorizações e todo o sistema de edição e redes sociais.
- Teste Kotlin isolado e contrato da tela acrescentados; build completo e geração dos cinco APKs ainda precisam de confirmação pelo GitHub Actions.
- ZIP de fonte oficial contém `.github/workflows/android-apk.yml` sincronizado.

# ALStudio · v0.1.257 — Central de Vozes paginada

- O catálogo Gemini pode salvar até 500 vozes. Exibição: 50 por página, mantendo busca e filtros globais sem rede por página.
- Filtros rápidos visíveis; ações de renomeação, favoritos, prévia e detalhes alinhadas; comparação A/B mantida.
- Índice de pesquisa e resultados memorizados, digitação com debounce de 180 ms, métricas de desempenho locais opcionais sem registrar textos ou conteúdo de áudio.
- O cache WAV e as vozes salvas não são removidos. Síntese de novas prévias continua sujeita à confirmação e cotas da API.
- A compilação Android completa ainda precisa ser validada pelo CI; o ZIP traz `.github/workflows/android-apk.yml`.

# ALStudio · v0.1.256 — Conexão YouTube simplificada

- Ao atualizar vídeos do YouTube de um canal antigo, o aplicativo identifica a conta Google escolhida e a associa ao canal apenas após verificar o ID pela API. Na atualização seguinte, tenta recuperar a autorização sem repetir a escolha.
- Novos canais vinculados guardam automaticamente o e-mail verificado, mas nunca tokens OAuth. Você não precisa digitar seu e-mail para cada canal.
- Se o Google revogar ou não conceder uma permissão, será necessário autorizar novamente. Consultas são explícitas; publicação ainda exige confirmação e escopo adicional.
- Corrigido `horizontalScroll` em Texto para Voz, responsável pelo erro de compilação do workflow 213.

# ALStudio · v0.1.255 — Vozes Google com renomeação e português BR

- Central de Vozes: toque no lápis ao lado de uma voz para renomeá-la localmente; o identificador da voz Google não muda.
- A geração Gemini TTS recebe orientação de fala pt-BR por padrão. Prévia e Texto para Voz permitem selecionar detecção automática. Testar pronúncia e sotaque em cada voz; não há garantia de sotaque brasileiro perfeito.
- As prévias históricas sem orientação explícita permanecem acessíveis offline; novas amostras usam versão nova de cache.

# ALStudio · v0.1.254 — Canais Google com conta associada

A atualização dos vídeos do YouTube usa a conta Google vinculada ao ID do canal, sem escolher novamente cada conta toda vez. Em Ajustes → Minhas contas e canais → Conta Google, informe uma vez o e-mail, confirme a autorização e o app valida o canal pela API antes de gravar a associação. Não persiste tokens OAuth. A leitura usa youtube.readonly, e o upload pede youtube.upload apenas durante publicação confirmada. Sem vínculo, não consulta a conta errada. Consentimento Google pode aparecer se necessário.

# ALStudio · v0.1.253 — Correção do pacote de código-fonte do CI 210

O workflow 210 falhou antes da compilação porque a versão do workflow no GitHub ficou em 0.1.251 enquanto o código Android estava em 0.1.252. O ZIP de fonte anterior omitiu o diretório oculto `.github/`. Este pacote inclui o workflow atualizado e um teste que valida **o ZIP real extraído**, não só a pasta de desenvolvimento.

**Para importar:** manter todos os arquivos e diretórios do ZIP, **inclusive `.github/workflows/android-apk.yml`**, ao enviar ao repositório. Gerar o pacote apenas com `python3 tools/package_source.py --output /caminho/arquivo.zip`. Verificar a alteração do workflow antes de executar novamente o GitHub Actions.

# ALStudio · v0.1.252 — Correção da compilação CI 209

O workflow **209** passou pelos testes Python e chegou ao Gradle, mas `:app:compileDebugKotlin` falhou em `ExportScreen.kt:501:36` por `Unresolved reference 'InfoOutline'`. A referência foi trocada por `Icons.Default.Info`, já utilizada em outras telas do aplicativo, sem alterar o texto, posicionamento ou comportamento da confirmação de exportação.

Adicionado teste `tools/test_ci209_export_info_icon_contract.py` para rejeitar o símbolo inválido e manter o aviso de confirmação. O projeto preserva todos os recursos anteriores, incluindo YouTube/Facebook Páginas, Coqui/Chatterbox, Gemini, legendas, cinco APKs previstos e assinatura. O build Android ainda deve ser confirmado no GitHub Actions.

# ALStudio · v0.1.251 — Correção do CI 208

O workflow 208 parou na validação Python porque um teste antigo ainda esperava o botão **Novidades** dentro das Configurações e histórico na tela pós-atualização. Esses itens foram intencionalmente removidos na v0.1.248. A versão 0.1.251 ajusta os testes ao comportamento atual sem regredir a interface, conservando o catálogo interno de histórico e a abertura automática de Novidades após atualizações. Mantém as funcionalidades anteriores de publicação, redes, vozes e exportação. Build Android e testes no aparelho seguem pendentes.

# ALStudio · v0.1.250 — Redes com consulta de publicações Facebook

- Redes Sociais passa a alternar entre vídeos do YouTube e publicações Facebook de Páginas autorizadas. A leitura Facebook acontece apenas quando o usuário solicita; filtros por Página e pesquisa local sobre o que foi carregado.
- A Meta pode não devolver todos os Reels e pode omitir miniaturas/visualizações: o aplicativo informa a limitação, sem fabricar estatísticas ou realizar publicações.
- Tokens OAuth/Meta não são persistidos; dados de projetos, edições e vídeos enviados permanecem no mesmo esquema.
- A consulta depende de configuração Meta, permissões aprovadas e conexão. Necessita testes reais no aparelho, além da validação do código.


A aba Redes Sociais agora destaca **Publicar vídeo** num cartão principal, seguido de Visão geral com filtros por canal e estatísticas realmente recebidas do YouTube. Os vídeos continuam em duas colunas com miniatura 16:9, título, origem e visualizações. As mensagens de ausência de canais/vídeos e a busca em janela central foram reorganizadas. Tudo respeita temas claro, escuro e AMOLED, sem criar solicitações de rede ao digitar. Não alteramos OAuth, armazenamento de projetos, esquema social, atualização dos canais ou envio de vídeos. Facebook/Reels não são listados ainda, pois faltam integração e autorização específicas de consulta. A validação visual e o build Android completos seguem pendentes.

# ALStudio · v0.1.248 — Biblioteca de vídeos e publicação renovadas

Na aba Redes Sociais, os **Vídeos publicados** de canais YouTube consultados aparecem em dois cartões por linha com imagem de capa real, contador de visualizações e indicação de canal. A lupa abre a busca local centralizada por título/canal; atualizar é uma ação manual única. Imagens de URL restrita (YouTube) são buscadas sem token OAuth e guardadas somente em cache de memória limitado. Miniaturas ainda podem faltar por falta de rede, remoção do vídeo ou CDN indisponível.

**Minhas contas e canais** foi movido para Configurações, conservando cadastro, vinculação e autorização de canais YouTube e Facebook Página. A biblioteca principal ainda consulta somente vídeos do YouTube; Facebook/Reels na listagem requer API e autorização próprias no futuro. Publicar vídeo aceita um arquivo por vez, mostra miniatura local e nome, permite assistir e remover com X antes de escolher outro, mantendo vários destinos quando permitidos e confirmação antes do upload.

O diálogo de exportação e o de autorização do YouTube usam o novo componente visual reutilizável com ações claras. A tela Novidades após atualização mostra apenas as alterações atuais; histórico técnico permanece na documentação e catálogo interno, mas não abre na interface pós-atualização. Não modificar apps/credenciais nem enviar vídeos sem toque explícito. Compilar CI e conferir UI no aparelho antes de usar como APK estável.

# ALStudio · v0.1.247 — Vozes Google com histórico de prévias offline

A Central de Vozes Gemini ganhou acesso a amostras WAV anteriores, mesmo depois de trocar a frase de comparação, o modelo ou o estilo. Na ficha de uma voz, use **Prévias offline** para listar o histórico local conhecido, reproduzir, parar, salvar WAV via seletor de arquivos do Android ou excluir só a amostra escolhida. O catálogo, os favoritos, as narrações e os projetos não são alterados.

O filtro **Somente prévias da frase/modelo atuais** continua existindo, separado do novo filtro **Vozes com qualquer prévia no histórico offline**. As prévias do histórico são identificadas por voz e hash; modelo, frase e estilo de arquivos antigos **não são recuperáveis**, portanto não são inventados. Prévia anterior ao índice de associação não recebe vínculo presumido.

A síntese Gemini mantém confirmação explícita de envio e possível custo; ações offline não geram requisições. Para impedir confusão no cache, a geração congela modelo, texto e instrução de estilo no início da chamada. Arquivos WAV exportados são salvos somente no destino escolhido, podendo ser usados em editores externos conforme termos dos serviços. Testes Android reais e CI ainda devem confirmar funcionamento.

# ALStudio · v0.1.246 — Fotos e projetos com mídia ausente

A importação de fotos agora tenta reconhecer o formato pelos dados decodificados quando a galeria retorna MIME genérico ou não fornece metadados. A validação ainda limita imagens a 24 MiB e 24 megapixels, rejeita formatos não suportados e cancela cópias de forma segura ao sair da tela. Nenhum original é apagado.

Quando um projeto encontra fontes inacessíveis, é apresentado um aviso com a opção **Reparar mídias** que abre o assistente já existente. Ele permite localizar novamente arquivos e preservar os ajustes existentes. A recuperação de fotos descarta a cópia privada provisória se não conseguir salvar o projeto. A checagem de acesso também aceita provedores que permitem abrir uma mídia por stream, mesmo sem descritor de arquivo.

O relatório diagnóstico opcional inclui a contagem (não a identidade) das mídias inacessíveis. Mensagens de importação evitam detalhes privados de provedores externos. Esta é uma versão de código-fonte; validar no APK real os provedores de galeria, o acesso após reiniciar e a reprodução da timeline. As diferenças visuais de legendas na exportação ainda precisam de comparação física de quadros.

# ALStudio · v0.1.245 — Atualizações, legendas e exportação

A tela Atualizações agora oferece **Pausar / Retomar / Parar** o download do APK. Retomar usa Range somente quando o servidor retorna intervalo correto; em outro caso reinicia sem reaproveitar um arquivo incompatível. A instalação continua dependendo de verificação SHA-256 e consentimento do Android.

Na edição das legendas, prévia e Media3 compartilham uma escala proporcional à largura do quadro (régua de 280, área horizontal de 90%). Isso reduz divergências anteriores de tamanho, mas requer comparação visual em MP4 exportado, especialmente em 720p/1080p e com o karaokê rosa.

A exportação pede confirmação, mostra o nome sem `.mp4` no campo, adiciona a extensão ao gerar o arquivo e renova as telas de progresso e vídeo salvo. A ferramenta Descrição saiu da barra do editor, mantendo geração de texto/IA na tela final. A qualidade padrão de Geral continua sendo a seleção inicial (pode ser substituída na exportação), com explicação corrigida e detalhes da nova mídia privada.

O diagnóstico opcional registra estados de download e exportação, classifica motivos de encerramento quando o Android fornece essa informação e limita taps redundantes. Os logs não capturam conteúdo privado. Esta é uma versão-fonte 0.1.245/versionCode 246; não é garantia de compilação nem de paridade visual sem CI/testes físicos.

# ALStudio · v0.1.244 — Correção Kotlin do karaokê rosa (CI 203)

O teste antigo de Texto para Voz foi ajustado ao atalho `HomeActionTile` da faixa horizontal, sem recolocar cartões duplicados na tela inicial.


O workflow 203 parou na compilação Kotlin (Debug e Release) porque `SubtitleKaraokeBadge.kt` importava `drawBehind` do pacote errado. Agora o efeito usa `androidx.compose.ui.draw.drawBehind`; o desenho `DrawScope.drawRoundRect` permanece inalterado. O teste `tools/test_ci203_karaoke_drawbehind_244_contract.py` previne a regressão.

Esta correção foi aplicada sobre **0.1.243**, preservando os sete atalhos azuis com rolagem horizontal, o renomear de projetos, o karaokê rosa e as vozes Coqui/Chatterbox. É uma atualização de código-fonte para **0.1.244/versionCode 245**; os cinco APKs Release e o comportamento visual no aparelho exigem verificação pelo GitHub Actions e dispositivo Android.

# ALStudio · v0.1.243 — Sete atalhos roláveis e renomeação de projetos

A página inicial reúne **Novo projeto**, **Animar fotos**, **Estúdio de Cenas**, **Vozes Google**, **Texto para Voz**, **Extrair áudio** e **Dividir vídeo** em uma única faixa de cartões azuis com rolagem horizontal. Os cartões grandes e botões independentes que ocupavam espaço abaixo foram removidos. Cada atalho mantém seu destino original.

Em **Edições recentes** e na aba **Projetos**, toque no **lápis** ao lado da lixeira para renomear. O nome é validado, limitado a 80 caracteres e confirmado em diálogo. Renomear altera somente o título e a data de atualização no cadastro mais recente; não recria o projeto, não move nem apaga mídias e não altera faixas ou legendas. Falhas de persistência são informadas sem descartar o conteúdo original. Não é possível renomear durante edição com alterações ainda não salvas.

A novidade mantém as legendas karaokê rosa, a biblioteca Coqui/Chatterbox, a exportação e o schema de projetos anterior. Regresso e sintaxe podem ser verificados localmente; compile no GitHub Actions e teste a interface em Android antes de publicar como validada.

# ALStudio · v0.1.242 — Karaokê rosa igual ao estilo do vídeo

A galeria **Legendas > Estilo** agora destaca **Karaokê rosa do vídeo** como primeira opção. As letras são brancas e maiúsculas, com contorno preto e a palavra falada destacada por um retângulo rosa arredondado. O fundo do restante da frase permanece transparente. A prévia, a miniatura do estilo e a exportação Media3 usam o mesmo efeito `karaoke_badge`.

Nas **Legendas automáticas**, a aparência inicial sugerida é **Rosa do vídeo** (22 sp, centralizada a cerca de 79% da altura). Você pode escolher **Karaokê IA** ou **Clássica (SRT)**. Novas legendas manuais também usam o efeito rosa; legendas e projetos existentes mantêm seu estilo original até escolha explícita. A sincronia segue os tempos por palavra quando disponíveis; sem eles, o destaque avança por divisão aproximada do intervalo, não por análise do áudio.

A fonte é a sans-serif em negrito do Android, similar, não necessariamente idêntica à usada na referência. Não muda modelos de voz nem serviços externos. A compilação e o vídeo exportado precisam ser validados em aparelho/CI.

# ALStudio · v0.1.241 — Biblioteca de vozes clonadas Coqui + Chatterbox

Em **Vozes IA > Clonar voz**, importe uma referência WAV de 3–30 segundos, escolha Coqui XTTS-v2 ou Chatterbox Multilingual V3, fixe-a no personagem e gere novas falas. Os modelos são processados por serviço Python HTTPS externo, com token informado em cada sessão. O app mantém a referência privada e insere WAVs após ação explícita, sem regenerar por Gemini. O backend e as instruções estão em `tools/voice_bridge/README.md`.

> É necessário configurar e executar o serviço Python: o APK não inclui modelos ou clonagem local Android. Coqui XTTS-v2 pode restringir o uso comercial dos áudios. Não clonar vozes sem autorização. O workflow 201 interrompeu na regressão legada da interface (4 ramos de botões / contador de áudios); os contratos foram corrigidos.

# ALStudio · v0.1.240 — Vozes IA: personagens, humor e importação externa

A tela **Vozes IA** respeita agora a voz fixa de cada personagem nas gerações em lote; os humores individuais continuam independentes. Com personagens definidos, a barra principal mostra Personagens e a lista de falas não permite trocar a voz individualmente. Toque numa fala para abrir ações, incluindo escolher humor ou importar áudio externo (WAV, MP3, M4A, AAC e OGG até 64 MiB). O áudio importado é guardado privadamente, validado e associado apenas à fala escolhida, sem gastar cota Gemini; o WAV anterior não é apagado automaticamente. Lembretes de pendência têm X e progresso separado. Dados de projeto schemaVersion 4, integração Gemini, Polly, Redes e cinco APKs preservados. Compilação Gradle Android e testes físicos continuam pendentes.

# ALStudio · v0.1.239 — Backups privados na importação e correção CI199

As cópias de segurança de vídeos, áudios e imagens importados para projetos agora ficam em `filesDir/project_media_v1/<ID>/` e são acessadas por FileProvider, sem registrar novos itens no MediaStore e sem duplicar vídeos na Galeria. A cópia permanece integral, verificada e atômica. Os vídeos finais exportados continuam sendo salvos normalmente na galeria.

Projetos antigos continuam usando as URIs previamente salvas, inclusive os arquivos públicos de `Filmes/ALStudio/Projetos/`. Nenhuma mídia legada é excluída nem migrada automaticamente. **A mudança evita novas duplicações na galeria, mas não recupera espaço ocupado por cópias já criadas.** Limpar dados ou desinstalar o aplicativo remove arquivos privados e pode deixar projetos sem suas mídias; preservar backup/exportações antes dessas ações.

Corrigida a falha do workflow 199 (`SocialYouTubeLibraryAggregateTest.loadedChannelCountConsidersOnlyNonEmptyLists`): a contagem local de canais com vídeos não inclui listas vazias, enquanto as métricas oficiais dos canais permanecem independentes. Versão 0.1.239, versionCode 240. A compilação Android e testes reais de recuperação/reprodução precisam passar no CI/aparelho.

# ALStudio · v0.1.238 — painel Redes unificado

A tela Redes agora reúne canais em uma faixa rolável (Todos/individual), estatísticas de canais consultadas do YouTube e vídeos anteriores junto dos uploads confirmados pelo ALStudio. O cartão Desempenho vazio foi removido; a ajuda fica no cabeçalho e o histórico técnico continua disponível recolhido. Consultas exigem ação explícita; a última resposta fica em cache privado local, sem tokens Google nem sincronização em segundo plano. Versão 0.1.238/versionCode 239; build Android e teste real OAuth pendentes.

# ALStudio · v0.1.237 — Correção da reprodução no editor

A prévia do editor agora **para ao concluir o último clipe**, em vez de repetir o projeto sem fim. Ao minimizar o aplicativo, bloquear a tela ou abrir outro app, a prévia é **pausada pelo ciclo de vida Android** e não retoma automaticamente quando o usuário volta. Se tocar em Play após o fim, a reprodução começa do início do projeto. Essas mudanças não alteram o vídeo exportado, os áudios originais, nem o posicionamento do projeto. Versão 0.1.237/versionCode 238. APK e teste em aparelho pendentes.

# ALStudio · v0.1.236 — Correção CI196 do teste da biblioteca YouTube

A versão 0.1.236 (versionCode 237) atualiza o contrato de regressão `test_social_youtube_history_228_contract.py` para a UI da biblioteca YouTube existente desde 0.1.235: visualizações nos vídeos e agregação dos canais consultados, com paginação individual. O workflow 196 parava na etapa Python antes do build. O comportamento de publicação e as credenciais permanecem preservados. É necessário confirmar a compilação completa pelo GitHub Actions.

# ALStudio · v0.1.235 — Redes mais compacta e biblioteca YouTube agregada

A versão 0.1.235 (versionCode 236) reorganiza a aba **Redes Sociais** para economizar espaço, exibindo as contas em grade com dois quadrinhos por linha quando possível. A área **Vídeos do YouTube** agora mostra as visualizações de cada vídeo e junta, em uma única lista e resumo, os dados já carregados de todos os canais consultados na sessão. A consulta continua manual, sem importar vídeos ao histórico do app e sem persistir tokens OAuth. Build Android e teste real no aparelho seguem pendentes.


Na Central de Vozes, abra **A/B** e toque em **Teste cego**. Com pelo menos duas prévias já salvas para a **mesma frase, modelo e estilo**, o app seleciona um par ainda não avaliado quando possível. Toque em 1 e 2 para ouvir offline; os nomes permanecem ocultos até marcar **Parecidas** ou **Diferentes**, ou optar por revelá-los. **Outro par** repete sem custo de API se houver amostras locais. O teste nunca gera áudio automaticamente; novas prévias exigem a confirmação já existente.

As avaliações continuam apenas no dispositivo e são subjetivas. O filtro de ocultar vozes parecidas foi corrigido para respeitar pares marcados explicitamente como diferentes, mesmo em cadeias de similaridade. Vozes de outros idiomas mantêm aviso de pronúncia não garantida em português. Amazon Polly, Gemini, cinco APKs e projetos anteriores permanecem preservados.

# ALStudio · v0.1.233 — Comparação A/B e descoberta de vozes Gemini

Na Central de Vozes, selecione A/B diretamente em cada cartão, reproduza o mesmo texto e registre localmente sua impressão de vozes parecidas ou diferentes. Em Filtros, a opção **Ocultar vozes que marquei como parecidas** mantém ao menos uma voz de cada grupo, priorizando favoritas. Isso não é prova de identidade acústica nem aplica classificação automática.

Em Configurações da Central, **Consultar todos os idiomas** busca o catálogo geral Gemini mediante toque, combina novas entradas com o catálogo atual até o limite local de 500 e preserva favoritos, apelidos e prévias; vozes catalogadas em outro idioma podem pronunciar português incorretamente. Só a geração de nova prévia envia texto e requer confirmação. A integração Amazon Polly, seu controle de caracteres e o editor permanecem independentes.

# ALStudio · v0.1.232 — Amazon Polly e controle de consumo

Em **Central de APIs e Contas > Amazon Polly**, cadastrar credenciais próprias AWS IAM com permissões `polly:DescribeVoices` e `polly:SynthesizeSpeech`, região da chave e token temporário opcional. O segredo é criptografado no Android Keystore, sem chaves no repositório, e pode ser importado/exportado somente por solicitação, com alerta de risco. Consultar vozes brasileiras não gera áudio; síntese MP3 exige confirmação e não tem retry automático. Limites locais diários e mensais opcionais, histórico CSV somente dos caracteres informados pela AWS e preços públicos estimados, não faturamento real nem saldo AWS. Gemini, Redes e editor permanecem independentes.

# ALStudio · v0.1.231 — Central de Vozes organizada e comparação A/B

A Central de Vozes foi compactada para corrigir a área superior em Android edge-to-edge, esconder ajustes infrequentes e expor filtros reais do catálogo Gemini (idioma, sotaque, contexto e persona), sem inferir identidade ou timbre a partir do nome. Apelidos são locais e preservam os IDs. A/B compara duas vozes usando a mesma frase, estilo e modelo, com prévias curtas, padrão ou personalizadas. Só gera uma amostra após confirmação explícita e mantém as anteriores. A seleção segue compartilhada pela Home, Texto para Voz e editor, sem gerar áudio ao selecionar. Compilação Android e teste real com vozes ainda pendentes.

# ALStudio · v0.1.230 — Correção de compilação do Texto para Voz

A versão 0.1.230 (versionCode 231) corrige o import `BackHandler` do novo módulo independente Texto para Voz, que ocasionava falha Kotlin no workflow 191. Não altera as chamadas Gemini, a integração do editor, a assinatura Android, a navegação ou o armazenamento de WAV. A compilação Android e o teste real no celular devem ser validados no GitHub Actions e no aparelho.

# ALStudio · v0.1.229 — Texto para Voz Gemini independente

A Home agora tem **Texto para Voz**: uma tela separada do editor para digitar/colar texto, selecionar voz na Central de Vozes Gemini, escolher modelo e interpretação, confirmar geração, ouvir, guardar e exportar WAV via Storage Access Framework. Os áudios persistem em armazenamento interno até serem excluídos; cópias exportadas ficam no destino escolhido.

Exibe caracteres, **estimativa aproximada** de tokens do texto (não representa cota/cobrança) e o total efetivamente informado pela API quando disponível. Nenhuma chamada é iniciada pela digitação ou abertura da tela. A chave Gemini configurada no app é reutilizada. Rascunho em memória, sem salvar automaticamente conteúdo de texto. Não integra narrações ao projeto ou ao editor.

# ALStudio · v0.1.228 — Consulta de vídeos antigos e Redes compactas

- A aba **Redes** separa **Vídeos do YouTube** (biblioteca remota consultada manualmente) de **Envios pelo ALStudio** (histórico local existente). A consulta usa somente o canal selecionado e exige OAuth Google com `youtube.readonly` e confirmação do ID.
- Botão **Buscar vídeos anteriores** carrega 20 itens por página da playlist de uploads do canal; **Carregar mais vídeos antigos** traz páginas adicionais, até 300 itens por consulta de sessão, e o campo Filtrar pesquisa apenas títulos das páginas já carregadas.
- Nada é sincronizado em segundo plano. Resultados remotos são mantidos somente em memória, sem gravar tokens, dados de vídeos de terceiros ou alterar publicações e projetos existentes.
- Filtros do histórico local passaram a caber numa linha rolável. Erros de rede ou acesso não são apresentados como ausência de vídeos.
- A verificação real com dois canais e o build Android completo dependem dos testes GitHub Actions/em aparelho.

# ALStudio · v0.1.227 — Redes e publicação compactas

- Redes agora apresenta cada conta em uma linha compacta com nome e tipo; verificar, vincular ou remover aparecem ao expandir. O status de cadastro não afirma login permanente.
- Histórico mantém filtros e avisos importantes, mas recolhe consultas, métricas, Studio, compartilhamento e detalhes, reduzindo o excesso de botões visíveis.
- Refatoração em arquivos dedicados: `SocialScreens.kt` (Redes), `SocialPublishScreen.kt` (publicação), `SocialAccountDialogs.kt` (diálogos), `SocialAccountCard.kt` (conta) e `SocialPublicConfig.kt` (backup público).
- A autorização e o envio continuam exigindo confirmação e canal certo. Nenhum token persistido, sem migração do catálogo social schema 1 ou projetos schema 4, sem reenvio automático.
- Compilação Gradle/Android e testes físicos de acessibilidade, upload e layout continuam pendentes.

# ALStudio · v0.1.226 — Histórico de publicação e status do YouTube

## Novidades v0.1.226

- Histórico em Redes com quatro filtros compactos: Todas, Pendentes, Recebidas e Revisar.
- Card do vídeo usa título editado, não nome do arquivo; envios já confirmados não oferecem compartilhar como se fosse obrigatório.
- Consulta voluntária de status oficial YouTube `videos.list(part=status,processingDetails)` após selecionar o canal correto no OAuth. Exibe privacidade e andamento da última consulta, sem declarar vídeo público apenas porque foi recebido.
- Cache local de status público sem tokens, campos opcionais compatíveis com `social_v1` e `schemaVersion=4`; nenhuma chamada automática nem reenvio após upload incerto.
- Build Android, API real, processamento remoto e visual no aparelho ainda pendentes de validação.

# ALStudio · v0.1.225 — Publicação após exportação mais direta

- Ao salvar um vídeo, **Publicar vídeo** é a ação principal. Descrição, Gemini e compartilhamento manual continuam disponíveis em opções secundárias.
- A tela **Publicar vídeo** reúne canal, título editável, descrição/hashtags e privacidade. Com um único canal YouTube selecionado, Continuar abre diretamente a confirmação de autorização/envio; vários destinos seguem com confirmação individual.
- O envio distingue progresso ativo de resultado sem confirmação; após resposta da API mostra o ID do vídeo e opção de abrir o Studio. **Recebido não significa público.** Sem reenvio automático de operação incerta.
- O diagnóstico de resolução tenta ler a orientação do arquivo MP4 salvo; sem metadados, mantém a informação do exportador, sinalizando a limitação. Catálogo social schema 1 e projetos schema 4 preservados, inclusive títulos antigos.
- Build Gradle, teste real YouTube e verificação visual em Android permanecem necessários.

# ALStudio · v0.1.224 — Confirmação de contas sociais mais simples

- v0.1.224: confirmação de canais YouTube e Páginas Facebook compacta, com dados públicos, botões visíveis e diálogo reutilizado em Redes e Integrações. OAuth, catálogo social, assinatura e exportação preservados.
A aba **Redes > Adicionar** agora apresenta conexão automática de YouTube e Facebook Página. O app consulta o canal ou Página pela API e pede confirmação antes de salvar nome e ID públicos; permite vários canais Google por seleção de conta e evita duplicatas. Destinos sem OAuth validado continuam manuais. Na hora de publicar, o ID do canal é novamente comparado ao ID autorizado. HTTP 403 YouTube informa categoria conhecida de erro sem exibir resposta privada. A API YouTube Data v3 precisa estar ativa no Google Cloud; mudanças no código não resolvem quotas ou permissões bloqueadas. Teste real Android/Meta/OAuth e Gradle pendentes.

# ALStudio · v0.1.222 — Correção do build do painel de voz
O workflow 184 identificou que o novo painel inferior em **Editor > Áudio > Melhorar voz** utiliza APIs experimentais do Compose Material 3 sem `@OptIn`. A correção declara `@OptIn(ExperimentalMaterial3Api::class)` no componente afetado, sem modificar efeitos, projetos nem exportação. Incluído teste de regressão CI184; compilação Android final depende de reexecutar o GitHub Actions.

# ALStudio · v0.1.221 — Ajustes de voz em pop-ups
Em **Editor > Áudio > Melhorar voz**, o painel mostra só a faixa, o estilo atual, quatro atalhos (Estilo, Ajustes, Equalizador, Limpeza), perfis e comparação Original/Tratada. Os detalhes são editados em painéis inferiores Material 3 com o mesmo tema e formas do ALStudio, sem opções cortadas por rolagem horizontal. O processamento PCM, presets, perfis e exportação permanecem inalterados.

# ALStudio · v0.1.220 — Tratamento de voz aperfeiçoado

Em **Editor > Áudio > Melhorar voz**, o painel oferece Natural/Encorpada/Clara/Estúdio, intensidade, compressão, compensação de volume, EQ de quatro bandas (±6 dB), de-esser e redução de ruído leve por expander. A/B retoma o mesmo ponto da faixa ao alternar. Três perfis de ajuste podem ser salvos localmente; é possível copiar o ajuste para outros vídeos mediante confirmação. Os efeitos offline são aplicados na exportação Media3 à fonte escolhida, sem alterar os arquivos originais nem automaticamente a música de fundo. Não há RNNoise, separação de fontes, cálculo LUFS ou limitador true peak nesta versão. A qualidade auditiva, a compilação Android e o uso de memória devem ser verificados no aparelho.

# ALStudio · v0.1.219 — Melhorar voz offline no editor

Em **Editor > Áudio > Melhorar voz**, selecione o áudio de um vídeo ou uma faixa adicionada. Ative Natural, Encorpada ou Clara e ajuste a intensidade; o **Equalizador (EQ) avançado** permite alterar graves, corpo/médios e clareza (±4 dB). Use **Original** e **Tratada** para comparar a fonte isolada. Os mesmos filtros PCM são usados na exportação Media3, sem modificar a mídia de origem. Projetos anteriores mantêm o efeito desligado. O efeito não isola voz de música nem remove ruído por IA; processamento e testes de nível de saída dependem de avaliação em aparelho. Release 0.1.219, versionCode 220.

# ALStudio · v0.1.218 — Correção CI180 (YouTube)
**Atualização v0.1.218 (versionCode 219):** correção do teste estrutural legado do YouTube, que ainda exigia `testBusy` na tela antiga; agora valida o estado real (`youtubeBusy`) do upload e o teste Google OAuth na nova Central de Integrações. Sem alterar o fluxo de publicação, credenciais, interface ou schema 4. Build Gradle e OAuth real pendentes.

# ALStudio · v0.1.217 — Integrações e redes sociais

**Atualização v0.1.217 (versionCode 218):** Central de Integrações reorganizada com cartões compactos, telas específicas para cada serviço e guias de configuração em português; a aba Redes coloca publicar e contas em primeiro plano, mantendo autorizações reais, testes opcionais e compartilhamento manual. Versão de código-fonte; ainda requer build Gradle e testes Android reais.

# ALStudio · versão 0.1.216 — divisão de vídeo revisada (versionCode 217)
- Revisão de Dividir vídeo: cópia MP4 cooperativamente cancelável, limpeza de itens não publicados, isolamento de callbacks antigos após nova tentativa, grupos de duração com memória de seleção e campos HH:MM:SS responsivos.
- Preserva 9,5/10/30/60s, presets em minutos e duração personalizada, limite 180 partes, Media3 e módulos existentes.
- Validação: contratos Python/Kotlin; build Android e teste real ainda pendentes.

# ALStudio · versão 0.1.215 — opções de divisão para redes sociais (versionCode 216)
- **Dividir vídeo**: cortes rápidos (9,5, 10, 30 e 60 s), em minutos (1, 1min05s, 2, 2min59s, 3, 4 e 8 min) e duração personalizada (HH:MM:SS entre 1 s e 23h59min59s).
- Cálculo de até 180 partes com última parte menor quando necessário, prévia precisa e avisos para trabalhos grandes. O app não garante requisitos de monetização; cada plataforma aplica condições próprias.
- Media3, salvamento de MP4/M4A, vídeo original e fluxo de resultado mantidos. Requer build Gradle e testes físicos no Android.

# ALStudio · versão 0.1.214 — Revisão de extração e arquivos incompletos (versionCode 215)
- **Extrair áudio**: continua com escolha SAF, progresso em tela cheia e resultado real. Agora há opção explícita de apagar somente o arquivo M4A parcial criado na tentativa cancelada/com erro, com diálogo de confirmação.
- A limpeza espera o fechamento da cópia; se o provedor de documentos rejeitar a exclusão, o usuário recebe mensagem para usar Arquivos. Não apaga automaticamente documentos nem a mídia original.
- Mantidos Dividir vídeo, edição, projetos, cinco variantes previstas e assinatura. Ainda requer compilação Android no CI e testes SAF com provedores reais.

# ALStudio · versão 0.1.213 — Extrair áudio em tela cheia (versionCode 214)
- **Extrair áudio**: após escolher o local de destino do M4A no seletor Android, acompanhar a operação em tela cheia. As fases informam quando o Media3 extrai e quando o aplicativo grava o arquivo final.
- Resultado mostra o arquivo M4A somente depois de uma gravação concluída, com opção de ouvi-lo, finalizar ou começar outra extração. Erro e cancelamento apresentam feedback específico; arquivo parcial no destino SAF pode precisar ser excluído manualmente.
- Mantidos os controles e as telas da divisão da 0.1.212, áudio AAC em M4A, vídeos originais, cinco APKs previstos e dados dos projetos.
- Compilação Android no GitHub Actions e teste físico permanecem pendentes.

# ALStudio · versão 0.1.212 — Dividir vídeo em tela inteira (versionCode 213)
- **Dividir vídeo**: o processamento agora ocupa uma tela própria, indicando exatamente qual parte está sendo cortada ou salva. Ao finalizar, a tela Resultado lista os MP4 e M4A realmente publicados e permite abrir cada arquivo, além de iniciar nova divisão.
- Cancelar pede confirmação, não apaga originais nem partes já gravadas. A barra avança apenas com partes completas; não é uma estimativa de FPS nem de bytes do Media3.
- Requer CI Gradle, Lint e validação visual/funcional em Android físico. Nenhum APK validado foi produzido nesta edição.

# ALStudio · versão 0.1.211 — Dividir vídeo responsivo (versionCode 212)
- **Dividir vídeo**: a seleção de 9,5/10 s se adapta a larguras menores e fonte ampliada; cartões de áudio e duração sinalizam estado para acessibilidade. Progresso informa a parte real, sem percentual fictício.
- Testar em dispositivos Android e tema escuro/AMOLED, inclusive fontes de 130% ou mais. O ambiente de edição não possui Android SDK e não conseguiu verificar compilação Gradle/CI no GitHub.

# ALStudio · versão 0.1.210 — interface Dividir vídeo renovada (versionCode 211)
- **Dividir vídeo**: interface por etapas, seleção de mídia destacada, cartões para 9,5 s/10 s e modos de áudio, prévia recolhível das partes e ação fixa no rodapé. Mesmos formatos, cópias e destinos anteriores.
- Essa evolução é visual. Requer validar compilação Gradle/Android Lint e testar em aparelho, principalmente telas pequenas, rolagem, acessibilidade e tema escuro.

# ALStudio · versão 0.1.209 — ferramentas do editor simplificadas (versionCode 210)

- A barra horizontal de edição não inclui mais Animar imagens nem Prompt Flow. Use **Animar fotos** e **Estúdio de Cenas** pela Home.
- Mantidos Corte, Transição, Legendas, Áudio, Marca d'água, Vozes IA e Descrição no editor, com Salvar no cabeçalho e inclusão de mídias na linha do tempo.
- A atualização mantém a proteção de mídias, rascunhos, schema 4 e exportação; conferir CI e testes no Android antes da distribuição.

# ALStudio · versão 0.1.208 — correção de regressão CI172 (versionCode 209)

- O workflow 172 parou antes do Gradle porque `tools/test_main_image_clip_169_contract.py` ainda procurava o antigo atalho **Imagem** na barra inferior do editor.
- O teste agora verifica a integração real da inserção de imagens pelo menu **Linha do tempo > Adicionar**, incluindo o encaminhamento a `onAddImage`. Não foram restaurados botões duplicados nem alterada a lógica de inserção/exportação.
- Mantidas as melhorias de 0.1.205–0.1.207: cópias de mídias, Salvar no cabeçalho, Animar imagens em posição visível e Sobre sem duplicar o histórico. `schemaVersion=4` permanece intacto.
- Testes de contrato e verificação do pacote-fonte podem passar localmente; Gradle Android, Android Lint e os cinco APKs Release ainda dependem de novo CI. Não há APK validado nesta entrega.

# ALStudio · versão 0.1.207 — proteção de mídias, editor e informações (versionCode 208)

- **Parte 1 · 0.1.205 (versionCode 206):** cópia automática de vídeos, áudios e PiPs, com MediaStore e confirmação antes do uso, reuso por projeto, limpeza de cópias parciais e proteção conservadora de projetos antigos ao reabrir. Imagens da faixa principal mantêm a cópia privada anterior.
- **Parte 2 · 0.1.206 (versionCode 207):** Salvar fixo no cabeçalho; Reparar mídias no menu; Animar imagens em destaque e retorno ao editor; Vídeo/Imagem/PiP inseridos pela linha do tempo.
- **Parte 3 · 0.1.207 (versionCode 208):** Sobre exibe um único destaque, desenvolvedor Adriedson Lemos, cópia da chave Pix e GitHub obtido do repositório embutido no build; Novidades no topo das Configurações e fluxo pós-atualização preservado.

**Armazenamento:** Android 10+ usa Filmes/Música/Imagens conforme o tipo, sob `ALStudio/Projetos/<ID>`; Android 8/9 usa cópia privada. Os originais não são movidos ou apagados. Cópias de mídia não substituem backup externo; projetos antigos devem ser salvos após a proteção.

**Validação:** testes estruturais e scripts locais; `:subtitle-core:test`, `:app:testDebugUnitTest`, `:app:lintDebug` e `:app:assembleRelease` ainda precisam ser executados no CI. Testar em aparelho cópias MediaStore, exportação e interface; não há APK validado localmente.

# ALStudio · versão 0.1.204 — Subtitle Studio: animações suaves (versionCode 205)

**Subtitle Studio, segunda etapa:** Pop suave, Cinema suave, Fade delicado, Impacto limpo e Deslizar suave; curvas temporais determinísticas implementadas no módulo `:subtitle-core` e usadas na prévia Compose e na exportação Media3. Os oito estilos recomendados passam a usar novas curvas quando apropriado, mantendo todos os 25 modelos legados e animações anteriores. As animações usam tempo absoluto, sem rede e sem Lottie/libass; velocidade existente (0,5×–2×) continua válida.

**Compatibilidade:** esquema de projeto 4, textos originais, SRT, horários por palavra, personagens, vozes Gemini, mídia e cinco variantes APK preservados. Build Gradle, Lint e renderização MP4 real ainda precisam ser verificados no GitHub Actions e em aparelho.

# ALStudio · versão 0.1.203 — Correção CI169: fontes do Subtitle Studio (versionCode 204)

O workflow 169 compilou Kotlin, mas `:app:testDebugUnitTest` reprovou 1 de 636 testes: `SubtitleTypographyTest.fontsAreLocalAndUnknownFallsBack`. O teste ainda exigia três famílias, embora o Subtitle Studio 0.1.202 tenha acrescentado a fonte local Cursiva. Atualizado o contrato para quatro famílias e acrescentado round-trip da fonte Cursiva e fallback para fonte remota desconhecida. Nenhuma alteração de UI, renderer, fonte ou modelo de projeto foi necessária. Reexecutar o Gradle/JUnit/Lint completo no GitHub Actions.

# ALStudio · versão 0.1.202 — Subtitle Studio (versionCode 203)

O Subtitle Studio apresenta 8 presets modernos com os 25 antigos acessíveis, conversão visual para MAIÚSCULAS/minúsculas, uma família de fonte cursiva do Android e módulo puro `:subtitle-core` de transformação. O texto original, marcações por palavra, SRT, vozes Gemini e exportação de mídias são preservados. Gradle/Media3 ainda precisam ser validados no CI e no aparelho.

# ALStudio · versão 0.1.201 — Atualizações e Novidades

A tela Novidades exibe apenas os destaques da versão instalada na primeira abertura, com histórico opcional. A tela Sobre resume as três versões recentes. O atualizador integrado informa taxa de download, bytes recebidos e progresso, mantendo verificação SHA-256 e confirmação explícita antes de instalar.

## Novidades v0.1.200
- **Visual mais uniforme:** diálogos e cartões de Flow, Vozes IA, Legendas, Corte, Exportação e configurações Gemini passaram a reutilizar a escala `ALStudioShapes`.
- **Botões discretos:** ações principais usam cantos de 8 dp, sem mudar o processamento, áudio, vídeo ou projetos.
- **Compatibilidade preservada:** timeline, geração Gemini, galerias, backups e as cinco variantes de APK continuam presentes; Gradle/Lint e teste visual no aparelho ainda precisam de confirmação.

## Novidades v0.1.199
- Padrão visual unificado (`ALStudioShapes`) com cantos discretos e botões compactos; diálogo de saída preserva Salvar, Descartar e Continuar.
- PiP reduz o uso vertical da tela e permite expandir a prévia; Áudio permite Play/Pausa de cada faixa importada e música em separado.
- Extração avançada mantém fontes do projeto e vídeo externo, recolhida por padrão. O leitor de mídias e as ferramentas rápidas continuam disponíveis.
- Validação estrutural/local não substitui compilação no GitHub Actions nem teste Android do player e da exportação.

# ALStudio · versão 0.1.199 — Galeria de vídeos integrada

**Ferramentas rápidas:** os atalhos Dividir vídeo e Extrair áudio agora abrem a mesma galeria interna de Criar projeto e Inserir imagem, com miniaturas, busca e pastas. Toque em um vídeo para escolhê-lo. A opção **Procurar nos arquivos** permanece disponível na própria galeria como alternativa Android SAF.

**Preservação:** seleção única para ferramenta rápida, nenhuma alteração nos projetos existentes, mídias originais ou áudios anteriores. Divisão em 9,5/10 s e extração M4A continuam disponíveis. v0.1.198/versionCode 199, cinco APKs Release previstos. A compilação e o funcionamento em aparelho ainda exigem testes.

# ALStudio · versão 0.1.197 — Correção CI163 para Media3 Lint

**Correção:** A extração de áudio via Media3 agora utiliza `@androidx.annotation.OptIn(UnstableApi::class)` no próprio `AudioExtractionEngine`. O workflow 163 compilou Release, mas `:app:lintDebug` bloqueou a publicação; a alteração remove o requisito indevido sobre a tela de ferramentas rápidas, sem desabilitar as verificações.

**0.1.197/versionCode 198**. Funcionalidades da 0.1.196, cinco APKs Release, projetos schemaVersion 4 e assinatura preservados. Validação real Android/Lint depende de novo workflow.

# ALStudio · versão 0.1.196 — Divisor de vídeo e extração rápida de áudio

**Novo na Home:** atalhos Dividir vídeo e Extrair áudio. Vídeos de origem podem ser divididos em trechos de 9,5 s ou 10 s, gerando MP4s independentes sem precisar criar projeto. A opção M4A por parte é exclusiva de Android 10+; no modo Extrair áudio separado, o destino é escolhido via SAF.

**Funcionamento:** Media3 Transformer processa um trecho por vez; publicação na galeria por `IS_PENDING` com rollback; vídeo original não é alterado. Salva em Filmes/ALStudio/Divididos; M4A por parte em Música/ALStudio/Divididos. Limite de 180 partes por lote, com interrupção pelo usuário e preservação do que terminou. Cortes dependem de precisão de quadros/codec e devem ser testados em APK real.

**0.1.196/versionCode 197**, schema do projeto 4 mantido, 5 APKs Release previstos e demais recursos preservados.

# ALStudio · versão 0.1.195 — Correção de compilação CI161

A versão 0.1.195 corrige o build Debug/Release bloqueado no workflow **Gerar APK 161**: faltava importar `androidx.compose.foundation.layout.height` em `ProjectDraftUi.kt`. O diálogo de saída preserva as três ações horizontais **Salvar**, **Descartar** e **Continuar** com ícones, sem alterar sua lógica.

**v0.1.195/versionCode 196**: mantidos os cinco APKs previstos, assinatura, projetos schemaVersion 4, backups, Central de Vozes e recursos da 0.1.194. O novo teste de regressão é estático; build Gradle, JUnit, lint e testes Android precisam passar no GitHub Actions.

# ALStudio · versão 0.1.194 — Exportação e inserção de mídias

Após exportar um MP4, **Concluir** confirma o salvamento do projeto no catálogo e retorna à página inicial; caso a gravação do projeto falhe, o editor não é descartado e o vídeo exportado permanece disponível. **Voltar ao editor** continua independente. Projetos continuam em formato schemaVersion 4, com snapshots gerados somente após o commit confirmado.

**Salvar edição?** mostra as ações Salvar / Descartar / Continuar lado a lado com ícones, e Salvar como cópia para projetos já existentes. A ferramenta **Vídeo +** abre a galeria e, antes de modificar o rascunho, pergunta onde inserir: Início, Antes, Depois ou Final. A inserção de múltiplos clipes usa o mesmo deslocamento de legendas, áudio e PiPs da inserção de imagens, preservando mídias e links. A ferramenta **Inserir imagem** exibe as quatro posições na mesma linha e mantém o controle de duração. Barra inferior mais compacta, rolagem finita.

**v0.1.194/versionCode 195**: preservar cinco APKs Release, assinatura, Central de Vozes, histórico e backups. Build Android real, testes de layout em tela pequena e verificação física de sincronização após múltiplas inserções ainda são necessários.

# ALStudio · versão 0.1.193 — Vozes IA mais simples

Na tela **Vozes IA**, cada legenda agora aparece em uma linha com três controles: **ouvir/gerar**, **tom** e **voz**. A voz configurada no personagem continua sendo herdada; alterações por fala são exceções. Toque em uma fala para mostrá-la no vídeo; **mantenha pressionada** para encontrar Inserir/Trocar na timeline, Refazer, Sincronizar, Restaurar WAV original ou Remover faixa, conforme o estado da fala. Nada é gerado ao selecionar uma voz ou interpretação.

A barra mostra WAVs prontos em relação ao total e o número faltante, com **Vozes**, **Gerar** e **Inserir**. Personagens e detalhes da fila são recolhíveis para deixar a lista maior. Ao retornar a um projeto em que a geração já começou e ainda há falas faltando, um aviso oferece gerar pendentes ou revisar a fila salva. A API não é chamada automaticamente; filas com resultados incertos continuam exigindo revisão explícita. Salve o projeto no editor para confirmar a configuração escolhida.

**v0.1.193 (versionCode 194)**: formato de projeto 4, cinco APKs Release e cache de vozes existentes preservados. Compilação Gradle/Android e testes visuais no aparelho continuam obrigatórios.

# ALStudio · versão 0.1.192 — Legendas por Personagem

Na tela Legendas, abra **Mais > Estilos por personagem**, escolha Cliente, Agiota ou outro personagem e ajuste cor, fundo, fonte, tamanho, sombra, contorno, animação e posição. Confirme para aplicar a todas as falas daquele personagem que não possuem exceção individual. Nas falas isoladas, edite normalmente e use **Restaurar estilo do personagem** para voltar à herança. A associação de personagem já existente é reutilizada. Texto, horários, IDs e marcações de palavras não mudam na aplicação visual. As alterações fazem parte do rascunho; confirme **Salvar projeto**.

A edição não desloca a lista de legendas ao topo. É possível reativar o acompanhamento da reprodução pelo ícone de seguir. Vozes IA depende de pelo menos uma legenda válida; sem ela, é mostrado um caminho para Legendas, enquanto a Central de Vozes e a Narração permanecem disponíveis. No editor, a faixa Salvar/Cortar/Unir/... possui limite de início/fim sem repetição circular. Mudanças de duração de fotos reconstroem a playlist de prévia; pulos visuais exigem comparação física com o MP4 de origem e exportado.

Versão **0.1.192 / versionCode 193**, schemaVersion 4 preservado, cinco APKs no GitHub Actions e backups antigos compatíveis. Validações estáticas não são substituto do build Android e testes reais.

# ALStudio · versão 0.1.191 — Correção CI157

A versão 0.1.191 atualiza o teste JUnit da identidade de prévia de voz, que bloqueou o workflow **Gerar APK ALStudio 157**. O teste antigo exigia IDs diferentes para chaves Gemini distintas. A Central de Vozes 0.1.190 passou a reutilizar amostras WAV entre chaves, desde que modelo, voz, interpretação e texto fixo coincidam. Esse comportamento está preservado; o teste agora reflete o contrato real. Nenhuma geração é disparada pela troca de chave.

O projeto continua com catálogo persistente, cache durável de prévias, vozes e interpretações por personagem, cinco APKs Release, assinaturas e projetos existentes. Sem implementação de voz de narrador padrão/global ou específica por projeto nesta correção; isso fica para a próxima evolução.

**Validação:** código-fonte e testes locais não substituem o próximo workflow Android nem os testes reais em aparelho.

# ALStudio · versão 0.1.190 — Central de Vozes

Use **Vozes Google** na Home para acessar o catálogo sem abrir um projeto. O mesmo componente central aparece nos seletores de **Vozes IA** e **Narração**. A lista é persistida dentro do armazenamento interno do app; por padrão, não há consulta à API ao abrir. Toque em Atualizar para renovar a lista, ou habilite atualização automática. Falhas mantêm o último catálogo válido.

**Prévias:** "Olá! Este é o ALStudio. Aqui você corta vídeos, edita cenas e cria novas histórias. Fácil, não é? Agora... vamos ouvir esta voz!". Os WAVs de teste são gerados somente após confirmação de cota e ficam salvos por voz, modelo e estilo; ouvir novamente usa o arquivo local. Capacidade selecionável 50/100/250 MB, 100 MB padrão, limpeza manual sem alterar narrações inseridas. A biblioteca armazenada pode ficar antiga; um erro de geração pode exigir atualização manual. A desinstalação ou limpeza de dados apaga a biblioteca.

Em Vozes IA, escolha a voz principal nos cartões dos personagens e personalize o **Tom** de cada legenda. A barra compacta expõe Central/Tom/Gerar/Inserir. Ainda é necessário salvar o projeto pelo editor para guardar as preferências das falas. Arquivos e backups existentes, formato do projeto 4, compilação CI dos cinco APKs e assinatura foram preservados.

**Validação:** análise sintática, contratos estáticos, parser de identidade e integridade ZIP. Android completo e Gemini real pendentes.

# ALStudio · versão 0.1.189 — Voz e interpretação por personagem

Em **Vozes IA**, agora é possível configurar interpretação por personagem (por exemplo Assustada ou Sarcástica), além da voz Gemini. Cada fala herda os valores do seu personagem, exceto se houver configuração individual. O rascunho do projeto guarda as preferências; finalize com **Salvar projeto** no editor.

Na faixa dos personagens, os ícones permitem escolher voz, interpretação, ouvir um teste curto (uma chamada Gemini confirmada e que pode consumir cota) e solicitar somente falas pendentes. O painel **Revisar lote** mostra estados, áudios desatualizados, sincronização e pendências por personagem e permite gerar somente o filtro ativo. A seleção não gera WAV automaticamente nem insere faixas sem confirmação.

O aplicativo preserva a importação SRT e o estilo Karaokê IA, timeline, assinaturas, backups e JSON schemaVersion 4. v0.1.189/versionCode 190. Build Android e testes físicos pendentes após verificação de código e testes locais.

# ALStudio · versão 0.1.188 — Vozes por personagem e legendas unificadas

Em **Vozes IA**, use os personagens cadastrados em **Legendas** para atribuir uma voz Gemini a todas as suas falas. O projeto conserva a preferência por personagem e permite uma voz diferente numa legenda isolada. Filtro por personagem e pesquisa atuam apenas na lista; a timeline e a geração em lote continuam completas. A prévia agora inicia compacta e pode ser ampliada.

Ao gerar legendas automáticas, escolha **Clássica (SRT)** ou **Karaokê IA** e ajuste o tamanho. O modo clássico usa a aparência da importação SRT, sem perder horários por palavra disponíveis. Trocar configurações de voz não consome API; gerar WAV pode consumir cota. Configurações aplicadas no editor devem ser confirmadas com **Salvar projeto**.

**Validação:** testes de regressão e integridade local não substituem compilação Gradle, CI ou teste em aparelho. Versão de código-fonte 0.1.188, versionCode 189, mantendo schemaVersion 4 e cinco APKs Release previstos.

# ALStudio · versão 0.1.187 — Correção de compilação dos testes

A versão 0.1.187 corrige o erro de compilação do teste instrumentado `HomeAboutPreviewAndroidTest.kt` observado no workflow 154, removendo o import inválido de `assertDoesNotExist`. As funções de edição e atualização da 0.1.186 permanecem inalteradas.

O GitHub Actions continua configurado para testar, executar Lint e compilar cinco APKs Release. É necessário validar esta versão no CI antes de declarar os APKs compilados.

# ALStudio · versão 0.1.186 — Sobre e atualizações simplificados

- Atualizações disponíveis em **Sobre → Verificar atualizações**, sem editar o repositório. A origem é incorporada à compilação do GitHub Actions; builds locais sem origem apresentam aviso.
- Quando houver versão mais recente com APK universal e SHA-256, o próprio ALStudio baixa e verifica o arquivo, mediante confirmação. A instalação depende da aprovação do Android e do mesmo certificado de assinatura.
- Consulta de Releases usa um lote menor e limite maior de resposta, com erros de resposta excessiva diferenciados.
- Diálogo de saída do editor mais conciso, com Salvar, Descartar, Continuar e Salvar cópia para projetos já existentes. Projetos, rascunhos e backups foram preservados.

- A tela de Legendas automáticas prioriza o modelo disponível e os botões Offline/Gemini, sem parágrafos repetidos.
- Informações de privacidade, limites e revisão ficam na ajuda `?`, com avisos essenciais visíveis antes do envio.
- A confirmação Gemini exibe apenas envio de áudio, custo/cota e modelo; detalhes locais de uso podem ser expandidos.
- Atribuir personagem usa diálogo proporcional à quantidade de pessoas, com seleção manual e cores.
- Compatibilidade de projeto, Gemini, Vosk, salvamento e exportação preservada; compilação/testes Android pendentes.

# ALStudio · versão 0.1.184 — Linha do tempo de legendas compacta

A tela de legendas aproveita melhor o espaço do celular: título, player, seguir e fullscreen na mesma barra, Zoom 1×/2×/4× em menu do progresso, filtro de personagem em menu junto a Legendas, ações avançadas em Mais e geração automática reunida em Automáticas. A timeline sempre desenha todas as legendas, atenuando as que não correspondem ao filtro; a lista continua filtrada e tocar um bloco fora do filtro restaura Todas. O toque manual na lista pausa Seguir; o ícone permite retomar. O botão Apagar todas ainda confirma antes de excluir. Projetos, schemaVersion 4, transcrição e exportação preservados. Compilação e testes de toque no Android pendentes.

# ALStudio · versão 0.1.183 — Vozes sugeridas e revisão de personagens

A transcrição Gemini 3.5 Transcribe ganhou opção para pedir diarização e horários de palavras na mesma chamada após consentimento. Voz 1 e Voz 2 são apenas rótulos de voz, não nomes; no painel de revisão, o usuário pode criar personagens, vincular a personagens existentes ou deixar falas sem personagem. Texto, cortes, horários, cores e arquivos originais permanecem preservados; a aplicação só ocorre quando confirmada. Modelos Vosk locais não sugerem locutores. O API pode errar, cobrar ou não retornar rótulos. `schemaVersion=4`, cinco APKs Release no CI, testes Android em aparelho pendentes.

# ALStudio · versão 0.1.182 — Legendas por personagem

Nesta versão o editor de Legendas ganhou modo de prévia compacta/ampliada, zoom 1×–4×, indicação da legenda em reprodução distinta da selecionada e personagens manuais por projeto. É possível cadastrar, renomear, atribuir, filtrar e remover personagens sem apagar legendas; a aplicação da cor do personagem ao texto exportado exige confirmação. O reconhecimento automático de quem fala não foi implementado. Compatibilidade `schemaVersion=4`, cinco APKs previstos no CI; sem build Android físico local.

# ALStudio · versão 0.1.181 — Prévia de vídeo na tela de legendas

- A tela de Legendas reproduz o vídeo mesmo quando o projeto ainda tem zero legendas.
- Faixa de referência mostra os vídeos e imagens por tempo absoluto, com miniaturas sob demanda e cursor sincronizado.
- O botão Nova inicia a legenda no cursor escolhido, inclusive após avançar/pausar o vídeo.
- Preserva cortes, imagens estáticas, rascunhos, backups e `schemaVersion=4`; exportação MP4 não alterada.
- Testes estruturais e Kotlin isolado não substituem a compilação Android nem teste visual.

# ALStudio · versão 0.1.180 — Vosk: ZIP seguro, recuperação e diagnóstico

- Instalação voluntária de modelo de fala português: ZIP oficial, pasta externa adicional ou arquivos do modelo na raiz são aceitos após validação do formato correto.
- Extração verifica tamanho global, número de entradas, caminhos seguros, CRC e entradas duplicadas antes de instalar. Um modelo já válido não é substituído; instalação incompleta anterior tem proteção de recuperação.
- Erros exibem orientações claras para ZIP inválido, modelo errado, conexão, permissão e armazenamento; diagnóstico registra apenas códigos controlados, não nomes/caminhos de arquivos.
- Projeto, timeline, salvos/rascunhos e backups da 0.1.179 não são alterados; `schemaVersion=4` preservado. Testar instalação Vosk e reconhecimento real em Android após CI.

# ALStudio · versão 0.1.179 — Salvar, descartar e recuperar sessões

- A edição agora utiliza um rascunho separado da lista de projetos. Projeto novo só passa a existir na Home após Salvar. Ao sair com mudanças, o usuário escolhe Salvar, Salvar cópia (projeto existente), Descartar ou Continuar editando.
- Recuperação emergencial em arquivo privado `editor_draft_recovery.json`, com integridade SHA-256, validação da versão original e confirmação para restaurar. Backups históricos são feitos apenas de projetos confirmados.
- Configurações → Salvamento e segurança mostra pasta e tamanho dos backups locais e permite limpeza confirmada de cópias de projetos excluídos; arquivos originais e backups externos preservados.
- **Pendente:** testes Gradle Android, rotação/process death, comportamento de teclado e validação da prévia/exportação no aparelho. Ver `docs/EDITOR_SAVE_SESSION_0.1.179.md`.

# ALStudio · versão 0.1.178 — Reparar arquivos de projetos antigos

- O editor agora possui **Reparar mídias** (ícone de pasta). Ele lista mídias locais cujo arquivo ou permissão deixou de estar acessível e permite selecioná-las novamente pelo Storage Access Framework do Android.
- A recuperação valida tipo, duração suficiente para os cortes existentes e concessão persistente para vídeos/áudios; fotos são copiadas para armazenamento privado, usando a validação de importação existente.
- Nenhum corte, legenda, posição de PiP, trilha, ID ou arquivo original é modificado. Projetos não passam por migração (`schemaVersion=4`).
- **Pendente:** compilação Gradle Android, testes SAF e reprodução/exportação real após reconectar arquivos. A identidade do conteúdo não pode ser comprovada apenas por metadados; escolha o arquivo original.

# ALStudio · versão 0.1.177 — Teste de limite do PiP corrigido

- O workflow 147 falhou em `:app:testDebugUnitTest`: a implementação já aceitava tamanho de PiP até 150%, mas um teste antigo ainda rejeitava 91%.
- Atualizada a verificação JUnit para aceitar 91%, 100% e 150%; rejeitar valores fora de 5%–150%. A funcionalidade do PiP e o formato dos projetos foram preservados.
- **Pendente:** executar novamente testes completos, Android Lint e publicação de APKs no GitHub Actions. Não confundir validação de fonte com build Android aprovado.

# ALStudio · versão 0.1.176 — Novo enquadramento de imagens da faixa principal

- O editor oferece **Enquadrar imagem** no cartão da foto principal: dois modos, **Ajustar** (mostra tudo) e **Preencher** (amplia para cobrir o quadro), zoom de 100–300% e arrasto com um ou dois dedos. O arquivo original permanece intacto; Salvar aplica apenas à foto selecionada e Cancelar descarta o rascunho.
- `Clip.imageFrameMode`, `imageZoom`, `imagePanX` e `imagePanY` são campos JSON **opcionais**, com defaults `fit`, `1`, `0` e `0`; schemaVersion 4 não muda. PiP mantém `Overlay.fitMode` e campos próprios.
- Uma transformação de matriz `ImageFrameEffect` após a apresentação do Media3 utiliza a mesma política de geometria da prévia do editor. Fotos personalizadas prevalecem sobre o recorte global da exportação vertical. Conteúdo da foto não sofre alteração de pixels na origem.
- **Limitação:** a prévia adota quadro de referência do primeiro vídeo do projeto, ou 9:16 para projeto composto só por fotos. Se o destino de exportação tiver outra proporção, o enquadramento precisa ser revisado. Igualdade pixel a pixel exige build e MP4 real.
- **Pendente:** transições reais de duas faixas de vídeo sobrepostas (crossfade/virada 3D) requerem renderizador especializado; a própria documentação atual do Media3 Transformer não suporta crossfade nativo em Composition. As transições anteriores continuam funcionando.

# ALStudio · versão 0.1.175 — Edição mais direta, PiP sem margem e timeline compacta

- Campos numéricos de tempo não são apagados ao receber foco. A seleção inicial permite substituir os dígitos existentes; o cursor permanece ajustável e entradas inválidas não se tornam horários salvos.
- PiP pode chegar a **100% da largura** e até 150% do controle de escala, alinhando com as bordas. O modo padrão **Ajustar** preserva a proporção; **Preencher** usa zoom e recorte intencional. O novo `Overlay.fitMode` é opcional e assume `fit` nos projetos anteriores, sem mudar schemaVersion 4.
- Galeria de transições começa com seis efeitos existentes (Corte direto, Zoom, Recuo, Deslocamento, Flash e Fade preto), com cartões gráficos e simulação de quadros reais; os demais efeitos são acessíveis em Ver todos. NÃO é dissolvência real nem virada 3D.
- Timeline oculta faixas vazias e oferece botão **Adicionar** para todas as mídias. O conteúdo oculto nunca é removido do projeto e volta a aparecer quando inserido.
- **Ainda não implementados:** livre transformação das fotos de fundo/quadros principais e uma verdadeira dissolvência por sobreposição de quadros. Os ajustes de enquadramento desta versão se aplicam ao PiP de imagem/vídeo.
- Testes JUnit e Android do compositor Media3 continuam necessários antes de declarar fidelidade exata da prévia/exportação e touch no aparelho.

# ALStudio · versão 0.1.174 — Edição direta nas faixas da timeline

- **Ajuste fino:** zoom com botões 1×/2×/4×/8× e encaixe magnético opcional, que pode ser desativado para movimentação livre.
- **Editor:** seleção por toque sem trocar de tela; arraste o centro dos blocos para reposicionar, use alças de início/fim para aparar e zoom de 1× a 8× para precisão.
- **Clipes principais:** vídeos/fotos continuam sequenciais; arrastar reordena, aparar ajusta o trecho/duração e recalcula o projeto. Foto pode durar até 15 minutos ao redimensionar.
- **PiP, música e vozes:** PiPs/áudios não vinculados são movidos e aparados sem exceder a fonte ou o projeto; PiP de vídeo preserva offset da fonte em `sourceStartMs` (default legado 0). Voz vinculada permanece no clipe.
- **Legendas:** edição de horários e palavras existentes; confirmação ao soltar; histórico de 15 operações em memória e controle Desfazer/Refazer.
- **Proteções:** PiPs novos que colidirem sem autorização são recusados com orientação; elementos globais contidos em clipes reordenados acompanham sua posição, os atravessados exigem revisão.
- **Limites:** é necessário validar a prévia e o MP4 exportado num Android real; não afirmar compilação sem CI.

# ALStudio · versão 0.1.173 — Correção da importação de fotos

- Corrigido o fluxo do botão Imagem: o leitor de dimensões BitmapFactory em modo `inJustDecodeBounds` não rejeita mais `null` de `decodeStream` para uma imagem válida.
- Preservadas a galeria integrada, a cópia privada da imagem, as durações, o posicionamento e a linha do tempo.
- Testes instrumentados adicionados para JPG/PNG válidos, persistência e JPEG inválido. Execução em dispositivo Android ainda pendente.

# ALStudio · versão 0.1.172 — Editor sincronizado e mídia durável

- **Editor:** linha do tempo sincronizada com faixas de vídeos, imagens, PiP, áudio, vozes e legendas; cursor único e rótulos em ícones, sem mudar JSON do projeto.
- **Imagens:** usar a galeria integrada já existente para selecionar fotos; SAF alternativo e cópia privada por projeto para evitar a perda de acesso por URI temporária.
- **Diagnóstico:** erros de Gemini/Meta/TikTok/YouTube com código HTTP categorizado; nenhuma chave, token ou prompt é registrado.
- **Limites:** edição da mídia original continua não destrutiva. Reprodução/exportação precisam ser testadas no Android CI e físico.

# ALStudio · versão 0.1.171 (05/11/2026)

- **Editor de cortes simplificado:** prévia ocupando o espaço superior, uma régua visual com 12 miniaturas, cursor arrastável e ações grandes Dividir, Aparar, Remover. Ação Pronto retorna ao editor principal; ajuste preciso, mover, excluir clipe e refazer ficam no menu secundário.
- **Recorte visual:** alças roxas escolhem o que manter; alças amarelas escolhem o que remover. A remoção do intervalo pede confirmação, divide a mídia sem regravar o original, remonta a sequência, mantém a transição na borda final e ajusta horários globais de legendas e PiP.
- **Segurança e compatibilidade:** undo/redo de até 15 passos em memória, mínimo de 250 ms por trecho, proibição de apagar o único clipe inteiro e persistência em schemaVersion 4. Áudio vinculado a clipe mantém referências; MP4 final ainda depende de validação real.
- **Regressão:** testes do núcleo e controle visual adicionados. Sintaxe e estrutura verificáveis localmente; CI Gradle e teste no Android são obrigatórios antes de declarar funcionamento aprovado.

# ALStudio · versão 0.1.170 (05/11/2026)

- **Correção CI143:** `StaticImageClip.kt` declara `@androidx.annotation.OptIn(UnstableApi::class)` na função `ClipMediaItems.playback`, que chama `MediaItem.Builder.setImageDurationMs`. Corrige especificamente `UnsafeOptInUsageError` encontrado em `:app:lintDebug` do workflow **Gerar APK 143** (0.1.169).
- **Sem mascarar diagnósticos:** lint permanece ativo, sem baseline, supressões globais ou `abortOnError=false`.
- **Compatibilidade:** a função Imagem/Capa 0.1.169, editor, projeto JSON schemaVersion 4, Estúdio, Gemini, Redes Sociais e cinco APKs Release são preservados. Versão 0.1.170, versionCode 171.
- **Validação:** execução local do contrato para opt-in, testes estruturais e sincronização; compilação Gradle/Lint e teste do MP4 no aparelho ainda precisam ser executados na nova versão.

# ALStudio · versão 0.1.169 (05/11/2026)

- **Fotos como clipes principais:** no editor, a opção **Imagem** abre o seletor do Android (SAF), valida JPG/PNG/WebP/HEIC/HEIF/BMP, limita arquivo a 24 MiB e imagem a 24 megapixels, permite definir de 1 a 30 segundos e inserir como capa no início, antes/depois do trecho selecionado ou no fim, sem alterar arquivo original.
- **Prévia/edição:** foto na mesma faixa Vídeo dos demais clipes, com rótulo próprio e miniatura; tocar nela abre opções para alterar duração, duplicar, mover ou excluir. Prévia Media3 usa `MediaItem.Builder.setImageDurationMs`; captura de quadro de origem fica desabilitada em foto. Tela Duração usa amostragem de bitmap em IO.
- **Exportação real via Media3 Transformer:** imagem via `EditedMediaItem.Builder.setFrameRate(30)` com duração configurada, mantidos efeitos de vídeo e áudio de fundo. Extrator e reconhecimento de fala ignoram trechos de foto sem áudio, mas preservam a duração no deslocamento das legendas. **Falta testar MP4 e sincronismo em Android real; testes estruturais não substituem build**.
- **Sincronização:** ao inserir/resimensionar uma foto, os elementos com tempo absoluto posteriores (legendas com tempo por palavra, PiPs e áudio extra global) avançam junto com os clipes. Trilhas de áudio vinculadas a ID de clipe seguem o deslocamento automaticamente. Música global mantém início no zero. Elementos cujo intervalo cruza o ponto de inserção podem exigir revisão manual.
- **Compatibilidade:** `Clip.isImage` e `imageMimeType` opcionais no JSON (defaults para vídeo), schemaVersion 4 mantido. Preservar projetos legados, recursos do Estúdio, Gemini, Redes Sociais, cinco APKs Release e versionCode 170. Fotos dependem da permissão de leitura SAF ainda válida; arquivo movido/excluído fora do app precisará ser relocalizado.

# ALStudio · versão 0.1.168 (05/11/2026)

- **Meta oficial, sem App Secret:** cliente Facebook Login SDK 19.0.0, autorização pelo Android sob toque, consulta `/me/accounts` e vinculação visual da Página cadastrada. Os IDs são públicos e persistidos; tokens de Página ficam apenas em memória e a sessão do usuário é gerida pelo SDK. A ação "Desconectar Meta" revoga a sessão local do SDK, sem excluir as fichas do ALStudio.
- **Publicação com sessão Meta:** autorização separada de `pages_manage_posts` para publicar; se a permissão existir e a Página estiver autorizada na sessão, dispensa colagem do token temporário no diálogo, ainda exigindo confirmação e estado UPLOAD_REVIEW antes do primeiro POST. Modo de token manual preservado como alternativa.
- **Configuração da Meta:** `META_APP_ID` e `META_CLIENT_TOKEN` opcionais no workflow, validados como IDs públicos no Gradle. Sem valores, o botão de login fica desabilitado e a publicação assistida continua disponível. App Secret é proibido no APK. Registre os hashes reais da assinatura Android e solicite revisão de `pages_show_list`, `pages_read_engagement`, `pages_manage_posts` nos produtos Meta. Não declarar produção habilitada sem aprovação.
- **TikTok:** central explica que Login Kit exige domínio verificado com HTTPS, certificado de assinatura e um backend próprio para troca de código por tokens, sem armazenar `client_secret` no cliente. A chave pública `TIKTOK_CLIENT_KEY` é opcional e não realiza login sozinha. Modo avançado de token temporário e status continuam disponíveis; OAuth TikTok integrado ainda pendente.
- **Compatibilidade:** não muda schema social 1 nem VideoProject schema 4, Editor, Gemini, Wizard ou o OAuth YouTube. Mantém 5 APKs Release e versionCode 169. A presença do SDK adiciona dependência a validar no CI; build, login, publish e visual Android real não foram executados localmente.

# ALStudio · versão 0.1.167 (05/11/2026)

- **Facebook Página:** vínculo de ID público confirmado pela Graph API v26.0 usando um token OAuth de Página inserido apenas para aquela sessão; START → upload binário → FINISH de Reel, cada envio exige consentimento e a conta deve corresponder à Página vinculada. Recebimento da API não garante processamento/público.
- **TikTok:** consulta oficial `creator_info` antes do envio para mostrar identidade, opções de privacidade e restrições de interação; seleção consciente, marcação opcional de conteúdo criado com IA, upload `FILE_UPLOAD` dividido em blocos, e consulta manual do status via `publish_id`.
- **Segurança:** o token OAuth é inserido no modo avançado, não persistido nem exportado; não há App Secret no APK, nem troca automática de tokens ou reenvio silencioso. A conexão não é login OAuth integrado, e o usuário deve obter token autorizado externamente. `UPLOAD_REVIEW` é gravado antes de qualquer POST; falha incerta exige inspeção da plataforma. `REMOTE_SUBMITTED` NÃO é confirmação de publicação pública.
- **Contas e compatibilidade:** perfil pessoal Facebook e Kwai permanecem manuais. `remotePageId` opcional não altera o schema social 1 nem `VideoProject` schemaVersion 4. Migração de cadastros 0.1.165/166, Gemini, Editor, Wizard e YouTube preservados. Metadados, fluxo de cinco APKs Release e versionCode 168 sincronizados.
- **Configuração externa:** Meta exige permissões aprovadas `pages_manage_posts`, `pages_read_engagement`/`pages_show_list`; TikTok exige `video.publish` e auditoria para visibilidade pública. No modo atual, tokens são fornecidos por ação, NÃO existe autenticação persistente nem OAuth integrado Meta/TikTok. Não publicar sem permissões reais.
- **Limites e testes:** nenhum token real, publicação real ou build Android foi validado nesta sessão; o cliente inclui testes de contrato, parser Kotlin, testes instrumentados pendentes e checagens de integridade do pacote. Upload depende de disponibilidade do serviço, formatos aceitos e rede estável; nunca presumir vídeo publicado.

# ALStudio · versão 0.1.166 (05/11/2026)

- **YouTube OAuth:** integração opcional com o AuthorizationClient do Google Play services (escopos `youtube.upload` e `youtube.readonly`). Vincular ID público do canal depois de consulta real e confirmação; nenhum token salvo/exportado.
- **Enviar ao YouTube:** botão por publicação preparada, confirmação individual, privacidade Privado/Não listado/Público (privado por padrão), inicialização de sessão recuperável e envio em blocos de 1 MiB. Sem envio automático de múltiplos destinos nem repetição cega após falha.
- **Status e métricas:** registrar `UPLOAD_REVIEW` antes do POST e `CONFIRMED_BY_API` somente quando API confirmar ID de vídeo. Atualizar métricas sob demanda com origem `youtube_api`, sem misturar valores manuais.
- **Compatibilidade:** campos novos opcionais em contas/publicações/métricas; JSON social ainda schema 1, projetos de vídeo `schemaVersion=4` e biblioteca do Estúdio preservados. Meta, TikTok e Kwai mantêm compartilhamento assistido; sem prometer upload automático.
- **Configuração externa necessária:** habilitar a YouTube Data API v3 e cadastrar OAuth Android com package `alsistemas.alstudio` + SHA-1 da assinatura realmente usada; Google Play services no aparelho. Requer consentimento da conta e cotas do projeto Google Cloud.
- **Limites:** uploads acontecem com a tela de publicação ativa. Após interromper a sessão ou erro inconclusivo, o app exige verificação manual no YouTube Studio; nesta versão não persiste URI sensível de retomada. Build Android, OAuth real, compatibilidade de API e upload com conta autorizada ainda não foram executados localmente.

# ALStudio · versão 0.1.165 (05/11/2026)

- **Redes Sociais:** nova aba no rodapé da Home, de Projetos e de Ajustes com cadastro local independente de TikTok, YouTube, Kwai, Facebook Página e Facebook Perfil. O cadastro não significa que a conta está autenticada.
- **Após exportação:** opção Publicar nas redes para o exportador tradicional e Animar Imagens. Escolha do MP4 pelo SAF, múltiplos destinos, descrição/hashtags comuns, compartilhamento manual individual e histórico persistente. Abrir o seletor não confirma postagem.
- **Histórico e métricas:** estados preparada/compartilhamento aberto/publicação confirmada manualmente; ligação por vídeo e destino; visualizações, curtidas, comentários e compartilhamentos apenas quando informados. Nunca confundir números manuais com dados oficiais.
- **Central de APIs e Contas:** acesso às chaves Gemini existentes, links oficiais de desenvolvedor e exportação/importação SAF de cadastros sem credenciais, URLs ou tokens. Testes de API e uploads diretos dependem de OAuth/permissões oficiais, ainda não implementados.
- **Segurança:** catálogo JSON privado com AtomicFile, preservação de arquivo corrompido, verificação de URLs HTTPS, sem tocar em VideoProject schemaVersion 4 e sem criar serviços/contas falsas. Nenhum envio de vídeo ou chamada de rede automática.
- **Validação:** verificações estruturais/PSI e instrumentados incluídos. Build Android/execução de OAuth e publicação real permanecem pendentes de ambiente e credenciais autorizadas. Detalhes em `docs/VALIDATION_0.1.165.md`.

# ALStudio · versão 0.1.164 (05/11/2026)

- **Wizard em cinco etapas:** novo projeto abre primeiro o estilo visual; depois personagens, cenários, montagem dos clipes e exportação para Flow. Cada tela foca uma tarefa, com navegação e autosave.
- **Sugestões imediatas sem API:** alienígena, pessoa, animal, fruta, robô, objeto animado e cenários. Fichas com nome e aparência em destaque; roupa, voz e objetos opcionais.
- **Biblioteca entre histórias:** personagens, cenários e estilos podem ser salvos e reutilizados; imagem opcional da galeria com cópia privada. Exportação ZIP inclui referências importadas.
- **Gemini opcional:** enriquecer individualmente personagem ou cenário após confirmação, com revisão antes de aplicar; sem chamadas pagas automáticas.
- **Cena = clipe:** editor oferece personagens cadastrados e seleção de quem fala; imagem inicial opcional, prompt preparável sem IA. Compatibilidade dos rascunhos v1 e projetos de vídeo schemaVersion=4.
- **Validação:** testes locais estáticos e de integridade não substituem build Android/uso real das APIs; ver `docs/VALIDATION_0.1.164.md`.

# ALStudio · versão 0.1.163 (05/11/2026)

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
**Gemini 0.1.156:** recuperação local e manual de legendas e descrição geradas, com checkpoint atômico temporário privado e validação por fingerprint; chamadas interrompidas não são repetidas automaticamente. Diagnóstico de erros categorizado e consumo agrupado por operação no painel Gemini. Sem alterar chaves, mídia de origem, projetos JSON (schema 4) ou exportação. Build Android e testes reais pendentes.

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
**Vozes IA:** agora permite favoritagem local das vozes Gemini, filtro de favoritas, nome amigável no seletor geral e porcentagem real por WAV finalizado em lote. Durante cada chamada individual, o progresso permanece indeterminado porque a API não fornece avanço parcial; nenhuma cota é estimada por quantidade de chaves. As chaves, legendas e a timeline não foram alteradas.
**CI128 — Publicação corrigida:** o workflow 128 passou em build/testes/Lint e verificou cinco APKs, mas a publicação foi rejeitada pela API GitHub porque as notas completas excedem 125.000 caracteres. O workflow gera notas curtas da versão atual sem apagar CHANGELOG/RELEASE_NOTES, testa o limite e atualiza notas de Releases existentes. Não altera o funcionamento Gemini ou a exportação de vídeo. Publicação v0.1.152 em CI ainda pendente.

# ALStudio · versão 0.1.151 (05/11/2026)
**Gemini 0.1.151:** novo painel de previsões locais por projeto/modelo/função, com médias de tokens de operações bem-sucedidas (mínimo 5 amostras) e limites RPM/TPM de entrada/RPD informados pelo usuário a partir do AI Studio. Não é uma consulta de saldo oficial; eventos antigos sem projeto não são atribuídos retroativamente. Dicas antes de gerar voz, legenda, descrição e Flow. Failover autorizado após HTTP 429 com pausa por projeto e modelo, sem mudar segurança das chaves. Compilação Android e testes de API reais pendentes.

# ALStudio · versão 0.1.150 (05/11/2026)
**CI126:** teste JUnit da exportação corrigido para reconhecer 480p como resolução válida desde a v0.1.147. O teste ainda rejeita resoluções não suportadas; nova regressão cruza a lista aceita pelo coordenador, pela UI e pelo JUnit. Não altera o comportamento da exportação. Código-fonte v0.1.150 / versionCode 151; confirmação Gradle completa depende do CI.

# ALStudio · versão 0.1.149 (05/11/2026)
**CI125:** correção de compilação Kotlin do painel Gemini: `Icons.Default.LockOutline` não é resolvido pela configuração atual de Material Icons; troca por `Icons.Default.Lock`. Nenhuma mudança no armazenamento de chaves, no layout funcional ou na geração de áudio. v0.1.149 / versionCode 150. APK depende do CI Android.

# ALStudio · versão 0.1.148 (05/11/2026)
**Gemini v0.1.148:** redesenho real da configuração de API: cabeçalho com status e campo protegido, atalhos de seis ações na barra compacta, cartões de chaves com selo de ativa, cadastro/edição em janela personalizada em vez de formulário comprido, alternância 429 com ajuda expansível e indicadores de consumo local com histórico estruturado. A troca de chave, a confirmação de cópia/exportação, os limites e a geração Gemini continuam inalterados. Validar composição/rolagem no APK Android.

# ALStudio · versão 0.1.147 (04/11/2026)
**Exportação v0.1.147:** novas resoluções econômicas 360p e 480p além de 720p e 1080p, opções maiores; progresso do Media3 explicado sem prometer velocidade linear. Tela final de vídeo salvo compacta, com ações Gerar descrição, Gerar com IA e Compartilhar; descrição, hashtags, consulta de modelos e consentimento Gemini somente em janela própria, sem envio do MP4 à IA. Build Android pendente.

# ALStudio · versão 0.1.146 (04/11/2026)
**Google Gemini v0.1.146:** página de API compacta, seis ações numa barra, botões de 8–9 dp de raio, chave com status protegido, cartões expansíveis para segurança e múltiplas chaves e indicadores locais de uso. Sem alterar segurança, tráfego TTS ou projetos.

# ALStudio · versão 0.1.145 (04/11/2026)
**Vozes IA v0.1.145:** seletor de voz Gemini com janela ampla e responsiva, filtros de gênero/timbre sem corte lateral, pesquisa sempre visível e lista mais densa com destaque da seleção atual.


**Vozes IA v0.1.144:** sincronização assistida com análise de conflito, ajuste local moderado de WAV que preserva o original, regeneração por ritmo confirmada, catálogo filtrável por características reais e botões compactos.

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
**Versão atual: 0.1.138**

- CI115: testes de karaokê não fixam mais versionCode/versionName de uma versão histórica; o código de vídeo e legendas permanece intacto.

- Legendas: Desfazer movido para a barra principal, tempo duplicado removido da barra do player e cabeçalho da linha do tempo mais compacto.
- Mudança focada em ergonomia; não altera formato dos projetos nem exportação.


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

# ALStudio · versão 0.1.134 (04/11/2026)

## Legendas · Karaokê com sincronização manual

- Na edição individual, **Sincronizar** permite distribuir tempos por palavra como ponto de partida **explicitamente estimado**, selecionar palavras e ajustar a divisão por 0,1 s ou digitando horários. Não realiza detecção de voz; horários vindos de ASR não são substituídos sem ação.
- Na prévia de 3 s, horários absolutos são escalados para a demonstração mantendo pausas; no modo duração real, mantêm a proporção original. A confirmação ativa o karaokê sem alterar textos, cor, posição ou IDs.
- Limite de edição manual: 40 palavras e duração mínima de 60 ms por palavra. Projetos JSON antigos (`schemaVersion=4`) permanecem compatíveis. O vídeo exportado e a sincronização efetiva com áudio exigem teste Android.

# ALStudio · versão 0.1.133 (04/11/2026)

## Legendas: inconsistências corrigidas e efeitos novos

- No modal **Editar todas**, os grupos Estilo, Animação e Posição são independentes; agora há opção separada para copiar cores de **palavras iguais**, sem misturar índices entre frases. As demais palavras mantêm suas cores.
- Texto de confirmação e desfazer descreve os grupos realmente aplicados; sem seleção, o aplicativo orienta o usuário.
- A prévia de animação não inventa texto quando um quadro está vazio; permite **Pausar**, **Reiniciar** e testar o ritmo em **3 s** ou na duração da legenda.
- **Nove efeitos adicionais**: subir, descer, entrar pela esquerda/direita, palavra por palavra, elástico, flutuar, balançar e tremor suave. **Dez estilos prontos adicionais**, totalizando 22. Efeitos organizados em Entrada / Texto / Movimento.
- As curvas de movimento são compartilhadas entre Compose e Media3, com deslocamento horizontal aplicado nas duas saídas. A equivalência visual exata depende de teste em aparelho Android.
- Projetos antigos preservados (`schemaVersion=4`), com novos IDs de efeito opcionais e normalização compatível. Sem serviços externos, sem mudança no motor de mídia.

# ALStudio · versão 0.1.132 (04/11/2026)


## Correção do workflow 110 · v0.1.132

- Compilação Debug/Release: import `horizontalScroll` restaurado ao painel Gemini e retorno de `countTokens` marcado com `return@withContext`.
- Contrato CI110 previne regressões; histórico, estimativas, failover e proteção das chaves mantidos. Compilação Android ainda requer validação em CI.

## Monitor Gemini de tokens · v0.1.131

O painel Configurações > Google Gemini > Consumo da IA registra somente consumo **informado pela API** e tentativas locais, com consulta por projeto/modelo e opção Limpar histórico. Antes de descrição, Flow, narração ou legendas, mostra aviso simples e previsão limitada. Em descrição e Flow, `countTokens` é opcional por toque. Isso não oferece acesso ao saldo de créditos nem calcula preços de faturamento automaticamente. Não transmite dados de mídia fora das gerações explicitamente autorizadas. Ver `docs/GEMINI_USAGE_MONITORING.md`.

## Recursos da v0.1.130

- **Múltiplas chaves Gemini:** até oito credenciais AES-GCM/Android Keystore, cada uma com nome, identificador do projeto Google Cloud, seleção de ativa, edição e exclusão confirmada.
- **Alternância opcional:** após erro HTTP 429 RESOURCE_EXHAUSTED, pausa o projeto por dez minutos e tenta, no máximo uma vez por outro projeto identificado e não pausado, sem retentar erro de cobrança, autenticação ou indisponibilidade. Exige consentimento explícito.
- **APIs conectadas:** narração TTS, transcrição de legendas, geração de descrições e refinamento de cenas Flow utilizam o mesmo gerenciador; a operação autorizada pelo usuário não roda em segundo plano.
- **Limites e segurança:** as cotas são por projeto Google Cloud e não por chave; cadastrar duas chaves do mesmo projeto NÃO duplica cotas. O app não cria contas nem projetos e não garante créditos. IDs são informados pelo usuário e não são comprovados automaticamente; usar apenas projetos autorizados, respeitando termos e orçamento. O backup do Android exclui credenciais.
- **Compatibilidade:** chave única anterior preservada; nenhuma modificação nos vídeos, projetos ou sistema Media3. Faltam Gradle/Android CI e teste com projetos reais distintos antes de declarar a alternância operacional.


A Home ganhou três cartões azuis compactos, com ícones e funções independentes: **Novo projeto**, **Animar fotos** e **Prompts Flow**. Os três ficam lado a lado, na mesma linha, sem tela intermediária. O cabeçalho foi reduzido e as edições recentes têm um estado vazio explicativo e um atalho Ver todos quando há projetos. A prévia em Sobre continua reutilizando os mesmos componentes, com cliques desabilitados. Não altera o motor de vídeo, armazenamento, schemaVersion=4, assinatura ou as cinco saídas APK do CI. Build Android e validação visual em aparelho ainda pendentes.

## Versão 0.1.128 · versionCode 129 (04/11/2026)

A exportação agora usa controles compactos com ícones e ações rápidas para destino, 9:16, resolução e compressão. A prévia local foi mantida em painel expansível com guias opcionais para legenda e elementos de interface; há exemplos visuais de Mostrar tudo vs Preencher. O resumo estimado e Salvar ficam no rodapé fixo. Sem alterações no motor Media3, projeto JSON, assinatura ou formatos. Ainda exige build Android e teste físico para confirmar a composição visual.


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

- Corrigido o seletor Gemini para não confirmar uma voz previamente marcada quando ela estiver oculta pelo filtro Femininas/Masculinas ou pela pesquisa. Trocar o filtro limpa uma escolha incompatível; somente uma voz visível pode ser confirmada.
- O círculo de seleção (radio) também responde ao toque, assim como a linha, e o cartão indica claramente a escolha.
- Botão **Ouvir voz marcada** no seletor permite escutar a voz escolhida antes de confirmar. Usa cache local quando disponível; caso contrário exige confirmação explícita de possível consumo de cota antes de chamar o Gemini. A prévia não altera a seleção confirmada, nem cria faixa de áudio.
- Confirmar voz mantém o comportamento anterior: retorna ao editor de vídeo e retoma a prévia sem gerar narração automaticamente. A geração da narração e a inclusão na timeline continuam exigindo confirmações independentes.
- Limite de validação: testes Kotlin isolados e checagens estáticas não garantem timbre feminino no áudio real; requer teste com chave Gemini no Android e build no GitHub Actions.

## Versão 0.1.106 · versionCode 107 (02/11/2026)

- O catálogo de vozes do Gemini foi redesenhado: cartões compactos com nome legível, resumo curto em português, campo de busca e filtros Todas/Femininas/Masculinas baseados somente nos metadados recebidos da API.
- Nome original, ID, descrição em inglês e metadados detalhados aparecem somente em **Detalhes**, com expansão sob demanda; outras vozes continuam acessíveis pela rolagem.
- Ao abrir Escolher voz, a janela de narração fica temporariamente oculta, evitando dois diálogos sobrepostos. Cancelar volta à narração sem aplicar escolha; Confirmar voz retorna ao editor e retoma o vídeo sem sintetizar automaticamente.
- Preservados seleção explícita, cache de amostras, reutilização de legendas, geração com confirmação, atualizações pelo GitHub e ferramentas de Animar Imagens. Teste real no Android pendente.

## Versão 0.1.105 · versionCode 106 (02/11/2026)

- **Animar Imagens:** prévia principal agora decodifica a imagem real via MediaStore/SAF, preservando proporção e orientação EXIF, em vez de usar miniatura quadrada solicitada em 640 px.
- Painel principal mais alto especialmente em 9:16; botão **Ampliar** oferece inspeção maior do enquadramento com o mesmo movimento e composição do editor.
- Seletor **Nitidez:** Rápida (720), Equilibrada (1280) e Alta (1920 pixels no lado maior), sem interpolar imagens originais pequenas e sem modificar opções do MP4 exportado.
- Memória limitada por amostragem, leitura assíncrona e bitmap único por foto; testes estruturais não substituem avaliação física de fluidez e nitidez no aparelho.

## Versão 0.1.104 · versionCode 105 (02/11/2026)

- Em **Atualizações pelo GitHub**, falhas antes ocultas agora aparecem com categorias concretas (DNS, rede, SSL, HTTP e JSON). O app preserva a privacidade: não mostra tokens, dados da requisição ou caminhos internos.
- **Abrir Releases no navegador** permite verificar manualmente o acesso ao repositório configurado. Repositórios privados não são consultáveis anonimamente pela API.
- Atualização automática significa apenas **verificação**; download e instalação continuam sob confirmação.

## Versão 0.1.103 · versionCode 104 (02/11/2026)

- Confirmar uma voz no catálogo agora fecha a janela de narração e retorna à prévia do vídeo no editor, retomando a reprodução no cursor existente.
- O rascunho da narração (texto, voz, catálogo, modelo e estilo) permanece em memória enquanto o mesmo projeto estiver aberto; tocar em confirmar voz não gera áudio nem adiciona trilha ao vídeo.
- Lista de vozes usa linhas clicáveis com botão de seleção, evitando cortes de texto da interface anterior. Nenhuma credencial ou áudio é persistido no rascunho.
- Continua necessário voltar em Áudio → Gerar por IA, confirmar a geração e confirmar a inclusão na timeline para ouvir a voz nova no vídeo. Não há cópia de áudio sem confirmação.
- Testes locais e validações do ZIP não substituem build Android nem teste no aparelho.

## Versão 0.1.102 · versionCode 103 (02/11/2026)

- Diagnóstico explícito na janela Narração com IA: consultar/diagnosticar vozes só por toque, indicar filtro pt-BR, fallback e falhas HTTP/SSL/rede sem mostrar a chave ou legendas. Busca geral após filtro vazio ou rejeição HTTP 400/422; erros de autenticação/cota não disparam retry desnecessário.
- Novos testes automatizados do catálogo com respostas simuladas (execução completa no Gradle pendente; 9 verificações Kotlin isoladas passaram). A consulta não sintetiza áudio nem escolhe voz. Requer compilar no GitHub Actions e testar com a chave real para identificar a causa específica no aparelho.

## Versão 0.1.101 · versionCode 102 (02/11/2026)

- Corrige os dois testes do workflow 85: `HomeAboutVersionContractTest` agora compara Sobre/Novidades com `BuildConfig` em vez de número de versão fixo; a documentação da prévia da Home é buscada no histórico, não apenas no release corrente.
- Testes de sincronização de metadados e verificações estáticas passam a aproveitar os valores atuais do Gradle, evitando versões antigas em asserts. Consulta de atualizações pelo GitHub e confirmações permanecem como na v0.1.100.
- Fonte preparada; a compilação completa Android e o teste real de atualização precisam ser executados no GitHub Actions/aparelho.

## Versão 0.1.100 · versionCode 101 (02/11/2026)

- **Atualizações GitHub Releases**: consulta online ao iniciar o aplicativo ou ao voltar para primeiro plano (com intervalo mínimo de um minuto para evitar excesso de chamadas), inclusive pré-releases, sem download automático. Se houver versão mais recente com APK universal, mostra diálogo; em Configurações → Atualizações pelo GitHub há consulta manual, dados da Release e confirmação para baixar e instalar.
- **Origem confiável**: desde v0.1.337, builds locais e do GitHub Actions consultam o canal fixo `drilemoz/ALStudio`. Nenhuma chave GitHub é exigida, não há consulta sem repositório configurado.
- **Segurança**: HTTPS, apenas asset universal oficial, SHA-256 da API, versão superior/mesmo pacote e instalação via Android com confirmação. Certificado precisa ser o mesmo do APK anterior. **CI bloqueia Releases sem os quatro Secrets de assinatura persistente** (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). Sem digest não faz download interno.

## Versão 0.1.99 · versionCode 100 (01/11/2026)

- Tela **Sobre**: teste visual da Home com os **mesmos componentes** de Criar projeto e Animar Imagens, mas ações desabilitadas para não alterar dados. Home e Sobre exibem versão pela mesma fonte `AppReleaseNotes`.
- Identificação para o **GitHub Manager**: `github-manager.json`, `app_identity.json` e `VERSION` na raiz. O validador bloqueia versões divergentes antes da publicação.
- Teste Android instrumentado de Home/Sobre adicionado; depende de emulador/aparelho para execução real.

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

## v0.1.91 — Galeria horizontal, presets animados e cache de áudio

- Opções visuais de legendas organizadas em rolagem horizontal finita, inclusive cores, fontes, alinhamentos e animações. Galeria de 12 cartões compactos animados.
- Escolha de modelo também define uma animação real; adicionados Bounce, Pulsar e Zoom reverso à prévia e exportação baseadas em SubtitleAnimations.frame.
- Novas transcrições Vosk/Gemini usam tamanho inicial de 20 sp em lugar de 30 sp. Controle 12–30 sp na revisão antes de aplicar; legendas antigas inalteradas.
- Áudio WAV reutilizável em cache privado para chamadas Gemini equivalentes, com hash de clipes/cortes, verificação de comprimento, retenção máxima de 3 horas e limpeza limitada. Nova chamada de API continua necessária.
- Ajuda de posicionamento movida para ícone na linha do tempo; menos texto persistente na tela.
- Build Gradle/Android e testes de exportação e API em dispositivo pendentes.

## v0.1.90 — Ferramentas e IA nas legendas

- Corrigida regressão do `SubtitlePresentationTest`: presets sem configuração explícita de sombra preservam o valor personalizado.
- Barra de ferramentas compacta, cantos de 8 dp, exportação SRT/TXT, e exclusão em lote com confirmação e desfazer.
- Reconhecimento Gemini 3.5 Transcribe opt-in, usando chave já cadastrada; extrai somente áudio temporário dos recortes do projeto, recebe horários por palavra, revisão antes de aplicar.
- Modo offline Vosk preservado; sem envio automático, respeitando limites/cota e `schemaVersion=4`.
- Build completo e testes de aparelho pendentes.

## v0.1.89 — Legendas expressivas e navegação

- Galeria de 12 presets com miniaturas, contorno, sombra, fontes nativas, itálico e cores de destaque.
- Escolha de cor por palavra; texto e cores persistem sem rede e sem afetar mídias originais.
- Novas legendas automáticas do Vosk preservam tempos reais das palavras para karaokê; legendas antigas continuam com aproximação temporal.
- Prévia Compose e MP4 Media3 aplicam a mesma regra de seleção de palavra e as cores de cada trecho.
- Voltar em Animar Imagens leva à Home, mesmo quando aberto pelo editor; mudanças não salvas continuam exigindo confirmação.
- `schemaVersion` 4 inalterado. Compilação Android e fidelidade visual aguardam execução no GitHub Actions/dispositivo.

## v0.1.88 — Salvamento e segurança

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

- **Configurações:** Gemini é um item clicável igual às demais categorias. Página dedicada para chave criptografada, seis ações em grade de duas colunas, campo com olho e painel de resultado do teste, sem expor a credencial salva.
- **Editor > Áudio:** botão **Gerar por IA** abre um pop-up com editor de narração, modelo, voz, estilo, geração, prévia, player e adição à timeline. O formulário não ocupa mais a tela de áudio.
- **Vozes:** catálogo retornado pela API pesquisável por nome ou ID, sem exibir descrições longas em inglês na tela principal. Os códigos reais seguem intactos na requisição; a prévia pode consumir cota.
- **Compatibilidade:** backend TTS, SAF, Keystore, Media3, projetos `schemaVersion=4`, workflows e assinatura mantidos. Build Android e inspeção visual em aparelho ainda pendentes.

## v0.1.76 (versionCode 77) · 31/10/2026

- **Gemini TTS opcional:** Configurações inclui chave pessoal criptografada via Android Keystore, importação `.env`/TXT/JSON, exportação confirmada, teste real de geração e link para AI Studio.
- **Áudio > Narração com IA:** consulta vozes via `GET /v1beta/voices`, suporta modelos `gemini-3.8-flash-tts` e `gemini-3.8-flash-lite-tts` em Interactions; estilos enviados como `speech_metadata.style`.
- **Integração local:** valida RIFF/WAV, salva áudio em `files/gemini_narrations`, reproduz e insere na faixa `audioTracks` do projeto preservando `schemaVersion=4`. Exportação do MP4 via Media3 existente; WAV aceito como entrada pelo Media3, mas composição real deve ser confirmada em aparelho.
- **Privacidade:** gerações enviam somente o texto/voz/estilo/modelo; os demais recursos permanecem offline. Não insira chaves de desenvolvedor em APK distribuído: use um backend. Áudios locais não são automaticamente apagados ao excluir trilhas ou projetos.
- **Validação:** verificações estáticas e testes JVM; API com chave real, Gradle/Android e exportação em aparelho ainda pendentes.

## v0.1.75 (versionCode 76) · 31/10/2026

- O menu Editar clipe agora abre Áudio do clipe: importar, ouvir, volume e aplicar; preserva vínculos nos cortes, divisões, duplicações e reordenação.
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

- **Timeline do editor:** criado `TimelinePlaybackCoordinator` independente de Media3/Compose, compartilhando o mapeamento entre tempo global do projeto e posição de cada clipe.
- **Busca consistente:** botões ±5 segundos, ajuste fino, entrada numérica e barra de progresso usam `seekProjectPosition`, inclusive atravessando as fronteiras entre clipes.
- **Arrasto previsível:** o cursor muda imediatamente durante o gesto e a leitura periódica do player não o substitui até o fim do arrasto.
- **Prévia e reprodução:** restaurar posição salva ao preparar mídia após recriação, publicar `isPlaying` pelo listener do Media3 e soltar o player ao sair da tela.
- **Estado pequeno no ViewModel:** `EditorPlaybackViewModel` mantém apenas projeto ativo e velocidade da prévia (0,25×–2×). Não persiste ExoPlayer/arquivos no `SavedStateHandle`, não altera FPS ou velocidade do MP4.
- **Testes:** mapeamento de clipes, limites, overflow e velocidade; build Android/CI e validação no aparelho continuam pendentes.
- **Compatibilidade:** preservados `schemaVersion=4`, opções de exportação 720p/1080p e componentes das versões anteriores.

## v0.1.63 (versionCode 64) · 30/10/2026
- **Animar Imagens modularizado:** `ImageAnimationTaskViewModel` assume o motor Media3, progresso, cancelamento e confirmação do MP4; a interface só apresenta estados e opções.
- **Reaproveitamento:** mesmo `ExportTaskCoordinator` do exportador principal com tickets de tentativas, fases PREPARING/RENDERING/SAVING e progresso numérico somente quando o Transformer o informa.
- **Concorrência:** instância própria de `ImageAnimationEngine` para cada tentativa, para impedir que a limpeza de um preparo cancelado remova arquivos de outra tentativa. A limpeza durante decodificação é adiada até terminar a operação atual.
- **Rotação:** ViewModel mantém a exportação durante recriação da Activity e as opções visuais são salváveis com valores simples; não recupera trabalho após morte do processo.
- **Compatibilidade:** animação continua offline, PNG temporário sem perdas, H.264 720p/1080p, limite de 80 imagens, formato `schemaVersion=4`, integração com editor e cinco APKs por ABI preservados.
- **Pendente:** build Android Gradle/CI, testes de rotação, cancelamento, salvamento e qualidade MP4 em dispositivo físico. Testes unitários da máquina de estados não provam processamento real.

## v0.1.62 (versionCode 63) · 30/10/2026
- **Exportação com ViewModel:** `ExportTaskViewModel` mantém o estado e o motor Media3 durante recriação da tela; a UI apenas exibe progresso e solicita início/cancelamento.
- **Máquina de estados testável:** `ExportTaskCoordinator` controla preparação, renderização e salvamento; tickets por tentativa ignoram callbacks atrasados, e o progresso só aparece quando informado pelo Media3.
- **Salvamento protegido:** cancelamento só é permitido antes de começar a cópia ao MediaStore. O motor conserva o arquivo temporário até a cópia terminar e retorna o resultado na thread principal.
- **Limites:** a exportação não é serviço em segundo plano, não reinicia automaticamente após encerramento do processo e exige validação em Android real.
- **Compatibilidade:** `schemaVersion=4`, parâmetros 720p/1080p, bitrates, recursos e formatos do projeto permanecem inalterados.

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
- Animar Imagens: ajustes unificados com chips compactos, mesma confirmação de salvamento MP4 usada no editor principal e atalho para continuar editando com áudio, narração, legendas, PiP e cortes.
- Novo **Salvar** no topo guarda a ordem das fotos e opções num rascunho local separado dos projetos de vídeo, retornando à Home ou ao editor de origem. Ao reabrir Animar Imagens, o rascunho é recuperado.
- Voltar com alterações não salvas oferece Salvar e voltar / Descartar / Continuar. O botão permanece disponível após exportações; etapa final de gravação bloqueia saída com explicação.
- Ao renderizar, o rascunho é gravado antes de iniciar o Media3. Arquivos de mídia originais não são copiados nem excluídos.
- Os recursos completos de áudio e timeline continuam no editor existente **após gerar o MP4**; o rascunho de fotos não é um MP4 nem um projeto de vídeo. Teste físico pendente.

## v0.1.51 (versionCode 52) · 30/10/2026
- Animar Imagens: corrigido o NPE do `LinearProgressIndicator` removendo `progress!!` e usando percentual imutável limitado a 0–100%, barra indeterminada quando ausente.
- Prévia com área compacta de 238 dp e proporção preservada, cartões menores, nomes curtos e controles **Ajustes/Animar** lado a lado.
- Alça de arrastar reposiciona a foto durante o gesto e permite rolagem nas bordas, mantendo botões subir/descer/remover e ordem da galeria.
- Identidade ALStudio no progresso, mantendo Media3 apenas no código e nos diagnósticos.
- Novo teste unitário do progresso; compilação Android, exportação MP4 e testes de gesto no aparelho ainda pendentes.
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

# ALStudio 0.1.53

Editor offline Android nativo em Kotlin, Jetpack Compose e Media3.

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


## Correção de build da versão 0.1.36
- O workflow 31 falhou ao compilar Debug e Release: a importação SRT acessava `searchQuery` antes de sua declaração em Compose. A variável foi movida para o escopo anterior ao callback, sem mudança funcional na busca.
- `tools/validate_source.py` agora valida a ordem da declaração e uso no importador SRT, além de verificar os demais recursos.
- Versão sincronizada em Gradle, workflow, empacotamento, tela Sobre, validação e notas de release. Compilação Android após a correção e teste no dispositivo estão pendentes.

## Novidades da versão 0.1.35
- **Prévia com proporção automática:** telas Legendas, Cortar e unir, PiP e Exportar ajustam o quadro ao vídeo vertical, horizontal ou quadrado, sem esticá-lo; altura limitada pela tela. Editor principal também muda a moldura quando a reprodução passa para outro clipe de proporção diferente.
- **Correção das legendas na prévia:** texto respeita a largura real do quadro, reduz a fonte apenas na visualização quando a palavra mais longa não cabe, e mantém a caixa visível. Evita que “Francisco” se parta entre linhas por causa da prévia estreita.
- **Edição preservada:** posição x/y, tamanho escolhido, SRT, tempos e `schemaVersion=4` não mudam. Essa correção não reprocessa o vídeo e não promete identidade de renderização com o MP4 até teste em aparelho.
- **Testes:** novos casos de geometria para retrato, paisagem, quadrado, metadados inválidos e passagem de clipes.
- **Pendente:** compilar no GitHub Actions e comparar prévia/exportação no aparelho.

## Novidades da versão 0.1.34
- **Busca em legendas:** encontre rapidamente textos entre dezenas ou centenas de entradas, sem exigir acentos ou maiúsculas. Mostra total filtrado, permite limpar e mantém a numeração original.
- **Anterior / Próxima:** navegue diretamente entre legendas cronológicas na prévia fixa. Desabilita setas nas extremidades e atualiza seleção e posição do vídeo.
- **Exclusão com confirmação:** exige confirmação antes de remover a legenda selecionada; texto e projeto permanecem intactos ao cancelar.
- **Segurança temporal e importação:** novas legendas não ultrapassam o vídeo; SRT acima de 250 mil caracteres é rejeitado com erro em vez de ser importado parcialmente.
- `schemaVersion=4` preservado. Sem modificação de fontes, vídeo, trilhas de áudio ou processo de exportação.
- **Validação Android:** build CI, comportamento real em aparelho e fidelidade do MP4 continuam pendentes.

## Novidades da versão 0.1.33
- **Legendas compactas:** uma única timeline horizontal com janelas de dez segundos, carregadas sob demanda, substitui as trilhas individuais empilhadas. As posições e durações exibidas usam horários absolutos, incluindo legendas sobrepostas.
- **Prévia fixa no topo:** vídeo Media3/ExoPlayer com reprodução do trecho selecionado e legenda arrastável; ao tocar na legenda, busca seu início sem alterar o MP4 original.
- **Lista enxuta e virtualizada:** número, texto abreviado, horário e ícone de edição. Tocar em uma linha expande somente a legenda ativa, incluindo texto, horários e uma pista de arrasto única para ajustar início, fim e deslocamento.
- **Avançado sob demanda:** fontes, estilos, cores, sombras, contornos, posição fina e copiar aparência para todas continuam disponíveis, mas inicialmente recolhidos.
- Importação SRT, criação e exclusão de legenda, defaults legados, persistência de propriedades e exportação foram preservados. Validação Android completa e teste visual em aparelho ainda pendentes.

## Histórico da versão 0.1.32
- Na tela Cortar e unir, a faixa **Trechos separados** apresenta miniatura, horários e destaque da parte ativa; os cartões rolam horizontalmente e a seleção rola automaticamente até o trecho escolhido.
- **Dividir** seleciona a parte à direita e recupera o cursor no ponto exato da divisão, sem importar novamente o vídeo. Ao reabrir o projeto, o último ponto de divisão permanece disponível.
- Excluir escolhe o trecho vizinho; Desfazer restaura a divisão e o marcador anterior. Transições já configuradas na fronteira de um clipe são preservadas.
- O arquivo de vídeo original não é alterado; salvar o projeto e exportar MP4 continuam separados.
- A lógica tem testes unitários; interface e Gradle Android aguardam validação em dispositivo/CI.

## Histórico da versão 0.1.31
- Editor: ação **Salvar** virou o primeiro cartão na barra inferior de ferramentas. Ao tocar, persiste o projeto local e volta diretamente à tela Home, sem exportar MP4.
- Os cartões da barra inferior rolam horizontalmente, retornando ao primeiro após o último, nas duas direções (lista virtual extensa, iniciada no centro para simular ciclo contínuo). Nenhuma ferramenta foi removida.
- Cortar e unir: sexto cartão **Salvar** após **Excluir** na faixa de ações com rolagem lateral. Salvar confirma também um corte ainda não aplicado, se início/fim forem válidos, e retorna diretamente à Home; um intervalo inválido exibe aviso e não sai da tela.
- A saída **Exportar** continua separada do salvamento do projeto editável. O arquivo original não é modificado.
- Testes estruturais e testes unitários da nova lógica foram adicionados. Compilação Android e verificação visual no aparelho ainda estão pendentes.

## Versões e ferramentas
- `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`.
- `versionName = 0.1.53`, `versionCode = 54`.
- Kotlin 2.1.21, AGP 8.10.1, Gradle 8.11.1, JDK 17.
- Media3 1.10.1, ExoPlayer e Transformer para composição H.264/AAC.
- O editor não exige conta; somente o download opcional do modelo de legendas automáticas exige internet. A biblioteca PiP solicita acesso às fotos/vídeos do Android, integral ou parcial conforme consentimento; o seletor de documentos continua como alternativa.

## Telas
- Início, Projetos, Editor, Cortar/Unir, PiP, Áudio, Transições (corte direto, fade preto e fade branco), Exportar MP4.
- Configurações, Geral, Tela e Sobre são **telas**, não pop-ups.
- Ícone azul integrado a `mipmap-*`; original também em `design/icone-alstudio.png`.

## Ajustes herdados da versão 0.1.10
- Quatro ferramentas na mesma linha, painel inferior sem alça, com margens compactas.
- Toque nos horários (prévia/editor, começo e fim de cada PiP) para informar **mm:ss**, **mm:ss.d** ou **hh:mm:ss**; valores validados dentro do vídeo.
- Novo PiP inicia após o término mais tardio dos PiPs anteriores; se o vídeo acaba, pergunta antes de permitir coincidência temporal.
- Aviso de conflito espacial-temporal: reorganizar, manter sobreposição com confirmação ou cancelar. Aprovação é persistida por PAR de PiPs, não aplicada indiscriminadamente.
- O tempo final do vídeo principal não é editado pelo campo de busca; esse campo move somente o cursor. Para aumentar a duração, edite/adicionar vídeos no projeto.

## Histórico v0.1.12: corte mais direto e controles compactos
- Miniaturas imediatamente abaixo do vídeo, **sem RangeSlider sobre as imagens**. Cada miniatura é tocável para saltar ao ponto aproximado; uma única barra separada permite ajuste fino.
- Removido o campo separado “Ir para”. O campo **Tempo** fica ao lado da reprodução e, a cada valor válido digitado com a máscara `mm:ss.d`, o cursor já salta, sem botão de aplicar.
- Entradas compactas de início/fim também aceitam digitação direta; somente o botão **Aplicar corte** modifica o projeto.
- **Marcar fim não é desativado silenciosamente:** quando o cursor não está após o início por pelo menos 250 ms, um aviso explica como resolver.
- Dividir, Desfazer, Anterior, Próximo e Excluir estão juntos em uma linha com ícones e rótulos pequenos. Dividir produz dois trechos na sequência; setas reordenam clipes quando há mais de um.
- Desfazer recupera a última alteração aplicada aos clipes nesta sessão: aplicar corte, dividir, mover ou excluir. Os arquivos originais permanecem intocados.
- Continua pendente validar compilação Android e testar reprodução, miniaturas e estados de entrada em hardware real.

## Histórico: 0.1.11: Cortar e unir e horários numéricos
- Tela Cortar e unir com prévia real do vídeo selecionado, reprodução/pausa, saltos de 1 s, cursor de reprodução independente, seis miniaturas carregadas sob demanda e linha do tempo única com seleção de início/fim por marcadores.
- Botões Marcar início e Marcar fim usando o ponto atual; editar os horários tocando no campo e digitando apenas números, com máscara automática `mm:ss.d` (exemplo: `00074` -> `00:07.4`). A máscara também vale para navegação da prévia e duração PiP.
- Aplicar corte grava a edição no projeto sem modificar o arquivo de mídia; Desfazer reverte a última aplicação de corte no clipe enquanto a tela permanecer aberta. Divisão, reordenação e exclusão preservadas.
- Miniaturas em baixa resolução e fora da thread principal para reduzir impacto de memória/fluidez. Prévia, edição temporal e exportação no aparelho ainda dependem de testes de CI e uso real.

## Novidades da 0.1.13: reprodução contínua e velocidade da prévia
- Em Cortar e unir, ExoPlayer repete o clipe automaticamente até o usuário pausar (REPEAT_MODE_ONE).
- Na tela principal de edição, a reprodução percorre todos os clipes e reinicia automaticamente (REPEAT_MODE_ALL).
- Botão compacto para velocidade de prévia: 0,25×, 0,5×, 0,75×, 1×, 1,25×, 1,5× e 2×. Não altera a velocidade nem a duração dos arquivos exportados.
- Áudio e vídeo PiP acompanham a velocidade da prévia principal no editor, mantendo ajuste separado do volume.
- Mini tutorial de 5 passos fica abaixo dos botões de edição de corte.
- Build e teste físico continuam pendentes; Media3 pode limitar decodificadores simultâneos no aparelho.

## Novidades acumuladas até 0.1.30
- Até **4 PiPs por projeto**, com vídeos ou imagens independentes, seleção de camada e opção de adicionar, substituir ou remover.
- Posição, escala 5–90%, duração, volume e silêncio independentes. Áudio desligado em um PiP não silencia os outros.
- Quatro botões quadrados e compactos Posição/Tamanho/Duração/Mídia **na mesma linha**. Cada botão abre um painel **ModalBottomSheet** deslizando da borda inferior, por cima dos controles e ações inferiores, sem alterar a altura ou a posição da prévia. Fechamento por gesto de arrastar, toque fora ou botão; altura máxima de 64% da tela, com conteúdo rolável.
- Mantidos os nove atalhos, escala 5–90% com entrada manual, início/fim e substituição de mídia. Os valores atualizam a prévia; o áudio individual continua fora da janela inferior.
- Prévia de até quatro PiPs ativos no instante do vídeo, edição por arrasto/pinça do selecionado, e faixas de tempo individuais no editor.
- Reposicionamento automático determinístico considerando retângulos, margens e **interseção temporal**. A camada editada recebe prioridade; as demais mudam de posição apenas se necessário. Se não houver espaço, bloqueia a mudança com aviso.
- Projeto JSON com `schemaVersion=4`, campo `overlays[]`, IDs persistentes e **migração de `pip` legado** sem descartar projetos antigos.
- `ExportEngine`: compõe as até quatro sequências visuais e trilhas de áudio independentes. **Compatibilidade real com 4 decodificadores, sincronismo e transparência depende de build e teste em aparelho**.
- Biblioteca de mídia MediaStore por tipo/pasta, alternativa SAF, e demais funcionalidades da 0.1.7 preservadas.

## v0.1.30 · Correção de compilação do contorno das legendas
- Corrigido `MainActivity.kt` para utilizar `StrokeJoin.Round`, enum disponível no Jetpack Compose, no lugar de `PathJoin.Round`, que causou `Unresolved reference` nas compilações Debug e Release do workflow 26.
- A geometria e a espessura do contorno continuam as mesmas. A mudança não altera JSON, presets, áudio, timeline, compatibilidade ou efeitos já configurados.
- Compilação da v0.1.30, lint e publicação dos cinco APKs devem ser confirmados pelo GitHub Actions.

## v0.1.29 · Sombras, entrelinhas e alinhamento das legendas
- Controle individual de sombra diagonal sem desfoque, com deslocamento de 0–6 dp (0 desativa) e cor preta ou branca.
- Espaçamento adicional entre linhas em 100–160% e alinhamento de linhas à esquerda, ao centro ou à direita para legendas com múltiplas linhas.
- A prévia Compose e a composição Media3 receberam o novo estilo, preservando o posicionamento normalizado X/Y. O contorno acompanha o alinhamento escolhido.
- Leitura de projetos antigos usa sombra desligada, espaçamento normal e centro. A ação de copiar aparência transfere também os três novos ajustes, sem alterar IDs, texto, horários ou posição.
- Incluídos `SubtitlePresentationTest` e validações de compatibilidade. Conferir a fidelidade visual no Android e no MP4 exportado antes de considerá-la comprovada.

## v0.1.28 · Fontes e contorno de legendas
- Três fontes locais do Android: Moderna (sans-serif), Serifada e Monoespaçada, sem download de arquivos ou permissão adicional.
- Contorno com intensidade de 0–4 dp e cor preta/branca, aplicável individualmente; prévia Compose com traço sobreposto e exportação Media3 por desenho de borda por linha.
- Os estilos podem ser copiados para todas as legendas sem alterar IDs, horários, conteúdo nem posição no vídeo.
- `SubtitleCue` persiste `fontFamily`, `outlineWidth` e `outlineColor` com padrões sem contorno e fonte Moderna para projetos antigos. Schema v4 preservado.
- A renderização exata, especialmente quebra de linha/alinhamento em fontes diferentes, precisa de teste comparativo em APK e MP4 reais.

## v0.1.27 · Estilos e aparência das legendas
- Cinco presets rápidos: Clássico, Destaque, Ciano, Limpo e Etiqueta, com visualização imediata na prévia e na imagem do vídeo.
- Controle individual de cor, tamanho, fundo (sem fundo/suave/escuro/claro) e negrito. Fundo transparente não cria tarja no MP4.
- A ação **Copiar aparência para todas** pede confirmação e muda somente cor/tamanho/fundo/negrito, sem afetar tempos, IDs, texto ou posição.
- `SubtitleCue` grava `backgroundColor`/`bold` no projeto e adota o aspecto clássico para legendas legadas sem esses campos; `schemaVersion=4` inalterado.
- Renderização real do MP4, fontes e contraste em aparelhos ainda requer testes no CI e no Android.

## v0.1.26 · Legendas editáveis na timeline
- Cada bloco da pista Legenda, na timeline principal, abre exatamente a legenda selecionada, sem depender da ordem de importação SRT.
- Na tela Legendas, cada texto tem sua pista individual: alça esquerda altera início, centro move mantendo duração e alça direita altera fim.
- Ajustes temporais aparecem durante o gesto e são gravados no projeto ao soltar; entradas numéricas de início/fim continuam disponíveis.
- Limites impedem ultrapassar início/fim do projeto e respeitam trechos curtos já importados. Os arquivos originais e a estrutura JSON permanecem intactos.
- O funcionamento visual e a exportação ainda precisam ser validados no Android.

## Compilação e APK
1. Envie os arquivos da pasta extraída para a **raiz** do repositório GitHub.
2. Abra **Actions > Gerar APK ALStudio > Run workflow** ou envie alterações para `main`.
3. O workflow valida código, roda testes, Android Lint e `assembleRelease` com API 36.
4. Ao concluir, o **GitHub Releases > v0.1.30 > Assets** oferece diretamente cinco arquivos `.apk` individuais, sem um Artifact adicional e sem ZIP de distribuição:
   - `ALStudio-v0.1.30-arm32.apk` (`armeabi-v7a`)
   - `ALStudio-v0.1.30-arm64.apk` (`arm64-v8a`)
   - `ALStudio-v0.1.30-x86.apk` (`x86`)
   - `ALStudio-v0.1.30-x86_64.apk` (`x86_64`)
   - `ALStudio-v0.1.30-universal.apk` (qualquer arquitetura suportada)
5. Somente o APK **Release** é publicado. O gatilho por tags `v*` foi removido para impedir segundo build disparado pela tag criada no Release. O GitHub Actions mostra links diretos no resumo.
6. O mesmo `versionCode=31` é usado em todas as variantes; o APK universal não exige conhecer a arquitetura. Apenas um deve ser instalado por vez. O app atual usa majoritariamente código gerenciado e Media3, portanto tamanhos de APK por ABI podem ser muito próximos. **Não presumir que uma variante é menor antes de medir**.
7. O script `tools/package_apks.py` valida os cinco resultados do Gradle por `output-metadata.json`, assinatura, pacote, `versionCode` e SDK; falha se faltar alguma ABI ou houver duplicata. Não escolhe o primeiro APK encontrado.

### Assinatura
Secrets exigidos para assinatura estável: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` e `KEY_PASSWORD`. Não inclua keystore, senhas ou arquivo TXT de Secrets no repositório. Sem Secrets, o script aceita assinatura debug provisória e pode não atualizar versões anteriores.

## Validações e limitações
- Validação estática executada. Testes Kotlin/JUnit, build Android e inspeção em aparelho ainda não foram executados neste ambiente.
- Testes unitários de posicionamento/intervalos adicionados ao projeto para rodar no CI; ainda sem compilação Android local.
- Ainda **não** foi realizado build Android Gradle nesta sessão nem teste em aparelho físico.
- A execução #3 (código 0.1.2) passou em Kotlin/assembleRelease, mas falhou no Lint; a 0.1.3 resolveu opt-in e a 0.1.4 adicionou upload obrigatório em Actions/Releases. O build 7 (0.1.6) falhou especificamente em `MediaBrowser.kt:165` por falta de opt-in Material 3; o build 15 (0.1.14) falhou em `MainActivity.kt` (OptIn Material 3 e escopo de maxWidth); a correção 0.1.15 aguarda nova compilação.
- A prévia de até quatro ExoPlayers de PiP pode apresentar limitação de decodificadores/defasagem em aparelhos reais. A exportação e transparência de imagens PNG também exigem testes.
- Dissolvência real ainda não é suportada. Fade preto/branco foram codificados para prévia/exportador e dependem de teste real. MP3/WAV não estão disponíveis na extração.
- Arquivos escolhidos no seletor do sistema usam URI persistente. Itens escolhidos pela biblioteca MediaStore dependem da permissão de leitura ativa e da existência do arquivo original; retirar a permissão pode tornar o PiP indisponível.

## Histórico
Ver `CHANGELOG.md`, `RELEASE_NOTES.md` e `docs/VALIDATION.md`.

## Novidades da v0.1.14
- Mesma origem horizontal para as faixas Vídeo, PiP, Áudio e Legenda, com cantos discretos em vez de cápsulas. Os clipes recebem menu inferior com Cortar, Duplicar, Mover, Excluir e volume individual, aplicado na prévia e exportação.
- Legendas manuais e importação SRT local. Ajuste de início/fim, texto, cor, tamanho e posição, renderização na prévia e sobreposição temporal no exportador.
- Transições por par de clipes: Corte direto e fade para preto/branco de 250 a 1000 ms. **Não existe dissolvência real** e os fades não reduzem a duração total.
- Extrair áudio de um clipe ou do projeto completo via Media3 (AAC dentro de MP4): salvar extensão M4A ou MP4 pelo seletor SAF e opcionalmente colocar na timeline.
- Áudio extra pode ser salvo em `audioTracks[]`; o campo antigo `music` continua legível. Novo JSON `schemaVersion=4`, preservando as listas de até quatro PiPs.
- **Limites:** não há codificador MP3 ou WAV. Algumas fontes sem faixa de áudio podem falhar na extração, com aviso. GPU, mixagem e combinações de PiPs/transições ainda precisam de build Gradle/CI e teste real.


## Correção da v0.1.15 · build 15

- Corrigido `@kotlin.OptIn(ExperimentalMaterial3Api::class)` nos composables `EditorScreen` e `PipScreen`, usados nos Bottom Sheets. O `@OptIn` AndroidX existente permanece somente para APIs Media3 `UnstableApi`.
- `TimelineRow` captura `maxWidth` em `BoxWithConstraints` antes do `Row` interno, evitando erro de receptor implícito na largura dos clipes.
- Atualizados Gradle, CI, validação de fonte, informações do aplicativo, notas de release e documentação para v0.1.15 / versionCode 16.
- **A validar:** executar Actions build 16 para confirmar compilação Kotlin Debug/Release, lint, APK e comportamentos em aparelho.

## Atualização 0.1.22: build 16 e download por arquitetura
- Logs do build 16: o Kotlin compilou, mas `:app:lintDebug` falhou com `UnsafeOptInUsageError` em chamadas `AspectRatioFrameLayout.RESIZE_MODE_FIT` dentro de lambdas `AndroidView` em `MainActivity.kt` (lint encontrou 3 erros e 39 avisos).
- Chamadas instáveis de Media3 (`resizeMode`, `setShowBuffering`, shutter) centralizadas no helper `previewPlayer`, anotado com `androidx.annotation.OptIn` para deixar explícita a adesão a `UnstableApi`.
- `splits.abi` configurado para quatro ABIs e APK universal. Publicação unificada em Releases, sem Actions Artifacts duplicado ou gatilho por nova tag.
- **Pendente:** compilar e testar 0.1.22 no Actions, confirmar que lint passou e que os cinco APKs instalaram/funcionam nas arquiteturas compatíveis.

## v0.1.22
A tela Transições agora anima uma prévia baseada em quadros reais da junção. Não é reprodução contínua do vídeo nem crossfade.

## v0.1.24 · Recorte e posicionamento das faixas de áudio

- Cada faixa importada/extraída tem ação **Editar corte** na tela Áudio. A entrada e saída do arquivo e a posição inicial na timeline são editadas por controle deslizante e horário numérico.
- Pré-escuta independente do trecho selecionado; **Salvar corte** aplica alterações ou **Cancelar** mantém a faixa anterior. Exige pelo menos 250 ms e impede passar dos limites da fonte/projeto.
- `AudioTrack.sourceStartMs` persiste a posição de entrada no arquivo, por padrão zero em projetos antigos (sem migração destrutiva). Prévia do editor e exportação agora começam na mesma posição da fonte.
- Não inclui waveform, crossfade ou codificação MP3/WAV. Validar compilação e sincronismo de reprodução/exportação no Android.


## v0.1.24 · Timeline de áudio com gestos
- **Editor principal:** faixas extras de áudio são blocos arrastáveis horizontalmente para mover o instante em que começam. A posição é salva no projeto **ao soltar**. Um toque curto abre diretamente a faixa selecionada na tela Áudio.
- **Tela Áudio:** barra visual com **alça esquerda** para adiantar/retroceder o começo do trecho mantendo o término fixo no projeto, **centro** para mover o trecho completo e **alça direita** para ajustar o término da fonte.
- Ajustes gestuais são uma prévia local até o usuário tocar **Salvar corte** na tela Áudio; **Cancelar** abandona essas mudanças. Campos numéricos continuam disponíveis para ajustes finos e trechos muito curtos.
- Os gestos usam os limites da mídia de origem e do projeto (mínimo de 250 ms); não alteram os arquivos de mídia. Prévia e exportação continuam usando `AudioTrack.sourceStartMs`, `durationMs` e `startMs`.
- **Pendente:** execução GitHub Actions (`testDebugUnitTest`, `lintDebug`, `assembleRelease`) e teste físico de gestos, reprodução e MP4.


## v0.1.25 · Posição proporcional das legendas e ajuste fino do cursor
- A prévia do editor agora posiciona legendas proporcionalmente às dimensões **reais do quadro**, usando âncora inferior central como a exportação Media3. O antigo deslocamento fixo em dp foi eliminado.
- Tela Legendas: miniatura do quadro no início da legenda com texto arrastável. A posição é salva **ao soltar**; sliders e setas de 1% completam o ajuste. A miniatura pode estar indisponível se a mídia não for legível.
- Editor principal: passos de ±0,1 segundo e ±1 segundo na timeline para acertar o cursor em períodos curtos; tempos extremos são limitados ao projeto.
- Lógica pura `TimelinePrecision` e `SubtitlePlacement`, com testes de limites e coordenadas. Arquivo original, JSON/schema e comportamento da exportação permanecem intactos.
- Pendente: compilação Android, teste de arrasto em diferentes proporções de vídeo e comparação visual com MP4 real.
