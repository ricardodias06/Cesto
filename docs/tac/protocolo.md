# Protocolo de medição - TAC (M2)

Como comparo as duas abordagens de sincronização sem rede (A e B) com a mesma app, os mesmos cenários e os mesmos critérios. Qualquer pessoa deve conseguir repetir as medições seguindo este ficheiro.

## 1. O que se compara

A decisão a estudar: o que acontece a uma marcação feita sem rede, dentro do supermercado?

- **Abordagem A, fila do Firebase.** O SDK guarda a escrita no telemóvel (persistência offline ligada) e envia-a quando houver rede. Se duas pessoas marcarem o mesmo produto, fica a última escrita. O ecrã não mostra o que está por enviar.
- **Abordagem B, fila própria no Room.** Cada alteração fica numa tabela do Room com um estado (PENDENTE, CONFIRMADA ou RECUSADA) e é enviada por ordem quando a rede volta. A marcação usa uma transação: fica quem chegou primeiro e o outro recebe um aviso. O ecrã mostra um relógio enquanto está pendente e um visto quando o servidor confirma.

A app vai ter um interruptor (MODO_SYNC) que escolhe A ou B. Assim mede-se a mesma app e só muda a abordagem.

## 2. Critérios

| Critério | Como se mede | Unidade |
|---|---|---|
| Perda de dados | Marcações que não chegam ao outro telemóvel ou que são sobrescritas sem aviso | N.º em 5 repetições |
| Tempo até o outro ver | Hora de receção na Pessoa 2 menos hora de envio na Pessoa 1, tiradas do Logcat e corrigidas com a diferença de relógio (ponto 5) | ms (média e pior caso) |
| Clareza para o utilizador | O ecrã diz o que ainda está por enviar? | Sim ou não, com captura |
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

Correm na consola do PC (PowerShell ou Git Bash). O `adb` está em `%LOCALAPPDATA%\Android\Sdk\platform-tools`. O primeiro emulador a arrancar fica `emulator-5554` e o segundo `emulator-5556` (confirmar com `adb devices`). Nos exemplos, `<serial>` é um destes dois.

| Para quê | Comando |
|---|---|
| Ver os emuladores ligados | `adb devices` |
| Instalar a app | `adb -s <serial> install -r app\build\outputs\apk\debug\app-debug.apk` |
| Abrir a app | `adb -s <serial> shell am start -n pt.umaia.cesto/.MainActivity` |
| Fechar a app à força | `adb -s <serial> shell am force-stop pt.umaia.cesto` |
| Modo de avião ligado / desligado | `adb -s <serial> shell cmd connectivity airplane-mode enable` / `disable` |
| Desligar / ligar o Wi-Fi | `adb -s <serial> shell svc wifi disable` / `enable` |
| Rede lenta | `adb -s <serial> emu network speed edge` e `adb -s <serial> emu network delay edge` (ou `gprs`) |
| Voltar à rede normal | `adb -s <serial> emu network speed full` e `adb -s <serial> emu network delay none` |
| Ver o perfil de rede atual | `adb -s <serial> emu network status` |
| Hora do emulador em ms | `adb -s <serial> shell date +%s%3N` |
| Limpar o registo | `adb -s <serial> logcat -c` |
| Guardar o registo | `adb -s <serial> logcat -d -v epoch -s RegistoSync > medicoes\<nome>.txt` |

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

Por isso, no início de cada sessão:

1. Para cada emulador, ler a hora do PC e a do emulador seguidas, 3 vezes (em PowerShell):

   ```powershell
   $pc = [DateTimeOffset]::Now.ToUnixTimeMilliseconds(); $emu = [long](adb -s emulator-5554 shell date +%s%3N); $emu - $pc
   ```

2. Guardar os 3 valores de cada emulador em `medicoes/relogios-AAAA-MM-DD.txt` e usar o do meio.
3. Nos tempos, corrigir: tempo real = (receção na Pessoa 2 - diferença da Pessoa 2) - (envio na Pessoa 1 - diferença da Pessoa 1).

O erro deste método é de algumas centenas de milissegundos quando o PC está com pouca memória. Se os resultados do cenário normal ficarem perto desse erro, diz-se isso na nota técnica.

## 6. Registo de eventos

A app vai escrever no Logcat (tarefa tac3a), com a etiqueta `RegistoSync`, uma linha por evento. Quem usa a app não vê nada. Formato de cada linha:

```
evento=ENVIO produto=p05 pessoa=1 abordagem=A t=1796650402146
```

- `evento`: ENVIO (a pessoa tocou no produto), RECECAO (o outro telemóvel recebeu a alteração), e só na B: PENDENTE, CONFIRMADA e RECUSADA.
- `t`: hora do telemóvel em milissegundos (`System.currentTimeMillis()`).

## 7. Preparação de cada sessão

1. Fechar as apps pesadas do PC (ponto 3).
2. Abrir os dois emuladores e confirmar com `adb devices`.
3. Escolher a abordagem no interruptor, compilar e instalar a mesma APK nos dois.
4. Medir os relógios (ponto 5).
5. No Pixel_9, a Pessoa 1 cria uma lista. No Pixel_9_2, a Pessoa 2 entra com o código.
6. A Pessoa 1 adiciona à lista os produtos dos cenários: p01, p05, p07, p11, p13, p15, p17 e p19, todos por marcar.
7. Antes de cada repetição: os dois com rede normal e Wi-Fi ligado, todos os produtos por marcar, e `logcat -c` nos dois.

## 8. Cenários

5 repetições de cada cenário com cada abordagem: 4 cenários × 2 abordagens × 5 repetições = 40 repetições.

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

Esperado: na A fica a marcação de quem ligou por último e a outra desaparece sem aviso (conta como 1 perda). Na B fica a primeira e a Pessoa 2 vê "Já estava no carrinho da Pessoa 1" (0 perdas).

### Recuperação

1. No Pixel_9_2: desligar o Wi-Fi, pôr o perfil `edge`, fechar a app à força e voltar a abri-la. Confirmar a rede lenta com o pedido HTTP do ponto 4.
2. A Pessoa 1 marca p19. Medir o tempo até a Pessoa 2 a ver.
3. No Pixel_9_2: perfil `gprs`, fechar e abrir a app outra vez.
4. A Pessoa 1 desmarca p19. Medir o tempo até a Pessoa 2 ver.
5. Voltar à rede normal (`full`, `none`) e ligar o Wi-Fi. Guardar os registos.

Esperado: o tempo sobe com EDGE e mais ainda com GPRS, sem perdas. Na B o relógio mostra a espera.

## 9. Onde ficam os resultados

**Registos:** um ficheiro por telemóvel e por repetição, em `medicoes/`, com o nome `<abordagem>-<cenário>-r<repetição>-p<pessoa>.txt`. Exemplo: `A-falha-r3-p1.txt` é o registo da Pessoa 1 na 3.ª repetição do cenário de falha com a abordagem A. Cenários: `normal`, `falha`, `limite`, `recuperacao`.

**Tabela:** `medicoes/resultados.csv`, uma linha por repetição (40 linhas), com estas colunas:

| Coluna | O que leva |
|---|---|
| abordagem | A ou B |
| cenario | normal, falha, limite ou recuperacao |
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
