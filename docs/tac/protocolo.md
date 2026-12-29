# Protocolo de medição - TAC (M2)

Como comparo as duas abordagens de sincronização sem rede (A e B) com a mesma app, os mesmos cenários e os mesmos critérios. Qualquer pessoa deve conseguir repetir as medições seguindo este ficheiro.

## 1. O que se compara

A decisão a estudar: o que acontece a uma marcação feita sem rede, dentro do supermercado?

- **Abordagem A, fila do Firebase.** O SDK guarda a escrita no telemóvel (persistência offline ligada) e envia-a quando houver rede. Se duas pessoas marcarem o mesmo produto, fica a última escrita. O ecrã não mostra o que está por enviar.
- **Abordagem B, fila própria no Room, com SMS.** Cada alteração fica numa tabela do Room e guarda até onde chegou: só no telemóvel, no servidor ou já no telemóvel do outro. Com internet vai por ordem para a Firebase; sem dados vai por SMS (ponto 12). Se duas pessoas mexerem no mesmo produto sem rede, a app junta as duas alterações e avisa "a dobrar". O ecrã mostra um relógio enquanto a alteração está só no telemóvel, um visto quando chega ao servidor e dois vistos quando chega ao outro telemóvel.

Revisto a 9 dez: na proposta, o conflito da B era resolvido com uma transação (ficava quem chegasse primeiro). Com o SMS, as alterações também viajam sem passar pelo servidor, por isso passou a ser "junta e avisa". A razão está na nota técnica, secção 4.

A app tem um interruptor (feito a 19 dez) que escolhe A ou B. Assim mede-se a mesma app e só muda a abordagem:

- no ecrã de entrada, carregar cerca de 1 s no símbolo do cesto troca a abordagem das listas novas, e a app mostra "Listas novas: abordagem A" (ou B). Desde 23 dez, sem tocar em nada, é a B, a escolhida. Nas medições era a A;
- a abordagem fica guardada na lista (`modo`, na Firebase). Quem entra com o código usa a abordagem da lista, por isso os dois telemóveis estão sempre na mesma;
- as listas antigas não têm `modo` e continuam na A.

## 2. Critérios

| Critério | Como se mede | Unidade |
|---|---|---|
| Perda de dados | Marcações que não chegam ao outro telemóvel ou que são sobrescritas sem aviso | N.º em 5 repetições |
| Tempo até o outro ver | Hora de receção na Pessoa 2 menos hora de envio na Pessoa 1, tiradas do Logcat e corrigidas com a diferença de relógio (ponto 5). Na B também sem dados (SMS) | ms (média e pior caso) |
| Clareza para o utilizador | O ecrã diz o que ainda está por enviar e até onde chegou? | Sim ou não, com captura |
| Esforço | Alterações nos commits de cada abordagem | Linhas e ficheiros |

## 3. Material

- Dois emuladores com a mesma imagem (Pixel 9, API 37, Google Play, páginas de 16 KB):
    - **Pixel_9** (no Device Manager aparece como "Pixel 9"): faz de Pessoa 1;
    - **Pixel_9_2** ("Pixel 9 (2)"): faz de Pessoa 2. Criado a 7 dez com as mesmas definições do primeiro.
- A mesma APK de debug instalada nos dois.
- O catálogo de teste `firebase/catalogo.json` (20 produtos fictícios, p01 a p20) já importado na Realtime Database.
- Os nomes usados na app são sempre "Pessoa 1" e "Pessoa 2".

**Memória do PC.** Cada emulador ocupa cerca de 4 GB, mesmo pedindo 2 GB (o emulador sobe a memória para 4096 MB nesta imagem). A 7 dez, com os dois ligados e o Android Studio aberto, o PC ficou com cerca de 200 MB livres e um dos emuladores fechou a app por falta de memória. Para medir: fechar o Android Studio, o browser e outras apps pesadas. Se mesmo assim não der, segue-se o plano B do plano: um emulador e um telemóvel real.

## 4. Comandos

Correm na consola do PC (PowerShell ou Git Bash), na pasta do projeto. O `adb` está em `%LOCALAPPDATA%\Android\Sdk\platform-tools` e o `emulator` em `%LOCALAPPDATA%\Android\Sdk\emulator`. O primeiro emulador a arrancar fica `emulator-5554` e o segundo `emulator-5556` (confirmar com `adb devices`). Nos exemplos, `<serial>` é um destes dois. Os ficheiros das medições ficam na pasta `medicoes` do projeto.

| Para quê | Comando |
|---|---|
| Ver os emuladores ligados | `adb devices` |
| Instalar a app | `adb -s <serial> install -r app\build\outputs\apk\debug\app-debug.apk` |
| Abrir a app | `adb -s <serial> shell am start -n pt.umaia.cesto/.MainActivity` |
| Fechar a app à força | `adb -s <serial> shell am force-stop pt.umaia.cesto` |
| Modo de avião ligado / desligado | `adb -s <serial> shell cmd connectivity airplane-mode enable` / `disable` |
| Desligar / ligar o Wi-Fi | `adb -s <serial> shell svc wifi disable` / `enable` |
| Desligar / ligar os dados móveis | `adb -s <serial> shell svc data disable` / `enable` |
| Simular a chegada de um SMS | `adb -s <serial> emu sms send <número de quem envia> "<texto>"` |
| Rede lenta | `adb -s <serial> emu network speed edge` e `adb -s <serial> emu network delay edge` (ou `gprs`) |
| Voltar à rede normal | `adb -s <serial> emu network speed full` e `adb -s <serial> emu network delay none` |
| Ver o perfil de rede atual | `adb -s <serial> emu network status` |
| Hora do emulador em ms | `adb -s <serial> shell date +%s%3N` |
| Limpar o registo | `adb -s <serial> logcat -c` |
| Guardar o registo | `adb -s <serial> logcat -d -v epoch -s RegistoSync > medicoes\<nome>.txt` |
| Apagar os dados da app (entrar como pessoa nova) | `adb -s <serial> shell pm clear pt.umaia.cesto` |
| Arrancar a frio (se um emulador ficar sem internet) | `emulator -avd Pixel_9 -port 5554 -no-snapshot-load` (ou `Pixel_9_2` e `5556`) |

### Cuidados com a rede lenta (descobertos a 7 dez)

1. **Só funciona com o Wi-Fi desligado.** Com o Wi-Fi ligado, o tráfego não passa pelo limitador e os tempos não mudam. Antes de usar `edge` ou `gprs`, desligar o Wi-Fi desse emulador (fica só com dados móveis).
2. **Só se nota em ligações novas.** Uma ligação à Firebase que já estava aberta antes de mudar o perfil continuou rápida (cerca de 0,1 s por escrita). Por isso, depois de mudar o perfil, fecha-se a app à força e volta-se a abrir, para a ligação abrir já com a rede lenta.
3. **O `ping` não serve para confirmar.** Nos dados móveis do emulador o `ping` para fora falha sempre, mas a internet funciona. Para confirmar que a rede está lenta, mede-se um pedido HTTP:

   ```
   adb -s <serial> shell "date +%s%3N; printf 'GET / HTTP/1.0\r\n\r\n' | toybox nc -w 10 www.google.com 80 > /dev/null; date +%s%3N"
   ```

   A diferença entre os dois números foi de cerca de 110 ms com rede normal e de 1300 a 1600 ms com GPRS.

## 5. Relógios

O plano partia do princípio de que os dois emuladores têm a hora do PC. O teste de 7 dez mostrou que não é bem assim: o Pixel_9 estava cerca de 0,6 s atrasado em relação ao PC e o Pixel_9_2 cerca de 0,1 s. Meio segundo de diferença estraga a medição do cenário normal, onde se espera menos de 1 s.

A 8 dez as diferenças já eram outras e mudaram de um arranque para o outro: o Pixel_9 estava a -606 ms e, depois de um arranque a frio, a -249 ms; o Pixel_9_2 estava a -530 ms. Não há um valor fixo, por isso mede-se em todas as sessões.

Em cada sessão:

1. Para cada emulador, medir 3 vezes a diferença para o PC (em PowerShell). O comando lê a hora do PC antes e depois de ler a do emulador e usa o meio, porque o próprio `adb` demora 40 a 150 ms:

   ```powershell
   $a = [DateTimeOffset]::Now.ToUnixTimeMilliseconds(); $emu = [long](adb -s emulator-5554 shell date +%s%3N); $b = [DateTimeOffset]::Now.ToUnixTimeMilliseconds(); $emu - [long](($a + $b) / 2)
   ```

2. Fazer isto no início e no fim da sessão e guardar tudo em `medicoes/relogios-AAAA-MM-DD.txt`. Nos cálculos usa-se o valor do meio das 3 medições do início.
3. Nos tempos, corrigir: tempo real = (receção - diferença de quem recebe) - (envio - diferença de quem envia). O `tempos.py` faz esta conta (ponto 9).

A 8 dez, as 3 leituras de cada emulador variaram até 20 ms e a diferença entre os dois relógios só mudou 5 ms em 4 minutos. Com o PC sem memória o erro pode ser maior. Se os resultados do cenário normal ficarem perto do erro, diz-se isso na nota técnica.

## 6. Registo de eventos

A app escreve no Logcat (`RegistoSync.kt`, feito a 8 dez na tarefa tac3a), com a etiqueta `RegistoSync`, uma linha por evento. Quem usa a app não vê nada. Formato de cada linha:

```
evento=ENVIO sitio=listas/59XU34/membros/tHV9ZHJtngUR3SQAxJhspnk9I7C2 abordagem=A t=1796747406884
```

- `evento`: ENVIO (a app vai escrever na Firebase, depois de confirmar que há ligação), RECECAO (a app viu esse sítio pela primeira vez: chegou de outro telemóvel ou já lá estava quando a app abriu) e, só na B, SERVIDOR (o servidor confirmou a alteração) e OUTRO (o outro telemóvel confirmou que a recebeu). Os eventos do SMS definem-se quando o SMS estiver na app.
- Na B, o ENVIO é escrito quando a pessoa toca, mesmo sem rede, tal como na A. Assim os tempos das duas contam a partir do mesmo momento.
- `sitio`: o caminho na Firebase. É o que liga o envio num telemóvel à receção no outro. Para já há `listas/<código>` (criar uma lista) e `listas/<código>/membros/<uid>` (entrar numa lista). Na A, cada produto é `listas/<código>/itens/<produto>`. Na B, cada alteração tem o seu sítio, `listas/<código>/alteracoes/<id>`, e a linha acaba com `tipo=` e `produto=`.
- `abordagem`: A ou B, a da lista aberta.
- `t`: hora do telemóvel em milissegundos (`System.currentTimeMillis()`).

Quem é a Pessoa 1 ou a Pessoa 2 vê-se pelo nome do ficheiro do registo (ponto 9).

## 7. Preparação de cada sessão

1. Fechar as apps pesadas do PC (ponto 3).
2. Abrir os dois emuladores e confirmar com `adb devices`.
3. Confirmar que os dois têm internet com o pedido HTTP do ponto 4 (deve aparecer `HTTP/1.0 200 OK`). Se um não responder, desligá-lo e arrancá-lo a frio (ponto 4). A 8 dez o Pixel_9 ficou duas vezes sem internet depois de um arranque rápido.
4. Compilar e instalar a mesma APK nos dois. A abordagem escolhe-se ao criar a lista, no interruptor (ponto 1).
5. Medir os relógios (ponto 5).
6. No Pixel_9, a Pessoa 1 cria uma lista. No Pixel_9_2, a Pessoa 2 entra com o código.
7. A Pessoa 1 adiciona à lista os produtos dos cenários: p01, p05, p07, p11, p13, p15, p17 e p19, todos por marcar.
8. Antes de cada repetição: os dois com rede normal e Wi-Fi ligado, todos os produtos por marcar, e `logcat -c` nos dois.
9. No fim da sessão, medir outra vez os relógios.

## 8. Cenários

5 repetições de cada cenário com cada abordagem: 4 cenários × 2 abordagens × 5 repetições = 40 repetições, mais 5 do cenário sem dados, que só existe na B. 45 no total.

### Normal

1. Os dois com rede normal.
2. A Pessoa 1 marca p01, p05 e p07, com cerca de 2 s entre cada.
3. Esperar 10 s e guardar os registos dos dois.

Esperado: as 3 chegam à Pessoa 2 em menos de 1 s, 0 perdas, nas duas abordagens.

### Falha

1. Modo de avião ligado no Pixel_9.
2. A Pessoa 1 marca p11, p13 e p15.
3. Fechar a app à força no Pixel_9.
4. Desligar o modo de avião e voltar a abrir a app.
5. Esperar 30 s e guardar os registos dos dois.

Esperado: as 3 chegam depois de reabrir. Mede-se o tempo desde que a app reabre até chegarem. Na A nada indicava que estavam pendentes; na B os 3 mostram o relógio até o servidor confirmar.

### Caso-limite

1. Modo de avião ligado nos dois.
2. A Pessoa 1 marca p17. Depois a Pessoa 2 marca p17.
3. Desligar o modo de avião no Pixel_9. Esperar 5 s. Desligar no Pixel_9_2.
4. Esperar 30 s. Guardar os registos e uma captura dos dois ecrãs.

Esperado: na A fica a marcação de quem ligou por último e a outra desaparece sem aviso (conta como 1 perda). Na B ficam as duas: a app junta-as e os dois veem o aviso "a dobrar" (0 perdas).

### Recuperação

1. No Pixel_9_2: desligar o Wi-Fi, pôr o perfil `edge`, fechar a app à força e voltar a abri-la. Confirmar a rede lenta com o pedido HTTP do ponto 4.
2. A Pessoa 1 marca p19. Medir o tempo até a Pessoa 2 a ver.
3. No Pixel_9_2: perfil `gprs`, fechar e abrir a app outra vez.
4. A Pessoa 1 desmarca p19. Medir o tempo até a Pessoa 2 ver.
5. Voltar à rede normal (`full`, `none`) e ligar o Wi-Fi. Guardar os registos.

Esperado: o tempo sobe com EDGE e mais ainda com GPRS, sem perdas. Na B o relógio mostra a espera.

### Sem dados (só na B)

**Mudou a 22 dez:** na app, só manda SMS quem está sem internet. Por isso é a Pessoa 1, sem dados, que acrescenta o p20, e a Pessoa 2 que o recebe por SMS (ponto 16). Os passos abaixo são os que tinha planeado.

1. No Pixel_9 (a Pessoa 1, na loja): desligar o Wi-Fi e os dados móveis. Fica só com rede para chamadas e SMS.
2. No Pixel_9_2, a Pessoa 2 (em casa, com internet) acrescenta p20 à lista.
3. O SMS não passa de um emulador para o outro (ponto 12). Por isso, nos emuladores, copia-se o texto do SMS do registo da Pessoa 2 e simula-se a chegada no Pixel_9 com o comando de SMS da consola. Com dois telemóveis reais, o SMS segue pela rede móvel.
4. Esperar 30 s. Guardar os registos e uma captura dos dois ecrãs.

Esperado: o p20 aparece no telemóvel da Pessoa 1 com uma notificação e com a indicação de que veio por SMS; no da Pessoa 2 aparecem os dois vistos. Nos emuladores mede-se só se chega e o que o ecrã mostra. O tempo do SMS só se mede com dois telemóveis reais (extra A). A regra de quando a app manda um SMS fecha-se na semana 5, quando a B existir.

## 9. Onde ficam os resultados

**Registos:** um ficheiro por telemóvel e por repetição, em `medicoes/`, com o nome `<abordagem>-<cenário>-r<repetição>-p<pessoa>.txt`. Exemplo: `A-falha-r3-p1.txt` é o registo da Pessoa 1 na 3.ª repetição do cenário de falha com a abordagem A. Cenários: `normal`, `falha`, `limite`, `recuperacao` e, só na B, `semdados`.

**Tempos:** o `tempos.py` lê o registo de quem envia e o de quem recebe e mostra, para cada envio, o tempo já corrigido com os relógios, ou "não chegou":

```
py medicoes\tempos.py <registo de quem envia> <diferença dele> <registo de quem recebe> <diferença dele>
```

**Tabela:** `medicoes/resultados.csv`, uma linha por repetição (45 linhas: 40 criadas a 8 dez e 5 do cenário sem dados acrescentadas a 9 dez, com a abordagem, o cenário e a repetição preenchidos), com estas colunas:

| Coluna | O que leva |
|---|---|
| abordagem | A ou B |
| cenario | normal, falha, limite, recuperacao ou semdados |
| repeticao | 1 a 5 |
| data | AAAA-MM-DD |
| enviadas | marcações feitas |
| recebidas | marcações que chegaram ao outro telemóvel |
| perdas | não chegaram ou foram sobrescritas sem aviso |
| tempo_1_ms, tempo_2_ms, tempo_3_ms | tempo de cada marcação, já corrigido com os relógios. Na recuperação: tempo_1 é EDGE e tempo_2 é GPRS |
| pendente_visivel | sim ou não: o ecrã mostrava que estava por enviar? |
| notas | o que correu de diferente |

Cada sessão de medição acaba com um commit `TAC:` com os ficheiros dessa sessão.

## 10. Falhas simuladas: o que confirmei a 7 dez

Ainda não há lista partilhada, por isso só se confirmou que cada falha se reproduz e que a app reage a ela. Usei o ecrã de entrada (entrar numa lista com um código) e o ecrã de produtos.

| Falha | Como a provoquei | O que vi |
|---|---|---|
| Segundo emulador | Pixel_9_2 criado com as definições do Pixel_9 | Arrancou em cerca de 1 min 45 s, com o Pixel_9 já ligado. A app instalou e falou com a Firebase. O PC ficou com cerca de 200 MB livres. |
| Modo de avião | `cmd connectivity airplane-mode enable` | Com produtos já guardados no telemóvel, a lista continua a aparecer. Sem nada guardado, aparece "Não foi possível carregar os produtos." Ao voltar a rede, os produtos aparecem sozinhos em menos de 15 s. Na entrada aparece "Sem ligação à internet". |
| Fechar à força | `am force-stop pt.umaia.cesto` | O processo da app desaparece (`pidof` vazio) e volta a abrir sem erros. |
| Rede lenta | Wi-Fi desligado e perfis `edge` e `gprs` | Pedido HTTP: cerca de 110 ms com rede normal, 1300 a 1600 ms com GPRS. App acabada de instalar: com rede normal a primeira resposta da Firebase chegou em 2,5 a 3 s; com EDGE, entrar numa lista respondeu em 12 s; com GPRS, a primeira tentativa acabou em "Sem ligação". |
| Relógios | `date +%s%3N` no PC e nos emuladores | Pixel_9 cerca de 0,6 s atrasado, Pixel_9_2 cerca de 0,1 s (ponto 5). |

## 11. Teste do método: entrar numa lista (8 dez)

Ainda não há lista partilhada, por isso testei o método com o que já existe: a Pessoa 2 entra numa lista e mede-se quanto tempo a Pessoa 1 leva a ver o novo membro. Serve para confirmar que o registo, os relógios e o `tempos.py` funcionam juntos antes das medições a sério.

Como fiz:

1. Medi os relógios: Pessoa 1 (Pixel_9) -249 ms, Pessoa 2 (Pixel_9_2) -530 ms (`relogios-2026-12-08.txt`).
2. No Pixel_9, a Pessoa 1 criou a lista 59XU34 e deixou a app aberta nos produtos.
3. Em cada repetição: `logcat -c` nos dois; no Pixel_9_2, apagar os dados da app (para entrar como pessoa nova), abrir, escrever "Pessoa 2" e o código e tocar em "Entrar na lista"; esperar 10 s e guardar os registos `teste-metodo-r<n>-p1.txt` e `teste-metodo-r<n>-p2.txt`.
4. Calcular com `py medicoes\tempos.py medicoes\teste-metodo-r<n>-p2.txt -530 medicoes\teste-metodo-r<n>-p1.txt -249`.

| Repetição | Sem corrigir (ms) | Corrigido (ms) | Escrita da Pessoa 2 até a ver no seu telemóvel (ms) |
|---|---|---|---|
| 1 | 408 | 127 | 377 |
| 2 | 397 | 116 | 306 |
| 3 | 477 | 196 | 524 |
| 4 | 481 | 200 | 416 |
| 5 | 1198 | 917 | 1092 |

Corrigido: média 311 ms, mediana 196 ms, pior caso 917 ms. As 5 entradas chegaram (0 perdas).

O que isto mostra:

- O método funciona: os dois registos ligam-se pelo `sitio` e o `tempos.py` dá o tempo sem contas à mão.
- Sem a correção dos relógios, cada tempo vinha 281 ms mais alto: mais do dobro do tempo real nas repetições 1 e 2.
- A repetição 5 foi lenta já no telemóvel da Pessoa 2: a sua própria escrita demorou cerca de 1,1 s a aparecer (nas outras, 0,3 a 0,5 s). O atraso veio da rede ou da Firebase nesse momento, não do método. O PC estava com 0,5 GB livres.
- O Pixel_9 ficou duas vezes sem internet depois de um arranque rápido (a ligação era recusada). Um arranque a frio resolveu. Daí o passo 3 do ponto 7.

## 12. Ensaio do SMS (9 dez)

O SMS é a dependência mais incerta da abordagem B: se não funcionar, a B fica só com a internet. Antes de o pôr na Cesto, testei-o numa app à parte (`pt.umaia.ensaiosms`, fora do projeto), nos dois emuladores. A app escreve no Logcat com a etiqueta `EnsaioSms`.

Três perguntas:

1. A app consegue receber um SMS sem pedir permissões?
2. Um SMS enviado num emulador chega ao outro?
3. Numa app instalada por .apk, como a Cesto vai ser distribuída, o envio automático funciona?

Como fiz:

1. Instalei a app nos dois emuladores. Ao abrir, a app mostra o seu código de 11 caracteres (`iyUyGEctPD/`, com a chave de debug) e começa a escutar com o SMS Retriever. O SMS Retriever não pede permissões e só entrega à app os SMS que trazem esse código.
2. No emulator-5554 (Pessoa 1), a app enviou com o SmsManager um SMS para o 5556 e depois para o número completo do 5556 (15555215556).
3. Como o SMS não chegou (ver abaixo), simulei a chegada no emulator-5556 com o comando de SMS da consola (ponto 4): um SMS da Cesto com o código, outro igual com a app em 2.º plano e um sem o código.
4. Instalei a app no 5554 como se tivesse sido descarregada da internet (`pm install --package-source 4`) e tentei enviar outra vez.

| Pergunta | O que vi | Evidência |
|---|---|---|
| Receber sem permissões | Sim. A app apanhou o SMS da Cesto logo que chegou, também com a app em 2.º plano. O SMS sem o código foi ignorado, como devia. | `medicoes/ensaio-sms/registo-p2.txt` |
| De um emulador para o outro | Não chega. O envio sai sem erro (`ok=true`), mas o outro emulador nunca o recebe, nem com o número curto nem com o completo. É uma limitação desta versão do emulador (37.3.10). | `medicoes/ensaio-sms/registo-p1.txt` |
| Enviar numa app instalada por .apk | Bloqueado à primeira. Ao pedir a permissão de enviar SMS, o Android 17 mostra "App was denied access to SMS". Depois de Definições → Apps → a app → ⋮ → "Allow restricted settings" (num telemóvel real pede o PIN), aparece o pedido normal e o SMS sai. | `medicoes/ensaio-sms/aviso-sms-bloqueado.png` e `registo-p1.txt` |

O que decidi com isto:

- O envio é automático, como na proposta. Cada pessoa desbloqueia as definições restritas uma vez, e a app vai ter um ecrã-guia com esses passos. Sem a permissão, a Cesto funciona só com internet.
- Nos emuladores, a chegada de um SMS simula-se pela consola. A prova completa, de um telemóvel ao outro, faz-se com dois telemóveis reais (extra A).
- Não meço o tempo do SMS nos emuladores. A chegada pela consola não passa pela rede móvel, e neste ensaio não medi os relógios (ponto 5), que a 8 dez estavam até 0,6 s atrasados. O tempo do SMS só se mede com telemóveis reais.

## 13. Medições da abordagem A (11 dez)

As 20 repetições da abordagem A (4 cenários × 5), com a app do commit 56f8775 e a lista GNHN7J. A Pessoa 1 está no Pixel_9 (emulator-5554) e a Pessoa 2 no Pixel_9_2 (emulator-5556). Os registos estão em `medicoes/A-<cenário>-r<n>-p1.txt` e `-p2.txt`, e as linhas no `resultados.csv`.

Como preparei:

1. Arranquei os dois emuladores a frio e sem janela (`-no-snapshot-load -no-window`), para poupar memória: com os dois ligados e o Android Studio aberto, o PC ficou com 0,4 GB livres. O pedido HTTP do ponto 4 deu 200 OK nos dois.
2. Instalei a app compilada numa cópia do projeto e apaguei os dados da app nos dois. A Pessoa 1 criou a lista GNHN7J e pôs 8 produtos: p01, p05, p07, p11, p13, p15, p17 e p19. A Pessoa 2 entrou com o código.
3. Medi os relógios: Pessoa 1 -774 ms, Pessoa 2 -677 ms (`relogios-2026-12-11.txt`). No fim da sessão estavam em -821 e -740 ms: cada um mexeu 50 a 60 ms, mas a diferença entre os dois só mudou 16 ms.
4. Os toques foram feitos pelo `adb` (`input tap`), na posição de cada produto lida com `uiautomator dump`. No fim de cada repetição li o estado do produto nos dois ecrãs.

Antes de medir, mudei o `tempos.py`:

- cada envio liga-se à primeira receção do mesmo produto que vem depois dele. Antes, o script guardava só a primeira receção de cada produto. Na recuperação, o p19 é marcado e depois desmarcado, e a desmarcação ficava ligada à receção errada;
- aceita um 5.º valor, `desde`: a hora do PC a partir da qual se conta o tempo. Na falha é a hora em que a app reabriu;
- no fim diz quantas chegaram, a média, a mediana e o pior caso.

Com os registos de 8 dez o script novo dá os mesmos tempos (127, 116, 196, 200 e 917 ms). Também o testei com um registo inventado de marcar e desmarcar o mesmo produto.

Resultados (tempos corrigidos com os relógios):

| Cenário | Chegaram | Perdas | Mediana | Pior caso | O ecrã mostra o que ainda não chegou? |
|---|---|---|---|---|---|
| Normal | 15 de 15 | 0 | 39 ms | 62 ms | Não se aplica: chegou tudo logo |
| Falha (desde que a app reabre) | 15 de 15 | 0 | 2762 ms | 3867 ms | Não. Só a faixa geral "sem internet"; cada produto diz "No teu carrinho" |
| Caso-limite | 5 de 10 | 5 (1 em cada repetição) | — | — | Não. Os dois viram "No teu carrinho" sem rede, e uma das marcações desapareceu sem aviso |
| Recuperação (Pessoa 2 em EDGE e depois em GPRS) | 10 de 10 | 0 | 51 ms | 58 ms | Não |

O que isto mostra:

- **Normal:** a A chega em 35 a 62 ms. As 3 leituras de cada relógio variaram até 68 ms, por isso o erro da correção é da mesma ordem que os próprios tempos. Serve para dizer "menos de 0,1 s", não para comparar milissegundos.
- **Falha:** nada se perdeu. Depois de reabrir, as 3 marcações chegaram em 2,3 a 3,9 s, quase todo o tempo a voltar a ligar (login anónimo e ligação à Firebase). Enquanto estava sem rede, a Pessoa 1 via "No teu carrinho" em todos, como se já tivessem chegado (captura `A-falha-r1-p1.png`).
- **Caso-limite:** em todas as repetições, uma das duas marcações perdeu-se sem aviso. Em 4 ficou a da Pessoa 2, que ligou por último. Na repetição 3 ficou a da Pessoa 1, apesar de ter ligado primeiro: pelos registos, a sua escrita chegou ao servidor depois da da Pessoa 2. Na A fica quem chega por último ao servidor, não quem liga por último. Capturas da repetição 1: `A-limite-r1-p1-sem-rede.png`, `A-limite-r1-p2-sem-rede.png`, `A-limite-r1-p1.png` e `A-limite-r1-p2.png`.
- **Recuperação:** nada se perdeu, mas os tempos não subiram como esperava: em EDGE a marcação chegou em 50 a 58 ms e em GPRS a desmarcação em 43 a 58 ms, quase o mesmo que com rede normal. A rede lenta estava mesmo ligada: o pedido HTTP de teste da Pessoa 2 demorou 341 a 651 ms em EDGE e 615 a 745 ms em GPRS (só até à primeira linha da resposta).
- **Teste extra (fora dos 5 × 4):** para perceber porquê, pus a Pessoa 2 em GPRS a enviar, e a Pessoa 1 a receber, 3 vezes (marcar e desmarcar o p19; `A-recuperacao-extra-r<n>-*.txt`). As 6 alterações chegaram em 81 a 90 ms, cerca de 40 ms mais do que com rede normal. No mesmo GPRS, a página inteira do pedido HTTP demorou 14,5 s. Pelo que medi, o limite do emulador corta sobretudo a velocidade, e uma alteração da Firebase tem poucas centenas de bytes, por isso quase não se nota. O atraso fixo do perfil (`delay`) não se viu nas mensagens da Firebase. Conclusão: nos emuladores, a rede lenta não é o que faz a A perder ou atrasar alterações; o que pesa é ficar sem rede (falha) e os conflitos (caso-limite). Com telemóveis reais num supermercado o resultado pode ser outro (`teste-supermercado.md`).
- No fim de cada repetição, a Pessoa 1 tinha o p19 "Por apanhar". Na Pessoa 2 a leitura automática deu "?", porque a app reabre no ecrã de produtos. Os registos mostram a desmarcação a chegar em todas, e no fim da sessão confirmei "Por apanhar" no ecrã da lista.

O que correu mal e o que refiz:

- Na falha, as repetições 2 e 4 marcaram o produto errado: a procura pelo nome não encontrava "Água Mineral" e o p15 ficou desmarcado em vez de marcado. Refiz as duas com a procura em qualquer parte do nome. Os ficheiros guardados são os da segunda vez.
- Na primeira volta do caso-limite, o p17 não foi encontrado: a faixa "sem internet" empurra a lista para baixo e o produto ficava fora do ecrã. Nenhuma marcação foi feita. Apaguei esses registos e refiz as 5 repetições, com a lista a deslizar até ao produto.

## 14. Primeiro teste da fila da B (19 dez)

Antes de medir a B, confirmei num só emulador (Pixel_9) que a fila funciona sozinha. As regras novas da Firebase ainda não estavam publicadas, por isso o servidor recusava todas as alterações da B. Serviu para ver o que a fila faz nesse caso. Para isso, pus a app na abordagem B, na lista GNHN7J, escrevendo a escolha no ficheiro de preferências da app.

| O que fiz | O que vi |
|---|---|
| Atualizar a app por cima da versão de 11 dez | A lista GNHN7J, com os 8 produtos, continuou lá |
| Acrescentar, marcar e desmarcar o p15 com o servidor a recusar | O ecrã mudou logo. Na base de dados ficaram 3 alterações por ordem, todas NO_TELEMOVEL |
| Modo de avião, marcar o p15 e fechar a app à força | Ao reabrir sem rede, o p15 continuava "No teu carrinho" e havia 4 alterações na fila |
| Sair da lista com as 4 por enviar | Ficaram guardadas. Só se apaga o que já foi enviado |
| Criar uma lista A, acrescentar e marcar um produto | Funcionou como antes, com as regras antigas |

Nunca apareceu um evento SERVIDOR ou OUTRO, como devia ser.

### Entre duas pessoas, com as regras publicadas (19 dez, mais tarde)

Os dois emuladores ao mesmo tempo não cabiam na memória do PC. Por isso usei um só (Pixel_9) com dois perfis Android: a app fica instalada duas vezes, cada uma com os seus dados e a sua conta Firebase. As alterações passam na mesma pelo servidor. A lista de teste foi a ZVERXJ.

| O que fiz | O que vi |
|---|---|
| A Pessoa 1 cria a lista B e a Pessoa 2 entra só com o código | O servidor aceitou, e a Pessoa 2 ficou na abordagem B sem escolher nada |
| A Pessoa 1 acrescenta 2 produtos | Chegaram à Pessoa 2 e o recibo voltou: NO_TELEMOVEL, NO_SERVIDOR, NO_OUTRO |
| Sem rede, os dois marcam o p16 e depois voltam a ter rede | Ficaram as duas marcações: 0 perdas |
| A Pessoa 2 desmarca o p16 | Saiu só a marcação dela. A da Pessoa 1 ficou |
| Sem rede, a Pessoa 1 remove o p01 e fecha a app à força, e a Pessoa 2 marca o p01 | O p01 ficou no carrinho da Pessoa 2, nos dois ecrãs. Quando ela o desmarcou, saiu da lista, porque o pedido já tinha sido removido |
| A Pessoa 2 sai da lista com uma alteração por enviar e volta a entrar | A alteração foi enviada na mesma e a lista voltou completa |

No fim, os dois tinham as mesmas 13 alterações e o mesmo ecrã. Ainda não é uma medição: foi uma vez cada passo, e falta repetir com dois telemóveis.

Cuidados para as medições da B:

- **A app tem de estar à frente nos dois telemóveis.** Em segundo plano, a alteração e o recibo só chegaram quando a app voltou a ser aberta.
- **Depois de um tempo sem rede, a ligação à Firebase demora a voltar.** A internet do emulador voltou em cerca de 5 s, mas a alteração só chegou ao servidor 5 a 27 s depois de desligar o modo de avião (5 vezes: 4,9, 8,6, 14,3, 19,8 e 27,0 s). A explicação mais provável é a Firebase esperar cada vez mais entre tentativas. Até lá o ecrã diz "sem internet". Resolvido na B a 22 dez (ver abaixo). No caso-limite, esperar pelo evento SERVIDOR nos dois em vez de contar 30 s.

### Estados no ecrã, "a dobrar" e religação (22 dez)

Outra vez um só emulador (Pixel_9) com dois perfis, na lista B E72KEL. Fiz cada passo uma vez.

| O que fiz | O que vi |
|---|---|
| A Pessoa 1 acrescenta 3 produtos e marca as bananas, com a app da Pessoa 2 em segundo plano | "Chegou ao servidor" (visto) |
| A Pessoa 2 abre a app | Na Pessoa 1, as bananas passaram a "Já chegou à Pessoa 2" (dois vistos) |
| Sem rede, os dois marcam o leite | "Só no teu telemóvel" (relógio) nos dois |
| A rede volta | Aviso "Leite Meio-Gordo 1L a dobrar" e "Nos dois carrinhos" nos dois ecrãs |
| A Pessoa 1 toca em "Ficam os dois", fecha a app à força e reabre | O aviso não voltou. Na Pessoa 2 continuou, porque cada pessoa responde por si |
| A Pessoa 2 toca em "Tiro o meu" | O leite ficou só no carrinho da Pessoa 1 |
| Numa lista A (CNWF3L), marcar sem rede | Funcionou como antes: "No teu carrinho", sem relógio nem vistos |

**Voltar a ligar.** A 19 dez, depois de um tempo sem rede, a alteração só chegava ao servidor 4,9 a 27,0 s depois de desligar o modo de avião. Agora, na B, a app volta a ligar-se à Firebase logo que o Android diz que há internet. Repeti 4 vezes, do desligar do modo de avião até ao evento SERVIDOR:

| Tempo sem rede | Até ao servidor confirmar |
|---|---|
| cerca de 20 s | 2,0 s |
| cerca de 30 s | 2,3 s |
| cerca de 60 s | 2,2 s |
| cerca de 120 s | 2,2 s |

A primeira tentativa dos 120 s não conta: comecei outro teste ao mesmo tempo, que apagou os dados da app. Repeti-a sozinha.

**A abordagem A não tem esta mudança**, porque foi medida a 11 dez sem ela. Ao comparar os tempos depois de uma falha, isto tem de ser dito: parte da diferença vem de voltar a ligar mais depressa, e não da fila.

## 15. SMS na app (22 dez)

Primeiro teste do SMS dentro da Cesto, num só emulador (Pixel_9) com dois perfis, na lista B 8Q5FUU. Fiz cada passo uma vez.

**O que é real e o que é simulado.** O envio é real: a app manda o SMS e o Android confirma que saiu. A chegada é simulada, porque os SMS não passam de um emulador para outro (ponto 12): o SMS da Pessoa 2 foi escrito por um programa à parte, que assina com a chave da lista, e entrou pela consola do emulador. **Falta a prova completa com dois telemóveis.** Só usei números de teste.

Para ficar sem dados mas com rede para SMS, desliguei o wi-fi e os dados (`svc wifi disable` e `svc data disable`). O modo de avião não serve, porque também corta os SMS. Na consola, a mudança de linha do SMS escreve-se `\n`; sem isso o texto é cortado e a app ignora-o.

| O que fiz | O que vi |
|---|---|
| Instalar como descarregada (`--package-source 4`) e abrir uma lista B | O ecrã-guia abriu sozinho. O Android bloqueou o pedido, a app abriu as definições e, depois de "Permitir definições restritas", voltou a pedir a permissão |
| Escrever um número com 2 algarismos | Foi recusado, com uma mensagem |
| Sem dados, a Pessoa 1 marca 2 produtos seguidos | Um só SMS de 89 bytes com as duas, 4,7 s depois da última. "Só no teu telemóvel" passou a "Enviado por SMS" |
| Chega o recibo da Pessoa 2 | "Já chegou por SMS" nos dois produtos |
| Chega um SMS com 2 alterações da Pessoa 2 | As duas entraram na lista ("Veio por SMS"), com notificação e aviso "a dobrar", e saiu um recibo por SMS |
| O mesmo SMS outra vez | Ignorado: nada mudou e não saiu outro recibo |
| Assinatura trocada, outra chave e um SMS da própria pessoa | Os três foram recusados |
| SMS com a app fechada | Entrou na lista, com notificação e recibo |
| Modo de avião | O SMS falhou, o produto ficou com "Só no teu telemóvel" e a app voltou a tentar. Saiu 31 s depois, já sem o modo de avião |
| A internet volta | As alterações seguiram também para o servidor em 1,3 s, sem ficarem a dobrar |
| Desligar o SMS | Não saiu nem entrou mais nenhum SMS, e o número saiu do servidor |
| Lista A (HX86NN), marcar sem dados | Funcionou como antes, sem SMS |

O tempo do SMS não se mede no emulador, porque a chegada é simulada.

Cuidados para o teste com dois telemóveis:

- os dois têm de ter o mesmo .apk, porque o código da app depende da assinatura;
- a lista tem de ser nova: as listas B criadas antes de hoje não têm chave e continuam só com internet;
- quem recebe tem de escrever o seu número no ecrã-guia. Para mandar o recibo, tem também de permitir o envio;
- os SMS podem ser pagos, conforme o tarifário;
- a app só manda SMS se estiver 10 s sem ligação à Firebase, e espera mais 5 s para juntar alterações. Por isso o tempo mínimo é de cerca de 5 a 15 s.

## 16. Medições da abordagem B (22 dez)

As 25 repetições da abordagem B (5 cenários × 5), com a app do commit ad63371 e a lista FKB9YX. Os emuladores, os passos e os tempos de espera foram os da A (ponto 13): Pessoa 1 no Pixel_9 e Pessoa 2 no Pixel_9_2, arrancados a frio e sem janela. Na recuperação, esperei só até a alteração chegar mais 3 s, em vez de 20 e 40 s. O SMS esteve desligado nos 4 primeiros cenários. Relógios: Pessoa 1 -366 ms, Pessoa 2 41 ms (`relogios-2026-12-22.txt`).

| Cenário | Chegaram | Perdas | Mediana | Pior caso | O ecrã mostra o que ainda não chegou? |
|---|---|---|---|---|---|
| Normal | 15 de 15 | 0 | 192 ms | 360 ms | Sim. Chegou tudo logo: "Já chegou à Pessoa 2" |
| Falha (desde que a app reabre) | 15 de 15 | 0 | 2753 ms | 3633 ms | Sim: "Só no teu telemóvel" em cada produto |
| Caso-limite | 10 de 10 | 0 | — | — | Sim, e no fim o aviso "a dobrar" nos dois ecrãs |
| Recuperação (Pessoa 2 em EDGE e depois em GPRS) | 10 de 10 | 0 | 213 ms | 280 ms | Sim |
| Sem dados (SMS) | 5 de 5 | 0 | — | — | Sim: "Enviado por SMS" e depois "Já chegou por SMS" |

**A comparação com a A, no cenário normal.** A 22 dez o PC tinha pouca memória livre (0,7 GB). Para saber se isso pesava, repeti a A no mesmo dia e nos mesmos emuladores (lista 737JMH, `A-normal-extra-r<n>-*.txt`): 15 de 15, mediana 120 ms, pior caso 207 ms. A 11 dez tinha dado 39 ms. Por isso, a comparação justa é 120 ms na A e 192 ms na B. A B é um pouco mais lenta, o que faz sentido, porque grava primeiro no Room e só depois envia. Para quem usa a app, as duas ficam abaixo de 0,4 s.

O que isto mostra:

- **Normal e recuperação:** nenhuma perdeu nada, e a rede lenta do emulador também não atrasou a B.
- **Falha:** tempos parecidos com os da A (mediana de 2753 ms contra 2762 ms), mas medidos em dias diferentes. A falha da A não foi repetida a 22 dez. A diferença está no ecrã: na A, os produtos pareciam já ter chegado.
- **Caso-limite:** é aqui que a B ganha. A A perdeu uma marcação em cada repetição (5 em 10). A B não perdeu nenhuma, e avisou os dois.
- **Sem dados:** o SMS saiu 5,5 a 6,0 s depois do toque (a app espera 5 s para juntar alterações). A Pessoa 2 recebeu-o com notificação, o recibo voltou, e quando a internet voltou ficou uma só cópia de cada alteração.

**O que o cenário sem dados não prova.** O envio foi real nos dois lados e o texto foi o da própria app, mas entre os emuladores os SMS foram levados pela consola. Falta ver um SMS a passar pela rede e quanto demora. Além disso, a app já estava sem ligação há mais de 10 s quando toquei. Se a ligação acabar de cair, somam-se até 10 s.

**Um limite que só vi ao medir.** O SMS só parte de quem está sem internet. Se a Pessoa 2, em casa e com internet, acrescentar um produto, a Pessoa 1 sem dados só o vê quando voltar a ter internet. A Pessoa 2 vê "Chegou ao servidor" e não "Já chegou à Pessoa 1", por isso sabe que ainda não chegou. Para mudar isto, a app teria de mandar um SMS sempre que o recibo do outro demorasse, o que também gastaria SMS quando o outro só tem a app fechada.

O que correu mal: no caso-limite, o meu programa confundiu o aviso com o produto ao repor a lista, depois de guardar a repetição 1. Corrigi-o e fiz as outras 4. Nas repetições 2 a 5 não leu "Só no teu telemóvel", porque a linha ficou fora do ecrã. Repeti esse passo à parte, deslizei a lista e a linha estava lá.

## 17. Teste com um telemóvel (24 dez)

Com a versão do commit a751ca7, compilada a partir de um clone novo do GitHub. A Pessoa 1 é um telemóvel Xiaomi com Android 17 e cartão SIM. A Pessoa 2 é o Pixel_9_2. Lista B LPD7AV, criada no telemóvel. Cada passo foi feito uma vez.

| O que se fez | O que se viu |
|---|---|
| Juntar 3 produtos e marcar um, com rede | Chegou à Pessoa 2, e o telemóvel mostrou "Já chegou à Pessoa 2" |
| A Pessoa 2 marca outro | O telemóvel mostrou "No carrinho da Pessoa 2" |
| Modo de avião, marcar, fechar a app e reabrir | Continuou marcado, com "Só no teu telemóvel" |
| Os dois marcam o mesmo produto sem rede e voltam a ligar-se | Aviso "a dobrar" nos dois. "Tiro o meu" fechou-o |
| Juntar 3 unidades de um produto e depois removê-lo | Certo nos dois |
| Sem Wi-Fi nem dados, marcar um produto | "Enviado por SMS". Quando os dados voltaram, ficou uma só cópia da alteração |

**O SMS pela rede da operadora.** O número da Pessoa 2 era o do próprio telemóvel, para o SMS sair e voltar a ele. Entre o SMS ficar registado como enviado e o mesmo SMS entrar passaram 7,7 s (uma só vez). A app do telemóvel recusou-o, como deve, por ser da própria pessoa. O texto foi depois entregue à Pessoa 2 pela consola do emulador.

**O que ficou por explicar.** Na primeira entrega pela consola, a Pessoa 2 recusou o SMS (`SMS_RECUSADO`). Com o mesmo texto, 44 s depois, aceitou-o. Repetiu-se a entrega mais de 20 vezes (app aberta, em segundo plano e fechada, com e sem internet, com a app acabada de instalar e com o emulador arrancado de novo) e não houve mais recusas. A causa não foi encontrada. Quando acontece, a alteração não se perde: segue pela internet quando ela volta.

**O que continua por provar.** Um SMS entre dois telemóveis, com o recibo a voltar. (Feito a 29 de dezembro: ponto 18.)

## 18. SMS entre dois telemóveis (29 dez)

Com a versão 2.3.1. A Pessoa 1 é um Xiaomi com Android 17, sem Wi-Fi nem dados móveis. A Pessoa 2 é um Samsung, com internet; não registei o modelo nem a versão. Usei os dois telemóveis sozinho e gravei os dois ecrãs. Os tempos foram tirados das gravações, por isso têm um erro de cerca de 1 s.

| Marcação | Chegou à Pessoa 2 | O recibo voltou |
|---|---|---|
| Arroz | Cerca de 50 s depois do toque | Não medi |
| Pão de forma | 14 s depois do toque | 16 s depois do toque |

São só duas medições, e não sei porque é que a primeira demorou mais. O tempo inclui a espera da app para juntar alterações (5 s).
