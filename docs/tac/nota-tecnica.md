# Nota técnica - Cesto: marcações sem rede numa lista de compras partilhada

TAC, M2. Rascunho: secções 1 e 2 escritas a 7 dez; as outras ficam para depois das medições.

## 1. Problema e público

Duas pessoas que fazem compras juntas, como uma família ou colegas de casa, costumam dividir a lista: uma está no supermercado e a outra em casa, ou cada uma vai a um corredor. Usam uma lista partilhada no telemóvel e marcam o que já está no carrinho, para a outra pessoa não comprar o mesmo.

O problema é que dentro do supermercado a rede é muitas vezes fraca ou nenhuma. Uma marcação feita sem rede pode demorar a chegar, perder-se se a app for fechada, ou ser apagada pela marcação de outra pessoa ao mesmo produto. Quem marca não sabe se o outro já viu. O resultado são produtos comprados a dobrar ou esquecidos.

O público é quem faz as compras com a app Cesto. Precisa de duas coisas: confiar que o que marcou chega aos outros, e saber quando ainda não chegou. Não é preciso uma conta: cada pessoa escreve o nome e entra na lista com um código de 6 caracteres.

Ficam fora deste estudo: contas com email e password, pagamentos, iOS, várias listas abertas ao mesmo tempo e notificações. O estudo é só sobre o que acontece a uma marcação feita sem rede.

## 2. A decisão

A pergunta é: o que acontece a uma marcação feita sem rede? Comparo duas abordagens plausíveis na mesma app, com um interruptor (MODO_SYNC) para escolher uma ou outra.

**A - Fila do Firebase.** A Realtime Database tem persistência offline: o SDK guarda a escrita no telemóvel e envia-a quando houver rede. Já está ligada na app de CM, por isso não custa código novo. Se duas pessoas marcarem o mesmo produto sem rede, fica a última escrita a chegar ao servidor e a primeira desaparece sem aviso. O ecrã também não mostra o que ainda está por enviar: a marcação parece feita mesmo que ainda não tenha saído do telemóvel.

**B - Fila própria no Room.** Cada alteração fica numa tabela local com um estado: PENDENTE, CONFIRMADA ou RECUSADA. Quando a rede volta, as alterações são enviadas por ordem. A marcação usa uma transação no servidor, por isso fica com o produto quem chegou primeiro e o outro recebe o aviso "Já estava no carrinho da Pessoa 1". O ecrã mostra um relógio enquanto a marcação está pendente e um visto quando o servidor confirma. Exige mais código: uma tabela, um sincronizador, a transação e o ícone.

Comparo as duas com quatro critérios:

1. **Perda de dados:** marcações que não chegam ou que são sobrescritas sem aviso, em 5 repetições de cada cenário.
2. **Tempo até o outro ver:** em milissegundos, com rede normal, com EDGE e GPRS, e depois de um período sem rede.
3. **Clareza para o utilizador:** o ecrã diz o que ainda está por enviar?
4. **Esforço:** linhas de código e ficheiros alterados em cada abordagem.

Os cenários são quatro: normal, falha (marcar sem rede e fechar a app à força), caso-limite (os dois marcam o mesmo produto sem rede) e recuperação (rede lenta). Os passos exatos e os comandos estão em `docs/tac/protocolo.md`.

## 3. O que implementei

(por escrever: separar o que é de CM do que é de TAC)

## 4. Método

(por escrever: emuladores, cenários, repetições e registo de eventos; ver `docs/tac/protocolo.md`)

## 5. Resultados

(por escrever depois das medições: tabela com o caso normal, a falha e o caso-limite)

## 6. Decisão

(por escrever: o que ganho e o que perco com a escolha)

## 7. Se uma hipótese mudar

(por escrever)

## 8. Uso de IA

(por escrever: uma sugestão aceite, corrigida ou descartada e como a verifiquei; ver `docs/tac/ia.md`)
