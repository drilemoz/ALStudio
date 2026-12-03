# ALStudio — validação 0.1.337

- Nome, pacote `alsistemas.alstudio`, namespace, árvore Kotlin, JNI e biblioteca nativa próprios.
- Canal fixo `drilemoz/ALStudio`; APKs `ALStudio-v<versão>-<ABI>.apk`; SDK 36; versionCode 338.
- Mantidos módulos de vídeo, áudio, música, testes e pipeline de cinco APKs.
- Testes locais: sincronização, contrato de integração musical, identidade e publicação de notas; XMLs analisados.
- A mudança de pacote cria uma instalação independente; dados privados, credenciais, permissões SAF e backups antigos não são migrados. As mídias públicas existentes não são removidas.
- Capturas de tela históricas mantidas como referência; ícones do app atualizados.
- Compilação Android/NDK, lint, assinatura, publicação efetiva e execução física não validadas neste ambiente. Configure os quatro secrets de assinatura no repositório novo.
