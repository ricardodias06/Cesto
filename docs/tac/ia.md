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