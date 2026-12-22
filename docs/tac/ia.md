# Registo de uso de IA — TAC (M2)

Ferramenta: Claude - Anthropic. Para cada sugestão: o que foi sugerido, o que fiz (aceitei, corrigi ou descartei) e como verifiquei.

## 1. Versões das bibliotecas (26 nov 2026)

- **Sugestão:** o plano gerado com IA indicava as versões das bibliotecas, incluindo o Firebase BoM 35.2.0, sem mudar o Kotlin que o template trazia (2.2.10).
- **O que aconteceu:** o Gradle Sync passou, mas a compilação falhou com `Module was compiled with an incompatible version of Kotlin. The binary version of its metadata is 2.4.0, expected version is 2.2.0.`
- **Correção:** subir o Kotlin para 2.4.21 no `gradle/libs.versions.toml`. A correção também veio da IA, depois de testar o build numa cópia do projeto.
- **Como verifiquei:** compilei o meu projeto antes e depois da mudança. Antes falhava; depois deu BUILD SUCCESSFUL e a app voltou a abrir no emulador.
- **O que aprendi:** versões sugeridas confirmam-se com um build. O Sync sozinho não chega.

## 2. Ecrã de entrada (30 nov e 2 dez 2026)

- **Sugestão:** a 30 nov, o Claude gerou a primeira versão do ecrã de entrada a partir do meu design no Figma. O ecrã abria no emulador e parecia igual ao design.
- **O que aconteceu:** quando comparei o ecrã com os frames do Figma, apareceram três diferenças:
    - o tema ainda era o do template (roxo, com as cores dinâmicas ligadas), por isso no Android 12 ou mais as cores do papel de parede podiam aparecer no lugar das do design;
    - as cores estavam escritas dentro do próprio ecrã, e a do contorno estava errada (`#7B8374` em vez de `#74796D`);
    - havia uma só mensagem de erro para o ecrã todo, mas nos frames de "Estados" o erro aparece por baixo do campo com o problema.
- **Correção:** a 2 dez pedi ao Claude para corrigir estas diferenças e aceitei a correção. As cores passaram para o tema (`CestoColors`), sem cores dinâmicas. Os ícones ficaram num só ficheiro (`Icones.kt`), com os traços do design. O `EntradaViewModel` passou a dizer qual é o campo com erro (`campoComErro`), para o erro aparecer por baixo desse campo e o campo ficar vermelho.
- **Como verifiquei:** compilei, corri no emulador Pixel_9 e comparei lado a lado com os frames do Figma: o ecrã normal, o erro de nome vazio e o erro de código com menos de 6 caracteres.
- **O que aprendi:** um ecrã gerado pela IA pode parecer igual ao design à primeira vista. Só a comparação com os frames, estado a estado, mostra as diferenças. As cores ficam no tema, num só sítio, para os outros ecrãs não repetirem o erro.

## 3. Ecrãs de produtos e de detalhe, catálogo e regras (4 dez 2026)

- **Sugestão:** os ecrãs de produtos e de detalhe foram feitos a partir dos frames do Figma, a navegação entre ecrãs (`Navegacao.kt`), o catálogo de 20 produtos (`firebase/catalogo.json`) e as regras da Firebase para os produtos. Os nomes, preços e emojis vieram dos cartões do Figma. As descrições dos 15 produtos novos foram escritas pelo Claude (as outras 5 já estavam nos `ProdutosFalsos`). São dados fictícios de teste.
- **O que aconteceu:** na comparação com o Figma apareceram dois pormenores, e houve mais dois problemas:
    - o indicador de carregamento do Material 3 tem um espaço entre o anel e o fundo que o Figma não tem;
    - nos cartões, o contorno de 1 dp conta para o tamanho, por isso com o espaço interior do Figma (14 dp) o conteúdo ficava 1 dp ao lado;
    - uma ordenação simples dos nomes punha a "Água" depois do "Sumo", porque o "Á" vem depois do "Z" na tabela de caracteres;
    - o `google-services.json` não tinha o endereço da base de dados (`firebase_url`), porque foi descarregado antes de eu criar a Realtime Database.
- **Correção:** `gapSize = 0.dp` no indicador; espaço interior de 13 dp nos cartões (13 + 1 do contorno = 14); ordenação com um `Collator` de português; voltei a descarregar o `google-services.json` da consola, já com o endereço.
- **Como verifiquei:** compilei, corri no emulador Pixel_9 e comparei com os frames do Figma. Importei o catálogo na consola e publiquei as regras. A 7 dez, com os produtos já a vir da Firebase, confirmei no emulador que em "Bebidas" a "Água Mineral" aparece antes do "Sumo de Laranja".
- **O que aprendi:** o ecrã tem de ser comparado com o Figma ao pormenor (um contorno também ocupa espaço). Texto com acentos não se ordena bem sem um `Collator`. O ficheiro da Firebase tem de ser descarregado depois de criar a base de dados.

## 4. Login anónimo, produtos da Firebase, listas e protocolo (7 dez 2026)

**Sugestão:** Foram realizadas as tarefas em atraso e as tarefas de CM desta semana. Foram implementadas as funcionalidades correspondentes às tarefas 3.2, 3.3, 4.1 e 4.2, incluindo o login anónimo (`Sessao.kt`), a leitura dos produtos da Firebase (`Ouvir.kt`, `RepositorioProdutos.kt`), a criação e entrada em listas (`RepositorioListas.kt`), a gestão de preferências com DataStore (`Preferencias.kt`), a persistência offline (`CestoApp.kt`), as alterações nos ViewModels e na navegação, e as regras de acesso às listas. Foi também elaborado o protocolo de medição (`docs/tac/protocolo.md`) e preparado um primeiro rascunho das secções 1 e 2 da nota técnica. Por fim, foram realizados testes em dois emuladores, utilizando uma cópia do projeto.
- **O que aconteceu:** os testes mostraram quatro coisas que com rede boa e dados certos não apareciam:
    - na entrada, a app esperava 5 s pela ligação à Firebase e 10 s pela resposta. Com a rede EDGE ou GPRS isso era pouco, e a app dizia "Sem ligação à internet" mesmo havendo rede;
    - a rede lenta do emulador só atua com o Wi-Fi desligado e só em ligações novas, e o `ping` falha nos dados móveis do emulador mesmo com internet;
    - os relógios dos emuladores não são iguais ao do PC (um estava 0,6 s atrasado e o outro 0,1 s). O plano dizia que as horas dos dois se comparavam diretamente;
    - no teste da mudança de preço, o preço foi escrito na consola com vírgula ("2,09"). A consola guardou-o como texto e a app fechou-se, porque não consegue ler texto como número. Um só produto mal escrito fechava a app a toda a gente.
- **Correção:** os tempos de espera passaram para 10 s (ligação) e 20 s (resposta). Um produto com um campo errado passa a ficar de fora da lista (`lerProduto` em `RepositorioProdutos.kt`), em vez de fechar a app. O protocolo manda desligar o Wi-Fi e reabrir a app depois de mudar a rede, confirmar a rede lenta com um pedido HTTP em vez do `ping`, e medir os relógios no início de cada sessão para corrigir os tempos.
- **Como verifiquei:** compilei e corri nos emuladores: os produtos e o detalhe vêm da Firebase, os filtros funcionam, sem rede aparecem os produtos guardados (ou o erro, se não houver nada guardado) e, quando a rede volta, os produtos aparecem sozinhos. Na entrada: um código que não existe dá "Não existe nenhuma lista com esse código." e criar sem rede dá "Sem ligação à internet". Depois da correção, com EDGE, entrar numa lista respondeu em 12 s. Depois de publicar as regras novas, testei com os dois emuladores: a Pessoa 1 criou uma lista e foi para os produtos; a Pessoa 2 tentou primeiro um código errado (as regras recusaram e apareceu o erro) e depois entrou com o código certo; ao fechar e reabrir a app, as duas foram logo para os produtos; o botão voltar nos produtos fecha a app. Com o preço ainda como texto na Firebase, a app corrigida abriu e mostrou os produtos sem a Água. Depois de pôr o preço com ponto na consola (2.09 e depois 1.99), a Água voltou à lista sem reabrir a app, já com 1,99 €. Como voltou para o topo, ficou logo acima do primeiro cartão visível e só se viu ao mudar de filtro: a lista fica presa no cartão que estava em cima quando entra um produto antes dele.
- **O que aprendi:** as falhas têm de ser testadas a sério, porque com rede boa tudo parece funcionar. Uma suposição do plano (os relógios) também tem de ser medida antes de servir de base às medições.

## 5. Registo de eventos, teste do método e folha de resultados (8 dez 2026)

- **Sugestão:** as tarefas de TAC da semana 3 foram feitas com ajuda de IA: o registo de eventos na app (`RegistoSync.kt`, chamado em `RepositorioListas.kt` e `Navegacao.kt`), o script `medicoes/tempos.py`, que calcula os tempos a partir de dois registos, a folha `medicoes/resultados.csv` e o primeiro teste do método com os dois emuladores. Também foram corrigidas no plano as duas frases que diziam que os relógios dos emuladores batem certo com o do PC.
- **O que aconteceu:**
    - no teste, o primeiro atalho para esconder o teclado carregava no botão voltar e fechava a app;
    - o Pixel_9 ficou duas vezes sem internet depois de um arranque rápido, e a Pessoa 1 não recebeu a entrada da Pessoa 2;
    - a medição dos relógios do protocolo lia a hora do PC só antes do `adb`, que demora 40 a 150 ms, e as diferenças mudaram de um arranque para o outro (o Pixel_9 passou de -606 para -249 ms);
    - o script só lia ficheiros em UTF-8, mas no PowerShell do Windows o `>` grava em UTF-16.
- **Correção:** o atalho passou a tocar no botão de esconder do teclado. O Pixel_9 voltou a ter rede com um arranque a frio, e o protocolo manda confirmar a internet antes de medir. A medição dos relógios usa o meio entre a hora antes e a hora depois do `adb` e faz-se no início e no fim da sessão. O script aceita UTF-8 e UTF-16.
- **Como verifiquei:** compilei e corri nos dois emuladores. Em 5 repetições, a Pessoa 2 entrou na lista e a Pessoa 1 viu-a chegar em 127, 116, 196, 200 e 917 ms, já corrigidos com os relógios (sem a correção seriam mais 281 ms). Testei o script com os registos em UTF-8 e em UTF-16 e deu o mesmo tempo. Os registos e as medições dos relógios estão em `medicoes/` e o resumo no protocolo, ponto 11.
- **O que aprendi:** o método tem de ser testado antes das medições, porque os relógios mudam de um arranque para o outro e um emulador pode ficar sem rede sem dar sinal. Um tempo alto também tem de ser explicado: na repetição 5, a própria escrita da Pessoa 2 já tinha sido lenta.

## 6. Ensaio do SMS, diagrama e plano revisto (9 dez 2026)

- **Sugestão:** o ensaio do SMS foi feito com ajuda de IA: uma app à parte, fora do projeto, que envia um SMS com o `SmsManager` e recebe com o SMS Retriever, e os testes nos dois emuladores. O diagrama da arquitetura (`docs/tac/arquitetura.svg`) e a revisão da parte de TAC do plano também foram feitos com ajuda de IA.
- **O que aconteceu:**
    - a IA esperava que o SMS chegasse de um emulador ao outro. O envio dizia que tinha saído (`ok=true`), mas o outro emulador nunca o recebeu, com nenhum dos números;
    - para testar a app como um .apk descarregado, a primeira tentativa foi instalá-la pela app Ficheiros do emulador, e o instalador recusou;
    - a primeira versão do diagrama dizia que, na B, "fica quem chega primeiro" (a transação da proposta), mas já tínhamos decidido juntar as duas alterações e avisar "a dobrar";
    - o diagrama dizia que a app apanhou o SMS "em 0,3 s". Esse tempo foi tirado sem corrigir os relógios dos emuladores, que a 8 dez estavam até 0,6 s atrasados;
    - o diagrama também dizia que a Firebase "só envia SMS no plano pago". Não está certo: a Firebase só envia SMS com códigos de verificação, no login por telefone, e nunca SMS com alterações a uma lista.
- **Correção:** a chegada do SMS passou a ser simulada com o comando de SMS da consola do emulador, e a prova completa fica para dois telemóveis reais. A app foi instalada com `pm install --package-source 4`, que a marca como descarregada. No diagrama: "junta e avisa 'a dobrar'", "apanhou-o logo" sem o número e "a Firebase não envia SMS com alterações".
- **Como verifiquei:** li os registos dos dois emuladores (`medicoes/ensaio-sms/`). Com a app instalada como descarregada, vi o aviso "App was denied access to SMS" (captura `aviso-sms-bloqueado.png`). Depois de permitir as definições restritas, o registo passou a `dada=true` e o SMS saiu. Comparei o diagrama com o que tinha decidido e com o protocolo, ponto 5, sobre os relógios.
- **O que aprendi:** um envio que diz "saiu" não prova que chegou: é preciso ver o outro lado. Um tempo sem a correção dos relógios não vale como medição. O diagrama tem de ser comparado com as decisões, porque a IA pode repetir o que estava na proposta.

## 7. Medições da abordagem A, soluções existentes e estados novos no Figma (11 dez 2026)

- **Sugestão:** as tarefas de TAC da semana 4 foram feitas com ajuda de IA:
    - a correção do `medicoes/tempos.py`;
    - as 20 repetições da abordagem A nos dois emuladores, com os toques no ecrã feitos pelo `adb`;
    - a secção 3 da nota técnica, que compara a Cesto com o Bring!, o Listonic e o Google Keep, com as fontes;
    - os estados novos da lista no Figma: até onde chegou cada alteração, sem dados por SMS, "Vou eu", "a dobrar" e o ecrã-guia para permitir o SMS.
- **O que aconteceu:**
    - o `tempos.py` guardava só a primeira receção de cada produto. Na recuperação, o p19 é marcado e depois desmarcado, por isso a desmarcação ficava ligada à receção errada. Também não havia forma de contar o tempo a partir de quando a app reabre, como pede o cenário de falha;
    - na falha, as repetições 2 e 4 marcaram o produto errado: a procura pelo nome não encontrava "Água Mineral", e o p15 ficou desmarcado em vez de marcado;
    - na primeira volta do caso-limite, o p17 não foi encontrado, porque a faixa "sem internet" empurra a lista para baixo. Nenhuma marcação foi feita, mas o script continuou;
    - na recuperação, esperava que os tempos subissem com EDGE e GPRS, como diz o protocolo, mas ficaram em 43 a 58 ms, quase como com rede normal. O pedido HTTP de teste do script só media até à primeira linha da resposta, por isso não dá para o comparar com o de 7 dez;
    - no Figma, dois textos novos ficaram cortados no item da lista ("Já chegou à Pessoa 1 por SMS" e "No teu carrinho e no da Pessoa 1").
- **Correção:**
    - o script passou a ligar cada envio à primeira receção do mesmo produto que vem depois dele e aceita a hora de reabrir (`desde`);
    - refiz as repetições 2 e 4 da falha, com a procura em qualquer parte do nome, e o caso-limite todo, com a lista a deslizar até ao produto;
    - no Figma, os textos ficaram mais curtos ("Já chegou por SMS" e "Nos dois carrinhos").
- **Como verifiquei:**
    - para explicar a recuperação, fiz um teste extra com o telemóvel lento a enviar (81 a 90 ms) e medi a página inteira em GPRS (14,5 s);
    - corri o script novo nos registos de 8 dez e deu os mesmos tempos (127, 116, 196, 200 e 917 ms). Também o testei com um registo inventado de marcar e desmarcar;
    - no fim de cada repetição li o estado do produto nos ecrãs (na recuperação, o da Pessoa 2 só no fim da sessão) e, no caso-limite, guardei capturas. As repetições que falharam foram refeitas e não entraram nos resultados;
    - a secção 3 baseia-se nas páginas das próprias apps (6 fontes, listadas na nota técnica). Falta um teste rápido em modo de avião, sobretudo no Bring!;
    - vi as capturas dos 5 ecrãs novos do Figma.
- **O que aprendi:**
    - uma repetição automática também falha sem dar sinal, por isso tem de se ver o estado final de cada uma;
    - na A, num conflito fica quem chega por último ao servidor, que nem sempre é quem liga por último (repetição 3 do caso-limite);
    - um resultado que contraria o esperado também conta, se for explicado: pelo que medi, o limite do emulador corta sobretudo a velocidade, e as alterações da Firebase são tão pequenas que quase não o sentem.

## 8. Regra de junção e testes unitários (17 dez 2026)

- **Sugestão:** a regra de junção da abordagem B (`data/Juncao.kt` e `data/model/Alteracao.kt`) e os testes unitários foram feitos com ajuda de IA:
    - cada alteração tem um identificador. Desmarcar e remover levam a lista das alterações que a pessoa via no ecrã e só anulam essas;
    - duas marcações do mesmo produto ficam as duas e dão o aviso "a dobrar";
    - uma alteração repetida conta uma vez;
    - os testes de CM do total da lista, do código e do preço. Para testar a limpeza do código escrito na entrada, essa linha saiu do `EntradaViewModel` para uma função à parte (`limparCodigo`).
- **O que aconteceu:** a IA ponderou que remover apagasse tudo o que havia do produto. Mas, se o outro tivesse marcado esse produto ao mesmo tempo sem rede, a marcação perdia-se sem aviso, que é o problema que a abordagem A tem no caso-limite.
- **Correção:** remover só anula o que a pessoa viu. Se o outro marcou o produto ao mesmo tempo, o produto continua na lista, no carrinho dele.
- **Como verifiquei:**
    - corri os 21 testes unitários (11 da junção, 9 de CM e o de exemplo) e todos passaram; a app compilou;
    - o teste da ordem experimenta as 5040 ordens possíveis de 7 alterações e todas dão a mesma lista;
    - estraguei a junção de propósito duas vezes. Com "fica só a última marcação", como na A, falhou o teste do caso-limite. Sem ignorar as repetidas, falhou o teste da alteração repetida;
    - a junção ainda não está ligada à app, por isso ainda não foi vista nos emuladores. Isso fica para a fila no Room.
- **O que aprendi:**
    - um teste só prova alguma coisa se falhar quando o código está errado;
    - se a lista depende só do conjunto de alterações e não da ordem em que chegam, os dois telemóveis acabam iguais, mesmo que uma alteração venha por SMS e outra pela internet.

## 9. Fila no Room, envio por ordem e interruptor A/B (19 dez 2026)

- **Sugestão:** a fila da abordagem B foi feita com ajuda de IA:
    - cada alteração é uma linha numa tabela do Room e guarda até onde chegou: no telemóvel, no servidor ou no outro telemóvel (`data/model/NaFila.kt` e `data/BaseDados.kt`);
    - o envio manda a mais antiga, espera pela confirmação do servidor e só depois passa à seguinte (`data/Envio.kt`);
    - o outro telemóvel escreve um recibo quando guarda a alteração (`data/RepositorioFila.kt`);
    - o interruptor fica na lista, para os dois telemóveis usarem sempre a mesma abordagem.
- **O que aconteceu:**
    - os testes foram escritos antes do código. Um deles mostrou que a app ia abaixo com qualquer produto por marcar, porque procurava o nome de quem o apanhou quando ninguém o tinha apanhado;
    - a primeira versão tinha uma só fila para todas as listas. Ao testar no emulador com o servidor a recusar, percebeu-se que uma lista apagada na consola prendia para sempre as listas novas.
- **Correção:**
    - o nome só se procura quando há alguém com o produto no carrinho;
    - cada lista passou a ter o seu envio, com dois testes novos para isso.
- **Como verifiquei:**
    - os testes novos falharam primeiro, com as funções vazias, e passaram depois. No fim passaram os 39 testes unitários e os 6 da base de dados, estes no emulador;
    - o teste da atualização da base de dados falhou sem a migração e passou com ela;
    - no emulador, com o servidor a recusar, sem rede e com a app fechada à força, nada se perdeu e nada apareceu como enviado (protocolo, ponto 14);
    - com as regras publicadas, testei a B entre duas pessoas no mesmo emulador, em dois perfis: criar, entrar com o código, acrescentar, marcar os dois sem rede, desmarcar, remover, sair e voltar a entrar. Os dois ecrãs acabaram iguais;
    - falta repetir em dois telemóveis e ver se as regras recusam o que devem recusar.
- **O que aprendi:**
    - a Firebase mostra logo no próprio telemóvel o que ainda não chegou ao servidor. Por isso, ver a alteração na lista não prova que foi enviada: só a confirmação prova;
    - ao mudar a base de dados de uma app já instalada é preciso uma migração, senão a app não abre ou perde a lista;
    - quando a internet volta, a app pode demorar até meio minuto a ligar-se outra vez à Firebase. Isso conta nos tempos medidos.
## 10. Estados no ecrã, aviso "a dobrar" e religação (22 dez 2026)

- **Sugestão:** esta parte foi feita com ajuda de IA, a partir dos ecrãs do Figma:
    - o relógio, o visto e os dois vistos são calculados a partir da fila e não ficam guardados noutro sítio (`data/Fila.kt` e `data/model/EstadoDoItem.kt`);
    - "Ficam os dois" guarda que marcações foram aceites. Se houver uma marcação nova, o aviso volta a aparecer;
    - quando a internet volta, a app desliga e liga a Firebase, para ela não ficar à espera da próxima tentativa (`data/Religar.kt` e `data/Internet.kt`).
- **O que mudei em relação ao Figma:** o texto do aviso diz "este produto" em vez de "o leite", porque a app não sabe se o nome é masculino ou feminino, e o título usa o nome completo do produto.
- **Como verifiquei:**
    - 17 testes novos. Antes do código, 14 falharam; os outros 3 confirmam que a app não faz nada quando não deve, e por isso passavam logo. No fim passaram os 56 testes unitários e os 6 da base de dados;
    - no emulador, com duas pessoas, os ecrãs ficaram como no Figma e os dois botões do aviso fizeram o que deviam (protocolo, ponto 14);
    - medi a religação 4 vezes, com 20 a 120 s sem rede: 2,0 a 2,3 s, quando antes eram 4,9 a 27,0 s;
    - numa lista A nada mudou;
    - falta repetir em dois telemóveis.
- **O que aprendi:**
    - ter internet e estar ligado à Firebase são coisas diferentes: depois de falhar, a Firebase espera antes de tentar outra vez;
    - se só melhorar uma das abordagens, tenho de o dizer na comparação, senão os tempos enganam.

## 11. SMS na abordagem B (22 dez 2026)

- **Sugestão:** esta parte foi feita com ajuda de IA:
    - a mensagem: várias alterações num só SMS, até 140 bytes, com assinatura HMAC-SHA256 feita com uma chave da lista (`data/MensagemSms.kt`);
    - quando enviar: só sem ligação à Firebase, juntando o que se faz em poucos segundos (`data/EnvioSms.kt`);
    - receber com o SMS Retriever, que não pede permissão, guardar na fila, avisar com uma notificação e responder com um recibo (`ReceptorSms.kt` e `data/RepositorioSms.kt`);
    - o ecrã-guia do Figma, com um campo opcional para o número, que não estava no desenho (`ui/sms/`).
- **O que falhou e foi corrigido:** no emulador, o primeiro SMS nunca saiu, apesar de os testes passarem. Depois de esperar para juntar alterações, a app voltava a perguntar se estava sem internet, e a contagem recomeçava do zero. Os testes não o apanharam porque usavam um valor que já estava pronto. Agora o código só aceita um valor sempre atual, e o erro já não compila.
- **O que a documentação não recomenda:** a Google diz para não calcular o código da app no telemóvel, porque conta com um servidor a escrever os SMS. Aqui não há servidor: são os telemóveis que os escrevem. O código não é segredo; o que protege a mensagem é a assinatura.
- **Como verifiquei:**
    - 22 testes unitários novos. Falharam primeiro, com as funções vazias, menos dois, que confirmam que a app não faz nada quando não deve. Os 3 novos da base de dados só os corri com o código já feito. No fim passaram os 78 unitários e os 9 da base de dados;
    - mudei cada letra de um SMS, uma a uma, e foi sempre recusado;
    - escrevi os SMS da outra pessoa com um programa à parte, noutra linguagem, e a assinatura deu igual à da app;
    - no emulador testei bloqueio, envio, recibo, falsos, repetidos, app fechada, modo de avião e volta da internet (protocolo, ponto 15);
    - falta a prova com dois telemóveis, porque nos emuladores a chegada é simulada.
- **O que aprendi:**
    - passar nos testes não chega: o erro só apareceu com a app a correr;
    - um SMS pode acordar a app fechada, e a ligação à Firebase não;
    - "enviado" e "chegou" são coisas diferentes também no SMS: só o recibo da outra app prova que chegou.

## 12. Medições da abordagem B (22 dez 2026)

- **Sugestão:** as medições foram feitas com ajuda de IA: um programa em Python toca nos dois emuladores pelo `adb`, com os passos usados na A, guarda os registos e calcula os tempos com o `tempos.py`.
- **Correção:** com rede normal, a B deu 192 ms e a A tinha dado 39 ms a 11 dez. Comparar dias diferentes não era justo, porque o PC estava com menos memória. Repeti a A no mesmo dia e deu 120 ms.
- **Como verifiquei:** os tempos foram calculados por dois programas diferentes, com o mesmo resultado, e vi as capturas dos ecrãs. No caso-limite, os registos mostram as duas marcações a chegar ao outro telemóvel nas 5 repetições.
- **O que aprendi:**
    - um número só se compara com outro medido nas mesmas condições;
    - medir mostrou um limite que os testes não mostravam: quem tem internet nunca manda SMS a quem não tem.
