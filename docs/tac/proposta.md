# M2 · Proposta individual (TAC) — respostas para o formulário

Copia cada resposta para a questão com o mesmo número no formulário do Moodle.

---

## Questão 1 · Título provisório

Cesto: lista de compras partilhada que não perde marcações quando a rede falha

---

## Questão 2 · Área

Computação Móvel

---

## Questão 3 · Problema, situação e para quem

Quando duas pessoas fazem compras juntas (uma família ou colegas de casa), dividem a lista: uma está no supermercado e a outra em casa, ou cada uma vai a um corredor. Usam uma lista partilhada no telemóvel e marcam o que já está no carrinho.

Dentro do supermercado a rede é muitas vezes fraca ou nenhuma. Uma marcação feita sem rede pode demorar a chegar, perder-se ou ser apagada pela marcação de outra pessoa. Quem usa a app não sabe se a outra pessoa já viu, e o resultado são produtos comprados a dobrar ou esquecidos.

A solução serve a quem faz as compras: precisa de confiar que o que marcou chega aos outros, e de saber quando ainda não chegou.

Não prevejo monetizar o protótipo. Numa versão comercial, quem decidiria a compra seria uma cadeia de supermercados que oferecesse a app aos clientes, e não a pessoa que a usa.

---

## Questão 4 · O que fará o protótipo

O protótipo é uma app Android (Kotlin, Jetpack Compose) com uma lista de compras partilhada em tempo real e uma cópia local no telemóvel.

Percurso a demonstrar, com dois telemóveis (emuladores):
1. A Pessoa 1 cria uma lista e recebe um código de 6 caracteres. A Pessoa 2 entra na mesma lista com esse código.
2. A Pessoa 1 adiciona produtos do catálogo de teste. Aparecem no telemóvel da Pessoa 2.
3. No supermercado, sem rede (modo de avião), a Pessoa 2 marca dois produtos e fecha a app.
4. Ao reabrir com rede, as marcações chegam à Pessoa 1, que vê "No carrinho da Pessoa 2".
5. Caso-limite: os dois marcam o mesmo produto sem rede e voltam a ligar-se. A app tem de resolver o conflito sem perder informação em silêncio.

Fica fora do âmbito: contas com email e password, pagamentos, fotografias dos produtos, iOS, várias listas abertas ao mesmo tempo, notificações e publicação na Play Store.

No portfólio vou mostrar: o vídeo do percurso, a tabela de medições das duas abordagens, a nota técnica, o README para reproduzir a demonstração e o histórico de commits.

---

## Questão 5 · Decisão a estudar

Decisão: o que acontece a uma marcação feita sem rede?

Abordagem A, a fila do Firebase. O SDK do Firebase guarda a alteração no telemóvel e envia-a quando houver rede. Se duas pessoas alterarem o mesmo produto, fica a última escrita. É simples, mas o utilizador não vê o que ainda está por enviar.

Abordagem B, uma fila própria no Room. Cada alteração fica guardada numa tabela local com um estado (pendente, confirmada ou recusada) e é enviada por ordem quando volta a rede. A marcação usa uma transação para que fique com o produto quem chegou primeiro, e o outro recebe um aviso. O ecrã mostra o que está pendente. Exige mais código.

Critérios de comparação:
1. Perda de dados: alterações que não chegam ou que são sobrescritas sem aviso, em 5 repetições de cada cenário.
2. Tempo até o outro telemóvel ver a alteração, em milissegundos, com rede normal, EDGE, GPRS e depois de um período sem rede.
3. Clareza para o utilizador: o ecrã indica o que ainda não foi enviado?
4. Esforço: linhas de código e ficheiros alterados.

---

## Questão 6 · Recursos, dependência crítica e alternativa

Recursos:
- Android Studio com dois emuladores (Pixel 9, API 37), Kotlin, Jetpack Compose, Room e DataStore.
- Firebase Realtime Database e Firebase Authentication anónima, no plano gratuito.
- adb para simular falhas: rede lenta (EDGE e GPRS), modo de avião e fecho forçado da app.
- Dados de teste: um catálogo fictício de 20 produtos em JSON e nomes fictícios.
- Git e GitHub para o código e as evidências.

Dependência crítica: o Firebase Realtime Database, um serviço externo.

Alternativa se falhar: o Firebase Local Emulator Suite, que corre a mesma base de dados no PC, sem internet e sem limites de quota. Se os dois emuladores forem pesados demais para o PC, uso um emulador e um telemóvel real.

---

## Questão 7 · Caso normal, falha, caso-limite e evidência

Caso normal: com os dois telemóveis ligados, uma marcação aparece no outro em menos de um segundo, sem perdas, nas duas abordagens.

Falha: a Pessoa 1 fica sem rede, marca três produtos e a app é fechada à força. Ao reabrir com rede, espero que as três marcações cheguem à Pessoa 2 nas duas abordagens. Na A nada indica que estavam pendentes. Na B os três itens mostram "pendente" até o servidor confirmar.

Caso-limite e recuperação: os dois marcam o mesmo produto sem rede e voltam a ligar-se com alguns segundos de diferença. Na A espero que a última escrita apague a primeira sem aviso. Na B espero que fique quem chegou primeiro e que o outro veja "Já estava no carrinho da Pessoa 1". Também vou medir os tempos com rede lenta.

Evidência a guardar:
- os registos de eventos de cada repetição, com a hora em milissegundos, exportados do Logcat;
- uma tabela CSV com as perdas e os tempos de cada cenário;
- capturas de ecrã e um vídeo dos dois telemóveis;
- os comandos adb usados, no README, para qualquer pessoa repetir as medições;
- testes unitários da regra de conflito.

---

## Questão 8 · O que vou implementar e decidir, e uso de IA

A app base (Cesto) é também o meu projeto de Computação Móvel, onde é avaliada a app em si: ecrãs, Firebase, Room e lista partilhada.

Em TAC a minha contribuição é o estudo da sincronização sem rede:
- o registo de eventos com tempos;
- a abordagem B (a fila no Room com estados, o envio quando volta a rede, a regra de conflito com transação e o indicador no ecrã);
- um interruptor para correr a mesma app com A ou com B;
- os cenários de teste, as medições e a nota técnica.

No fim decido qual das abordagens fica, com base nos dados, e explico o que se ganha e o que se perde.

Uso Claude para planear o projeto e rever código e os comandos de teste. Verifico cada resultado compilando, correndo os testes unitários e repetindo os cenários nos emuladores. Registo num ficheiro (docs/tac/ia.md) as sugestões que aceitei, corrigi ou descartei.

Um exemplo já registado: a IA propôs versões de bibliotecas (Kotlin 2.2.10 com o Firebase BoM 35.2.0) que não compilavam. Verifiquei compilando, o erro mostrou que o Firebase Auth exigia Kotlin 2.4, e a correção (Kotlin 2.4.21) foi confirmada com um build.
