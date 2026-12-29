# Cesto

App Android de lista de compras partilhada. Uma pessoa cria a lista, passa o código de 6 caracteres a outra e as duas veem as mesmas alterações, mesmo quando uma delas fica sem internet dentro do supermercado.

O projeto serve duas unidades curriculares da UMAIA:

- **Computação Móvel (CM):** a app, com os ecrãs, o catálogo, as listas partilhadas e a cópia local.
- **Tópicos Avançados de Computação (TAC), M2:** o estudo de duas formas de sincronizar sem rede, com medições. A nota técnica está em [`relatorio/`](relatorio/).

Os PowerPoints, com o vídeo de demonstração, e os relatórios das duas UCs estão em [`apresentacao/`](apresentacao/).

A versão atual é a **2.3.1**. A entrega é a 1.0, a versão da nota técnica e das medições (etiqueta `v1.0`). A 2.0.0 redesenhou os ecrãs, com a mesma sincronização. A 2.0.1 corrige cinco erros, e um deles muda a regra que diz quando um produto está no carrinho. A 2.1.0 junta o histórico da lista e o botão "Repor". A 2.2.0 deixa juntar artigos que não estão no catálogo e mudar a quantidade e o preço do que já está na lista. A 2.3.0 mostra a lista por categorias, pela ordem da loja de cada pessoa, e junta o convite e as opções da lista. A 2.3.1 avisa que a operadora pode cobrar os SMS.

| Entrada | Produtos | Detalhe |
|---|---|---|
| <img src="docs/capturas/entrada.png" width="230" alt="Ecrã de entrada"> | <img src="docs/capturas/produtos.png" width="230" alt="Catálogo de produtos"> | <img src="docs/capturas/detalhe.png" width="230" alt="Detalhe de um produto"> |

| Lista partilhada | Aviso "a dobrar" | Sem dados, por SMS |
|---|---|---|
| <img src="docs/capturas/lista.png" width="230" alt="Lista com produtos no carrinho e por apanhar"> | <img src="docs/capturas/a-dobrar.png" width="230" alt="Aviso de produto a dobrar"> | <img src="docs/capturas/sem-dados.png" width="230" alt="Lista sem dados, com envio por SMS"> |

| Acabado de remover | Histórico |
|---|---|
| <img src="docs/capturas/removido.png" width="230" alt="Produto removido há pouco, com o botão Repor"> | <img src="docs/capturas/historico.png" width="230" alt="Histórico da lista, com os produtos removidos no cimo"> |

| Procurar ou escrever um artigo | Mudar quantidade e preço |
|---|---|
| <img src="docs/capturas/procurar.png" width="230" alt="Procura por fraldas, com a opção de juntar o artigo"> | <img src="docs/capturas/mudar.png" width="230" alt="Ecrã Mudar artigo, com o preço, a categoria e a quantidade"> |

| Opções da lista | Ordem das categorias |
|---|---|
| <img src="docs/capturas/opcoes.png" width="230" alt="Quem entrou com o código, o convite, a ordem das categorias, o SMS e sair"> | <img src="docs/capturas/ordem.png" width="230" alt="Categorias com setas para subir e descer"> |

## O que faz

- Criar uma lista ou entrar numa com o código, sem registo.
- Convidar outra pessoa por WhatsApp, SMS ou outra app. Quem recebe pode colar a mensagem inteira no campo do código.
- Ver a lista por categorias, com quantos produtos faltam em cada uma. Cada pessoa escolhe a ordem e a categoria dos artigos, só no seu telemóvel.
- Ver 20 produtos fictícios por categoria e em promoção, e procurá-los pelo nome.
- Juntar um artigo que não está no catálogo, com ou sem preço (só nas listas da B).
- Mudar a quantidade e o preço de um produto que já está na lista (só nas listas da B).
- Escolher a quantidade, juntar à lista e ver o total estimado.
- Marcar o que já está no carrinho. O outro vê a marcação e quem a fez.
- Repor um produto removido, na lista durante 10 segundos ou mais tarde no histórico.
- Ver no histórico quem juntou, apanhou, desmarcou, mudou, removeu ou repôs cada produto, e a que horas. O histórico só existe nas listas da B.
- Continuar a usar a lista sem internet. As alterações seguem quando a rede volta.

## As duas abordagens (TAC)

| | A: fila da Firebase | B: fila própria |
|---|---|---|
| Sem rede | A Firebase guarda e envia depois | Cada alteração fica numa tabela do Room e segue por ordem |
| Sem dados móveis | Espera | Vai num SMS assinado |
| Os dois marcam o mesmo produto sem rede | Fica só a última marcação | Ficam as duas, com o aviso "a dobrar" |
| O que o ecrã mostra | "Sem internet" | Também o relógio, o visto ou os dois vistos em cada alteração |

**Como escolher:** as listas novas são da B, a abordagem escolhida. Para criar uma da A, carregar cerca de 1 segundo na palavra "Cesto", no ecrã de entrada (na 1.0 era no símbolo do cesto). Aparece "Listas novas: abordagem A". Carregar outra vez volta à B. Quem entra com um código usa a abordagem dessa lista.

## Correr a app

É preciso:

- o Android Studio, com o SDK do Android 37 (o Java vem com o Android Studio);
- um emulador ou telemóvel com Android 7.0 ou superior e os serviços da Google;
- internet na primeira utilização.

Passos:

1. Fazer clone do repositório e abrir a pasta no Android Studio:

   ```
   git clone https://github.com/ricardodias06/Cesto.git
   ```

2. Esperar que a sincronização do Gradle acabe.
3. Escolher o emulador e carregar em **Run**.

Pela linha de comandos, no Windows:

```
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat :app:assembleDebug
```

O .apk fica em `app/build/outputs/apk/debug/app-debug.apk`.

### Dados de teste

O `app/google-services.json` já liga a app à base de dados do projeto, que tem o catálogo e as regras. Não é preciso configurar nada. Na app usam-se os nomes "Pessoa 1" e "Pessoa 2".

Para usar outra Firebase:

1. criar o projeto, com uma app Android `pt.umaia.cesto`, e trocar o `google-services.json`;
2. ligar o login anónimo em Authentication;
3. criar a Realtime Database e importar [`firebase/catalogo.json`](firebase/catalogo.json);
4. publicar as regras de [`firebase/database.rules.json`](firebase/database.rules.json).

## Repetir a demonstração

São precisos dois emuladores com a app instalada. Cada um ocupa cerca de 4 GB de memória, por isso convém fechar os outros programas.

1. **Preparar:** na Pessoa 1, criar uma lista (nasce na B). No ecrã do SMS, carregar em "Agora não". Na Pessoa 2, entrar com o código.
2. **Normal:** a Pessoa 1 junta dois produtos e marca um. Aparecem logo na Pessoa 2, e na Pessoa 1 surgem os dois vistos.
3. **Falha:** pôr a Pessoa 1 em modo de avião, marcar um produto e fechar a app. Voltar a abrir: o produto continua marcado, com o relógio. Tirar o modo de avião: a alteração segue.
4. **Caso-limite:** pôr as duas em modo de avião e marcar o mesmo produto nas duas. Voltar a ligar a rede: ficam as duas marcações e aparece o aviso "a dobrar".
5. **Comparar:** repetir o passo 4 numa lista da A (carregar cerca de 1 segundo na palavra "Cesto" antes de a criar). Uma das marcações perde-se sem aviso.

O envio por SMS liga-se em "Opções" → "Envio por SMS" e precisa de permissão e do número de quem recebe. Os SMS não passam de um emulador para o outro, por isso a chegada é simulada pela consola. Os comandos e os cuidados estão nos pontos 4, 15 e 16 do [protocolo](docs/tac/protocolo.md).

## Testes

```
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

O primeiro corre 165 testes no PC. O segundo corre 10 num emulador ligado, 9 deles da base de dados.

A 23 de dezembro de 2026 também testei a 1.0 à mão num emulador:

| O que testei | Resultado |
|---|---|
| Criar ou entrar sem nome; código vazio, curto ou que não existe | Mensagem de erro por baixo do campo certo |
| Criar uma lista sem internet | "Sem ligação à internet. Tenta outra vez." |
| Rodar o ecrã na entrada, nos produtos, no detalhe, na lista e no guia do SMS | Mantém o texto, o filtro, a quantidade e a lista |
| Marcar e juntar produtos sem internet, fechar a app e reabrir | Continua tudo lá |
| Abrir a lista sem internet | Dizia "online" nos primeiros segundos. Corrigido |

A 24 de dezembro repeti a demonstração, ainda na 1.0, com um telemóvel (Android 17) e um emulador: marcar com rede, marcar sem rede e reabrir a app, os dois marcarem o mesmo produto, mudar a quantidade, remover e enviar por SMS. Correu tudo como esperado, menos a recusa do SMS descrita em [Resultados das medições](#resultados-das-medições).

A 2.0.0 foi testada a 25 de dezembro, em dois emuladores com Android 17:

| O que se testou | Resultado |
|---|---|
| Instalar a 2.0.0 por cima da 1.0 | A lista, as marcações e a fila continuam lá |
| Uma pessoa na 1.0 e outra na 2.0.0 | Veem a mesma lista. O aviso "a dobrar" aparece nas duas |
| Marcar sem rede, SMS com recibo, abordagem A | Funcionam como na 1.0 |
| Letra a 200%, ecrã pequeno, ecrã deitado, modo escuro | Nada cortado nem sobreposto |
| Ligar o SMS antes de a outra pessoa dar o número | Dizia "SMS desligado". Corrigido |

A 2.0.1 foi testada no mesmo dia, também em dois emuladores:

| O que se testou | Resultado |
|---|---|
| Pedir mais 2 leites quando já há 1 no carrinho | Dizia que estava tudo apanhado. Agora diz "Faltam 2, o resto já está no carrinho" |
| O mesmo, com os dois sem rede ao mesmo tempo | Os dois veem que faltam 2 quando a rede volta |
| Carregar em "Sair" | Saía logo. Agora mostra o código e pede confirmação |
| Repor a app noutro telemóvel com a cópia de segurança do Android | Mostrava a lista, mas o servidor recusava o acesso. Agora abre no ecrã de entrada |
| Sair de uma lista, esperar 135 segundos e criar outra | Dizia "Sem ligação à internet" até se reabrir a app. Agora cria a lista |
| Repetir a demonstração: normal, falha, "a dobrar" e SMS | Funciona como na 1.0 |

A 2.1.0 foi testada a 27 de dezembro, em dois emuladores com Android 17:

| O que se testou | Resultado |
|---|---|
| Remover e carregar em "Repor", na lista e no histórico | O produto volta com a mesma quantidade e por apanhar |
| Os dois repõem o mesmo produto sem rede | Conta uma só vez: ficam 2 leites, e não 4 |
| Repor sem dados móveis | Chega por SMS, o recibo volta e não há cópias quando a rede regressa |
| Uma pessoa na 2.0.1 e outra na 2.1.0 | O produto reposto aparece nas duas |
| Letra a 130% e ecrã deitado, no histórico | Nada cortado, e o histórico mantém-se |
| Repetir a demonstração: normal, falha e "a dobrar" | Funciona como na 1.0 |
| Abordagem A | Funciona como antes, sem histórico |

A 2.2.0 foi testada no mesmo dia, também em dois emuladores:

| O que se testou | Resultado |
|---|---|
| Instalar a 2.2.0 por cima da 2.1.0 | A lista e as marcações continuam lá |
| Os dois mudam a quantidade sem rede, para 4 e para 5 | Ficam 5 nos dois, e o histórico mostra as duas mudanças |
| Sem rede, um muda o preço e o outro só a quantidade | Ficam as duas mudanças. À primeira perdia-se o preço novo. Corrigido |
| Uma pessoa na 2.1.0 e outra na 2.2.0 | A quantidade certa aparece nas duas, a subir e a descer |
| Sem dados móveis: quantidade, preço e um artigo próprio | Chegam por SMS, com o nome e o preço |
| Os dois escrevem "fraldas" e "FRALDAS" sem rede | Fica um só artigo, com 2 |
| Juntar, mudar, remover e repor um artigo próprio pela internet, com as regras novas da Firebase | Chega ao outro em cerca de 4 s, com o nome e o preço |
| Letra a 130% e ecrã deitado | Com o teclado aberto, o campo do preço ficava tapado. Corrigido |
| Repetir a demonstração: normal, falha e "a dobrar" | Funciona como na 1.0. Os avisos aparecem agora em baixo, por cima do total |
| Abordagem A | Funciona como antes, só com a procura a mais |

A 2.3.0 foi testada a 28 de dezembro, também em dois emuladores:

| O que se testou | Resultado |
|---|---|
| Instalar a 2.3.0 por cima da 2.2.0 | A lista continua lá, agora por categorias |
| Uma pessoa na 2.2.0 e outra na 2.3.0 | As marcações e as quantidades aparecem nas duas |
| Mudar a ordem das categorias e a categoria de um artigo | Só muda nesse telemóvel. Mantém-se ao sair da lista e voltar a entrar |
| Fechar a app e reabrir sem rede | As mesmas categorias, pela mesma ordem |
| Marcar, remover e repor um produto | Fica no mesmo sítio, e o título diz quantos faltam |
| Copiar o convite na janela de partilha e colá-lo inteiro no campo do código | Entra na lista certa |
| Sem dados móveis: marcar um produto e juntar um artigo próprio | Chegam por SMS e o recibo volta. Com a rede de volta, a marcação não fica repetida |
| Letra a 130% e ecrã deitado | Nada cortado |
| Repetir a demonstração: "a dobrar" e SMS | Funciona como na 1.0. O SMS liga-se agora em "Opções" |
| Abordagem A | Também por categorias, sem histórico nem SMS |

No mesmo dia testei listas grandes e repeti a demonstração completa, com a 2.3.0. A 2.3.1 só mudou o texto do ecrã do SMS.

| O que se testou | Resultado |
|---|---|
| Lista com 101 produtos, sem rede | Abre em cerca de 2 s, e o total está certo |
| Voltar a rede com 101 alterações por enviar | Seguem todas, por ordem, em cerca de 31 s |
| Outra pessoa entrar nessa lista | Recebe tudo de uma vez |
| Juntar 64 artigos próprios sem dados móveis | Seguiram em 35 SMS. Com a rede de volta, nada ficou repetido nem se perdeu |
| Demonstração completa: normal, falha, "a dobrar", SMS e comparação com a A | Funciona. Depois do modo de avião, as marcações chegaram ao outro em cerca de 8 s |

A 29 de dezembro testei a 2.3.1 em dois telemóveis, um Xiaomi com Android 17 e um Samsung. Usei os dois sozinho e gravei os ecrãs:

| O que se testou | Resultado |
|---|---|
| Entrar na lista ao colar a mensagem inteira do convite | Entra na lista certa |
| Juntar um produto e um artigo próprio | Aparecem no outro telemóvel, com o preço certo |
| Mudar a ordem das categorias | Só muda nesse telemóvel |
| Remover um produto e repô-lo pelo histórico | Volta à lista |
| Marcar sem rede, fechar a app e reabrir | A marcação não se perde |
| Sem dados móveis, marcar um produto | Chega ao outro por SMS: uma marcação demorou 14 s e outra cerca de 50 s. O recibo da mais rápida voltou aos 16 s |
| Os dois marcam o mesmo produto sem rede | O aviso "a dobrar" só ficou gravado em dois emuladores |

Falta testar num Android antigo, dentro de uma loja e com outra pessoa a usar a app sem ajuda. Uma lista com os 20 produtos do catálogo pareceu deslizar bem no telemóvel, mas não medi.

## Resultados das medições

45 repetições na versão 1.0, em dois emuladores, com 5 de cada cenário:

- **A:** 5 alterações perdidas em 50, todas quando os dois marcam o mesmo produto sem rede.
- **B:** 0 perdidas em 55.

Foi escolhida a B. Os números estão em [`medicoes/resultados.csv`](medicoes/resultados.csv) e o método no [protocolo](docs/tac/protocolo.md).

**O SMS entre dois telemóveis reais:** a 29 de dezembro chegou nas duas vezes, em 14 s e em cerca de 50 s. São só duas medições, e não sei porque é que uma demorou mais.

**O que não está provado:** a 24 de dezembro, uma Pessoa 2 num emulador recusou um SMS na primeira entrega e aceitou-o nas seguintes. A causa não foi encontrada. Se acontecer, a alteração segue pela internet quando ela voltar. Além disso, só manda SMS quem está sem internet: o que a outra pessoa acrescentar em casa só aparece quando a internet voltar.

## Onde está cada coisa

| Pasta | Conteúdo |
|---|---|
| `app/src/main/java/pt/umaia/cesto/ui` | Ecrãs e ViewModels. As peças comuns estão em `Componentes.kt` |
| `app/src/main/java/pt/umaia/cesto/data` | Firebase, Room, fila, junção e SMS |
| `app/src/test`, `app/src/androidTest` | Testes no PC e no emulador |
| `firebase` | Catálogo de teste e regras de acesso |
| `medicoes` | Registos, capturas, resultados e o programa que calcula os tempos |
| `docs/tac` | Protocolo, diário, proposta, arquitetura e rascunho da nota |
| `docs/licencas` | Licença da letra Montserrat (SIL Open Font License) |
| `relatorio` | Nota técnica em LaTeX |
| `apresentacao` | PowerPoints com o vídeo, relatórios de CM e de TAC e a lista das 10 455 críticas analisadas |

## Uso de IA

Usei o Claude em ambas as UCs: no planeamento, algumas ajudas no código, ajudas na compreensão de alguns testes, no ícone e nas medições. O resultado foi verificado com compilação, testes automáticos e testes em emuladores.
