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
