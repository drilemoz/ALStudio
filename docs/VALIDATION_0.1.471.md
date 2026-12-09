# Validação 0.1.471

Base disponível: ZIP 0.1.469. A entrega 0.1.470 do chat anterior foi reconstruída a partir do histórico, não comparada byte a byte. Nova fase: 2/8 etapas implementadas (25%), validação Android ainda necessária.

- 27/27 scripts de contrato de voz executados diretamente, sem falhas.
- 48 testes unittest de voz aprovados; incluem os contratos acima, não são uma contagem adicional independente.
- `tools/validate_source.py` e `tools/check_version_sync.py`: aprovados.
- Kotlin/JVM: compilação e execução isoladas de VoiceRecordingFormat, verificando limites 3–30 s e cabeçalhos WAV PCM16 mono 16 kHz, aprovadas.
- A bateria global de regressões foi iniciada, mas não terminou neste ambiente. Sem SDK Android/Gradle local configurado, não houve build nem execução dos testes Android/JUnit completos.

Teste no aparelho: Home > Vozes IA > Clonar nova voz > Português > Avançar > Gravar referência. Permitir microfone; ler frase por 3–30 s; concluir, ouvir, salvar WAV. Cancelar outra gravação, negar permissão, minimizar durante gravação e verificar se a captura é encerrada. Em português importe o WAV manualmente no auxiliar; buscar e selecionar a voz cadastrada, informar nome e autorização. Em inglês, a referência gravada pode ser salva diretamente na biblioteca, mas o modelo precisa estar instalado para síntese. Conferir navegação de volta e presença do mesmo assistente no editor. Não há cadastro direto PT nesta entrega.

Próxima fase: importação e conversão de áudio MP3/M4A/AAC para WAV. Depois extração de áudio de vídeos, integração de cadastro Pocket PT (se suportada), comparação, exportação de testes e revisão final.
