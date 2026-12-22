# Nota técnica - Cesto: a lista de compras partilhada quando a internet falha

TAC, M2. Rascunho em Markdown, com as 6 partes que o enunciado pede. As 6 secções estão escritas (22 dez). A versão que se entrega é a de `relatorio/main.tex`, mais curta e com o modelo do M2. Este rascunho guarda o pormenor.

## 1. Problema e público-alvo

Duas pessoas que fazem compras juntas, como uma família ou colegas de casa, costumam dividir a lista: uma está no supermercado e a outra em casa, ou cada uma vai a um corredor. Usam uma lista partilhada no telemóvel e marcam o que já está no carrinho, para a outra pessoa não comprar o mesmo.

O problema é que dentro do supermercado a rede é muitas vezes fraca ou nenhuma. Muitas vezes ainda há rede para chamadas e SMS, mas os dados móveis não funcionam (hipótese a confirmar no teste no supermercado). Uma alteração feita sem rede pode demorar a chegar, perder-se se a app for fechada, ou ser apagada pela alteração de outra pessoa ao mesmo produto. Quem marca não sabe se o outro já viu. O resultado são produtos comprados a dobrar ou esquecidos.

Hoje isto resolve-se com uma chamada ou uma mensagem a perguntar "já pegaste no leite?", ou com uma app de listas que só sincroniza quando há dados (secção 3).

O público é quem faz as compras com a app Cesto. Precisa de duas coisas: confiar que o que marcou chega aos outros, e saber quando ainda não chegou. Não é preciso uma conta: cada pessoa escreve o nome e entra na lista com um código de 6 caracteres.

Ficam fora deste estudo: contas com email e password, pagamentos, iOS e várias listas abertas ao mesmo tempo. O estudo é sobre o que acontece a uma alteração feita sem rede.

## 2. Proposta de valor

A Cesto continua a funcionar quando a internet falha dentro do supermercado:

- **Chega mesmo sem dados:** sem internet, a alteração segue por SMS, enviado pelo próprio telemóvel, e o outro recebe-a com uma notificação.
- **Nada se perde:** se os dois mexem no mesmo produto sem rede, a app junta as duas alterações e avisa "leite a dobrar", em vez de apagar uma em silêncio.
- **Sabes o que o outro já sabe:** cada produto mostra até onde chegou a alteração (no teu telemóvel, no servidor ou no telemóvel do outro) e se foi por internet ou por SMS.

| Benefício esperado | Como verifico |
|---|---|
| Uma alteração chega ao outro mesmo sem dados móveis | Cenário sem dados (secção 4) e teste no supermercado: em quantos sítios da loja não há dados mas sai um SMS |
| Nenhuma alteração se perde nem é apagada em silêncio | Caso-limite nas duas abordagens: perdas em 5 repetições |
| Quem usa sabe o que ainda não chegou | Captura do ecrã em cada cenário: o estado aparece? |
| Não se compra a dobrar | No caso-limite, o aviso "a dobrar" aparece nos dois telemóveis |

O que observei (medições de 11 e 22 dez):

- **Perdas:** no caso-limite, a A perdeu 5 de 10 marcações e a B nenhuma.
- **Saber o que falta chegar:** sem rede, a A diz só "No teu carrinho". A B diz também "Só no teu telemóvel".
- **Aviso:** o "a dobrar" apareceu nos dois ecrãs nas 5 repetições.
- **Sem dados:** os 5 SMS saíram e foram aceites pelo outro emulador, mas a chegada foi simulada.

Isto não prova que se compra menos a dobrar: faltava testar com famílias a fazer compras. A hipótese da rede dentro da loja também está por confirmar.

## 3. Soluções existentes

Vi o que três apps conhecidas dizem fazer quando não há rede. Usei as páginas oficiais, consultadas a 11 dez 2026. Onde não encontrei informação oficial, digo-o.

| | Bring! | Listonic | Google Keep | Cesto (abordagem B) |
|---|---|---|---|---|
| Marcar sem rede | Não encontrei informação oficial | Sim: vê, marca e edita sem ligação [2] | Sim | Sim |
| Quando envia | Sincroniza a lista entre aparelhos [1]; não diz o que faz sem rede | Quando a rede volta [2], também nas listas partilhadas [3] | Quando volta a ligação [4] | Com internet, pela Firebase; sem dados, por SMS |
| Sem dados, mas com rede para SMS | Não encontrei | Espera pela internet | Espera pela internet | Envia por SMS |
| Duas pessoas mexem no mesmo sem rede | Não encontrei | Não encontrei | Avisa "Conflicting edits found" e a pessoa escolhe uma versão ou guarda as duas [5] | Junta as duas sozinha e avisa "a dobrar" |
| Mostra o que ainda não chegou ao outro | Não encontrei | Avisa quando alguém muda a lista [6], mas não mostra o que está por enviar | Não encontrei | Relógio, visto e dois vistos em cada produto |

O que tiro daqui:

- **Marcar sem rede e enviar depois já existe.** O Listonic e o Keep fazem isso, por isso a abordagem A, sozinha, não traz nada de novo. A diferença está na B.
- **Nenhuma das três envia sem dados.** Todas esperam pela internet. A Cesto é a única que manda a alteração por SMS quando só há rede para chamadas.
- **No conflito, o Keep pergunta.** Mostra as duas versões e a pessoa escolhe. A Cesto junta as duas sem perguntar e avisa. No supermercado, com o carrinho na mão, ninguém quer escolher versões.
- **Nenhuma mostra até onde chegou cada alteração.** O Listonic avisa quando alguém muda a lista, mas não diz se a minha marcação já saiu do telemóvel.

Limite desta comparação: vem do que as apps dizem nas páginas delas. Falta confirmar com um teste rápido em modo de avião, sobretudo no Bring!, que não diz nada sobre o uso sem rede.

Fontes:

1. Bring! Shopping List & Recipes, App Store: https://apps.apple.com/us/app/-/id580669177
2. Listonic, "Every Listonic feature, explained" (pergunta "Does Listonic work offline?"): https://listonic.com/features
3. Listonic, listas partilhadas: https://listonic.com/features/share-lists
4. Google Keep, página do produto: https://workspace.google.com/intl/en_ie/products/keep
5. Ajuda do Google Keep, "Fix problems with Google Keep" (secção "Conflicting edits in a note"): https://support.google.com/keep/answer/6102239?hl=en&co=GENIE.Platform%3DAndroid
6. Listonic, avisos quando alguém muda a lista: https://listonic.com/features/notifications

## 4. Arquitetura e decisão técnica

A figura 1 (`docs/tac/arquitetura.svg`) mostra a arquitetura: os dois telemóveis com a mesma app, a Firebase (Realtime Database e login anónimo, no plano gratuito), o canal SMS, que só existe na abordagem B, e a medição. O que é de CM e de TAC aparece com cores diferentes.

A pergunta é: o que acontece a uma alteração feita sem rede? Comparo duas abordagens plausíveis na mesma app, com um interruptor para escolher uma ou outra. A escolha fica guardada na lista, por isso os dois telemóveis usam sempre a mesma.

**A - Fila do Firebase.** A Realtime Database tem persistência offline: o SDK guarda a escrita no telemóvel e envia-a quando houver rede. Já está ligada na app de CM, por isso não custa código novo. Se duas pessoas marcarem o mesmo produto sem rede, fica a última escrita a chegar ao servidor e a primeira desaparece sem aviso. O ecrã também não mostra o que ainda está por enviar: a marcação parece feita mesmo que ainda não tenha saído do telemóvel. Sem dados móveis, a alteração espera até voltar a internet.

**B - Fila própria no Room, com SMS.** Cada alteração fica numa tabela local e guarda até onde chegou: só no telemóvel, no servidor ou já no telemóvel do outro. Com internet, as alterações vão por ordem para a Firebase. Sem dados, vão por SMS, enviado pelo próprio telemóvel, e o outro telemóvel apanha-o com o SMS Retriever, que não pede permissões. Cada SMS leva uma assinatura (HMAC), para um SMS falso ser recusado e um repetido ser ignorado. Se duas pessoas mexerem no mesmo produto sem rede, a app junta as duas alterações e avisa "leite a dobrar". O ecrã mostra em cada produto até onde chegou a alteração (relógio, visto ou dois vistos) e se foi por internet ou por SMS. Exige mais código: uma tabela, um sincronizador, a junção, o canal SMS e os estados no ecrã.

**Mudança desde a proposta.** Na proposta, o conflito da B resolvia-se com uma transação no servidor: ficava quem chegasse primeiro. Com o SMS, as alterações também viajam sem passar pelo servidor, por isso deixa de haver quem decida quem chegou primeiro. Juntar as duas dá o mesmo resultado em qualquer ordem e mostra o que aconteceu de facto: o leite está nos dois carrinhos.

**Como junta.** Cada alteração tem um identificador. Desmarcar e remover levam a lista das alterações que a pessoa via no ecrã e só anulam essas: o que o outro fez ao mesmo tempo, sem rede, fica. Se ficarem duas marcações do mesmo produto, a app avisa "a dobrar". Se duas pessoas acrescentarem o mesmo produto, as quantidades somam, até 99. Uma alteração repetida, como um SMS que chega duas vezes, só conta uma vez. A lista depende só do conjunto de alterações e não da ordem em que chegam, por isso os dois telemóveis acabam iguais. O código está em `app/src/main/java/pt/umaia/cesto/data/Juncao.kt`.

**Como envia.** Cada lista tem a sua fila. A app manda a alteração mais antiga, espera que o servidor confirme e só depois passa à seguinte. Se o servidor recusar ou a ligação cair, volta a tentar a mesma. O estado só avança com uma confirmação: do servidor, ou um recibo que o outro telemóvel escreve quando guarda a alteração. Nunca anda para trás. Uma alteração enviada duas vezes tem o mesmo identificador, por isso não conta a dobrar. Quando a internet volta, a app liga-se logo à Firebase, em vez de esperar pela próxima tentativa dela. A abordagem A não faz isto.

**O SMS num .apk.** A app é distribuída como .apk no GitHub. O ensaio de 9 dez (secção 5) mostrou que, numa app instalada assim, o Android 17 bloqueia o envio de SMS até a pessoa permitir as definições restritas uma vez. A app tem um ecrã-guia com esses passos. Sem essa permissão, a Cesto funciona só com internet.

**Como funciona o SMS.** Ao criar uma lista B, a app cria uma chave aleatória que só os membros podem ler. Se ficar 10 s sem ligação à Firebase, junta as alterações dos últimos segundos num SMS de até 140 bytes, assinado com essa chave (HMAC-SHA256). O outro telemóvel confirma a assinatura, guarda as alterações na mesma fila, mostra uma notificação e responde com um recibo por SMS. Quando a internet volta, as alterações seguem também para o servidor e, como têm o mesmo identificador, não contam a dobrar. O número de cada pessoa é opcional, só os membros da lista o veem e sai do servidor quando se desliga o SMS ou se sai da lista.

Limites: só manda SMS quem está sem internet, por isso o que é acrescentado por quem tem internet não chega por SMS a quem está sem dados; quem recebe tem de ter escrito o número; cada SMS pode ser pago; e o texto não é cifrado, só assinado. Um SMS falso é recusado, mas a operadora pode ler o que lá vai (códigos de produtos, sem nomes de pessoas).

Comparo as duas com quatro critérios:

1. **Perda de dados:** alterações que não chegam ou que são sobrescritas sem aviso, em 5 repetições de cada cenário.
2. **Tempo até o outro ver:** em milissegundos, com rede normal, com EDGE e GPRS, depois de um período sem rede e, na B, sem dados (SMS).
3. **Clareza para o utilizador:** o ecrã diz o que ainda está por enviar e até onde chegou?
4. **Esforço:** linhas de código e ficheiros alterados em cada abordagem.

Os cenários são cinco: normal, falha (marcar sem rede e fechar a app à força), caso-limite (os dois marcam o mesmo produto sem rede), recuperação (rede lenta) e, só na B, sem dados (a alteração vai por SMS). Os passos exatos e os comandos estão em `docs/tac/protocolo.md`.

**Escolha: a B.** O problema que quero resolver é perder marcações sem ninguém saber, e só a B o resolve.

| Critério | A: fila da Firebase | B: fila no Room e SMS |
|---|---|---|
| Perda de dados | 5 em 50, todas no caso-limite | 0 em 55 |
| Tempo com rede normal (medido no mesmo dia, 22 dez) | mediana 120 ms, pior 207 ms | mediana 192 ms, pior 360 ms |
| Tempo depois de reabrir (dias diferentes) | mediana 2762 ms, pior 3867 ms | mediana 2753 ms, pior 3633 ms |
| Sem internet, com rede para SMS | espera pela internet | o SMS sai 5,5 a 6,0 s depois do toque |
| Clareza | só uma faixa geral "sem internet" | estado em cada produto e aviso "a dobrar" |
| Esforço | 1 ficheiro (`RepositorioItens.kt`, 81 linhas) e 1 linha para ligar a fila | 22 ficheiros novos e 12 mudados, cerca de 1900 linhas; 824 são em ficheiros só do SMS |

- **O que ganho:** nenhuma alteração perdida nos testes, o ecrã diz o que ainda não chegou e há um caminho quando não há internet.
- **O que perco:** cerca de 70 ms com rede normal, que não se notam, e muito mais código para manter. O SMS pode ser pago, pede autorização e não vai cifrado.

As linhas foram contadas com o `git diff` entre os commits bd69623 e ad63371, só em ficheiros Kotlin da app e sem os testes.

**Se uma hipótese mudar:**

- Se o supermercado tivesse sempre boa rede, a A chegava, com menos código e o mesmo resultado no caso normal. O SMS deixava de ser preciso.
- Se o que se marca valesse dinheiro (encomendas, stock), a regra de conflito passava para o servidor (Cloud Functions), onde ninguém a contorna, e o SMS só avisava.
- Se a lista tivesse muitas pessoas, cada alteração custava um SMS por pessoa. Juntavam-se mais alterações em cada SMS ou mandava-se só a quem está na loja.
- Se a Firebase ou o SMS falharem: sem Firebase, a alteração vai por SMS; sem SMS, fica na fila e o ecrã mostra que ainda não chegou. Se o SMS fosse pago ou bloqueado, desligava-se o interruptor do SMS e a B continuava com a fila e os vistos.

## 5. Testes e evidências

| Teste | Tipo | Esperado | Observado | Evidência |
|---|---|---|---|---|
| Teste do método: a Pessoa 2 entra na lista e a Pessoa 1 vê-a chegar (8 dez) | Normal | Chega em menos de 1 s, 0 perdas | 5 de 5 chegaram; mediana 196 ms, pior caso 917 ms, já corrigidos com os relógios | `medicoes/teste-metodo-*`, protocolo ponto 11 |
| Ensaio do SMS: receber o SMS da Cesto sem permissões (9 dez) | Normal | A app apanha o SMS | Apanhou, também com a app em 2.º plano | `medicoes/ensaio-sms/`, protocolo ponto 12 |
| SMS sem o código da app | Falha | É ignorado | Foi ignorado | Protocolo ponto 12 |
| SMS de um emulador para o outro | Falha | Chega ao outro emulador | O envio saiu sem erro, mas não chegou: limitação do emulador | `medicoes/ensaio-sms/registo-p1.txt` |
| Enviar SMS numa app instalada por .apk | Caso-limite | Aparece o pedido de permissão | Bloqueado ("App was denied access to SMS") até permitir as definições restritas; depois o SMS saiu | `medicoes/ensaio-sms/aviso-sms-bloqueado.png` |
| Abordagem A, normal: a Pessoa 1 marca 3 produtos (11 dez) | Normal | Chegam em menos de 1 s, 0 perdas | 15 de 15 chegaram; mediana 39 ms, pior caso 62 ms | `medicoes/A-normal-*`, protocolo ponto 13 |
| Abordagem A, falha: marca 3 sem rede, fecha a app e reabre com rede | Falha | Chegam depois de reabrir; nada mostra que estão pendentes | 15 de 15 chegaram, 2,3 a 3,9 s depois de reabrir. Sem rede, cada produto dizia "No teu carrinho", e só a faixa geral avisava que não havia internet | `medicoes/A-falha-*`, `A-falha-r1-p1.png` |
| Abordagem A, caso-limite: os dois marcam o mesmo produto sem rede | Caso-limite | Fica uma marcação e a outra perde-se sem aviso | 1 perda em cada uma das 5 repetições, sempre sem aviso. Em 4 ficou a da Pessoa 2 e numa a da Pessoa 1: fica quem chega por último ao servidor | `medicoes/A-limite-*` e capturas da repetição 1 |
| Abordagem A, recuperação: a Pessoa 2 em EDGE e depois em GPRS | Recuperação | O tempo sobe com EDGE e mais com GPRS, 0 perdas | 10 de 10 chegaram, em 43 a 58 ms: quase o mesmo que com rede normal. No teste extra, com a Pessoa 2 em GPRS a enviar, 81 a 90 ms. Uma alteração tem poucas centenas de bytes, e o limite do emulador corta sobretudo a velocidade | `medicoes/A-recuperacao-*`, protocolo ponto 13 |
| Junção da B, testes unitários (17 dez) | Caso-limite | Os dois marcam o p17 sem rede: ficam as duas marcações e o aviso "a dobrar". As mesmas alterações, em qualquer ordem, dão a mesma lista | 11 de 11 testes passaram, incluindo as 5040 ordens possíveis de 7 alterações. A 17 dez ainda não estava ligada à app | `app/src/test/java/pt/umaia/cesto/data/JuncaoTest.kt` |
| Fila da B, testes unitários (19 dez) | Falha | Envia por ordem, só passa à seguinte depois da confirmação e, se o servidor recusar, repete a mesma. Uma lista presa não prende as outras | 18 de 18 testes passaram | `FilaTest.kt` e `EnvioTest.kt`, em `app/src/test/java/pt/umaia/cesto/data/` |
| Fila da B na base de dados (19 dez) | Falha | Atualizar a app não apaga a lista antiga; o estado nunca anda para trás; sair da lista não apaga o que falta enviar | 6 de 6 testes passaram no Pixel_9 | `app/src/androidTest/java/pt/umaia/cesto/data/BaseDadosTest.kt` |
| Fila da B num só telemóvel, com o servidor a recusar (19 dez) | Falha | Sem rede e com a app fechada à força, nada se perde nem aparece como enviado | As 4 alterações ficaram na fila, por ordem e por enviar | Protocolo, ponto 14 |
| B entre duas pessoas, com as regras publicadas (19 dez) | Normal e caso-limite | As alterações e os recibos passam de uma pessoa para a outra. Se os dois marcarem o mesmo sem rede, ficam as duas marcações | Passou, uma vez cada passo: 0 perdas e os dois ecrãs iguais no fim. Foi num só emulador com dois perfis. Depois de um tempo sem rede, o envio demorou 5 a 27 s. Falta repetir em dois telemóveis | Protocolo, ponto 14 |
| B, estados e aviso "a dobrar" (22 dez) | Caso-limite | O ecrã mostra até onde chegou cada alteração. Se os dois marcarem o mesmo sem rede, os dois veem o aviso e podem escolher | Passou, uma vez cada passo, num só emulador com dois perfis: relógio, visto, dois vistos e aviso nos dois ecrãs. 13 de 13 testes unitários passaram | Protocolo, ponto 14; `EstadoDoItemTest.kt` e `TextosTest.kt` |
| B, voltar a ligar depois de 20 a 120 s sem rede (22 dez) | Recuperação | A alteração segue logo que a internet volta | 4 vezes: 2,0 a 2,3 s (antes, 4,9 a 27,0 s) | Protocolo, ponto 14; `ReligarTest.kt` |
| SMS da B, testes unitários (22 dez) | Falha e caso-limite | A mensagem chega igual, cabe em 140 bytes e é recusada se mudar uma letra, a chave ou a lista. Só sai SMS sem internet | 13 de 13 testes passaram | `MensagemSmsTest.kt` e `EnvioSmsTest.kt` |
| SMS da B na app (22 dez) | Sem dados | Sem dados, a alteração segue por SMS e o outro recebe-a, mesmo com a app fechada. Os falsos são recusados e os repetidos ignorados | Passou, uma vez cada passo. O envio foi real; a chegada foi simulada pela consola do emulador. Falta repetir com dois telemóveis | Protocolo, ponto 15; `medicoes/B-sms-recebido.png` e `B-sms-guia.png` |
| Abordagem B, normal: a Pessoa 1 marca 3 produtos (22 dez) | Normal | Chegam em menos de 1 s, 0 perdas | 15 de 15 chegaram; mediana 192 ms, pior caso 360 ms. A A, repetida no mesmo dia, deu mediana de 120 ms | `medicoes/B-normal-*` e `A-normal-extra-*`, protocolo ponto 16 |
| Abordagem B, falha: marca 3 sem rede, fecha a app e reabre com rede | Falha | Chegam depois de reabrir, e o ecrã mostra que estão pendentes | 15 de 15 chegaram, 2,2 a 3,6 s depois de reabrir. Sem rede, cada produto dizia "Só no teu telemóvel" | `medicoes/B-falha-*`, `B-falha-r1-p1.png` |
| Abordagem B, caso-limite: os dois marcam o mesmo produto sem rede | Caso-limite | Ficam as duas marcações e aparece o aviso "a dobrar" | 0 perdas nas 5 repetições, com o aviso nos dois ecrãs | `medicoes/B-limite-*` e capturas da repetição 1 |
| Abordagem B, recuperação: a Pessoa 2 em EDGE e depois em GPRS | Recuperação | 0 perdas | 10 de 10 chegaram, em 163 a 280 ms | `medicoes/B-recuperacao-*`, protocolo ponto 16 |
| Abordagem B, sem dados: a Pessoa 1 acrescenta um produto só com rede para SMS | Sem dados | O SMS sai, o outro recebe-o e o recibo volta | 5 de 5. O SMS saiu 5,5 a 6,0 s depois do toque. Entre os emuladores foi levado pela consola, por isso não há tempo de chegada | `medicoes/B-semdados-*`, protocolo ponto 16 |

A comparação das duas abordagens e a escolha estão na secção 4.

## 6. Contributo próprio e uso de IA

**O que reutilizei:** Android Jetpack (Compose, Room, DataStore, Navigation), Firebase (Realtime Database e login anónimo) e o SMS Retriever da Google.

**O trabalho de TAC:** a decisão entre a A e a B, a fila, a junção, os estados no ecrã, o canal SMS e as 45 medições (mais as repetições de controlo). Há 78 testes unitários e 9 da base de dados, que contam também os de CM.

**Uso de IA:** usei o Claude (Anthropic) para escrever código, testes e textos e para automatizar as medições.

**Uma sugestão corrigida:** para remover um produto, a IA ponderou apagar tudo o que havia dele. Assim, se o outro o tivesse marcado sem rede, a marcação perdia-se em silêncio. Remover passou a anular só o que a pessoa via. Verifiquei com um teste em que o outro marca o produto ao mesmo tempo: a marcação fica (`JuncaoTest.kt`).

**Base partilhada com CM:**

| UC | Trabalho apresentado | Contributo individual | Evidência |
|---|---|---|---|
| CM | App Cesto: ecrãs, catálogo, listas partilhadas e cópia local | Desenho, ecrãs, ligação à Firebase e ao Room | `ui/`, `data/` e commits `CM:` |
| TAC | Decisão entre A e B e canal SMS | Fila, junção, estados, SMS e medições | `Juncao.kt`, `Envio.kt`, `MensagemSms.kt`, `medicoes/` e commits `TAC:` |
