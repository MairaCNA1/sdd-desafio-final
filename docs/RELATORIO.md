# Relatório — Desafio SDD

**Aluno:** Maira Cristina N. Assis · **Repositório:** https://github.com/MairaCNA1/sdd-desafio-final · **Data:** 2026-12-10

Este relatório registra o processo com base no histórico do Git, nos arquivos da spec e nas sessões exportadas em `docs/sessions/`.

## Delegação

Eu fiquei responsável pelas decisões de negócio e pela revisão. O Claude Code ficou responsável pela implementação, pelos testes, pela atualização das tasks e pelos commits do ciclo de cada task.

| Atividade | Quem | Por quê |
|---|---|---|
| Identificar ambiguidades | Eu e Claude | O Claude levantava as perguntas e eu conferia se elas apareciam nos dados e na política. |
| Decidir as ambiguidades | Eu | As decisões mudavam o comportamento do sistema e precisavam ser minhas. |
| Escrever a spec | Claude, com minha revisão | Era mais rápido deixar o agente organizar o texto, mas eu conferia as regras e corrigia contradições |
| Desenhar a arquitetura | Claude, com revisão | O plano foi proposto pelo agente e revisado antes da implementação|
| Implementar | Claude Code | As tasks eram pequenas e o agente conseguia implementar e testar cada uma |
| Escrever testes | Claude Code, com auditoria | Os testes foram escritos pelo agente, mas conferi os nomes, resultados, mutações e casos de bord
| Absorver o envelope | Eu decidi; Claude executou | Eu aprovei as decisões da v4 e o Claude atualizou a documentação e o código. |

### Onde deleguei e me arrependi

No começo deixei o agente avançar com muita autonomia sem uma regra clara para exportar sessões e revisar antes dos commits. Isso quase repetiu o problema do primeiro desafio: muito trabalho feito, mas pouca separação entre sessão, implementação e documentação. Depois ajustei o fluxo para cada task ter seu commit, seu registro em `tasks.md` e sua sessão exportada.

### Onde não deleguei e deveria ter delegado

Eu poderia ter deixado o Claude executar blocos maiores desde o início. Depois que o protocolo foi testado na T-004, passamos a trabalhar em blocos de tasks, mas mantendo um commit separado para cada task

### Ferramentas usadas

Usei o Claude Code como agente principal e o Codex como revisão externa. Não usei subagentes. O trabalho principal foi feito com Git, Maven, JUnit e os comandos do próprio projeto. O export das sessões foi feito manualmente com `/export`, porque esse comando precisava ser executado na interface do Claude Code e não via terminal

## Descrição

Escolhi a ambiguidade do limite diário de alimentação e transporte.

### Versão inicial

A política dizia apenas que alimentação tinha limite de R$ 60 por dia e transporte de R$ 80 por dia. nãodizia se o limite era aplicado a cada despesa ou à soma da categoria no dia, nem dizia como distribuir o corte entre vários itens.

### Versão final

Na versão final, a spec define que o limite é agregado por categoria e por dia. Os itens elegíveis consomem o saldo na ordem em que aparecem na entrada. O item que ultrapassa o saldo recebe o restante disponível e os seguintes recebem zero quando o saldo acaba. A decisão está registrada nas regras RN-010 e AMB-001/AMB-002 da `spec.md`.

### O que estava ambíguo

Se duas despesas de alimentação no mesmo dia deveriam receber dois limites separados ou dividir um único limite diário. Também faltava dizer qual item absorveria o cortee

### Como percebi

Os itens d-001 e d-002 do exemplo oficial mostram exatamente esse problema. Eu comparei as duas interpretações e escolhi a soma por dia, porque a expressão “por dia” não deveria permitir contornar o teto dividindo uma despesa em várias notas.

### Evidência

A decisão aparece nas sessões `03-decisoes-politica.md` e `04-decisoes-finais.md`, na spec v1.0 e depois nos testes da T-014. O resultado é conferido pelo testes `rn010_amb002_d001_60_e_d002_zero`.

## Discernimento

### Caso 1 — valor errado no teste do envelope

**O que o Claude propôs:** na T-032, um teste do envelope sem arquivo de câmbio esperava total de R$ 1.383,00.

**Por que estava errado:** a despesa e-001 também era em BRL. Ela contribuía com R$ 300,00, então as linhas em BRL somavam R$ 1.683,00, não R$ 1.383,00.

**Como detectei:** o Claude refez a soma antes do commit e comparou com a tabela 9.3 da spec. O teste inicialmente estava verificando uma expectativa aritmeticamente errada.

**O que foi feito:** o teste foi corrigido para `1.683,00`. O código de produção não foi alterado.

**Evidência:** sessão `docs/sessions/21-t032.md`, commit `54a20a5`.

### Caso 2 — redação inconsistente da D-005

Uma primeira redação tratava `id` vazio como aceito e, ao mesmo tempo, dizia que `id` era obrigatório. Também havia uma redação que faria fornecedor vazio entrar na detecção de duplicatas. Eu identifiquei a contradição antes do commit e pedi a correção. A decisão final ficou registrada na D-005 e no commit `8d4a708`.

### Padrão que passei a observar

Os erros mais perigosos não eram erros de compilação. Eram pequenas mudanças de interpretação: um valor esperado errado, uma regra implícita ou um campo que ficava diferente entre spec, plano e código. Por isso passei a conferir primeiro as decisões e os testes, e só depois aceitar o commit.

## Diligência

Meu procedimento foi revisar o status do Git, o diff da task, os testes previstos, os resultados do Maven e a atualização correspondente em `tasks.md`. Antes de cada bloco, eu também conferia se a task seguinte não tinha começado por engano.

Os testes foram executados pelo Claude Code, mas eu conferi os resultados e usei testes de mutação e os casos oficiais como sinais adicionais. Ao final da fase de implementação, a suíte chegou a 416 testes sem falhas e o `mvn package` gerou o jar com Java 21.

Não li cada linha de todos os arquivos com a mesma profundidade. Fiz auditorias mais detalhadas nos pontos de risco: política por centro de custo, câmbio, duplicatas, limites, saída, CLI e regressões do envelope. Essa é uma limitação real do processo, e não uma verificação que eu queira esconder.

O que aceitei sem verificar direito em alguns momentos foi o conteúdo completo de todas as sessões antes do commit. Isso exigiu voltar depois para conferir a numeração dos exports e perceber que uma sessão ainda estava sem rastreio.

## O envelope do Dia 2

**Quantos arquivos toquei na mão:** não editei manualmente o código. Minha intervenção manual foi executar os exports, confirmar decisões e autorizar os ciclos. O agente alterou os arquivos do projeto.

**Quanto tempo levou:** não cronometrei o tempo total. Não vou inventar uma estimativa, pois no primeiro desafio que comecei e cheguei a terminar foi implementado de maneira totalmente errada e o que me fez recomeçar do zero,

**Diff de absorção:** comparando o commit anterior ao envelope (`a65cef8`) com o estado final, o diff tem 54 arquivos, com 8.989 inserções e 209 remoções. A maior parte inclui as sessões exportadas; o código da v4 também aparece nesse intervalo.

### O que a arquitetura absorveu de graça

As etapas separadas do motor, o uso de `BigDecimal`, a validação estrutural, a serialização e a CLI facilitaram a mudança. Foi possível acrescentar leitores de política e câmbio e trocar a fonte dos limites sem reescrever toda a lógica de cada regra.

### O que resistiu

A política v3 estava inicialmente representada por constantes. Foi preciso criar um modelo de política lido de arquivo e migrar as etapas, o motor, a saída e a CLI. A moeda também atravessou validação, conversão, nota fiscal, duplicatas, estorno, limites e serialização.

### Ordem em que fiz

A ordem final foi spec → `DECISIONS.md` → plan → tasks → arquivos do envelope → código → testes → commits. As decisões D-009, D-010 e D-011 foram registradas antes das novas tasks T-022 a T-033.

### Se eu tivesse escrito a spec original sabendo da mudança

Eu teria deixado mais explícita a origem externa dos limites e teria separado, desde o começo, a política aplicável, a moeda original e o valor convertido em BRL. Também teria previsto no modelo de saída a origem da política e a taxa usada.

### O que a spec me poupou

Ela mostrou quais partes precisavam ser refeitas e quais podiam permanecer. Em vez de alterar o motor inteiro sem direção, a mudança foi dividida em tarefas para leitura da política, escolha do centro de custo, câmbio, conversão, saída e CLI

## Fechamento

Esse processo valeu a pena para um projeto que já tem várias regras, entradas, exceções e mais de uma pessoa ou agente trabalhando nele. Para um script pequeno, com uma regra simples e vida curta, seria exagero.

Eu teria definido o protocolo de export e revisão antes de começar. Também teria conferido os nomes e a numeração das sessões desde a primeira conversa, em vez de descobrir isso durante o trabalho.

A coisa mais desconfortável que aprendi é que delegar implementação não significa delegar responsabilidade. O agente pode escrever centenas de linhas e passar em centenas de testes, mas uma decisão pequena ou uma expectativa errada ainda pode contaminar o resultado inteiro. A parte que continuou sendo minha foi parar, perguntar e conferir.

## Fechamento técnico

- Última implementação: T-033, commit `b86a8fb`.
- Último registro de task: `3274bf9`.
- Última sessão exportada: `docs/sessions/22-t033.md` (commit `07f09d5`).
- Suíte final registrada: 416 testes, 0 falhas.
- Repositório: `https://github.com/MairaCNA1/sdd-desafio-final`.
