# ALStudio · versão 0.1.474 — Cadastro guiado Pocket TTS

Base exclusiva 0.1.473. No assistente PT, após gravar/importar/extrair, autorize explicitamente a exportação, prepare o motor e modo avião sem redes, toque Salvar WAV e abrir Pocket TTS, selecione pasta local pelo Android, importe o WAV no auxiliar e salve a voz. Volte ao assistente, busque vozes e confirme a seleção; novos IDs aparecem primeiro e são apenas sugestões, não prova de associação com o WAV. Referência privada e fluxo anterior preservados; cópia exportada permanece no destino até exclusão pelo usuário. Em caso de falha de escrita, confira e remova eventual arquivo parcial. Sem API pública de cadastro automático confirmada no Pocket TTS 0.5.7 (manifesto upstream expõe SEND apenas para texto); não há clonagem PT nativa nem importação automática. Nenhuma dependência nova; SDK 36, versionCode 475, assinatura, pacote e workflow preservados. Compilação e teste físico pendentes. Etapa 5 parcial.

# ALStudio · versão 0.1.464 — Assistente de clonagem de voz

Base exclusiva 0.1.463. Assistente compartilhado na Home/central e editor, com quatro etapas: motor, referência, nome e autorização, teste opcional após salvar. Português usa referência cadastrada no auxiliar, busca offline e revalidação na gravação do perfil; inglês e servidores opcionais do editor usam importação WAV existente. Testes offline com pré-escuta temporária, duração, tempo e cancelamento, sem alterar projetos. Modelos continuam nos ajustes; voltar da preparação reabre o assistente sem preservar rascunho. Sem gravação de microfone ou extração de vídeo no wizard nesta versão. SDK 36, versionCode 465, assinatura e workflow preservados. Compilação Android e testes físicos pendentes.

# ALStudio · versão 0.1.459 — Validação WAV dos motores offline

Base exclusiva 0.1.458. Valida WAV PCM16 gerado pelos motores Sherpa e português auxiliar antes de retornar o arquivo, incluindo RIFF, tamanho, formato, quadros completos e sinal audível, com leitura de 16 KiB e cancelamento cooperativo; validação do auxiliar em dispatcher IO. Em falha mantém limpeza e preserva timeline. Sem pesos, dependências novas ou fallback online. Investigação do runtime multilíngue: o motor auxiliar usa PocketTTS.cpp com JNI e ONNX Runtime; o código remoto não pôde ser obtido neste ambiente para compilação, e o português nativo permanece pendente. SDK 36, versionCode 460, pacote, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# ALStudio · versão 0.1.458 — Diagnóstico de compatibilidade neural

Base exclusiva 0.1.457. Acrescenta ferramenta local `tools/probe_pocket_model.py` para testar um pacote Sherpa confiável com o executável de desktop fornecido pelo usuário, validação dos sete arquivos, tokenizadores, referência consentida e WAV de saída, timeout, dois threads, relatório de tempo e fator de tempo real, sem sobrescrever áudio existente. Não certifica idioma, timbre ou compatibilidade Android. O motor interno rejeita amostras não finitas ou silenciosas antes de salvar o WAV. Sem pesos novos, alteração de dependências ou fallback online. Português nativo ainda pendente: o runtime Sherpa e pesos portugueses não estão disponíveis para inferência neste ambiente. SDK 36, versionCode 459, pacote, assinatura e workflow preservados. Compilação e teste físico pendentes.

## Testar candidato no computador (offline)

Com um executável confiável `sherpa-onnx-offline-tts` (preferencialmente a mesma versão 2.0.1 do APK), um pacote compatível extraído e WAV autorizado de 3–30 segundos, execute:

```sh
python3 tools/probe_pocket_model.py --engine /caminho/sherpa-onnx-offline-tts --model /caminho/modelo --reference referencia.wav --output teste-pt.wav --consent
```

Mantenha o computador desconectado; o script não usa rede, mas não isola o executável fornecido. Ouça a fala, compare idioma e timbre. O relatório não certifica Android nem qualidade. Se falhar, não renomeie grafos de outros runtimes. Teste o modelo inglês conhecido primeiro, depois o candidato português. Fonte: https://k2-fsa.github.io/sherpa/onnx/tts/pocket.html. Exportações Sherpa multilíngues publicadas em https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx não listam português; outros pacotes não têm compatibilidade comprovada.

# ALStudio · versão 0.1.457 — Importação de modelos Sherpa ZIP

Base exclusiva 0.1.456. Importa ZIP local com os sete arquivos Sherpa de uma única pasta, sem descompactar manualmente. Limita a 512 MiB descompactados, 256 entradas e 2 MiB por tokenizador; rejeita caminhos inseguros, grafos extras, duplicatas e decodificadores ambíguos. Valida JSON antes de substituir o modelo e preserva o anterior em falhas de importação; cancelamento cooperativo e limpeza temporária. Aplica validação JSON também à importação por pasta. A estrutura não certifica a compatibilidade neural: modelos portugueses de Sonata e do motor auxiliar ainda não são comprovados no Sherpa Android. Não há suporte nativo PT confirmado, pesos novos, alteração de dependências ou fallback online. SDK 36, versionCode 458, pacote, assinatura e workflow preservados. Compilação Android e teste físico pendentes.

# Atualização 0.1.456 — estabilidade offline

Base exclusiva 0.1.455. Leitura PCM16 em blocos de 16 KiB alinhados a quadros, sem cópia integral adicional e com detecção de silêncio na mesma passagem. Consulta sinal de memória baixa do Android antes da inferência e a cada fala em lote; mantém dois threads Sherpa e libera o motor após cada fala. Serializa gerações do auxiliar PT e remove WAV completo se o retorno de dispatcher for cancelado. Sem alteração de pesos, dependências ou fallback online. Português nativo ainda não implementado: há exportações comunitárias de seis camadas, mas o contrato de tensores e o runtime Android precisam ser validados. SDK 36, versionCode 457, pacote, assinatura e workflow preservados. Desempenho, compilação e teste físico pendentes.

Investigação: https://github.com/jbgrimsby/sonata-sherpa-voices/releases/tag/pocket-models-2026-10-29 descreve exportações portuguesas testadas para Sonata (Windows), não certificadas para Sherpa Android. https://huggingface.co/lineofflight/pocket-tts-onnx também publica um formato de outro runtime. Não importar sem verificar o contrato dos grafos e licenças. Teste no Android: gerar com WAV mono e estéreo longo; repetir lote e cancelar no meio; verificar arquivos e timeline; repetir com memória baixa e depois liberar RAM.

# Atualização 0.1.455 — lote offline

Vincule as vozes offline autorizadas aos personagens ou falas. Na janela Clonar voz, seção Lote de vozes offline, confira a contagem, toque Gerar lote offline e confirme. Cada rodada gera até dez falas pendentes válidas; não troca voz existente nem escolha de voz original. Perfis de servidor são ignorados. A geração é sequencial e só salva depois de todas as falas passarem na validação de duração e sobreposição. Se cancelar ou falhar, descarte dos WAVs novos, sem alterar o projeto. Ajuste a fala problemática e tente outra rodada. Para português mantenha motor auxiliar preferencial e modo avião sem redes. Português nativo, importação automática no auxiliar e testes físicos ainda pendentes.

# Atualização 0.1.454 — voz portuguesa na timeline

No painel português, busque as vozes com modo avião e todas as redes desligadas; selecione a voz autorizada, confirme autorização, dê um nome e toque **Salvar voz PT na biblioteca**. A voz é selecionada automaticamente. Feche/recolha o painel, escolha a legenda no Voz IA, selecione a voz salva e opcionalmente toque **Fixar voz** para vincular ao personagem ou à fala. Toque **Gerar e inserir esta fala**; é possível cancelar. A faixa é vinculada à legenda, substituindo a anterior somente após sucesso, se couber no vídeo e o projeto não tiver mudado. O áudio original recebe a mesma redução dos outros clones. Excluir perfil PT remove apenas o cadastro local; para excluir a referência, use o motor auxiliar. O modelo e a referência permanecem instalados no auxiliar, não há fallback online nem lote automático. Português ainda experimental; teste a fala antes de monetizar e confirme licença e consentimento.

# Atualização 0.1.453 — central de modelos

Abra Voz IA > Clonar voz > Central de modelos offline · Português. Baixe o motor (23,6 MB) e toque Instalar motor; autorize a fonte no Android se solicitado, volte e toque novamente. Baixe português FP32 (198 MB), Salvar ZIP para importar, escolha Downloads, abra motor e importe ZIP. O motor possui armazenamento privado próprio; é necessário importar e cadastrar a referência WAV autorizada nele, depois definir o motor preferencial e desligar todas as redes antes de testar no ALStudio. Atualizar estado verifica a assinatura do APK instalado, não os modelos internos do auxiliar. Apagar ZIP/APK remove apenas cache do ALStudio; apague também a cópia exportada no gerenciador de arquivos e modelos instalados dentro do auxiliar se desejar liberar espaço. Remover modelo Sherpa apaga pesos internos, não referências. Cache pode ser limpo pelo Android. Reserve espaço para cache, exportação e descompactação. Downloads fixados em releases https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.7 e https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/tag/v0.5.5, hashes publicados em expanded_assets. Consulte MODEL_LICENSE.md e VOICE_ATTRIBUTION.md no repositório. Nenhuma inferência online; o auxiliar continua obrigatório para português, e não foi testado em Moto G60/Android 12. Não há nova integração à timeline nesta versão.

# Atualização 0.1.452 — teste português com motor auxiliar

O modelo português do Pocket TTS Android Engine usa um runtime diferente do Sherpa. Para experimentar sem converter pesos: baixe o APK oficial do projeto e o pacote português em https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases (consulte licença dos pesos). Importe o ZIP no motor auxiliar, cadastre referência WAV autorizada e salve a voz. Selecione esse motor nas configurações Android de texto para fala. No ALStudio abra Clonar voz > Testar Pocket TTS em português. Desconecte todas as redes, ative modo avião, busque vozes, escolha uma voz e gere teste. O áudio é temporário e não entra na timeline. O APK auxiliar não está incluído. O projeto terceiro declara suporte ARM64/API 26+, mas não validou Android 12 físico; desempenho e sotaque brasileiro precisam de teste. O motor interno Sherpa permanece independente. Android TTS pode tentar fallback na inicialização; exigimos assinatura do auxiliar, motor preferencial, voz offline portuguesa com formato específico e desconexão antes/depois da geração. Mantenha as conexões desligadas durante o teste. Não garantimos comportamento de apps terceiros. Não há integração automática dos clones da biblioteca interna nesta etapa.

# Atualização 0.1.451

Selecione uma voz Pocket cadastrada e um modelo instalado, escreva um texto de teste no idioma do modelo, clique em Gerar teste offline e Ouvir teste. O WAV de diagnóstico é descartado ao fechar ou trocar voz/modelo e não entra na timeline. Confira tempo, pronúncia e timbre antes de gerar a fala definitiva. Português ainda não validado; o pacote INT4 português https://huggingface.co/prasadvittaldev/pocket-tts-portuguese-onnx-int4 usa outro runtime, e o pacote Sherpa comunitário https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx lista apenas EN/FR/DE/ES. Não renomeie os pesos para simular compatibilidade.

# Atualização 0.1.450

Use o botão Baixar modelo inglês (~198 MB) na janela Clonar voz, confirme e aguarde a instalação; o download pode ser cancelado, e não é necessário descompactar. Desligue a internet para gerar uma fala curta em inglês. O modelo anterior é preservado em caso de falha anterior à troca. Importação de pasta continua disponível. O download fixado no commit `4145e1e8ec6c81dc73a28641c6ab031ab57ea5b3` vem de https://huggingface.co/csukuangfj2/sherpa-onnx-pocket-tts-int8-2026-01-26 ; hashes dos ONNX publicados nas respectivas páginas dos arquivos. Os JSON são obtidos da revisão fixa e verificados estruturalmente. Não há upload de referências. Não há suporte português confirmado neste runtime; veja https://github.com/k2-fsa/sherpa-onnx/issues/3755 sobre condicionamento BOS e estados KV. O pacote comunitário https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx ainda não disponibiliza português. Não misture formatos de runtime. Testes de dispositivo e download pendentes.

# Pocket TTS — ALStudio 0.1.449 (experimental)

Build local: `bash tools/prepare_pocket_tts.sh` antes do Gradle. O workflow Gerar APK também executa o script e verifica SHA-256 oficial do AAR Sherpa 2.0.1. Nenhum peso está no código-fonte ou APK.

## Teste manual
1. Instale o APK arm64 ou universal em sistema Android de 64 bits.
2. Abra projeto com legendas, Voz IA, Clonar voz. Selecione Pocket TTS offline.
3. Baixe um modelo compatível com Sherpa Pocket TTS, por exemplo o pacote oficial de teste em inglês: https://k2-fsa.github.io/sherpa/onnx/tts/pocket.html (arquivo tar.bz2). Extraia o arquivo usando um descompactador e selecione a pasta que contém os sete arquivos, não o arquivo compactado.
4. O formato esperado é `lm_flow.int8.onnx`, `lm_main.int8.onnx`, `encoder.onnx`, `decoder.int8.onnx` (ou `decoder.onnx`), `text_conditioner.onnx`, `vocab.json`, `token_scores.json`. Use apenas modelos confiáveis e compatíveis; a presença dos arquivos não certifica a arquitetura ONNX. A importação não valida o grafo nativo. Não use arquivos de outros runtimes simplesmente renomeados.
5. Cadastre WAV PCM16 com autorização (3–30 segundos, 8–48 kHz, mono ou estéreo). Selecione a voz, desligue a internet e gere uma legenda curta no idioma do modelo. A faixa deve entrar na timeline; se não couber no vídeo, use texto mais curto ou ajuste o trecho.
6. Confira reprodução, duração, temperatura do aparelho e RAM. O motor é liberado ao fim de cada geração. O modo experimental não usa fallback de rede.

Português: o Pocket TTS upstream oferece modelos portugueses, mas não foi confirmado um pacote português compatível com a API Sherpa 2.0.1. O pacote oficial acima é inglês. A exportação/validação em português é uma etapa pendente; outros formatos ONNX não são automaticamente compatíveis. Não anuncie suporte PT-BR antes do teste real. Use somente gravações autorizadas e revise as licenças antes de distribuir modelos.

Referências: https://github.com/kyutai-labs/pocket-tts ; https://github.com/k2-fsa/sherpa-onnx/tree/v2.0.1 ; https://github.com/k2-fsa/sherpa-onnx/releases/tag/v2.0.1 ; https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx (EN/FR/DE/ES, não PT).

## Roteiro para integração nativa multilíngue (0.1.459)

O [motor Android auxiliar](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/tree/v0.5.7) integra PocketTTS.cpp via JNI/ONNX Runtime; sua documentação de build indica SDK 37, NDK 27 e ARM64, enquanto ALStudio usa SDK 36, NDK 28 e quatro ABIs. Não copiar o APK nem misturar as bibliotecas ONNX de versões distintas. O runtime e pesos não foram obtidos para teste neste ambiente.

Critérios antes de incorporar: revisar código e licenças do snapshot v0.5.7 e dependências; identificar interfaces de inicialização, cancelamento e síntese com referência WAV; confirmar possibilidade de compartilhar ONNX Runtime com Sherpa ou isolar símbolos; compilar primeiro para ARM64 com SDK 36; preservar builds de 32 bits sem o motor; validar geração com referência autorizada no Moto G60 em modo avião, medir memória e tempo, comparar pronúncia/timbre; verificar cancelamento, lote e timeline. Manter o auxiliar como caminho experimental até esses critérios serem satisfeitos. A API MediaPipe PocketTTS documenta voz fixa pt-BR Rafael, mas não oferece evidência de clonagem de referência arbitrária; não substitui a meta de clonagem.

Referências: https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine ; https://github.com/VolgaGerm/PocketTTS.cpp ; https://developers.google.com/edge/mediapipe/solutions/audio/text_to_speech/index .

### 0.1.463 — Downloads independentes

Os três downloads usam `VoiceModelDownloads`, compartilhado no processo. Pode voltar à Home e acompanhar ou cancelar; voltar aos modelos atualiza o estado. Se o Android encerrar o processo, será necessário reiniciar o download. A importação do ZIP português no motor auxiliar permanece manual.
