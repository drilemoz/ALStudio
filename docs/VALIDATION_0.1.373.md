# ALStudio 0.1.373 / versionCode 374

- Biblioteca privada acessível em Camadas/PiP pelo ícone de pasta; importar imagem/vídeo e selecionar para inserir. O mesmo arquivo é compartilhado por projetos; duplicação evitada por SHA-256 dos bytes finais. Variações com recorte/fundo branco são arquivos distintos quando seus bytes diferem. A biblioteca não tem remoção nesta versão para não quebrar referências de projetos. Desinstalação ou limpeza de dados remove a biblioteca.
- Recorte opcional com alpha > 5 para ignorar pixels quase transparentes; fundo branco opcional composto após o recorte. Imagens transformadas limitadas a 16 MP; PNG final. Arquivo original não é alterado. Logos são importados pelo usuário; não são embutidos no APK.
- Escala em lista 5%, 10%, 20% ... 100% (até 150% em Preencher), além do slider.
- União manual de legendas adjacentes sem sobreposição com identificadores de locutor iguais; tempos por palavra preservados quando íntegros. Quando incompletos, sinaliza revisão.
- Testes estruturais não substituem compilação ou verificação de renderização. Nenhuma dependência adicionada.
