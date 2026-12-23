# Revisão de TAC (9 ou 10 dez)

O enunciado pede, nesta revisão, três coisas: o diagrama, as alternativas e um primeiro teste da dependência mais incerta. Leva o plano aberto em "Como se ligam" e "A decisão" e a captura `medicoes/ensaio-sms/aviso-sms-bloqueado.png`.

## O que mostro (cerca de 5 minutos)

1. **O que torna a Cesto diferente (1 min).** "A Cesto continua a funcionar quando a internet falha dentro do supermercado." A alteração chega mesmo sem dados (por SMS), nada se perde ("leite a dobrar"), cada produto mostra até onde chegou a alteração, e há o "Vou eu".
2. **O diagrama (1 min).** `docs/tac/arquitetura.svg`: os dois telemóveis, a Firebase, o canal SMS, que só existe na B, e a medição. Amarelo é CM, azul é TAC e tracejado é o que falta fazer.
3. **As alternativas (1 min).** A (fila do Firebase) contra B (fila no Room, com SMS), com os 4 critérios e os 5 cenários. A mudança desde a proposta: na B o conflito passou de "fica quem chega primeiro" para "junta as duas e avisa", porque com o SMS deixa de haver um servidor que decida quem chegou primeiro.
4. **O primeiro teste (1,5 min).** O ensaio do SMS (protocolo, ponto 12):
    - receber funciona sem permissões, também com a app em 2.º plano, e um SMS sem o código da app é ignorado;
    - de um emulador para o outro o SMS não chega, por isso nos emuladores a chegada simula-se pela consola;
    - numa app instalada por .apk o envio fica bloqueado até a pessoa permitir as definições restritas (mostrar a captura).
   E o teste do método de 8 dez: 5 de 5 entradas chegaram, com mediana de 196 ms.
5. **O que vem a seguir (0,5 min).** A 17 dez: o percurso principal com a abordagem A e um resultado de teste. Na semana 5: a abordagem B com o SMS.

## O que pergunto ao professor

1. O SMS sem dados e a junção sem perdas chegam para a Cesto se destacar, ou falta alguma coisa?
2. A mudança desde a proposta (juntar em vez da transação) está bem justificada?
3. Nos emuladores o SMS não passa de um para o outro. Chega simular a chegada pela consola e fazer a prova completa com dois telemóveis reais? Na defesa, posso mostrar o SMS com dois telemóveis reais?
4. Um teste rápido em 2 ou 3 supermercados (onde há dados e onde sai um SMS) serve como o "benefício observado" que o enunciado pede?
5. O enunciado prefere um repositório privado com o docente convidado. Qual é o utilizador do GitHub para o convite?

## O que o professor disse

- Pediu que o progresso fosse entregue no Moodle. Foi entregue.

## O que muda no plano

- O "Vou eu" saiu do plano a 22 dez, para haver tempo para o SMS.
- Só manda SMS quem está sem internet. O que a outra pessoa acrescenta em casa só chega quando a internet volta.
