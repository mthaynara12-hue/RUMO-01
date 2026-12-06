# Rumo — viagem completa (Android)

App de demonstração: uma busca monta voo, hospedagem, passeios e extras num pacote só, com roteiro dia a dia.
Preços, companhias e hospedagens são fictícios.

## Como gerar o APK
1. Envie esta pasta para um repositório no GitHub (branch `main`).
2. A aba **Actions** roda o workflow "Gerar APK" sozinha (uns 4 minutos).
3. Ao terminar, o arquivo `Rumo.apk` aparece em **Releases**, na página do repositório.

## Como instalar no celular
1. No Android, abra a página de Releases do repositório e baixe `Rumo.apk`.
2. Ao abrir o arquivo, permita "instalar apps desconhecidos" para o navegador, se o Android pedir.
3. Toque em Instalar.

## Atualizar o app
O app é nativo, em Java (sem página web). Os arquivos ficam em `app/src/main/java/br/com/rumo/viagens/`:
- `Data.java`: destinos, hospedagens, passeios, origens e extras (edite aqui para mudar o conteúdo);
- `MainActivity.java`: as telas e as regras de preço e roteiro;
- `SceneView.java`, `StayArtView.java`, `ScoreRingView.java`: os desenhos.

Edite e envie ao GitHub: um APK novo é gerado.
Para que o Android aceite atualizar por cima, aumente também `versionCode` em `app/build.gradle`.
