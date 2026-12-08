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
