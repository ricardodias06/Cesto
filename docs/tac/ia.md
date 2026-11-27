# Registo de uso de IA — TAC (M2)

Ferramenta: Claude - Anthropic. Para cada sugestão: o que foi sugerido, o que fiz (aceitei, corrigi ou descartei) e como verifiquei.

## 1. Versões das bibliotecas (26 nov 2026)

- **Sugestão:** o plano gerado com IA indicava as versões das bibliotecas, incluindo o Firebase BoM 35.2.0, sem mudar o Kotlin que o template trazia (2.2.10).
- **O que aconteceu:** o Gradle Sync passou, mas a compilação falhou com `Module was compiled with an incompatible version of Kotlin. The binary version of its metadata is 2.4.0, expected version is 2.2.0.`
- **Correção:** subir o Kotlin para 2.4.21 no `gradle/libs.versions.toml`. A correção também veio da IA, depois de testar o build numa cópia do projeto.
- **Como verifiquei:** compilei o meu projeto antes e depois da mudança. Antes falhava; depois deu BUILD SUCCESSFUL e a app voltou a abrir no emulador.
- **O que aprendi:** versões sugeridas confirmam-se com um build. O Sync sozinho não chega.