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