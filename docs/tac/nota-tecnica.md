# Nota técnica - Cesto: a lista de compras partilhada quando a internet falha

TAC, M2. Rascunho em Markdown, com as 6 partes que o enunciado pede. As secções 1, 2 e 4 estão escritas (revistas a 9 dez) e a 5 já tem os primeiros testes. A versão final é feita em LaTeX, com o modelo do M2, na pasta `relatorio/`.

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
- **"Vou eu":** antes de ir ao corredor, reservas o produto e o outro não vai também.

| Benefício esperado | Como verifico |
|---|---|
| Uma alteração chega ao outro mesmo sem dados móveis | Cenário sem dados (secção 4) e teste no supermercado: em quantos sítios da loja não há dados mas sai um SMS |
| Nenhuma alteração se perde nem é apagada em silêncio | Caso-limite nas duas abordagens: perdas em 5 repetições |
| Quem usa sabe o que ainda não chegou | Captura do ecrã em cada cenário: o estado aparece? |
| Não se compra a dobrar | No caso-limite, o aviso "a dobrar" aparece nos dois telemóveis |

O que observei: (por preencher com o teste no supermercado e as medições).

## 3. Soluções existentes

(por escrever na semana 4: o Bring!, o Listonic e o Google Keep, com a fonte de cada um. O que fazem quando não há dados e o que a Cesto faz de diferente.)

## 4. Arquitetura e decisão técnica

A figura 1 (`docs/tac/arquitetura.svg`) mostra a arquitetura: os dois telemóveis com a mesma app, a Firebase (Realtime Database e login anónimo, no plano gratuito), o canal SMS, que só existe na abordagem B, e a medição. O que é de CM e de TAC, e o que já está feito, aparece com cores e contornos diferentes.

A pergunta é: o que acontece a uma alteração feita sem rede? Comparo duas abordagens plausíveis na mesma app, com um interruptor (MODO_SYNC) para escolher uma ou outra.

**A - Fila do Firebase.** A Realtime Database tem persistência offline: o SDK guarda a escrita no telemóvel e envia-a quando houver rede. Já está ligada na app de CM, por isso não custa código novo. Se duas pessoas marcarem o mesmo produto sem rede, fica a última escrita a chegar ao servidor e a primeira desaparece sem aviso. O ecrã também não mostra o que ainda está por enviar: a marcação parece feita mesmo que ainda não tenha saído do telemóvel. Sem dados móveis, a alteração espera até voltar a internet.

**B - Fila própria no Room, com SMS.** Cada alteração fica numa tabela local e guarda até onde chegou: só no telemóvel, no servidor ou já no telemóvel do outro. Com internet, as alterações vão por ordem para a Firebase. Sem dados, vão por SMS, enviado pelo próprio telemóvel, e o outro telemóvel apanha-o com o SMS Retriever, que não pede permissões. Cada SMS leva uma assinatura (HMAC), para um SMS falso ser recusado e um repetido ser ignorado. Se duas pessoas mexerem no mesmo produto sem rede, a app junta as duas alterações e avisa "leite a dobrar". O ecrã mostra em cada produto até onde chegou a alteração (relógio, visto ou dois vistos) e se foi por internet ou por SMS. Exige mais código: uma tabela, um sincronizador, a junção, o canal SMS e os estados no ecrã.

**Mudança desde a proposta.** Na proposta, o conflito da B resolvia-se com uma transação no servidor: ficava quem chegasse primeiro. Com o SMS, as alterações também viajam sem passar pelo servidor, por isso deixa de haver quem decida quem chegou primeiro. Juntar as duas dá o mesmo resultado em qualquer ordem e mostra o que aconteceu de facto: o leite está nos dois carrinhos.

**O SMS num .apk.** A app é distribuída como .apk no GitHub. O ensaio de 9 dez (secção 5) mostrou que, numa app instalada assim, o Android 17 bloqueia o envio de SMS até a pessoa permitir as definições restritas uma vez. A app vai ter um ecrã-guia com esses passos. Sem essa permissão, a Cesto funciona só com internet.

Comparo as duas com quatro critérios:

1. **Perda de dados:** alterações que não chegam ou que são sobrescritas sem aviso, em 5 repetições de cada cenário.
2. **Tempo até o outro ver:** em milissegundos, com rede normal, com EDGE e GPRS, depois de um período sem rede e, na B, sem dados (SMS).
3. **Clareza para o utilizador:** o ecrã diz o que ainda está por enviar e até onde chegou?
4. **Esforço:** linhas de código e ficheiros alterados em cada abordagem.

Os cenários são cinco: normal, falha (marcar sem rede e fechar a app à força), caso-limite (os dois marcam o mesmo produto sem rede), recuperação (rede lenta) e, só na B, sem dados (a alteração vai por SMS). Os passos exatos e os comandos estão em `docs/tac/protocolo.md`.

**Escolha:** (por escrever depois das medições: o que ganho e o que perco.)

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

(As medições de A e B entram aqui nas semanas 4 e 5.)

## 6. Contributo próprio e uso de IA

(por escrever: o que reutilizei, o que fiz eu, a tabela da base partilhada com CM e uma sugestão da IA aceite, corrigida ou descartada e como a verifiquei; ver `docs/tac/ia.md`.)
