
> Ola

∷ API Error: Connection refused — a firewall or proxy may be blocking it
  (ECONNREFUSED)

> ola

● Olá! Como posso ajudar você hoje?

> Confie nessa pasta C:\LATAM\Anthropic Academy\Desafio Sdd Final e apenas leia
  o documento que está nela. só analise não precisa de resumo apenas aguarde
  as minhas proximas instruções.

  Searched for 1 pattern, ran 1 shell command (ctrl+o to expand)

● Li o documento (Plano_Reinicio_SDD_Treinamento_NTT_DATA_2026.docx). Aguardo
  suas próximas instruções.

> Sessão de teste iniciada

● Recebido. Estou pronto e aguardando suas instruções.

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\docs\sessions\2026-12-06-165926-ola.txt in the
  IDE. This may or may not be related to the current task.</ide_opened_file>

> Estamos iniciando o Desafio SDD Final neste repositório.

  Leia README.md, DESAFIO.md, RUBRICA.md, FAQ.md e template/.
  Não implemente código.

  Quero apenas preparar a estrutura inicial exigida pelo README:
  copiar template/CLAUDE.md para a raiz, template/specs para specs/ e
  template/docs para docs/, preservando template/ e docs/sessions/.

  Antes de alterar qualquer arquivo, explique o que será feito e aguarde minha
  confirmação.

  Read 7 files, ran 1 shell command (ctrl+o to expand)

● Li README, DESAFIO, RUBRICA, FAQ e os arquivos de template/. Ainda não alterei
  nada.

  O que será feito

  Segundo o README (passo 2), a estrutura inicial é montada assim:

  1. Copiar template/CLAUDE.md para CLAUDE.md, na raiz.
  2. Copiar template/specs/ para specs/. Isso cria specs/001-motor-reembolso/
     com spec.md, plan.md, tasks.md e DECISIONS.md.
  3. Copiar template/docs/ para docs/. Isso cria docs/RELATORIO.md.

  O comando será Copy-Item ... -Recurse, que só copia. Não vou mover nem apagar
  nada. template/ fica intacto. docs/sessions/ também fica, porque a cópia só
  adiciona RELATORIO.md dentro de docs/.

  Pontos de atenção

  - docs/ já existe e está sem commit (untracked). Ela contém só
    sessions/2026-12-06-165926-ola.txt. Como template/docs/ só tem RELATORIO.md,
    não há conflito de arquivos.
  - Há um arquivo solto na raiz, 2026-12-06-165519-ola.txt, também sem commit.
    Parece ser um export de teste da sessão anterior. Não vou mexer nele, a
    menos que você peça.
  - O README sugere git add -A && git commit. Você só pediu a cópia, então não
    vou commitar. Do jeito que o README manda, o git add -A incluiria os dois
    arquivos .txt de teste. Se quiser commitar depois, sugiro adicionar só
    CLAUDE.md, specs/ e docs/RELATORIO.md.
  - Os arquivos continuam como esqueleto, com os <...> do template. Não vou
    preenchê-los.

  Posso executar a cópia?

> Sim, execute somente a cópia da estrutura. Não faça commit ainda. Depois
  mostre o resultado de git status --short.

  Ran 1 shell command (ctrl+o to expand)

● A cópia foi feita, mas o Copy-Item template\docs . -Recurse reportou um erro:
  "Já existe um item com o nome… docs". O motivo é que docs/ já existia, e o
  PowerShell reclama nesse caso. O git status mostra que docs/RELATORIO.md foi
  criado mesmo assim. Não houve sobrescrita nem perda de nada.

  Resultado de git status --short:

  ?? 2026-12-06-165519-ola.txt
  ?? CLAUDE.md
  ?? docs/
  ?? specs/

  Como docs/ aparece só como diretório, listei também os arquivos individuais
  com -uall:

  ?? 2026-12-06-165519-ola.txt
  ?? CLAUDE.md
  ?? docs/RELATORIO.md
  ?? docs/sessions/2026-12-06-165926-ola.txt
  ?? specs/001-motor-reembolso/DECISIONS.md
  ?? specs/001-motor-reembolso/plan.md
  ?? specs/001-motor-reembolso/spec.md
  ?? specs/001-motor-reembolso/tasks.md

  - Criados: CLAUDE.md, docs/RELATORIO.md e os quatro arquivos de
    specs/001-motor-reembolso/.
  - Preservados: template/ e docs/sessions/.
  - Sem commit: nenhum commit foi feito. O arquivo solto
    2026-12-06-165519-ola.txt continua na raiz, sem commit.

  Aguardo suas próximas instruções.

> Agora não altere nem commite nada.

  Inspecione somente o arquivo 2026-12-06-165519-ola.txt:
  - mostre as primeiras linhas;
  - informe tamanho e hash;
  - compare, se possível, com docs/sessions/2026-12-06-165926-ola.txt.

  Quero confirmar se ele também é um export de sessão antes de decidir onde
  ficará.

  Ran 1 shell command (ctrl+o to expand)

● Não alterei nem commitei nada. Só li os dois arquivos.

  2026-12-06-165519-ola.txt (raiz)

  - Tamanho: 633 bytes, 13 linhas.
  - Modificado em: 06/12/2026 16:55:39.
  - SHA-256: F02F09D76434C9E5A46D2CBAFFF99BEFCB69AA8A5D9F8558745E12E2B5D4CF99
  - Primeiras linhas:
  > Ola
  ∷ API Error: Connection refused — a firewall or proxy may be blocking it
    (ECONNREFUSED)
  > ola
  ● Olá! Como posso ajudar você hoje?
  > Confie nessa pasta C:\LATAM\Anthropic Academy\Desafio Sdd Final e apenas
  leia
    o documento que está nela. só analise não precisa de resumo apenas aguarde
    as minhas proximas instruções.
    Searched for 1 pattern, ran 1 shell command (ctrl+o to expand)

  docs/sessions/2026-12-06-165926-ola.txt

  - Tamanho: 633 bytes, 13 linhas.
  - Modificado em: 06/12/2026 17:10:22.
  - SHA-256: F02F09D76434C9E5A46D2CBAFFF99BEFCB69AA8A5D9F8558745E12E2B5D4CF99

  Conclusão

  - Conteúdo: os dois arquivos são idênticos, byte a byte. O hash é o mesmo e a
    comparação linha a linha não achou diferença.
  - Origem: o arquivo da raiz é um export de sessão. É a conversa de teste que
    vai da primeira mensagem "Ola" até o pedido para ler a pasta do desafio.
  - Cópia: o de docs/sessions/ é uma cópia exata dele.
  - Limitação: o export está truncado. Termina em "Searched for 1 pattern…
    (ctrl+o to expand)", sem a resposta do Claude nem o restante da sessão.

  Como o da raiz é duplicata, tanto faz onde ele fica. Pelo README, os exports
  devem ficar em docs/sessions/. Quando você decidir, as opções são mover o da
  raiz para lá, apagá-lo ou deixá-lo de fora do commit. Também vale notar que a
  convenção pede o nome NN-descricao-curta.md, e esses dois são .txt com nome de
  data.

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\2026-12-06-165519-ola.txt in the IDE. This may or
  may not be related to the current task.</ide_opened_file>

> Faça somente o commit inicial da estrutura oficial.

  Inclua explicitamente:
  - CLAUDE.md
  - docs/RELATORIO.md
  - docs/sessions/2026-12-06-165926-ola.txt
  - specs/001-motor-reembolso/DECISIONS.md
  - specs/001-motor-reembolso/plan.md
  - specs/001-motor-reembolso/spec.md
  - specs/001-motor-reembolso/tasks.md

  Não inclua:
  - 2026-12-06-165519-ola.txt
  - nada dentro de template/ que já esteja versionado.

  Use exatamente esta mensagem:
  chore: estrutura inicial a partir do template

  Antes de commitar, mostre o git diff --cached --stat e aguarde minha
  confirmação.

  Ran 1 shell command (ctrl+o to expand)

● Os 7 arquivos estão no stage e ainda não commitei.

   CLAUDE.md                               |  49 ++++++++++++
   docs/RELATORIO.md                       | 137
  ++++++++++++++++++++++++++++++++
   docs/sessions/2026-12-06-165926-ola.txt |  22 +++++
   specs/001-motor-reembolso/DECISIONS.md  |  42 ++++++++++
   specs/001-motor-reembolso/plan.md       |  69 ++++++++++++++++
   specs/001-motor-reembolso/spec.md       | 102 ++++++++++++++++++++++++
   specs/001-motor-reembolso/tasks.md      |  58 ++++++++++++++
   7 files changed, 479 insertions(+)

  - Fora do stage: 2026-12-06-165519-ola.txt continua sem commit (??). Nada de
    template/ entrou, porque já estava versionado e não mudou.
  - Tamanho do export: o docs/sessions/…ola.txt aparece com 22 linhas, e não 13
    como eu tinha medido. Provavelmente o arquivo cresceu desde a verificação.
    Isso é esperado se o export foi regravado depois, e não me parece problema.

  Mensagem do commit: chore: estrutura inicial a partir do template

  Confirma que posso commitar?

> Confirmo. Faça o commit com a mensagem:
  chore: estrutura inicial a partir do template

  Depois mostre:
  o hash do commit;
  git status --short;
  git log -1 --oneline.

  Committed 1514555 (ctrl+o to expand)

● Commit feito.

  - Hash: 1514555e4f860382805802c08c7c031737e0aace
  - git log -1 --oneline: 1514555 chore: estrutura inicial a partir do template
  - git status --short: saiu vazio, ou seja, a árvore está limpa.

  O commit tem os 7 arquivos pedidos, com 479 inserções.

  O 2026-12-06-165519-ola.txt não aparece mais no status, embora eu não o tenha
  incluído. Não sei por que ele sumiu. Pode ter sido removido ou movido por
  fora, ou pode estar sendo ignorado pelo .gitignore. Confirmo isso se você
  quiser.

> Sobre o "O 2026-12-06-165519-ola.txt não aparece mais no status, embora eu
  não o tenha incluído."

∷ Interrupted · What should Claude do instead?

> Sobre o "O 2026-12-06-165519-ola.txt não aparece mais no status, embora eu
  não o tenha incluído.". Eu que apaguei

● Entendi, então não havia nada estranho. Você apagou o arquivo, e ele nunca
  tinha sido commitado, então o Git não registrou nada. Ele era uma duplicata
  exata do que está em docs/sessions/, que foi para o commit 1514555, então
  nenhum conteúdo foi perdido.

  A árvore continua limpa e aguardo a próxima instrução.

> Agora execute somente a Fase 0 — Investigação do Desafio SDD.

  Leia e analise:
  README.md
  DESAFIO.md  RUBRICA.md
  FAQ.md
  exemplos/despesas-exemplo.json
   os arquivos de template já copiados

  Não crie código, não altere a spec, não preencha plan.md, tasks.md ou
  DECISIONS.md.

  Produza um diagnóstico conciso e rastreável contendo:
  1. objetivo do desafio;
  2. requisitos funcionais;
  3. critérios de avaliação;
  4. entregáveis obrigatórios;
  5. restrições e regras do processo;
  6. ambiguidades que exigem decisão humana;
  7. riscos;
  8. fontes consultadas, com arquivo e seção.

  Pare ao concluir o diagnóstico e aguarde minha aprovação.

  Read 4 files, ran 1 shell command (ctrl+o to expand)

● Diagnóstico — Fase 0 (Investigação)

  Não criei código nem alterei spec, plan, tasks ou DECISIONS. Só li os
  arquivos.

  1. Objetivo

  - Construir um motor de cálculo de reembolso. É uma CLI que lê um JSON de
    despesas e escreve um JSON com o valor reembolsável de cada item e a
    justificativa (DESAFIO.md, "O problema").
  - O que se avalia é o processo: transformar uma política de RH ambígua em spec
    verificável, com rastreabilidade e resposta à mudança do Dia 2. O produto
    vale 10 dos 100 pontos (DESAFIO.md, "Por que este desafio existe";
    README.md, "O resumo em um parágrafo").

  2. Requisitos funcionais

  Fixos (DESAFIO.md, "Interface"):
  - RF-1: comando <seu-comando> calcular --input despesas.json --output
    resultado.json.
  - RF-2: a entrada segue exemplos/despesas-exemplo.json.
  - RF-3: o schema de saída é definido por mim e documentado na spec.
  - RF-4: testes automatizados são obrigatórios.
  - RF-5: a stack é livre.

  Política do RH v3, 9 itens (DESAFIO.md, "A política"):
  - Limites: alimentação R$ 60/dia, transporte urbano R$ 80/dia, hospedagem R$
    250/diária.
  - Excedente reembolsado "parcialmente".
  - Nota fiscal obrigatória acima de R$ 100.
  - Limites +50% em viagem.
  - Despesa dentro do período de competência.
  - Duplicatas "tratadas".
  - Categoria fora da política não é reembolsável.

  Campos da entrada (exemplo): colaborador{id,nome,centro_custo},
  periodo{competencia,inicio,fim},
  despesas[]{id,data,categoria,descricao,fornecedor,valor,tem_nota_fiscal}. Não
  há campo de viagem, de número de diárias nem de estorno.

  3. Critérios de avaliação (RUBRICA.md)

  ┌─────────────────┬─────┬─────────────────────────────────────────────────┐
  │    Critério     │ Pts │                  Ponto crítico                  │
  ├─────────────────┼─────┼─────────────────────────────────────────────────┤
  │ Qualidade da    │     │ Zera se não mencionar nenhuma ambiguidade. Sem  │
  │ spec            │ 25  │ vazamento de solução. Escopo negativo           │
  │                 │     │ declarado.                                      │
  ├─────────────────┼─────┼─────────────────────────────────────────────────┤
  │                 │     │ Spec → tasks → commits → testes. Datas dos      │
  │ Rastreabilidade │ 25  │ commits em ordem. Tasks marcadas ao longo do    │
  │                 │     │ caminho.                                        │
  ├─────────────────┼─────┼─────────────────────────────────────────────────┤
  │ Mudança do Dia  │ 20  │ Ordem: spec → DECISIONS → tasks → código. Bônus │
  │ 2               │     │  de até +3 se o relatório trouxer números.      │
  ├─────────────────┼─────┼─────────────────────────────────────────────────┤
  │                 │     │ Sem caso concreto de erro do agente, o          │
  │ Relatório       │ 20  │ Discernimento zera (−8). Sem sessões            │
  │                 │     │ exportadas, zera o critério.                    │
  ├─────────────────┼─────┼─────────────────────────────────────────────────┤
  │ Produto         │ 10  │ É conferido contra a spec do próprio aluno, num │
  │                 │     │  conjunto oculto.                               │
  └─────────────────┴─────┴─────────────────────────────────────────────────┘

  Penalidades (RUBRICA.md, "Penalidades transversais"):
  - Regra só no chat: −5 por ocorrência, teto −15.
  - DECISIONS.md ausente: −5.
  - CLAUDE.md ausente: −3.
  - README que não roda o projeto: −3.
  - Commit único: −15.

  4. Entregáveis obrigatórios (DESAFIO.md, "O que entregar"; README.md)

  - CLAUDE.md. Já copiado, mas ainda como esqueleto.
  - README.md do meu projeto, substituindo o do desafio.
  - specs/001-motor-reembolso/ com spec, plan, tasks e DECISIONS. Já copiado,
    como esqueleto.
  - src/ e tests/.
  - docs/sessions/ com um arquivo por sessão (NN-descricao-curta.md) e
    docs/RELATORIO.md.
  - Link do repositório no formulário, Dia 2, 18h.

  5. Restrições e regras do processo

  1. Nenhum commit sem task: feat(T-003):, test(T-003):, docs(spec|plan|tasks):
     (DESAFIO.md, "As três regras").
  2. Regra de negócio dita no chat e ausente da spec é bug de spec: parar,
     corrigir a spec e registrar no DECISIONS.
  3. Exportar e commitar as sessões ao final de cada uma.
  4. A spec não pode citar linguagem, biblioteca, classe nem pasta (template
     spec.md; FAQ, "Sobre a spec").
  5. Cada ambiguidade segue o ciclo registrar → decidir → justificar em uma
     linha, na spec.
  6. Não reescrever o histórico para maquiar (FAQ, "Sobre execução").
  7. O cronograma pede Dia 1 manhã para spec, plan e tasks, e só depois código.
  8. Itens do repositório local:
     - instrutor/ e PARECER-*.md estão no .gitignore e nunca devem ser
       commitados.
     - O plano de reinício (docx) exige parar e pedir decisão humana em cada
       ambiguidade de negócio, e exige que as reflexões do relatório sejam suas.

  6. Ambiguidades que exigem decisão sua

  Mapeei cada uma ao item do JSON que a motiva. Ainda não decidi nada. Os tipos
  vêm da RUBRICA ("Sobre a lista de ambiguidades").

  Unidade de aplicação
  - A1. Limite "por dia": por despesa ou somado no dia? (d-001+d-002 = 110,50;
    d-006+d-007 = 109,80; d-003+d-004 = 200,01.) O limite vale por categoria e
    por dia?
  - A2. "Parcialmente". Pagar até o limite e cortar o excedente, ou recusar o
    item inteiro? Com limite diário agregado, qual item absorve o corte?
  - A3. Hospedagem "por diária". (d-010: "2 diárias", 480; d-013: "3
    noites", 690.) A entrada não traz o número de diárias. Extrai-se da
    descrição, assume-se 1, ou não se avalia?
  - A4. Duplicatas. (d-006 e d-007 idênticos.) Qual critério identifica a
    duplicata, e o que se faz: paga a primeira e recusa a repetida, ou sinaliza
    para revisão? Os pares d-003/d-004 (mesmo fornecedor e dia, valores
    diferentes) são duplicata?

  Fronteira
  - A5. "Acima de R$ 100". (d-003 = 100,00; d-004 = 100,01.) Exatamente 100
    exige nota? Vale a mesma dúvida para "acima do limite" (valor igual ao
    limite).
  - A6. Sem nota fiscal onde é obrigatória. Recusa total ou parcial? A nota se
    mede pelo valor original ou pelo valor após o corte do limite? (d-003, d-004
    e d-013, de 690, sem nota.)
  - A7. Período de competência. (d-008 é de abril, e d-014 cai no último dia,
    31/07.) Os limites são inclusivos? Qual manda se competencia divergir de
    inicio/fim? Despesa fora do período é recusada ou sinalizada?
  - A8. Arredondamento. (d-011 = 33,333.) Qual regra, e quando se arredonda: por
    item ou só no total?

  Dado ausente
  - A9. "Em viagem". Não há campo. Inferir por hospedagem no período? Por
    intervalo de datas? Por descrição? Ou não aplicar? A ampliação de 50% vale
    para todas as categorias, incluindo hospedagem? (d-010, d-011 e d-012.)
  - A10. Categoria fora da política. (d-005 coworking.) Recusa total? A
    normalização de maiúsculas e minúsculas deve tratar ALIMENTACAO (d-014) como
    alimentacao?
  - A11. Estorno (valor negativo). (d-009 = −45.) Ignora, abate do total do dia
    ou abate do total geral? Entra no cálculo dos limites? Não há vínculo com a
    despesa original.
  - A12. Sábado e "plantão". (d-012, 18/07/2026, um sábado.) A política é
    silenciosa sobre fim de semana. Declaro explicitamente que é irrelevante, ou
    isso muda alguma regra?

  Decisões de desenho que também são suas
  - A13. Ordem de aplicação das regras (template spec, seção 8). Por exemplo:
    duplicata → competência → categoria → nota fiscal → limite. A ordem muda o
    resultado.
  - A14. Schema de saída, incluindo totais, status e motivo por item (RF-3).
  - A15. Entrada inválida ou malformada. Tratar ou declarar fora de escopo?

  Isso dá cerca de 12 ambiguidades de política, mais as de desenho, acima do
  mínimo de oito. Os casos ocultos do instrutor exercitam as mesmas ambiguidades
  com valores diferentes.

  7. Riscos

  #: R1
  Risco: Conflito de fontes sobre o repositório. O README e o FAQ exigem fork
    público. O plano de reinício prevê repositório privado e sem fork. O
    remote atual é github.com/MairaCNA1/sdd-desafio-final. Não consegui
    verificar se ele é público nem se é fork.
  Evidência: README, passo 1; FAQ, "Sobre entrega"; docx §2
  ────────────────────────────────────────
  #: R2
  Risco: Os .txt de teste não seguem a convenção NN-descricao-curta.md e a
    sessão está truncada. Esse export já foi commitado.
  Evidência: README, "Antes de começar"; commit 1514555
  ────────────────────────────────────────
  #: R3
  Risco: A mudança do Dia 2 é desconhecida. Evitar generalização prematura.
  Evidência: FAQ, "Como me preparo?"
  ────────────────────────────────────────
  #: R4
  Risco: Spec gerada pelo Claude e aceita sem revisão cai em 0–8. As decisões
    precisam ser suas.
  Evidência: RUBRICA 1; DESAFIO FAQ
  ────────────────────────────────────────
  #: R5
  Risco: Vazamento de solução na spec.
  Evidência: FAQ, "Sobre a spec"
  ────────────────────────────────────────
  #: R6
  Risco: Perder sessões sem exportar. Ausência total zera o critério.
  Evidência: RUBRICA 4
  ────────────────────────────────────────
  #: R7
  Risco: O Discernimento exige um erro real do agente, e eu não posso
    inventá-lo. Ele precisa ser percebido durante o trabalho e registrado no
    momento.
  Evidência: RUBRICA 4; docx §14
  ────────────────────────────────────────
  #: R8
  Risco: Dinheiro em ponto flutuante: 100,01 e 33,333 são casos de borda
    previsíveis. Isso é decisão do plan.
  Evidência: template plan §1
  ────────────────────────────────────────
  #: R9
  Risco: Paralisia de especificação. Fechar a spec até o meio-dia do Dia 1.
  Evidência: FAQ, "Sobre execução"
  ────────────────────────────────────────
  #: R10
  Risco: Os materiais do curso, citados no plano de reinício como fonte, não
    estão neste repositório. Não confirmei "conceitos do curso aplicáveis".
  Evidência: docx §13 e §15
  ────────────────────────────────────────
  #: R11
  Risco: Não sei os horários reais do Dia 1 e do Dia 2 neste calendário.
  Evidência: Não confirmado

  8. Fontes consultadas

  ┌───────────────────────────────────┬─────────────────────────────────────┐
  │              Arquivo              │            Seções usadas            │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │                                   │ "Comece por aqui", "Como            │
  │ README.md                         │ participar", "O que o seu fork      │
  │                                   │ precisa conter", "Antes de          │
  │                                   │ começar…/export", resumo            │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │                                   │ Todo o enunciado: problema,         │
  │ DESAFIO.md                        │ interface, política, entregáveis,   │
  │                                   │ três regras, cronograma, relatório, │
  │                                   │  avaliação, FAQ                     │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │ RUBRICA.md                        │ Critérios 1–5, penalidades, "não    │
  │                                   │ premia"                             │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │ FAQ.md                            │ Política, spec, execução, entrega,  │
  │                                   │ Dia 2                               │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │ exemplos/despesas-exemplo.json    │ Os 14 itens d-001 a d-014           │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │ template/ e cópias em specs/,     │ spec.md (seções 1–10), plan.md,     │
  │ docs/, CLAUDE.md                  │ tasks.md, DECISIONS.md,             │
  │                                   │ RELATORIO.md, CLAUDE.md             │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │ .gitignore                        │ Bloco "Material do instrutor"       │
  ├───────────────────────────────────┼─────────────────────────────────────┤
  │ Plano_Reinicio_SDD…docx           │ §3–§8, §13–§15 (papéis, fluxo,      │
  │                                   │ regras de qualidade)                │
  └───────────────────────────────────┴─────────────────────────────────────┘

  Decisão necessária antes de avançar

  R1, o conflito sobre fork público versus repositório privado, afeta a entrega.
  Quando você aprovar este diagnóstico, preciso saber qual regra vale.

  Parei aqui e aguardo sua aprovação.

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\docs\sessions\2026-12-06-172424-ola.txt in the
  IDE. This may or may not be related to the current task.</ide_opened_file>

> Inicie a Fase 2 — decisões de negócio.

  Apresente somente a ambiguidade A1:
  “Limite por dia: o limite de alimentação e transporte se aplica por despesa
  individual ou ao total agregado da categoria no mesmo dia?”

  Use os dados relevantes do exemplo oficial para explicar o impacto.

  Apresente:
  - opção A e consequência;
  - opção B e consequência;
  - sua recomendação;
  - quais requisitos e testes seriam afetados.

  Não altere nenhum arquivo ainda. Aguarde minha decisão.

● Fase 2 — Decisão A1: unidade de aplicação do limite diário

  Texto original do RH: "Alimentação tem limite de R$ 60 por dia" e "Transporte
  urbano tem limite de R$ 80 por dia" (DESAFIO.md, política, itens 1 e 2).

  A pergunta: o limite vale para cada despesa individual ou para a soma da
  categoria no mesmo dia?

  Dados do exemplo que importam

  Considero o limite base, sem viagem. A ampliação de 50% é outra ambiguidade
  (A9).

  ┌─────────────┬─────────────┬────────────────────────┬───────────┬────────┐
  │     Dia     │  Categoria  │         Itens          │ Soma do   │ Limite │
  │             │             │                        │    dia    │        │
  ├─────────────┼─────────────┼────────────────────────┼───────────┼────────┤
  │ 03/07       │ alimentação │ d-001 = 72,50 · d-002  │ 110,50    │ 60     │
  │             │             │ = 38,00                │           │        │
  ├─────────────┼─────────────┼────────────────────────┼───────────┼────────┤
  │ 09/07       │ alimentação │ d-006 = 54,90 · d-007  │ 109,80    │ 60     │
  │             │             │ = 54,90                │           │        │
  ├─────────────┼─────────────┼────────────────────────┼───────────┼────────┤
  │ 06/07       │ transporte  │ d-003 = 100,00 · d-004 │ 200,01    │ 80     │
  │             │             │  = 100,01              │           │        │
  ├─────────────┼─────────────┼────────────────────────┼───────────┼────────┤
  │ 15/07,      │             │ d-011 = 33,333 · d-012 │ um item   │        │
  │ 18/07,      │ alimentação │  = 47,20 · d-014 =     │ por dia   │ 60     │
  │ 31/07       │             │ 61,00                  │           │        │
  └─────────────┴─────────────┴────────────────────────┴───────────┴────────┘

  Os itens sozinhos em um dia (d-011, d-012, d-014) dão o mesmo resultado nas
  duas opções. Quem separa as opções são os três dias com mais de uma despesa.

  Opção A: limite por despesa individual

  Cada item é comparado ao limite isoladamente.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │  Dia  │                            Resultado                             │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 03/07 │ d-001 → 60,00 (corta 12,50); d-002 → 38,00. Total: 98,00         │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 09/07 │ d-006 → 54,90; d-007 → 54,90. Total: 109,80 (acima de 60, e      │
  │       │ passa inteiro)                                                   │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 06/07 │ d-003 → 80,00; d-004 → 80,00. Total: 160,00                      │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Consequências:
  - É simples de calcular e de explicar, porque cada item tem a sua decisão.
  - Não depende de ordem entre itens.
  - O limite "por dia" na prática vira "por nota". Quem fracionar um gasto em
    várias notas contorna o teto. Pelo exemplo, dois almoços de 54,90 passam
    inteiros, num dia em que o RH disse 60.
  - Ignora a palavra "dia" do texto do RH.

  Opção B: limite agregado por categoria e por dia

  Soma-se a categoria no dia e o teto vale para o total.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │  Dia  │                            Resultado                             │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 03/07 │ min(110,50; 60) → 60,00 (corta 50,50)                            │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 09/07 │ min(109,80; 60) → 60,00 (corta 49,80). Se d-007 for duplicata    │
  │       │ (A4), vira 54,90                                                 │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 06/07 │ min(200,01; 80) → 80,00 (corta 120,01)                           │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Consequências:
  - Segue a letra do RH ("por dia") e é coerente com "por diária" na hospedagem.
  - Não dá para burlar o teto fracionando notas.
  - Cria uma decisão extra: qual item absorve o corte? Isso é a ambiguidade A2.
    Pode ser o primeiro item do dia, o último, ou proporcional. Muda o status
    individual de cada item e não muda o total do dia.
  - O resultado precisa de uma justificativa no nível do dia, além da de cada
    item. Isso afeta o schema de saída (A14).
  - Interage com A4 (duplicata) e A11 (estorno). Por exemplo, o estorno d-009 de
    −45 em 11/07 abate o total do dia de transporte?

  Recomendação: opção B

  1. O texto diz "por dia", não "por despesa". Com isso, B é a leitura mais
     fiel.
  2. Fecha a brecha do fracionamento, que é o risco que um limite diário existe
     para controlar.
  3. Os dois dias do exemplo com almoços duplos (03/07 e 09/07) parecem existir
     justamente para testar essa distinção. Isso é leitura minha, não confirmada
     pelas fontes.

  O custo da B é que ela obriga a decidir A2 logo depois. Eu trataria A1 e A2
  como um par. A rubrica diz que não há interpretação certa. Vale a decisão que
  estiver escrita e justificada.

  O que seria afetado

  A spec ainda não tem IDs. Os números abaixo são provisórios, no formato do
  template.

  Seções da spec:
  - AMB-001 (esta decisão)
  - RN do limite diário de alimentação e RN do limite diário de transporte
  - Casos de borda (seção 7)
  - Ordem de aplicação (seção 8)
  - Schema de saída (seção 4)

  Plano e tasks: a agregação por categoria e dia entra como task própria. Tasks
  de limite podem ter de depender da decisão sobre qual item absorve o corte
  (A2).

  Testes, com valores esperados a vir da decisão:

  ┌────────────────────────────────────────┬────────┬──────────────────────┐
  │                  Caso                  │ Opção  │       Opção B        │
  │                                        │   A    │                      │
  ├────────────────────────────────────────┼────────┼──────────────────────┤
  │ 03/07, alimentação (d-001 + d-002)     │ 98,00  │ 60,00                │
  ├────────────────────────────────────────┼────────┼──────────────────────┤
  │ 09/07, alimentação (d-006 + d-007)     │ 109,80 │ 60,00 (ou 54,90 com  │
  │                                        │        │ A4)                  │
  ├────────────────────────────────────────┼────────┼──────────────────────┤
  │ 06/07, transporte (d-003 + d-004)      │ 160,00 │ 80,00                │
  ├────────────────────────────────────────┼────────┼──────────────────────┤
  │ Item único acima do limite (d-014 =    │ 60,00  │ 60,00                │
  │ 61,00)                                 │        │                      │
  ├────────────────────────────────────────┼────────┼──────────────────────┤
  │ Item único abaixo do limite (d-012 =   │ 47,20  │ 47,20                │
  │ 47,20)                                 │        │                      │
  └────────────────────────────────────────┴────────┴──────────────────────┘

  Os valores acima são só ilustrativos do impacto. Os valores esperados dos
  testes virão da spec que você aprovar. Esses números mudam ainda com A4, A5,
  A6, A9 e A11.

  Decisão necessária

  A1: opção A ou opção B? Se for B, quer decidir A2 em seguida?

  Não alterei nenhum arquivo. Aguardo sua decisão.

> Vamos começar pelas decisões da política. Não mexa nos arquivos ainda.

  Analise a primeira dúvida: o limite de alimentação e transporte é por despesa
  ou soma tudo da mesma categoria no mesmo dia?

  Mostre as duas interpretações, o efeito delas nos exemplos e diga qual você
  recomenda. Eu vou decidir depois.

● Essa análise é a A1 que acabei de apresentar, então resumo e não repito tudo.
  Não mexi em nenhum arquivo.

  As duas interpretações

  A. Por despesa. Cada item é comparado ao limite sozinho.
  B. Soma da categoria no dia. O teto vale para o total da categoria naquele
  dia.

  Efeito nos exemplos oficiais

  Limite base, sem viagem:

  ┌───────────────────────────┬────────┬──────────────┬─────────────────────┐
  │        Dia e itens        │  Soma  │   A (por     │   B (soma no dia)   │
  │                           │        │   despesa)   │                     │
  ├───────────────────────────┼────────┼──────────────┼─────────────────────┤
  │ 03/07, alimentação: d-001 │        │ 60,00 +      │                     │
  │  (72,50) + d-002 (38,00)  │ 110,50 │ 38,00 =      │ 60,00               │
  │                           │        │ 98,00        │                     │
  ├───────────────────────────┼────────┼──────────────┼─────────────────────┤
  │ 09/07, alimentação: d-006 │        │              │ 60,00 (54,90 se     │
  │  + d-007 (54,90 cada)     │ 109,80 │ 109,80       │ d-007 for           │
  │                           │        │              │ duplicata)          │
  ├───────────────────────────┼────────┼──────────────┼─────────────────────┤
  │ 06/07, transporte: d-003  │        │ 80,00 +      │                     │
  │ (100,00) + d-004 (100,01) │ 200,01 │ 80,00 =      │ 80,00               │
  │                           │        │ 160,00       │                     │
  └───────────────────────────┴────────┴──────────────┴─────────────────────┘

  Os itens que estão sozinhos no dia (d-011, d-012, d-014) dão o mesmo resultado
  nas duas opções.

  Recomendação: B

  - O texto do RH diz "por dia", não "por despesa".
  - Impede burlar o teto dividindo o gasto em várias notas. Pela opção A, dois
    almoços de 54,90 passam inteiros num dia com limite de 60.
  - É coerente com "por diária" na hospedagem.

  O custo da B: ela obriga a decidir qual item absorve o corte (ambiguidade A2)
  e exige uma justificativa no nível do dia. Também interage com duplicata (A4)
  e estorno (A11).

  Aguardo sua decisão: A ou B? Se for B, posso apresentar a A2 em seguida.
> Vamos seguir com a opção B: o limite vale para o total da categoria no mesmo
  dia.

  Agora analise a próxima dúvida: quando a soma do dia passa do limite, como
  devemos distribuir o valor reembolsável entre as despesas? Mostre as
  alternativas e o impacto no exemplo. Não altere os arquivos ainda.

● Decisão A2: como distribuir o limite do dia entre as despesas

  A1 está decidida: opção B, limite agregado por categoria e por dia. Não
  alterei nenhum arquivo.

  Em B o total do dia já está definido: min(soma, limite). A dúvida agora é só
  qual item fica com quanto. O total reembolsado não muda de uma alternativa
  para outra, mas o valor aprovado de cada item e a justificativa mudam.

  Premissa que preciso confirmar: parto de que o excedente é cortado e o
  restante é pago ("pagar até o limite"). Isso segue o item 4 do RH,
  "reembolsadas parcialmente". Recusar o dia inteiro ou o item inteiro seria uma
  leitura mais fraca do texto. Se discordar, me avise.

  Alternativas

  1. Ordem de entrada (consumo sequencial). Os itens do dia, na ordem em que
  aparecem na lista, consomem o limite um a um. O que ultrapassa o limite é
  cortado, e os itens seguintes recebem 0.

  2. Proporcional ao valor. Cada item recebe limite × valor / soma do dia, e
  todos são reduzidos na mesma proporção.

  3. Menor valor primeiro. Os itens menores são pagos integralmente, e o maior
  absorve o corte.

  4. Maior valor primeiro. O inverso: o item maior é pago primeiro, e o restante
  fica com os menores.

  Impacto nos exemplos

  Limite base, sem viagem e sem tratar duplicata (A4):

  ┌────────────────┬────────────┬───────────┬──────────────┬───────────────┐
  │                │            │ 1. Ordem  │     2.       │   3. Menor    │
  │      Dia       │   Itens    │    de     │ Proporcional │   primeiro    │
  │                │            │  entrada  │              │               │
  ├────────────────┼────────────┼───────────┼──────────────┼───────────────┤
  │ 03/07          │ d-001 =    │           │              │               │
  │ alimentação    │ 72,50 ·    │ 60,00 ·   │ 39,37 ·      │ 22,00 · 38,00 │
  │ (limite 60)    │ d-002 =    │ 0,00      │ 20,63        │               │
  │                │ 38,00      │           │              │               │
  ├────────────────┼────────────┼───────────┼──────────────┼───────────────┤
  │ 09/07          │ d-006 =    │           │              │ 54,90 · 5,10  │
  │ alimentação    │ 54,90 ·    │ 54,90 ·   │ 30,00 ·      │ (empate:      │
  │ (limite 60)    │ d-007 =    │ 5,10      │ 30,00        │ ordem de      │
  │                │ 54,90      │           │              │ entrada)      │
  ├────────────────┼────────────┼───────────┼──────────────┼───────────────┤
  │ 06/07          │ d-003 =    │           │              │               │
  │ transporte     │ 100,00 ·   │ 80,00 ·   │ 40,00 ·      │ 80,00 · 0,00  │
  │ (limite 80)    │ d-004 =    │ 0,00      │ 40,00        │               │
  │                │ 100,01     │           │              │               │
  └────────────────┴────────────┴───────────┴──────────────┴───────────────┘

  A alternativa 4 (maior primeiro) só difere da 1 em 06/07, onde d-004 recebe
  80,00 e d-003 recebe 0,00. Os totais do dia são 60,00, 60,00 e 80,00 em todas.

  Prós e contras

  Alternativa: 1. Ordem de entrada
  A favor: Simples. É verificável à mão, item a item. Reproduz o que o
    enunciado descreve do processo atual: o financeiro "confere item por
    item".
  Contra: O resultado por item depende da ordem do arquivo. O último item fica
    com 0,00 e aparece como "recusado por limite".
  ────────────────────────────────────────
  Alternativa: 2. Proporcional
  A favor: Não depende de ordem. É "justa".
  Contra: Gera centavos quebrados e exige regra de arredondamento e de resíduo
    (A8). Fica difícil de explicar e de verificar. Todo item sai cortado.
  ────────────────────────────────────────
  Alternativa: 3. Menor primeiro
  A favor: Protege os itens pequenos.
  Contra: Parece arbitrário, e só se justifica com um critério que o RH não
    deu. Exige regra de desempate.
  ────────────────────────────────────────
  Alternativa: 4. Maior primeiro
  A favor: Fácil de explicar.
  Contra: O RH também não deu esse critério. É arbitrário do mesmo jeito, e o
    desempate é parecido com o da 3.

  Recomendação: alternativa 1 (ordem de entrada)

  1. Responde ao critério da rubrica: qualquer pessoa verifica o resultado sem
     ler código. Eu usaria o exemplo de 03/07 como caso de aceite.
  2. Evita o problema dos centavos da proporcional.
  3. Combina com o que o enunciado diz sobre o processo manual.

  Fragilidade a registrar na spec: o resultado por item depende da ordem da
  lista de entrada, e a spec deve declarar isso. O total do dia não depende.

  Interações com outras decisões

  - A13 (ordem das regras): se duplicata, competência e nota fiscal rodarem
    antes do limite, os itens excluídos não consomem o limite. Em 06/07, por
    exemplo, d-004 pode ser recusado por falta de nota (A5 e A6) e d-003 ficaria
    sozinho no dia.
  - A8 (arredondamento): só pesa na alternativa 2.
  - A11 (estorno): define se o −45 de 11/07 reduz o total do dia.
  - A14 (schema de saída): cada item precisa de valor pedido, valor aprovado,
    status e motivo.

  O que seria afetado

  - Spec: AMB-002, as RNs dos limites diários, os casos de borda e a seção 8.
  - Tasks: a task de agregação do limite por dia e a de distribuição do corte
    entre os itens.
  - Testes: os três casos da tabela acima, mais um dia com três itens e um dia
    em que o primeiro item sozinho já passa do limite.

  Aguardo sua decisão: qual alternativa (1, 2, 3 ou 4)? E confirma a premissa de
  cortar o excedente e pagar o restante?

> Alternativa 1 e confirmo a premissa

● Registrado como decisão do usuário. Ainda não alterei nenhum arquivo.

  Decisões tomadas

  ID: A1
  Decisão: O limite de alimentação e de transporte vale para a soma da
    categoria no mesmo dia.
  Justificativa: O RH escreveu "por dia", e isso impede burlar o teto
    fracionando notas.
  ────────────────────────────────────────
  ID: A2
  Decisão: O excedente é cortado e o restante é pago. Os itens do dia consomem
    o limite na ordem em que aparecem na entrada. Quando o limite acaba, os
    itens seguintes recebem 0,00.
  Justificativa: É simples e verificável item a item, como no processo manual
    do financeiro.

  Fragilidade a declarar na spec: o valor por item depende da ordem da lista de
  entrada. O total do dia não depende.

  Efeito nos exemplos

  Isso vale se nenhuma outra regra mudar o quadro. Duplicata, nota fiscal e
  viagem ainda estão em aberto.

  ┌────────────────────┬─────────────────────────────┐
  │        Dia         │          Resultado          │
  ├────────────────────┼─────────────────────────────┤
  │ 03/07, alimentação │ d-001 → 60,00; d-002 → 0,00 │
  ├────────────────────┼─────────────────────────────┤
  │ 09/07, alimentação │ d-006 → 54,90; d-007 → 5,10 │
  ├────────────────────┼─────────────────────────────┤
  │ 06/07, transporte  │ d-003 → 80,00; d-004 → 0,00 │
  └────────────────────┴─────────────────────────────┘

  Pendências que dependem dessas decisões

  - A4 (duplicata): pode alterar 09/07. Se d-007 for duplicata, ele sai antes do
    limite.
  - A13 (ordem das regras): define se itens excluídos consomem o limite.
  - A9 (viagem): muda os limites base para 90 e 120.

  As decisões ficam só nesta conversa até você mandar registrá-las. Depois
  disso, entram na spec.md como AMB-001 e AMB-002, e as mudanças vão para o
  DECISIONS.md.

  Próxima

  A A4, duplicatas (d-006 e d-007), é a que mais interage com o que você acabou
  de decidir. Posso apresentá-la agora, ou você prefere outra?

> A1 e A2 estão decididas.

  Antes de passar para duplicatas, vamos tratar a A3: a hospedagem tem limite
  “por diária”, mas a entrada não possui um campo específico para quantidade de
  diárias. Analise as interpretações possíveis, mostre o impacto nos exemplos
  e recomende uma. Não altere os arquivos ainda.

● Decisão A3: hospedagem "por diária" sem campo de quantidade

  Não alterei nenhum arquivo.

  Texto do RH: "Hospedagem tem limite de R$ 250 por diária" (item 3).
  O problema: a entrada traz um valor por despesa e uma única data. Não há campo
  de quantidade de diárias nem data de saída. A única pista está na descricao,
  texto livre.

  Dados do exemplo

  ┌───────┬─────────────────┬────────┬──────────┬───────────────────────────┐
  │ Item  │    Descrição    │ Valor  │  Nota    │  Média por diária, se a   │
  │       │                 │        │  fiscal  │  descrição estiver certa  │
  ├───────┼─────────────────┼────────┼──────────┼───────────────────────────┤
  │ d-010 │ "Hotel Rio - 2  │ 480,00 │ sim      │ 240,00                    │
  │       │ diarias"        │        │          │                           │
  ├───────┼─────────────────┼────────┼──────────┼───────────────────────────┤
  │ d-013 │ "Airbnb 3       │ 690,00 │ não      │ 230,00                    │
  │       │ noites"         │        │          │                           │
  └───────┴─────────────────┴────────┴──────────┴───────────────────────────┘

  As duas despesas estão abaixo de 250 por noite, mas passam de 250 no total.
  Com a descrição desprezada, o limite parece estourado nas duas.

  Interpretações

  1. Ler a quantidade na descrição. O teto da despesa é quantidade × 250.
  "Diária" e "noite" são tratadas como sinônimos. Sem quantidade identificável,
  vale uma regra de reserva, que descrevo na recomendação.

  2. Cada despesa vale 1 diária. O teto é sempre 250 por lançamento.

  3. Calcular pelas datas. Fica descartada, porque a entrada só tem uma data por
  despesa, sem saída.

  4. Não avaliar sem quantidade confiável. A despesa vai para um status de
  revisão manual e não é aprovada nem recusada automaticamente.

  Impacto nos exemplos

  Limite base. A ampliação de viagem (A9) levaria o limite a 375 por diária.

  ┌────────────────┬────────────────────┬────────────────────┬─────────────┐
  │      Item      │     1. Ler da      │  2. 1 diária por   │ 4. Revisão  │
  │                │     descrição      │      despesa       │   manual    │
  ├────────────────┼────────────────────┼────────────────────┼─────────────┤
  │                │ teto 500, paga     │ teto 250, paga     │             │
  │ d-010 (480,00) │ 480,00             │ 250,00 (corta      │ pendente    │
  │                │                    │ 230,00)            │             │
  ├────────────────┼────────────────────┼────────────────────┼─────────────┤
  │ d-013 (690,00, │ teto 750, o limite │ teto 250, o limite │ pendente    │
  │  sem nota)     │  não corta nada    │  cortaria 440,00   │             │
  └────────────────┴────────────────────┴────────────────────┴─────────────┘

  Para d-013 o resultado final depende da regra de nota fiscal. O valor passa de
  R$ 100 e não tem nota, então A5 e A6 se aplicam. Se a falta de nota recusar o
  item inteiro, a decisão da diária fica sem efeito nele.

  Prós e contras

  Interpretação: 1. Ler da descrição
  A favor: Usa a informação que a entrada realmente traz. O resultado concorda
    com o que o exemplo parece querer dizer.
  Contra: O texto livre é frágil. "2 diarias", "duas diárias" e "fim de
    semana" não são equivalentes. A spec precisa dizer exatamente quais formas
    aceita.
  ────────────────────────────────────────
  Interpretação: 2. 1 diária por despesa
  A favor: Simples e não depende do texto.
  Contra: Contradiz o exemplo: um hotel de duas diárias seria cortado em
    230,00 por uma limitação da entrada, não do negócio.
  ────────────────────────────────────────
  Interpretação: 4. Revisão manual
  A favor: Nunca decide errado.
  Contra: Cria um status novo no schema de saída (A14). Os itens ficam sem
    valor final, e o exemplo oficial teria dois itens sem resultado.
    Provavelmente conflita com "decide quanto é reembolsável".

  Recomendação: interpretação 1, com reserva de 1 diária

  - Regra: a quantidade é um número inteiro seguido de "diária(s)" ou
    "noite(s)", sem distinguir maiúsculas nem acentos. O exemplo escreve
    "diarias" sem acento.
  - Reserva: se não houver quantidade identificável, vale 1 diária. É a leitura
    mais conservadora para o cálculo e é o que a política diz literalmente.
  - Registro: declaro na spec, em "o que fica em aberto", que a leitura da
    descrição é uma decisão provisória sujeita a erro de redação.

  Por quê: a quantidade está na descrição, e ignorá-la (interpretação 2)
  contradiria a evidência do próprio exemplo. A rubrica diz que o dado ausente é
  um tipo de ambiguidade, e a decisão boa é a que está escrita e justificada.

  O que seria afetado

  - Spec: AMB-003, a RN do limite de hospedagem e os casos de borda. O schema de
    saída deve mostrar quantas diárias foram consideradas e como.
  - Tasks: uma task para extrair a quantidade e uma para aplicar o teto de
    hospedagem.
  - Testes:
    - d-010: paga 480,00.
    - d-013: depende de A6.
    - Descrição sem número: reserva de 1 diária.
    - Ilustrativo: 3 diárias por R$ 800,00, com teto 750, paga 750,00.
    - Descrição com formas diferentes, como "noite" no singular.

  Decisão necessária

  1. Interpretação: 1, 2 ou 4?
  2. Se for a 1, quer a reserva de 1 diária quando não houver número, ou prefere
     outra reserva?

> Continue o Desafio SDD Final a partir do estado atual deste repositório.

  O projeto em C:\LATAM\Anthropic Academy\DesafioParaUsarComoConsulta serve
  apenas como referência dos erros que devemos evitar. Não copie código,
  decisões, textos, testes, commits ou estrutura desse projeto.

  Você é o agente principal deste desafio. Eu sou responsável pelas decisões de
  negócio e pelo aceite final. O Codex fará auditoria independente. Trabalhe
  com autonomia operacional, mas pare quando houver uma decisão humana
  necessária.

  Estado já aprovado:
  - o fork público e o clone estão corretos;
  - o commit inicial da estrutura já foi feito;
  - a investigação da Fase 0 foi concluída;
  - A1: limites de alimentação e transporte são agregados por categoria e por
  dia;
  - A2: o excedente é cortado, o restante é pago e os itens consomem o limite
  na ordem da entrada.

  Regras obrigatórias do desafio:
  - não invente requisitos;
  - use README.md, DESAFIO.md, RUBRICA.md, FAQ.md e
  exemplos/despesas-exemplo.json como fontes oficiais;
  - se houver conflito, registre o conflito e peça decisão;
  - toda regra de negócio deve existir na spec, não apenas no chat ou no
  código;
  - a spec descreve o quê e o porquê, sem linguagem, bibliotecas, classes ou
  estrutura de pastas;
  - o plan.md descreve o como;
  - cada task deve ser pequena, verificável e ter critério de aceite;
  - nenhum commit pode existir sem referência a uma task, exceto o commit
  inicial já realizado;
  - não acumule várias tasks em um commit;
  - atualize tasks.md com o hash imediatamente após concluir cada task;
  - não declare teste executado sem realmente executá-lo;
  - resultados esperados devem vir da spec ou dos exemplos oficiais, nunca
  apenas do comportamento atual do código;
  - registre no DECISIONS.md toda mudança de interpretação, escopo ou contrato;
  - não altere ou apague arquivos importantes sem me explicar antes.

  Fluxo desta etapa:
  1. Continue organizando as ambiguidades restantes da política.
  2. Apresente-as em grupos pequenos, com alternativas, consequências e
  recomendação.
  3. Aguarde minha decisão apenas nas escolhas de negócio.
  4. Mantenha uma lista clara das decisões aprovadas e pendências.
  5. Não altere spec.md, plan.md, tasks.md ou DECISIONS.md até concluir a
  rodada de decisões e me mostrar o resumo.
  6. Depois proponha as alterações da spec e do DECISIONS.md para revisão.
  7. Só após minha aprovação, atualize esses documentos e faça um commit
  documental coerente.
  8. Em seguida elabore plan.md e tasks.md, também para revisão antes de
  implementar.
  9. Só depois comece a implementação, uma task por vez: implementar, testar,
  revisar, atualizar tasks.md, exportar a sessão e commitar.
  10. Ao final de cada fase, faça uma verificação independente da
  rastreabilidade antes de avançar.

  Sessões:
  - ao terminar cada sessão de trabalho, avise que é hora de executar /export;
  - os exports devem ser salvos em docs/sessions/;
  - use nomes sequenciais e descritivos, como 03-decisoes-politica.md,
  04-spec.md e 05-plan.md;
  - não deixe várias sessões para exportar no fim;
  - nunca fabrique ou reconstrua uma sessão perdida.

  Dia 2:
  - não abra nem incorpore o envelope antes do momento oficial;
  - quando a mudança chegar, atualize primeiro spec.md, DECISIONS.md, plan.md e
  tasks.md;
  - depois implemente o impacto em código e testes;
  - registre quais arquivos, tasks e testes foram afetados;
  - preserve os resultados do Dia 1 quando a nova regra não os invalidar.

  Relatório:
  - não escreva minhas reflexões pessoais por mim;
  - mantenha evidências de decisões, erros reais do agente, verificações,
  testes, commits e impacto do envelope;
  - não declare o projeto concluído apenas porque compila ou porque os testes
  passam.

  Comece agora pela próxima ambiguidade ainda não decidida. Não edite arquivos
  nesta primeira resposta; apresente a análise e aguarde minha decisão.

● Entendi o fluxo: eu conduzo, você decide as questões de negócio e eu só edito
  arquivos depois da rodada de decisões. Não li o projeto de consulta e não vou
  usá-lo. Nenhum arquivo foi alterado.

  Decisões e pendências

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                              Situação                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ Decidida: limite agregado por categoria e por dia.                 │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ Decidida: corta o excedente e paga o resto. Os itens consomem o    │
  │     │ limite na ordem da entrada.                                        │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ Pendente. Hospedagem "por diária" sem campo de quantidade.         │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A4  │ Duplicatas.                                                        │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A5  │ Fronteira de R$ 100 e do limite exato.                             │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A6  │ Sem nota fiscal: recusa total ou parcial.                          │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A7  │ Período de competência.                                            │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A8  │ Arredondamento.                                                    │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A9  │ "Em viagem".                                                       │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A10 │ Categoria fora da política e normalização de maiúsculas.           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A11 │ Estorno.                                                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A12 │ Sábado e "plantão".                                                │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A13 │ Ordem de aplicação das regras.                                     │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A14 │ Schema de saída.                                                   │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A15 │ Entrada inválida.                                                  │
  └─────┴────────────────────────────────────────────────────────────────────┘

  A3 ainda sem decisão

  Você não respondeu à análise anterior, então ela segue em aberto. Resumo:

  - Dados: d-010 é "2 diarias" por 480,00 (240 por diária). d-013 é "3 noites"
    por 690,00 (230 por diária) e não tem nota fiscal.

  ┌─────────────────────────┬───────────────────────────────────────────────┐
  │          Opção          │                Efeito em d-010                │
  ├─────────────────────────┼───────────────────────────────────────────────┤
  │ 1. Ler a quantidade na  │ Teto de 500, paga 480,00.                     │
  │ descrição               │                                               │
  ├─────────────────────────┼───────────────────────────────────────────────┤
  │ 2. Cada despesa vale 1  │ Teto de 250, paga 250,00. Corta 230,00 de um  │
  │ diária                  │ hotel de duas diárias.                        │
  ├─────────────────────────┼───────────────────────────────────────────────┤
  │ 4. Revisão manual       │ Fica pendente, sem valor final.               │
  └─────────────────────────┴───────────────────────────────────────────────┘

  Recomendo a opção 1, com reserva de 1 diária quando a descrição não trouxer
  número. Ela usa a informação que a entrada de fato traz. A fragilidade é o
  texto livre, e a spec teria de dizer exatamente quais formas aceita
  ("diária(s)" e "noite(s)").

  Decisões que preciso de você:
  1. Opção 1, 2 ou 4?
  2. Se for a 1, a reserva de 1 diária quando não houver número está boa?

  Sessões

  Quando você encerrar esta sessão de trabalho, eu aviso para você rodar o
  /export. Quem executa o /export é você, e o arquivo vai para docs/sessions/
  com nome sequencial, como 03-decisoes-politica.md. Não vou reconstruir nenhuma
  sessão que se perca.

  Depois da A3, sigo para as duplicatas (A4), em grupos pequenos.

> Escolho a opção 1. A quantidade deve ser lida da descrição, e quando não
  houver quantidade identificável deve ser usada 1 diária.

● A3 está registrada. Nenhum arquivo foi alterado.

  Decisões aprovadas

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                              Decisão                               │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ O limite de alimentação e transporte é agregado por categoria e    │
  │     │ por dia.                                                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ O excedente é cortado e o resto é pago. Os itens consomem o limite │
  │     │  na ordem da entrada.                                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ A quantidade de diárias é lida da descrição ("diária(s)" ou        │
  │     │ "noite(s)"). Sem quantidade identificável, vale 1 diária.          │
  └─────┴────────────────────────────────────────────────────────────────────┘

  Pendentes: A4 a A15.

  A4: duplicatas

  Texto do RH: "Duplicatas devem ser tratadas" (item 8).

  São duas perguntas: o que é uma duplicata e como tratá-la.

  Dados do exemplo

  - d-006 e d-007: mesma data (09/07), mesma categoria, mesmo fornecedor (Bistro
    Central), mesmo valor (54,90), mesma descrição e as duas com nota. Só o id
    muda.
  - Quase iguais, mas diferentes:
    - d-003 e d-004: mesmo fornecedor e dia, mas valores e descrições
      diferentes.
    - d-001 e d-002: mesmo dia, mas fornecedores diferentes.
  - A entrada não tem número de nota fiscal. Por isso não há como provar que
    duas despesas iguais são o mesmo documento.

  Pergunta 1: critério de duplicata

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                             Critério                             │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Mesma data, categoria, fornecedor e valor. A descrição é         │
  │       │ ignorada.                                                        │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Todos os campos de A e a mesma descrição.                        │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Em todas as opções, comparo categoria e fornecedor sem diferenciar maiúsculas
  de minúsculas. Isso depende de A10.

  - A: pega mais casos, mesmo com descrição digitada de outro jeito ("Almoco" e
    "Almoço"). Pode pegar dois almoços legítimos, de duas pessoas, no mesmo
    lugar e pelo mesmo preço.
  - B: é mais estrita e tem menos falsos positivos, mas deixa passar a duplicata
    com descrição diferente.

  Pergunta 2: tratamento

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                            Tratamento                            │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 1     │ Paga a primeira (na ordem da entrada). As repetidas ficam        │
  │       │ recusadas, com motivo "duplicata de d-006" e valor 0,00.         │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 2     │ Recusa todas as ocorrências, inclusive a primeira.               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 3     │ Paga todas e só sinaliza.                                        │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Efeito em 09/07 (alimentação, limite 60)

  ┌──────────────────────┬───────┬──────────────────┬──────────────┐
  │      Tratamento      │ d-006 │      d-007       │ Total do dia │
  ├──────────────────────┼───────┼──────────────────┼──────────────┤
  │ Sem tratar duplicata │ 54,90 │ 5,10             │ 60,00        │
  ├──────────────────────┼───────┼──────────────────┼──────────────┤
  │ 1. Mantém a primeira │ 54,90 │ 0,00 (duplicata) │ 54,90        │
  ├──────────────────────┼───────┼──────────────────┼──────────────┤
  │ 2. Recusa todas      │ 0,00  │ 0,00             │ 0,00         │
  ├──────────────────────┼───────┼──────────────────┼──────────────┤
  │ 3. Só sinaliza       │ 54,90 │ 5,10             │ 60,00        │
  └──────────────────────┴───────┴──────────────────┴──────────────┘

  A diferença do tratamento 1 é de 5,10 a menos, porque a duplicata sai antes do
  limite e não consome o teto. Isso depende da A13, a ordem das regras.

  Recomendação: critério A e tratamento 1

  - Critério A: a descrição é texto livre e a política não menciona descrição. A
    rubrica avalia a decisão escrita, e a A é simples de verificar.
  - Tratamento 1: é o que "tratar" costuma significar no financeiro (pagar uma
    vez) e combina com a regra de ordem da A2.
  - Opção 2: punir a primeira ocorrência não tem apoio no texto do RH.
  - Opção 3: deixaria o comportamento igual ao de não tratar, e criaria um
    status novo no schema.

  Risco a declarar na spec: falso positivo para dois gastos reais idênticos. Sem
  número de nota na entrada, isso não tem como ser distinguido.

  O que seria afetado

  - Spec: AMB-004, a RN de duplicata e um caso de borda com três ocorrências
    idênticas. Também a seção 8, porque a duplicata sai antes do limite.
  - Testes:
    - d-006 e d-007 (54,90 e 0,00).
    - Dois itens que diferem só na descrição, que o critério A trata como
      duplicata.
    - d-003 e d-004, que não são duplicata.

  Decisões que preciso de você

  1. Critério: A ou B?
  2. Tratamento: 1, 2 ou 3?

> Escolho o critério A e o tratamento 1: a primeira ocorrência é mantida e as
  seguintes são recusadas como duplicatas.

● A4 está registrada. Nenhum arquivo foi alterado.

  Decisões aprovadas

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                              Decisão                               │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ O limite de alimentação e transporte é agregado por categoria e    │
  │     │ por dia.                                                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ O excedente é cortado e o resto é pago. Os itens consomem o limite │
  │     │  na ordem da entrada.                                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ A quantidade de diárias é lida da descrição. Sem quantidade        │
  │     │ identificável, vale 1 diária.                                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │     │ Duplicata: mesma data, categoria, fornecedor e valor, sem olhar a  │
  │ A4  │ descrição. A primeira ocorrência é mantida e as seguintes são      │
  │     │ recusadas como duplicatas.                                         │
  └─────┴────────────────────────────────────────────────────────────────────┘

  Pendentes: A5 a A15.

  A5 e A6: nota fiscal obrigatória "acima de R$ 100"

  Texto do RH: "Nota fiscal é obrigatória acima de R$ 100" (item 5).

  Dados do exemplo

  ┌───────┬────────┬────────────┬────────────────────────────────────────────┐
  │ Item  │ Valor  │   Nota     │                  Situação                  │
  │       │        │   fiscal   │                                            │
  ├───────┼────────┼────────────┼────────────────────────────────────────────┤
  │ d-003 │ 100,00 │ não        │ Exatamente na fronteira.                   │
  ├───────┼────────┼────────────┼────────────────────────────────────────────┤
  │ d-004 │ 100,01 │ não        │ Um centavo acima.                          │
  ├───────┼────────┼────────────┼────────────────────────────────────────────┤
  │ d-013 │ 690,00 │ não        │ Muito acima.                               │
  ├───────┼────────┼────────────┼────────────────────────────────────────────┤
  │ d-005 │ 89,00  │ sim        │ Abaixo de 100 e com nota, então não testa  │
  │       │        │            │ a regra.                                   │
  └───────┴────────┴────────────┴────────────────────────────────────────────┘

  d-003 e d-004 são o par que testa a fronteira. Os dois estão em 06/07,
  transporte, com limite diário de 80.

  A5, pergunta 1: fronteira

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Exige nota quando o valor é maior que 100. Exatamente 100,00     │
  │       │ dispensa.                                                        │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Exige nota a partir de 100, ou seja, igual ou maior.             │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Em A, d-003 (100,00) é aceito sem nota e d-004 (100,01) exige. Em B, os dois
  exigem.

  O mesmo vale para "acima do limite": um valor exatamente igual ao limite é
  pago por inteiro, sem corte. Aqui o valor pago não muda em nenhuma opção. Muda
  só o status e a justificativa do item.

  A5, pergunta 2: o que se compara com 100

  ┌───────┬───────────────────────────────────────────┐
  │ Opção │            Base de comparação             │
  ├───────┼───────────────────────────────────────────┤
  │ X     │ O valor lançado da despesa individual.    │
  ├───────┼───────────────────────────────────────────┤
  │ Y     │ O valor depois do corte do limite diário. │
  ├───────┼───────────────────────────────────────────┤
  │ Z     │ A soma da categoria no dia.               │
  └───────┴───────────────────────────────────────────┘

  Efeito em 06/07, transporte (d-003 e d-004):

  - X: d-003 passa sem nota (100,00 não é maior que 100), e d-004 exige nota.
  - Y: como d-003 consome os 80 do dia, d-004 fica com 0,00 depois do corte, e
    nenhuma nota seria exigida dele. Isso dá um resultado estranho.
  - Z: a soma do dia é 200,01, então os dois exigem nota.

  A6: o que fazer quando falta a nota

  ┌───────┬───────────────────────────────────────────────────────────────┐
  │ Opção │                          Tratamento                           │
  ├───────┼───────────────────────────────────────────────────────────────┤
  │ 1     │ Recusa o item inteiro (0,00), com o motivo "sem nota fiscal". │
  ├───────┼───────────────────────────────────────────────────────────────┤
  │ 2     │ Paga até R$ 100 e corta o resto.                              │
  ├───────┼───────────────────────────────────────────────────────────────┤
  │ 3     │ Paga e só sinaliza.                                           │
  └───────┴───────────────────────────────────────────────────────────────┘

  Efeito, com a fronteira A e a base X:

  ┌────────────┬───────┬─────────────────────────┬─────────────────────────┐
  │    Item    │ Opção │         Opção 2         │         Opção 3         │
  │            │   1   │                         │                         │
  ├────────────┼───────┼─────────────────────────┼─────────────────────────┤
  │ d-004      │ 0,00  │ 100,00, depois ainda    │ 80,00, sujeito ao       │
  │ (100,01)   │       │ sujeito ao limite de 80 │ limite de 80            │
  ├────────────┼───────┼─────────────────────────┼─────────────────────────┤
  │ d-013      │ 0,00  │ 100,00                  │ 690,00 se o limite de   │
  │ (690,00)   │       │                         │ hospedagem permitir     │
  └────────────┴───────┴─────────────────────────┴─────────────────────────┘

  Em 06/07, com a opção 1, a ordem dos efeitos fica: d-003 consome 80,00, e
  d-004 é recusado por falta de nota. O resultado numérico é o mesmo da A2, mas
  o motivo muda.

  Recomendação

  - A5, fronteira A: "acima de 100" é estritamente maior que 100. É a leitura
    literal, e d-003 existe para testar isso.
  - A5, base X: o valor lançado de cada despesa. Documento fiscal é por despesa
    e não por categoria. Y e Z criam resultados difíceis de explicar.
  - A6, opção 1: recusa integral. "Obrigatória" indica condição para reembolsar,
    e a opção 2 inventaria um valor de R$ 100 que o RH não escreveu. A opção 3
    nunca bloquearia nada.

  Dependência com a A13: a falta de nota seria avaliada antes do limite, para
  que um item recusado não consuma o teto do dia. Isso será confirmado na
  decisão da ordem das regras.

  O que seria afetado

  - Spec: AMB-005, AMB-006, a RN da nota fiscal e os casos de borda 100,00 e
    100,01.
  - Testes:
    - d-003 aceito sem nota.
    - d-004 recusado por falta de nota.
    - d-013 recusado.
    - Despesa de 100,01 com nota, que é aceita.

  Decisões que preciso de você

  1. A5, fronteira: A ou B?
  2. A5, base de comparação: X, Y ou Z?
  3. A6, tratamento: 1, 2 ou 3?

> Escolho A na fronteira, X como base de comparação e 1 para o tratamento sem
  nota: quando a nota for obrigatória e estiver ausente, a despesa é recusada
  integralmente.

● A5 e A6 estão registradas. Nenhum arquivo foi alterado.

  Decisões aprovadas

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                              Decisão                               │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ O limite de alimentação e transporte é agregado por categoria e    │
  │     │ por dia.                                                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ O excedente é cortado e o resto é pago. Os itens consomem o limite │
  │     │  na ordem da entrada.                                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ A quantidade de diárias é lida da descrição. Sem quantidade        │
  │     │ identificável, vale 1 diária.                                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A4  │ Duplicata: mesma data, categoria, fornecedor e valor. A primeira é │
  │     │  mantida e as seguintes são recusadas.                             │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A5  │ A nota é exigida quando o valor da despesa é maior que 100,00.     │
  │     │ Compara-se o valor lançado da despesa individual.                  │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A6  │ Sem nota quando obrigatória: a despesa é recusada integralmente.   │
  └─────┴────────────────────────────────────────────────────────────────────┘

  Pendentes: A7 a A15.

  A7: período de competência

  Texto do RH: "Despesas devem ser lançadas dentro do período de competência"
  (item 7).

  Dados do exemplo

  - O período é 2026-07-01 a 2026-07-31, com competencia: "2026-07".
  - d-008: data 15/04, 41,00, "lançado com atraso". Está claramente fora.
  - d-014: data 31/07, no último dia do período.
  - A entrada não tem data de lançamento. O RH fala em "lançadas", mas só existe
    o campo data.

  Perguntas

  1. Qual data se compara com o período?
  A única disponível é data. Proponho tratá-la como a data de lançamento e
  registrar isso como premissa na spec.

  2. Os extremos são incluídos?
  - A: inclusivos nos dois lados (inicio ≤ data ≤ fim). Aqui d-014 (31/07)
    entra.
  - B: o último dia é excluído. d-014 sairia.

  3. Qual campo define o período se competencia e inicio/fim divergirem?
  - A: inicio e fim definem o intervalo, e competencia fica só como rótulo.
  - B: competencia define o mês.

  No exemplo os campos são consistentes, então a pergunta só importa para os
  casos ocultos.

  4. O que fazer com uma despesa fora do período?
  - 1: recusar integralmente, com o motivo "fora do período".
  - 2: só sinalizar e pagar.

  Efeito no exemplo

  ┌─────────────────┬───────────────────────────────────────────────────────┐
  │      Item       │                 Resultado recomendado                 │
  ├─────────────────┼───────────────────────────────────────────────────────┤
  │ d-008 (41,00,   │ Recusado, 0,00, "fora do período".                    │
  │ 15/04)          │                                                       │
  ├─────────────────┼───────────────────────────────────────────────────────┤
  │ d-014 (61,00,   │ Dentro do período. Depois ainda passa pelo limite de  │
  │ 31/07)          │ 60, então é pago 60,00.                               │
  └─────────────────┴───────────────────────────────────────────────────────┘

  Recomendação

  Intervalo inclusivo, definido por inicio e fim (2.A e 3.A), com recusa
  integral fora dele (4.1). A premissa da pergunta 1 também vale.

  Recomendo 3.A porque o intervalo explícito é mais preciso que um mês inferido.
  Se os campos divergirem, recomendo tratar isso como entrada inválida (A15) em
  vez de escolher um deles em silêncio.

  A8: arredondamento

  Dados do exemplo

  - d-011: valor 33,333, com três casas decimais. Os limites e demais valores
    têm no máximo duas.
  - Com a A2 (consumo sequencial), a proporcional foi descartada, então os
    centavos quebrados só vêm de valores da entrada com mais de duas casas.

  Perguntas

  1. Quando arredondar?
  - A: logo na entrada, cada valor vai a 2 casas. d-011 vira 33,33. Todo o resto
    trabalha em centavos.
  - B: calcula com precisão total e arredonda só o valor aprovado de cada item
    no final.

  2. Qual regra de arredondamento?
  - A: meio para cima (comercial). 10,005 vira 10,01.
  - B: meio para o par. 10,005 vira 10,00.

  Efeito nos exemplos

  - Para d-011 o resultado é o mesmo nas duas opções: 33,33 aprovado.
  - A diferença aparece em valores de fronteira. Um valor de 100,004:
    - Em 1.A vira 100,00 e dispensa a nota.
    - Em 1.B continua maior que 100 e exige nota.

  Recomendação

  1.A e 2.A. Dinheiro vive em centavos. Um valor com 3 casas não é uma quantia
  real, e normalizar na entrada deixa todos os cálculos e comparações em
  centavos, o que é mais fácil de verificar. O arredondamento comercial é o que
  o financeiro espera. A saída deve mostrar o valor lançado original e o valor
  considerado, para dar transparência.

  O que seria afetado

  - Spec: AMB-007 (competência), AMB-008 (arredondamento), as RNs
    correspondentes e os casos de borda.
  - Testes:
    - d-008 recusado.
    - d-014 dentro do período.
    - 01/07 e 31/07 como limites.
    - d-011 com 33,33.
    - Um valor de fronteira como 100,004.

  Decisões que preciso de você

  1. A7: confirma as perguntas 1 a 4: premissa de data, extremos inclusivos,
     inicio/fim como definição e recusa integral?
  2. A8, momento: A ou B?
  3. A8, regra: A ou B?

> Confirmo a A7: usar data como data de lançamento, considerar inicio e fim
  inclusivos, usar o intervalo como definição do período e recusar
  integralmente despesas fora dele.

  Na A8, escolho arredondar na entrada para duas casas e usar arredondamento
  meio para cima.

● A7 e A8 estão registradas. Nenhum arquivo foi alterado.

  Decisões aprovadas

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                              Decisão                               │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ O limite de alimentação e transporte é agregado por categoria e    │
  │     │ por dia.                                                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ O excedente é cortado e o resto é pago. Os itens consomem o limite │
  │     │  na ordem da entrada.                                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ A quantidade de diárias é lida da descrição. Sem quantidade        │
  │     │ identificável, vale 1 diária.                                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A4  │ Duplicata: mesma data, categoria, fornecedor e valor. A primeira é │
  │     │  mantida e as seguintes são recusadas.                             │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A5  │ A nota é exigida quando o valor lançado da despesa é maior que     │
  │     │ 100,00.                                                            │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A6  │ Sem nota quando obrigatória: recusa integral.                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A7  │ data vale como data de lançamento. O intervalo inicio a fim é      │
  │     │ inclusivo e define o período. Fora dele, a recusa é integral.      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A8  │ Os valores são arredondados a 2 casas na entrada, meio para cima.  │
  └─────┴────────────────────────────────────────────────────────────────────┘

  Pendentes: A9 a A15.

  A9: "em viagem" e limites ampliados em 50%

  Texto do RH: "Colaborador em viagem tem limites ampliados em 50%" (item 6).
  Problema: a entrada não tem campo de viagem.

  Limites ampliados

  ┌─────────────┬──────┬───────────┐
  │  Categoria  │ Base │ Em viagem │
  ├─────────────┼──────┼───────────┤
  │ Alimentação │ 60   │ 90        │
  ├─────────────┼──────┼───────────┤
  │ Transporte  │ 80   │ 120       │
  ├─────────────┼──────┼───────────┤
  │ Hospedagem  │ 250  │ 375       │
  └─────────────┴──────┴───────────┘

  Dados do exemplo

  - d-010: hospedagem em 14/07, "2 diarias", no Hotel Copa Sul.
  - d-011: café da manhã em 15/07, no Hotel Copa Sul.
  - d-013: hospedagem em 22/07, "3 noites". Será recusada por falta de nota (A5
    e A6).
  - d-012: sábado 18/07, "plantão". Não tem hospedagem relacionada.
  - d-014: 31/07, 61,00, sem hospedagem perto.

  Pergunta 1: como identificar que o colaborador está em viagem

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │       │ Um dia é de viagem quando há uma despesa de hospedagem que o     │
  │ 1     │ cobre. A cobertura começa na data da despesa e dura N diárias (N │
  │       │  vem da A3).                                                     │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 2     │ Inferir pela descrição, com palavras como "hotel" ou "viagem".   │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ 3     │ Nunca ampliar. A regra é declarada fora de escopo por falta de   │
  │       │ dado.                                                            │
  └───────┴──────────────────────────────────────────────────────────────────┘

  - Opção 1: d-010 cobre 14 e 15/07, então d-011 (15/07) é viagem. d-013
    cobriria 22, 23 e 24/07.
  - Opção 2: o texto livre é frágil e fácil de errar.
  - Opção 3: a FAQ aceita declarar fora de escopo, mas o item 6 do RH ficaria
    sem efeito.

  Efeito nos exemplos (opção 1)

  Nenhum resultado numérico do exemplo oficial muda:

  ┌───────────────┬─────────────┬───────────────────────────────────────────┐
  │     Item      │   Limite    │                 Resultado                 │
  │               │  aplicado   │                                           │
  ├───────────────┼─────────────┼───────────────────────────────────────────┤
  │ d-011 (15/07, │ 90          │ Pago integralmente; já estaria abaixo de  │
  │  33,33)       │             │ 60.                                       │
  ├───────────────┼─────────────┼───────────────────────────────────────────┤
  │ d-012 (18/07, │ 60          │ Pago integralmente; não é dia de viagem.  │
  │  47,20)       │             │                                           │
  ├───────────────┼─────────────┼───────────────────────────────────────────┤
  │ d-014 (31/07, │ 60          │ Cortado para 60,00. Se o mês inteiro      │
  │  61,00)       │             │ fosse viagem, seria pago por inteiro.     │
  └───────────────┴─────────────┴───────────────────────────────────────────┘

  Esta decisão importa mais para os casos ocultos do instrutor do que para o
  exemplo oficial.

  Pergunta 2: a ampliação vale para hospedagem?

  Com a opção 1, todo dia com hospedagem é, por construção, um dia de viagem. Se
  a ampliação valer para hospedagem, o limite de 250 nunca seria aplicado: ele
  viraria sempre 375. Isso é circular.

  - A: ampliar só alimentação e transporte.
  - B: ampliar os três.

  Pergunta 3: uma hospedagem recusada conta como viagem?

  - A: conta. A viagem é um fato sobre o colaborador, independente de a despesa
    ser reembolsável.
  - B: só conta se a hospedagem for aceita.

  Em d-013, a opção A faria 22 a 24/07 serem dias de viagem, mesmo com a
  hospedagem recusada.

  Recomendação

  - Pergunta 1: opção 1. Usa a única evidência de viagem na entrada, e a A3 já
    extrai o número de diárias.
  - Pergunta 2: opção A, para evitar o limite de hospedagem que nunca se aplica.
  - Pergunta 3: opção A, pelo motivo acima.

  Pontos a declarar na spec:
  - A cobertura conta N dias a partir da data da despesa. Isso pode deixar de
    fora o dia de saída do hotel.
  - Esta é uma regra de inferência, e o RH não a escreveu.

  O que seria afetado

  - Spec: AMB-009, a RN da ampliação de limite e a seção 8.
  - Tasks: uma para calcular os dias de viagem e uma para aplicar o fator.
  - Testes:
    - d-011 no dia de viagem.
    - d-014 no limite base.
    - Alimentação de 80 em dia de viagem, que paga 80,00.
    - O mesmo valor fora do dia de viagem, que paga 60,00.

  Decisões que preciso de você

  1. Pergunta 1: opção 1, 2 ou 3?
  2. Pergunta 2: A ou B?
  3. Pergunta 3: A ou B?

> Confirmo a opção 1 na pergunta 1, a opção A na pergunta 2 e a opção A na
  pergunta 3.

● A9 está registrada. Nenhum arquivo foi alterado.

  Decisões aprovadas

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                              Decisão                               │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ O limite de alimentação e transporte é agregado por categoria e    │
  │     │ por dia.                                                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ O excedente é cortado e o resto é pago. Os itens consomem o limite │
  │     │  na ordem da entrada.                                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ A quantidade de diárias é lida da descrição. Sem quantidade        │
  │     │ identificável, vale 1 diária.                                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A4  │ Duplicata: mesma data, categoria, fornecedor e valor. A primeira é │
  │     │  mantida e as seguintes são recusadas.                             │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A5  │ A nota é exigida quando o valor lançado da despesa é maior que     │
  │     │ 100,00.                                                            │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A6  │ Sem nota quando obrigatória: recusa integral.                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A7  │ data vale como data de lançamento. O intervalo inicio a fim é      │
  │     │ inclusivo. Fora dele, a recusa é integral.                         │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A8  │ Os valores são arredondados a 2 casas na entrada, meio para cima.  │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │     │ Em viagem: dias cobertos por hospedagem (N diárias a partir da     │
  │ A9  │ data), mesmo que a hospedagem seja recusada. A ampliação de 50%    │
  │     │ vale só para alimentação e transporte.                             │
  └─────┴────────────────────────────────────────────────────────────────────┘

  Pendentes: A10 a A15.

  A10, A11 e A12: as três últimas regras de política

  A10: categoria fora da política e maiúsculas

  Texto do RH: "Categorias fora da política não são reembolsáveis" (item 9).

  Dados:
  - d-005: coworking, 89,00, com nota. A categoria não está na política.
  - d-014: ALIMENTACAO, em maiúsculas, 61,00, em 31/07.

  Pergunta: como comparar o nome da categoria?

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Ignora maiúsculas/minúsculas e espaços nas pontas. Não adivinha  │
  │       │ sinônimos.                                                       │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Comparação exata.                                                │
  └───────┴──────────────────────────────────────────────────────────────────┘

  ┌───────┬───────────────────────────────────┬─────────────────────────────┐
  │ Item  │              Opção A              │           Opção B           │
  ├───────┼───────────────────────────────────┼─────────────────────────────┤
  │ d-014 │ Vira alimentação, é cortado ao    │ Categoria desconhecida,     │
  │       │ limite e pago 60,00.              │ recusado, 0,00.             │
  ├───────┼───────────────────────────────────┼─────────────────────────────┤
  │ d-005 │ Recusado ("categoria fora da      │ Idem.                       │
  │       │ política").                       │                             │
  └───────┴───────────────────────────────────┴─────────────────────────────┘

  A recusa de d-005 já está dita pelo item 9, então não é decisão sua. Só
  confirmo que ela fica na spec, com motivo.

  Recomendo A. Maiúsculas vs. minúsculas é diferença de formatação, não de
  categoria. Sinônimos como "transporte" para "transporte_urbano" seriam
  requisito inventado.

  A11: estorno (valor negativo)

  Dado: d-009 é transporte_urbano, 11/07, −45,00, "Estorno de corrida
  cancelada". Não há corrida original ligada a ele, e nenhum outro item de
  transporte foi lançado nesse dia.

  Pergunta: o que fazer com um valor negativo?

  ┌───────┬─────────────────────────────────────────┬───────────────────────┐
  │ Opção │               Tratamento                │    Efeito em d-009    │
  ├───────┼─────────────────────────────────────────┼───────────────────────┤
  │ A     │ Ignorar: não é despesa, vale 0,00 e não │ O total não muda.     │
  │       │  reduz nada.                            │                       │
  ├───────┼─────────────────────────────────────────┼───────────────────────┤
  │ B     │ Abater do total final a reembolsar.     │ O total final cai     │
  │       │                                         │ 45,00.                │
  ├───────┼─────────────────────────────────────────┼───────────────────────┤
  │ C     │ Abater do total do dia e da categoria,  │ O dia de 11/07 fica   │
  │       │ antes do limite.                        │ negativo.             │
  └───────┴─────────────────────────────────────────┴───────────────────────┘

  - A: simples. O risco é que, se a corrida original foi reembolsada, a empresa
    não recupera o valor. Ficaria declarado como fora de escopo: conciliar
    estorno com a despesa original.
  - B: é mais fiel financeiramente, mas o estorno não tem vínculo com nenhuma
    despesa, e o total pode ficar negativo.
  - C: complica o limite diário sem apoio no texto do RH.

  Recomendo A, declarando a conciliação como fora de escopo e como ponto em
  aberto.

  A12: sábado e "plantão"

  Dado: d-012 é alimentação em 18/07/2026, que é um sábado, com a descrição
  "Almoco de sabado - plantao". Vale 47,20 e tem nota.
  O que o RH diz: nada sobre fim de semana ou plantão.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Dia da semana e descrição não influenciam. É tratado como        │
  │       │ qualquer outro dia.                                              │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Fim de semana não é reembolsável.                                │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Recomendo A. B inventaria um requisito. Em A, d-012 é pago por inteiro
  (47,20), e a spec declara explicitamente que o sistema não olha dia da semana
  nem descrição de plantão. A FAQ pede isso: o caso existe nos dados, então a
  spec precisa tratá-lo, nem que seja como fora de escopo.

  Decisões que preciso de você

  1. A10: A ou B? Confirma a recusa de d-005?
  2. A11: A, B ou C?
  3. A12: A ou B?

  Depois disso restam só as decisões de desenho: A13 (ordem das regras), A14
  (formato da saída) e A15 (entrada inválida).

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\docs\sessions\2026-12-06-183241-ola.txt in the
  IDE. This may or may not be related to the current task.</ide_opened_file>

> Vamos continuar de onde paramos. As decisões A1 a A9 já estão aprovadas.

  Quero fechar agora A10, A11 e A12. Relembre rapidamente as opções que você
  apresentou, mantenha suas recomendações e espere minhas escolhas. Ainda não
  altere os arquivos.

● Resumo de A10, A11 e A12

  Nenhum arquivo foi alterado. Mantenho as recomendações que apresentei.

  ┌──────────────────┬──────────────────────────────────────────┬───────────┐
  │     Decisão      │                  Opções                  │ Recomendo │
  ├──────────────────┼──────────────────────────────────────────┼───────────┤
  │ A10 — categoria  │ A: ignora maiúsculas/minúsculas e        │           │
  │ fora da política │ espaços nas pontas, sem adivinhar        │ A         │
  │  e maiúsculas    │ sinônimos. B: comparação exata.          │           │
  ├──────────────────┼──────────────────────────────────────────┼───────────┤
  │                  │ A: ignora, vale 0,00 e não reduz nada.   │           │
  │ A11 — estorno    │ B: abate do total final. C: abate do     │ A         │
  │ (d-009, −45,00)  │ total do dia e da categoria, antes do    │           │
  │                  │ limite.                                  │           │
  ├──────────────────┼──────────────────────────────────────────┼───────────┤
  │ A12 — sábado e   │ A: dia da semana e descrição não         │           │
  │ "plantão"        │ influenciam. B: fim de semana não é      │ A         │
  │ (d-012)          │ reembolsável.                            │           │
  └──────────────────┴──────────────────────────────────────────┴───────────┘

  Efeito nos itens do exemplo

  - A10:
    - Com A, d-014 (ALIMENTACAO, 61,00) é aceito e cortado para 60,00. Com B
      seria recusado (0,00).
    - d-005 (coworking, 89,00) é recusado nas duas opções, porque o item 9 do RH
      já diz isso. Fica na spec, com o motivo "categoria fora da política".
  - A11: com A, d-009 vale 0,00 e o total não muda. Com B o total final cai
    45,00. Com C o dia 11/07 fica negativo.
  - A12: com A, d-012 (47,20) é pago por inteiro. Com B seria recusado.

  Pontos a declarar na spec

  - A11: fica fora de escopo a conciliação do estorno com a despesa original.
  - A12: o sistema não olha dia da semana nem descrição de plantão.

  Suas escolhas

  1. A10: A ou B? Confirma a recusa de d-005?
  2. A11: A, B ou C?
  3. A12: A ou B?

  Depois dessas três, restam A13 (ordem das regras), A14 (formato da saída) e
  A15 (entrada inválida).

> Confirmo A10-A, A11-A e A12-A. A categoria desconhecida continua recusada; o
  estorno sem vínculo é ignorado; sábado e descrição de plantão não mudam o
  cálculo.

● A10, A11 e A12 estão registradas. Nenhum arquivo foi alterado. A1 a A12 estão
  aprovadas. Restam A13, A14 e A15.

  A13: ordem de aplicação das regras

  Esta é a decisão que o template chama de "separa spec boa de spec média".
  Quando duas regras incidem sobre a mesma despesa, a ordem muda o resultado.

  Ordem proposta

  Ela decorre das suas decisões anteriores:

  1. Normalização: valores a 2 casas (A8) e categoria sem diferenciar maiúsculas
     (A10).
  2. Estorno: valor negativo é ignorado (A11).
  3. Categoria fora da política: recusa (A10).
  4. Período: fora do intervalo é recusada (A7).
  5. Nota fiscal: obrigatória acima de 100,00 (A5 e A6).
  6. Duplicata: a primeira ocorrência é mantida e as seguintes são recusadas
     (A4).
  7. Limite: viagem (A9), diárias (A3) e consumo na ordem da entrada (A1 e A2).
  8. Total: soma dos valores aprovados.

  Despesa recusada em qualquer etapa não consome o limite do dia.

  Duas perguntas

  Pergunta 1: a duplicata vem antes ou depois da nota fiscal?

  A diferença aparece quando duas despesas idênticas diferem só na nota. A
  primeira não tem nota e vale mais de 100. A segunda tem nota.

  ┌───────────────────────┬─────────────────────────────────────────────────┐
  │         Ordem         │                    Resultado                    │
  ├───────────────────────┼─────────────────────────────────────────────────┤
  │ X: duplicata antes da │ A primeira é a "mantida" e depois é recusada    │
  │  nota                 │ por falta de nota. A segunda é recusada como    │
  │                       │ duplicata. Nada é pago.                         │
  ├───────────────────────┼─────────────────────────────────────────────────┤
  │ Y (proposta acima):   │ A primeira é recusada por falta de nota. A      │
  │ nota antes da         │ segunda não é duplicata de nenhuma despesa      │
  │ duplicata             │ elegível e é paga.                              │
  └───────────────────────┴─────────────────────────────────────────────────┘

  O exemplo oficial não distingue X de Y, porque d-006 e d-007 têm nota. A
  diferença só aparece nos casos ocultos.

  Recomendo Y. Recusar a cópia que tem nota só porque a primeira não tinha seria
  duro e o RH não escreveu isso. O custo é que Y refina a A4: a duplicata passa
  a ser avaliada entre despesas que já passaram nas regras anteriores. A
  "primeira ocorrência mantida" vira "primeira ocorrência elegível". Preciso da
  sua confirmação, porque isso ajusta o que você aprovou.

  Pergunta 2: quando uma despesa falha em mais de uma regra, qual motivo
  aparece?

  ┌───────┬────────────────────────────────────────────────────┐
  │ Opção │                     Resultado                      │
  ├───────┼────────────────────────────────────────────────────┤
  │ A     │ Um só motivo: o da primeira regra, na ordem acima. │
  ├───────┼────────────────────────────────────────────────────┤
  │ B     │ A lista de todos os motivos.                       │
  └───────┴────────────────────────────────────────────────────┘

  Recomendo A. É determinístico e simples de verificar. No exemplo oficial
  nenhum item falha em duas regras.

  Premissa a registrar

  A cobertura de viagem (A9) é calculada a partir de qualquer hospedagem com
  categoria reconhecida, mesmo que a despesa seja recusada. Isso não depende da
  ordem acima.

  Prévia do exemplo oficial

  Estes são os valores esperados que sairiam de todas as decisões até aqui. Eles
  vêm das suas decisões e não do comportamento de código. Ainda dependem de
  A13, A14 e A15.

  ┌───────┬───────────┬───────────────────────────────────────────────┐
  │ Item  │ Resultado │                    Motivo                     │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-001 │ 60,00     │ Cortado ao limite (72,50 → 60,00).            │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-002 │ 0,00      │ Limite do dia já consumido por d-001.         │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-003 │ 80,00     │ Cortado ao limite. 100,00 não exige nota.     │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-004 │ 0,00      │ Sem nota (100,01 > 100,00).                   │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-005 │ 0,00      │ Categoria fora da política.                   │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-006 │ 54,90     │ Integral.                                     │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-007 │ 0,00      │ Duplicata de d-006.                           │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-008 │ 0,00      │ Fora do período.                              │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-009 │ 0,00      │ Estorno ignorado.                             │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-010 │ 480,00    │ Dentro do teto de 500 (2 diárias × 250).      │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-011 │ 33,33     │ 33,333 arredondado. Dia de viagem, limite 90. │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-012 │ 47,20     │ Integral.                                     │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-013 │ 0,00      │ Sem nota (690,00 > 100,00).                   │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ d-014 │ 60,00     │ Cortado ao limite (61,00 → 60,00).            │
  ├───────┼───────────┼───────────────────────────────────────────────┤
  │ Total │ 815,43    │                                               │
  └───────┴───────────┴───────────────────────────────────────────────┘

  Decisões que preciso de você

  1. Pergunta 1: X ou Y? Y refina a A4.
  2. Pergunta 2: A ou B?
  3. Confirma a ordem das etapas 1 a 8?

> Confirmo Y na primeira pergunta, A na segunda e a ordem das etapas 1 a 8.
  Atualize o entendimento da A4 para considerar duplicatas entre despesas que
  chegaram elegíveis a essa etapa.

● A13 está registrada, com o refinamento da A4. Nenhum arquivo foi alterado.

  A4 atualizada

  A duplicata é avaliada só entre despesas que chegaram elegíveis a essa etapa,
  ou seja, as que passaram por categoria, período e nota fiscal. A primeira
  ocorrência elegível é mantida e as seguintes são recusadas como duplicatas.

  Isso refina o que você aprovou antes. Vai entrar no DECISIONS.md como mudança
  de entendimento, com a data e o motivo.

  A1 a A13 estão aprovadas. Restam A14 e A15.

  A14: formato da saída

  O desafio diz que o formato de saída é meu e deve ser documentado na spec.
  Proponho o desenho abaixo. A spec descreve o significado dos campos, sem nada
  de tecnologia.

  Estrutura proposta

  Resumo do resultado
  - Identificação: colaborador e competência, repetidos da entrada.
  - total_reembolsavel: soma dos valores aprovados, com 2 casas.

  Uma entrada por despesa, na mesma ordem da entrada
  - id e categoria (já normalizada).
  - valor_lancado: o valor original. valor_considerado: o valor depois do
    arredondamento (A8).
  - valor_aprovado.
  - status, com quatro valores: aprovado, aprovado_parcial (cortado pelo
    limite), recusado e ignorado (estorno).
  - motivo: um código estável, uma mensagem legível e a regra da spec que o
    originou.
  - detalhes quando fizerem sentido: o limite aplicado, se o dia é de viagem e
    as diárias consideradas (A3).

  Exemplo

  Para d-001 e d-002, que usam o limite do dia na ordem da entrada:

  { "id": "d-001", "valor_lancado": 72.50, "valor_aprovado": 60.00,
    "status": "aprovado_parcial",
    "motivo": { "codigo": "LIMITE_DIARIO", "mensagem": "Excedente de 12,50
  cortado ao limite diário de 60,00" } }
  { "id": "d-002", "valor_lancado": 38.00, "valor_aprovado": 0.00,
    "status": "recusado",
    "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "mensagem": "Limite diário
  de alimentação já consumido" } }

  Pergunta

  Quer também um resumo por dia e categoria?

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                           O que inclui                           │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Só as despesas e o total. Cada item mostra o limite aplicado e o │
  │       │  motivo.                                                         │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ A, mais uma lista por dia e categoria com limite, total elegível │
  │       │  e total aprovado.                                               │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Recomendo A. A justificativa de cada despesa já mostra o limite do dia. B
  duplica informação e aumenta o que a spec precisa descrever e testar.

  Confirma o desenho acima? Em particular os quatro status e o motivo com
  código, mensagem e regra.

  A15: entrada inválida

  O exemplo oficial não tem erros de formato, mas a CLI precisa decidir o que
  fazer com eles. Esta decisão também fecha o ponto que ficou aberto na A7: o
  que fazer quando competencia diverge de inicio/fim.

  Casos

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Tipo     │                         Exemplos                          │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │             │ Arquivo ilegível ou JSON malformado. Falta periodo.       │
  │ Estrutural  │ inicio depois de fim. competencia que não bate com        │
  │             │ inicio/fim.                                               │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ De item     │ Falta valor, data ou categoria. O valor não é número. A   │
  │             │ data é inválida.                                          │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ Campo       │ tem_nota_fiscal ausente.                                  │
  │ opcional    │                                                           │
  └─────────────┴───────────────────────────────────────────────────────────┘

  Opções

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                            Tratamento                            │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Qualquer erro aborta tudo, sem resultado e com mensagem clara.   │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Erro estrutural aborta. Erro de item recusa só aquele item, com  │
  │       │ o motivo dado_invalido, e os demais seguem.                      │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ C     │ Declarar fora de escopo: a entrada se presume válida.            │
  └───────┴──────────────────────────────────────────────────────────────────┘

  - A: é a mais simples e a mais segura, mas um único item ruim derruba o
    cálculo inteiro.
  - B: é a mais útil para o financeiro e se encaixa no desenho de status. Fica
    uma etapa de validação antes da normalização, que seria a "etapa 0" da ordem
    aprovada em A13.
  - C: é a mais barata, mas deixa a CLI sem comportamento definido quando algo
    falha.

  Pergunta 2

  Se tem_nota_fiscal estiver ausente, deve valer false (sem nota)? Recomendo que
  sim, por ser o tratamento conservador. A alternativa é tratar como dado
  inválido do item.

  Recomendação

  B, com tem_nota_fiscal ausente valendo false e competencia divergente tratada
  como erro estrutural. Esta última é a recomendação que eu já tinha feito na A7
  e que fecha o ponto aberto lá.

  Se aprovar, a ordem de A13 passa a ter a etapa 0 de validação antes da
  normalização.

  Suas escolhas

  1. A14: o desenho está bom? A ou B para o resumo diário?
  2. A15, tratamento: A, B ou C?
  3. A15, nota ausente: false ou dado inválido?

  Quando A14 e A15 estiverem fechadas, esta é uma boa hora para você rodar o
  /export e salvar a sessão como docs/sessions/03-decisoes-politica.md. Depois
  eu consolido o resumo das decisões e proponho o texto da spec e do
  DECISIONS.md.

> Confirmo o desenho da A14 com a opção A para o resumo. Confirmo a opção B na
  A15, com tem_nota_fiscal ausente valendo false e divergência de competência
  tratada como erro estrutural.

● A14 e A15 estão registradas. Nenhum arquivo foi alterado. A rodada de decisões
  da política está concluída: A1 a A15 estão aprovadas.

  Resumo das decisões

  ┌─────┬────────────────────────────────────────────────────────────────────┐
  │ ID  │                          Decisão aprovada                          │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A1  │ Limite de alimentação e transporte agregado por categoria e por    │
  │     │ dia.                                                               │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A2  │ O excedente é cortado e o resto é pago. Os itens consomem o limite │
  │     │  na ordem da entrada.                                              │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A3  │ Hospedagem: o teto é N × 250. N é lido da descrição ("diária(s)"   │
  │     │ ou "noite(s)"). Sem número, N = 1.                                 │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A4  │ Duplicata: mesma data, categoria, fornecedor e valor. A primeira   │
  │     │ ocorrência elegível é mantida e as seguintes são recusadas.        │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A5  │ Nota exigida quando o valor lançado da despesa é maior que 100,00. │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A6  │ Sem nota quando obrigatória: recusa integral.                      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A7  │ data vale como data de lançamento. O intervalo inicio–fim é        │
  │     │ inclusivo e define o período. Fora dele, a recusa é integral.      │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A8  │ Valores arredondados a 2 casas na entrada, meio para cima.         │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │     │ Viagem: dias cobertos por hospedagem (N diárias a partir da data), │
  │ A9  │  mesmo que a hospedagem seja recusada. Ampliação de 50% só para    │
  │     │ alimentação e transporte.                                          │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A10 │ Categoria sem diferenciar maiúsculas e sem sinônimos. Categoria    │
  │     │ desconhecida é recusada, como coworking.                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A11 │ Estorno (valor negativo) é ignorado: vale 0,00 e não reduz nada.   │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A12 │ Dia da semana e a descrição de plantão não influenciam o cálculo.  │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │     │ Ordem: estorno → categoria → período → nota fiscal → duplicata →   │
  │ A13 │ limite → total. Um só motivo por item, o da primeira regra que     │
  │     │ recusa. Recusados não consomem o limite.                           │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │ A14 │ Saída com resumo, total, uma entrada por despesa, quatro status e  │
  │     │ motivo com código, mensagem e regra. Sem resumo diário.            │
  ├─────┼────────────────────────────────────────────────────────────────────┤
  │     │ Erro estrutural aborta. Erro de item recusa só o item, com         │
  │ A15 │ dado_invalido. tem_nota_fiscal ausente vale false. competencia     │
  │     │ divergente é erro estrutural. Etapa 0 de validação antes da        │
  │     │ normalização.                                                      │
  └─────┴────────────────────────────────────────────────────────────────────┘

  O que vai para "fica em aberto" na spec

  - A conciliação de estorno com a despesa original está fora de escopo (A11).
  - A leitura das diárias depende de texto livre (A3).
  - O dia de saída do hotel não entra na cobertura de viagem (A9).
  - Dois gastos reais idênticos podem ser tratados como duplicata (A4).

  Propostas para o registro

  - Spec: AMB-001 a AMB-015, as RNs correspondentes, os casos de borda e a
    prévia do exemplo oficial (total 815,43).
  - DECISIONS.md: proponho uma entrada para a rodada inicial de decisões e outra
    separada para o refinamento da A4. A rodada de decisões foi feita antes de
    a spec existir, e quero preservar o histórico como aconteceu, sem
    reescrevê-lo.

  Hoje as decisões só existem nesta conversa. A regra do desafio diz que isso é
  bug de spec, então o próximo passo é registrá-las antes de qualquer código.

  Próximos passos

  1. Você: rode o /export e salve esta sessão como
     docs/sessions/03-decisoes-politica.md. Nunca reconstruo uma sessão perdida.
  2. Você: confirme este resumo ou aponte correções.
  3. Eu: proponho o texto da spec.md e do DECISIONS.md para sua revisão, sem
     gravar nada.

  Aguardo sua confirmação.

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\docs\sessions\04-decisoes-finais.md in the IDE.
  This may or may not be related to the current task.</ide_opened_file>

> salvei em docs/sessions/04-decisoes-finais.md

  Ran 1 shell command (ctrl+o to expand)

● O export 04-decisoes-finais.md está salvo e inclui toda a conversa até o meu
  último resumo. Não alterei nada.

  O que encontrei em docs/sessions/

  ┌───────────────────────────┬──────────────────────────────────────────────┐
  │          Arquivo          │                  Observação                  │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ 02-fase0-investigacao.md  │ Existe, sem commit.                          │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ 03-decisoes-politica.md   │ Existe, sem commit. Foi exportado às 18:32,  │
  │                           │ antes das decisões A10 a A15.                │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ 04-decisoes-finais.md     │ Existe, sem commit. Foi exportado às 18:47 e │
  │                           │  é o mais completo (156 KB).                 │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ 2026-12-06-165926-ola.txt │ Já está commitado.                           │
  └───────────────────────────┴──────────────────────────────────────────────┘

  Os três exports novos continuam sem commit. 04 contém tudo o que está em 03,
  então há sobreposição. As sessões não se excluem, mas 03 e 04 repetem parte da
  conversa. Isso não é problema, só vale registrar no relatório que os exports
  acumulam o histórico.

  Não existe 01-…md. Se a numeração sequencial importar para você, o .txt de
  teste ocupa esse lugar. Não vou renomear nada sem você pedir.

  Esses exports e este resumo precisam entrar em um commit antes do código. Como
  pelas regras todo commit referencia uma task, proponho um commit documental,
  por exemplo docs(spec): registra sessões 02 a 04 da fase de decisões, quando
  formos commitar a spec. Você decide.

  Pendente

  Você ainda não confirmou o resumo das 15 decisões. Antes de eu propor o texto
  da spec.md e do DECISIONS.md, preciso de uma destas respostas:

  1. Confirmo o resumo como está.
  2. Tenho correções (diga qual ID).

> Mostre agora o resumo completo das decisões A1 a A15, incluindo as
  justificativas e qualquer impacto na ordem das regras. Não altere arquivos
  ainda.

● Nenhum arquivo foi alterado. A1 a A15 estão aprovadas.

  Decisões A1 a A15

  ID: A1
  Tema: Unidade do limite diário
  Decisão: O limite de alimentação e transporte vale para a soma da categoria
    no mesmo dia.
  Justificativa: O RH escreveu "por dia", e a soma impede burlar o teto
    dividindo o gasto em várias notas.
  Onde entra na ordem: Etapa 7
  ────────────────────────────────────────
  ID: A2
  Tema: Distribuição do corte
  Decisão: O excedente é cortado e o resto é pago. Os itens do dia consomem o
    limite na ordem em que aparecem na entrada.
  Justificativa: Verificável item a item, como no processo manual do
    financeiro. O item 4 do RH diz "parcialmente".
  Onde entra na ordem: Etapa 7
  ────────────────────────────────────────
  ID: A3
  Tema: Diárias de hospedagem
  Decisão: O teto é N × 250. N é lido da descrição ("diária(s)" ou
    "noite(s)"). Sem número, N = 1.
  Justificativa: A quantidade está na descrição, e ignorá-la contradiria o
    exemplo. A reserva de 1 diária segue a política literal.
  Onde entra na ordem: Etapa 7
  ────────────────────────────────────────
  ID: A4
  Tema: Duplicata
  Decisão: Mesma data, categoria, fornecedor e valor, sem olhar a descrição. A
    primeira ocorrência elegível é mantida. As seguintes são recusadas.
  Justificativa: "Tratar" costuma significar pagar uma vez. A descrição é
    texto livre. Recusar a cópia com nota só porque a primeira não tinha seria
    duro.
  Onde entra na ordem: Etapa 6
  ────────────────────────────────────────
  ID: A5
  Tema: Fronteira da nota
  Decisão: A nota é exigida quando o valor da despesa é maior que 100,00.
    Compara-se o valor lançado da despesa individual, já arredondado (A8).
  Justificativa: "Acima de" é literal. O documento fiscal é por despesa.
  Onde entra na ordem: Etapa 5
  ────────────────────────────────────────
  ID: A6
  Tema: Sem nota
  Decisão: Quando a nota é obrigatória e está ausente, a despesa é recusada
    integralmente.
  Justificativa: "Obrigatória" é condição para reembolsar. Pagar até R$ 100
    inventaria um valor que o RH não escreveu.
  Onde entra na ordem: Etapa 5
  ────────────────────────────────────────
  ID: A7
  Tema: Período
  Decisão: data vale como data de lançamento. O intervalo inicio–fim é
    inclusivo e define o período. Fora dele, a recusa é integral.
  Justificativa: É o único campo disponível. O intervalo explícito é mais
    preciso que um mês inferido.
  Onde entra na ordem: Etapa 4
  ────────────────────────────────────────
  ID: A8
  Tema: Arredondamento
  Decisão: Os valores são arredondados a 2 casas na entrada, meio para cima.
  Justificativa: Dinheiro vive em centavos. Normalizar na entrada deixa todos
    os cálculos em centavos. É o arredondamento comercial.
  Onde entra na ordem: Etapa 1
  ────────────────────────────────────────
  ID: A9
  Tema: Viagem
  Decisão: Dias cobertos por hospedagem: N diárias a partir da data da
    despesa. A ampliação de 50% vale só para alimentação e transporte. Uma
    hospedagem recusada também conta como viagem.
  Justificativa: A hospedagem é a única evidência de viagem na entrada.
    Ampliar a própria hospedagem seria circular. A viagem é um fato sobre o
    colaborador.
  Onde entra na ordem: Etapa 7
  ────────────────────────────────────────
  ID: A10
  Tema: Categoria
  Decisão: Compara-se sem diferenciar maiúsculas e sem adivinhar sinônimos.
    Categoria desconhecida é recusada (coworking, por exemplo).
  Justificativa: Maiúsculas são formato, não categoria. Sinônimos seriam
    requisito inventado. O item 9 do RH é explícito.
  Onde entra na ordem: Etapas 1 e 3
  ────────────────────────────────────────
  ID: A11
  Tema: Estorno
  Decisão: O valor negativo é ignorado: vale 0,00 e não reduz nada.
  Justificativa: Não é despesa, e não tem vínculo com nenhuma despesa
    original. Abater criaria totais negativos sem apoio do RH.
  Onde entra na ordem: Etapa 2
  ────────────────────────────────────────
  ID: A12
  Tema: Sábado e "plantão"
  Decisão: Dia da semana e descrição de plantão não influenciam o cálculo.
  Justificativa: O RH não escreveu nada sobre isso, e recusar fim de semana
    inventaria um requisito.
  Onde entra na ordem: Nenhuma
  ────────────────────────────────────────
  ID: A13
  Tema: Ordem das regras
  Decisão: A ordem é a descrita abaixo. Um só motivo por item: o da primeira
    regra que recusa. Recusados não consomem limite.
  Justificativa: A ordem decorre das decisões anteriores. Um motivo único é
    determinístico e simples de verificar.
  Onde entra na ordem: A própria ordem
  ────────────────────────────────────────
  ID: A14
  Tema: Saída
  Decisão: Resumo e total, mais uma entrada por despesa na ordem da entrada,
    com valor_lancado, valor_considerado, valor_aprovado, status e motivo. Os
    status são aprovado, aprovado_parcial, recusado e ignorado. O motivo tem
    código, mensagem e regra. Não há resumo por dia.
  Justificativa: A justificativa de cada despesa já mostra o limite do dia. Um
    resumo diário só duplicaria informação.
  Onde entra na ordem: Etapa 8
  ────────────────────────────────────────
  ID: A15
  Tema: Entrada inválida
  Decisão: Erro estrutural aborta. Erro de item recusa só o item, com
    dado_invalido. tem_nota_fiscal ausente vale false. competencia divergente
    de inicio/fim é erro estrutural.
  Justificativa: Um item ruim não derruba o cálculo inteiro. Divergência de
    campos não deve ser resolvida em silêncio. Nota ausente é o tratamento
    conservador.
  Onde entra na ordem: Etapa 0

  Ordem final de aplicação das regras

  ┌───────┬───────────────────────────────────────────────────┬─────────────┐
  │ Etapa │                  O que acontece                   │  Decisões   │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 0     │ Validação da entrada. Erro estrutural aborta.     │ A15         │
  │       │ Erro de item recusa o item.                       │             │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 1     │ Normalização: valores a 2 casas e categoria sem   │ A8, A10     │
  │       │ diferenciar maiúsculas.                           │             │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 2     │ Valor negativo vira ignorado.                     │ A11         │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 3     │ Categoria fora da política é recusada.            │ A10         │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 4     │ Fora do período é recusada.                       │ A7          │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 5     │ Valor maior que 100,00 sem nota é recusado.       │ A5, A6      │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 6     │ Duplicata entre as despesas que chegaram          │ A4, A13     │
  │       │ elegíveis até aqui.                               │             │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 7     │ Limite: ampliação de viagem, diárias de           │ A1, A2, A3, │
  │       │ hospedagem, consumo na ordem da entrada.          │  A9         │
  ├───────┼───────────────────────────────────────────────────┼─────────────┤
  │ 8     │ Total reembolsável: soma dos valores aprovados.   │ A14         │
  └───────┴───────────────────────────────────────────────────┴─────────────┘

  Efeitos que cruzam as etapas

  - A15 antes de A11: um valor negativo é uma entrada válida para o item, e
    chega à etapa 2 para ser ignorado.
  - A8 antes de A5: a comparação com 100,00 usa o valor já arredondado.
  - Etapas 3, 4 e 5 antes da 6: a duplicata é avaliada só entre despesas
    elegíveis (refinamento da A4).
  - Etapas 2 a 6 antes da 7: itens recusados ou ignorados não consomem o limite
    do dia.
  - A9 fora da sequência: a cobertura de viagem é calculada a partir das
    hospedagens com dados válidos e categoria reconhecida, mesmo que a despesa
    seja recusada. A etapa 7 só a consome.
  - Motivo único: quando um item falha em mais de uma regra, aparece o motivo da
    regra de menor número.

  Prévia do exemplo oficial

  O total esperado é 815,43. Os valores por item estão na minha mensagem
  anterior sobre a A13.

  O que fica em aberto na spec

  - A conciliação do estorno com a despesa original está fora de escopo (A11).
  - A leitura das diárias depende de texto livre (A3).
  - O dia de saída do hotel não entra na cobertura de viagem (A9).
  - Dois gastos reais idênticos podem ser tratados como duplicata (A4).

  Próximo passo

  Se o resumo estiver correto, eu proponho o texto da spec.md e do DECISIONS.md
  para sua revisão, sem gravar nada. Confirma ou há correções?

> Confirmo o resumo das decisões A1 a A15 como está. Pode propor o conteúdo de
  spec.md e DECISIONS.md para revisão, sem gravar arquivos e sem fazer commit
  ainda.

● Escrito para: quem nunca viu o projeto e precisa conferir o sistema só pela
  spec (avaliador ou desenvolvedor). Você revisa antes de eu gravar qualquer
  coisa.

  Nenhum arquivo foi gravado e não houve commit. Abaixo está o conteúdo
  proposto.

  Lacunas que preenchi e que você não decidiu

  Marquei todas na spec, na seção 10, como provisórias. Revise, porque elas são
  requisitos novos:

  1. Obrigatórios do item: id, data, categoria e valor. fornecedor e descricao
     ausentes valem texto vazio. Os campos do colaborador são só informativos.
  2. "Divergência de competência": o mês de inicio ou de fim é diferente de
     competencia.
  3. Leitura das diárias (A3): vale o primeiro número inteiro maior ou igual a 1
     seguido de "diária(s)" ou "noite(s)", sem diferenciar maiúsculas e
     acentos. Caso contrário, N = 1.
  4. Hospedagem: cada despesa é avaliada isoladamente. Duas hospedagens no mesmo
     dia não se somam.
  5. Duplicata: o fornecedor é comparado sem diferenciar maiúsculas e sem
     espaços nas pontas.
  6. Acentos na categoria: alimentação com acento não é igual a alimentacao.
  7. Casos não definidos: lista de despesas vazia gera total 0,00, e valor zero
     não é tratado de forma especial.
  8. Itens de escopo negativo que acrescentei: não verifica autenticidade de
     nota, processa um colaborador e um período por execução, e não integra com
     sistemas financeiros.

  ---

  spec.md (proposta)

  Spec — Motor de Cálculo de Reembolso

  Versão: 1.0 · Status: proposta para revisão · Última alteração: 2026-12-06

  1. Problema

  Hoje o financeiro confere, numa planilha, cada despesa de cada colaborador
  contra a política de reembolso, item por item. O processo é lento, e a
  política (v3) é ambígua, então analistas diferentes decidem de forma
  diferente.

  2. Objetivo

  Dado o conjunto de despesas de um colaborador num período, o sistema informa
  quanto é reembolsável em cada despesa, o motivo da decisão e o total
  reembolsável. Ele segue a política v3 com as interpretações da seção 6.

  3. Fora de escopo

  - Não concilia estorno com a despesa original (AMB-011).
  - Não considera dia da semana nem o texto da descrição, exceto a quantidade de
    diárias de hospedagem (AMB-012, AMB-003).
  - Não reconhece sinônimos de categoria, nem acentuação diferente. Só ignora
    maiúsculas e espaços nas pontas (AMB-010).
  - Não verifica a autenticidade da nota fiscal. Usa só o indicador de presença.
  - Processa um colaborador e um período por execução.
  - Não paga, não aprova manualmente e não integra com sistemas financeiros.
  - Não altera os limites da política. Os valores são os da v3.

  4. Entrada e saída

  O sistema é acionado por um comando de cálculo que recebe um arquivo de
  entrada e produz um arquivo de resultado.

  Entrada: conforme exemplos/despesas-exemplo.json.

  Campo: colaborador (id, nome, centro_custo)
  Tipo: texto
  Significado: Identificação, só informativa
  Obrigatório: não
  ────────────────────────────────────────
  Campo: periodo.competencia
  Tipo: texto AAAA-MM
  Significado: Mês de competência
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: periodo.inicio, periodo.fim
  Tipo: data
  Significado: Limites do período, inclusivos
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas
  Tipo: lista
  Significado: Despesas do período
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].id
  Tipo: texto
  Significado: Identifica a despesa
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].data
  Tipo: data
  Significado: Data da despesa. Vale como data de lançamento
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].categoria
  Tipo: texto
  Significado: Categoria da despesa
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].descricao
  Tipo: texto
  Significado: Usada só para ler a quantidade de diárias
  Obrigatório: não (ausente = vazio)
  ────────────────────────────────────────
  Campo: despesas[].fornecedor
  Tipo: texto
  Significado: Usado só na detecção de duplicata
  Obrigatório: não (ausente = vazio)
  ────────────────────────────────────────
  Campo: despesas[].valor
  Tipo: número
  Significado: Valor em reais. Negativo é estorno. Aceita mais de 2 casas
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].tem_nota_fiscal
  Tipo: verdadeiro/falso
  Significado: Indica a presença de nota fiscal
  Obrigatório: não (ausente = falso)

  Saída:

  ┌───────────────────────────┬─────────────────────────────────────────────┐
  │           Campo           │                 Significado                 │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ colaborador_id,           │ Repetidos da entrada                        │
  │ competencia               │                                             │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ total_reembolsavel        │ Soma dos valor_aprovado, com 2 casas        │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[]                   │ Uma entrada por despesa, na ordem da        │
  │                           │ entrada                                     │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].id, categoria     │ Identificação e categoria já normalizada    │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].valor_lancado     │ Valor original                              │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].valor_considerado │ Valor após o arredondamento a 2 casas       │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].valor_aprovado    │ Valor reembolsável do item                  │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].status            │ aprovado, aprovado_parcial, recusado ou     │
  │                           │ ignorado                                    │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].motivo            │ codigo, mensagem e regra. Ausente quando o  │
  │                           │ item é aprovado integralmente               │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].detalhes          │ Quando aplicável: limite_aplicado,          │
  │                           │ dia_de_viagem, diarias_consideradas         │
  └───────────────────────────┴─────────────────────────────────────────────┘

  Status: aprovado quando o aprovado é igual ao considerado. aprovado_parcial
  quando 0 < aprovado < considerado. recusado quando o aprovado é 0,00 por uma
  regra de recusa. ignorado para estorno.

  Códigos de motivo: DADO_INVALIDO (RN-001), ESTORNO_IGNORADO (RN-004),
  CATEGORIA_FORA_DA_POLITICA (RN-005), FORA_DO_PERIODO (RN-006), SEM_NOTA_FISCAL
  (RN-007), DUPLICATA (RN-008), LIMITE_DIARIO (RN-010, parcial),
  LIMITE_DIARIO_ESGOTADO (RN-010, recusado) e LIMITE_HOSPEDAGEM (RN-011,
  parcial).

  Erro estrutural: nenhum resultado é produzido, a execução termina indicando
  falha e informa o problema encontrado.

  Exemplo: duas despesas de alimentação no mesmo dia, 03/07, sem outras no dia.

  { "colaborador_id": "c-0417", "competencia": "2026-07", "total_reembolsavel":
  60.00,
    "itens": [
      { "id": "d-001", "categoria": "alimentacao", "valor_lancado": 72.50,
  "valor_considerado": 72.50,
        "valor_aprovado": 60.00, "status": "aprovado_parcial",
        "motivo": { "codigo": "LIMITE_DIARIO", "regra": "RN-010",
                    "mensagem": "Excedente de 12,50 cortado ao limite diário de
  60,00" },
        "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
      { "id": "d-002", "categoria": "alimentacao", "valor_lancado": 38.00,
  "valor_considerado": 38.00,
        "valor_aprovado": 0.00, "status": "recusado",
        "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "regra": "RN-010",
                    "mensagem": "Limite diário de alimentação já consumido" } }
  ] }

  5. Regras de negócio

  RN-001 — Validação da entrada. (AMB-015)
  - Regra: são erros estruturais: arquivo ilegível ou malformado, periodo ou
    despesas ausentes ou inválidos, inicio posterior a fim, e competencia
    divergente (o mês de inicio ou de fim difere dela). Eles abortam tudo. Se
    uma despesa não tiver id, data, categoria ou valor, ou se valor não for
    número ou data for inválida, ela é recusada com DADO_INVALIDO e as demais
    seguem.
  - Aceite: um item sem valor é recusado e os outros são calculados. competencia
    "2026-08" com período de julho aborta.

  RN-002 — Arredondamento na entrada. (AMB-008)
  - Regra: valor_considerado é o valor lançado arredondado a 2 casas, meio para
    cima. Todas as regras usam o valor considerado.
  - Aceite: 33,333 → 33,33 (d-011). 10,005 → 10,01. 100,004 → 100,00.

  RN-003 — Normalização de categoria. (AMB-010)
  - Regra: a categoria é comparada ignorando maiúsculas e espaços nas pontas. As
    categorias reconhecidas são alimentacao, transporte_urbano e hospedagem.
  - Aceite: ALIMENTACAO (d-014) é tratada como alimentacao.

  RN-004 — Estorno. (AMB-011)
  - Regra: valor considerado negativo → ignorado, aprovado 0,00,
    ESTORNO_IGNORADO. Não afeta limites nem total.
  - Aceite: d-009 vale 0,00 e o total não muda.

  RN-005 — Categoria fora da política. (Política 9; AMB-010)
  - Regra: categoria não reconhecida → recusado, CATEGORIA_FORA_DA_POLITICA.
  - Aceite: d-005 (coworking, 89,00) é recusado.

  RN-006 — Período de competência. (Política 7; AMB-007)
  - Regra: a despesa só segue se inicio ≤ data ≤ fim, com extremos inclusivos.
    Caso contrário, recusado, FORA_DO_PERIODO.
  - Aceite: d-008 (15/04) é recusado. d-014 (31/07) é aceito. Uma despesa em
    01/07 é aceita.

  RN-007 — Nota fiscal. (Política 5; AMB-005, AMB-006)
  - Regra: se o valor considerado for maior que 100,00 e não houver nota
    (ausente = falso), a despesa é recusada integralmente, SEM_NOTA_FISCAL.
  - Aceite: d-003 (100,00) segue sem nota. d-004 (100,01) e d-013 (690,00) são
    recusados. 100,01 com nota segue.

  RN-008 — Duplicatas. (Política 8; AMB-004)
  - Regra: são duplicatas as despesas de mesma data, mesma categoria, mesmo
    fornecedor (ignorando maiúsculas e espaços nas pontas) e mesmo valor
    considerado. A descrição e o id não contam. A comparação é feita só entre
    despesas elegíveis (que passaram nas RN-003 a RN-007). A primeira, na ordem
    da entrada, é mantida. As seguintes são recusadas, DUPLICATA, com a mensagem
    citando o id mantido.
  - Aceite: d-007 é recusado como duplicata de d-006. Com três cópias idênticas,
    as duas últimas são recusadas. Se a primeira cópia (acima de 100,00) não
    tem nota e a segunda tem, a primeira é recusada por falta de nota e a
    segunda é paga.

  RN-009 — Dias de viagem. (Política 6; AMB-009)
  - Regra: um dia é de viagem quando uma despesa de hospedagem o cobre. A
    cobertura vai da data da despesa por N dias consecutivos, contando a própria
    data. N vem da RN-011. A hospedagem conta mesmo se for recusada, exceto
    quando for DADO_INVALIDO.
  - Aceite: d-010 cobre 14 e 15/07. Em 16/07, o dia de saída, vale o limite
    base. d-013 cobre 22 a 24/07 mesmo recusada.

  RN-010 — Limite diário de alimentação e transporte. (Política 1, 2, 4;
  AMB-001, AMB-002, AMB-009)
  - Regra: o limite base é 60,00 para alimentação e 80,00 para transporte, por
    categoria e por dia. Em dia de viagem, os limites são 90,00 e 120,00. Os
    itens elegíveis do dia consomem o saldo na ordem da entrada. Cada item
    recebe min(valor considerado, saldo) e o saldo diminui do valor aprovado.
    Quando o aprovado é menor que o considerado e maior que 0, o status é
    aprovado_parcial (LIMITE_DIARIO). Quando o aprovado é 0 por falta de saldo,
    o status é recusado (LIMITE_DIARIO_ESGOTADO). Valor igual ao saldo é pago
    por inteiro.
  - Aceite:
    - 03/07: d-001 60,00 e d-002 0,00.
    - 06/07: d-003 80,00.
    - d-014: 60,00.
    - d-011 (dia de viagem, limite 90): 33,33.

  RN-011 — Hospedagem. (Política 3, 4; AMB-003)
  - Regra: N é o primeiro número inteiro maior ou igual a 1 seguido de
    "diária(s)" ou "noite(s)" na descrição, sem diferenciar maiúsculas e
    acentos. Sem isso, N = 1. O teto é N × 250,00. Cada despesa é avaliada
    isoladamente, e a ampliação de viagem não se aplica. Pago = min(valor
    considerado, teto). Quando há corte, o status é aprovado_parcial
    (LIMITE_HOSPEDAGEM).
  - Aceite: d-010 ("2 diarias", 480,00) tem teto 500,00 e é pago por inteiro.
    Uma descrição sem número com 480,00 e nota é paga em 250,00. Derivado: 3
    diárias por 800,00 com nota é pago em 750,00.

  RN-012 — Total. (AMB-014)
  - Regra: total_reembolsavel é a soma dos valor_aprovado, com 2 casas.

  RN-013 — Dia da semana e plantão. (AMB-012)
  - Regra: o dia da semana e o texto da descrição, fora a leitura das diárias,
    não alteram nenhum cálculo.
  - Aceite: d-012 (sábado, "plantao", 47,20) é pago por inteiro.

  6. Ambiguidades identificadas e decisões

  ID: AMB-001
  Texto do RH: "R$ 60 por dia" e "R$ 80 por dia"
  O que não estava claro: Limite por despesa ou soma da categoria no dia
  Decisão e justificativa: Soma da categoria por dia. O RH disse "por dia", e
    a soma impede o fracionamento.
  Regra: RN-010
  ────────────────────────────────────────
  ID: AMB-002
  Texto do RH: "reembolsadas parcialmente"
  O que não estava claro: Cortar o excedente ou recusar o item. Qual item
    absorve o corte
  Decisão e justificativa: Corta o excedente, e os itens consomem o limite na
    ordem da entrada. É verificável item a item, como no processo manual.
  Regra: RN-010
  ────────────────────────────────────────
  ID: AMB-003
  Texto do RH: "R$ 250 por diária"
  O que não estava claro: A entrada não tem número de diárias
  Decisão e justificativa: Lido da descrição. Sem número, vale 1 diária. A
    quantidade está na descrição, e a reserva segue a política literal.
  Regra: RN-011
  ────────────────────────────────────────
  ID: AMB-004
  Texto do RH: "Duplicatas devem ser tratadas"
  O que não estava claro: O que é duplicata e como tratar
  Decisão e justificativa: Mesma data, categoria, fornecedor e valor. A
    primeira elegível é paga e as demais são recusadas. "Tratar" costuma ser
    pagar uma vez, e recusar a cópia com nota só porque a primeira não tinha
    seria duro.
  Regra: RN-008
  ────────────────────────────────────────
  ID: AMB-005
  Texto do RH: "acima de R$ 100"
  O que não estava claro: Se 100,00 exige nota. Qual valor se compara
  Decisão e justificativa: Exige quando o valor da despesa é maior que 100,00,
    comparando o valor individual lançado. "Acima de" é literal, e a nota é
    por despesa.
  Regra: RN-007
  ────────────────────────────────────────
  ID: AMB-006
  Texto do RH: "Nota fiscal é obrigatória"
  O que não estava claro: O que fazer sem nota
  Decisão e justificativa: Recusa integral. "Obrigatória" é condição para
    reembolsar.
  Regra: RN-007
  ────────────────────────────────────────
  ID: AMB-007
  Texto do RH: "lançadas dentro do período de competência"
  O que não estava claro: Qual data. Extremos inclusivos. Qual campo define o
    período
  Decisão e justificativa: data é a de lançamento, inicio–fim define o
    período, extremos inclusivos, fora é recusado. É o único dado disponível.
  Regra: RN-006
  ────────────────────────────────────────
  ID: AMB-008
  Texto do RH: Sem texto (d-011 = 33,333)
  O que não estava claro: Quando e como arredondar
  Decisão e justificativa: Na entrada, a 2 casas, meio para cima. Dinheiro
    vive em centavos.
  Regra: RN-002
  ────────────────────────────────────────
  ID: AMB-009
  Texto do RH: "em viagem"
  O que não estava claro: Não há campo de viagem
  Decisão e justificativa: Dias cobertos por hospedagem. A ampliação vale só
    para alimentação e transporte. A hospedagem é a única evidência, e ampliar
    a própria hospedagem seria circular.
  Regra: RN-009, RN-010
  ────────────────────────────────────────
  ID: AMB-010
  Texto do RH: "Categorias fora da política"
  O que não estava claro: Maiúsculas e sinônimos (d-005, d-014)
  Decisão e justificativa: Ignora maiúsculas e espaços, sem sinônimos.
    Maiúsculas são formato, e sinônimos seriam requisito inventado.
  Regra: RN-003, RN-005
  ────────────────────────────────────────
  ID: AMB-011
  Texto do RH: Sem texto (d-009 = −45,00)
  O que não estava claro: O que fazer com valor negativo
  Decisão e justificativa: Ignorado. Não é despesa e não tem vínculo com
    nenhuma despesa original.
  Regra: RN-004
  ────────────────────────────────────────
  ID: AMB-012
  Texto do RH: Sem texto (d-012, sábado e plantão)
  O que não estava claro: Se fim de semana ou plantão muda a regra
  Decisão e justificativa: Não muda. Recusar seria inventar um requisito.
  Regra: RN-013
  ────────────────────────────────────────
  ID: AMB-013
  Texto do RH: Sem texto
  O que não estava claro: Ordem das regras quando mais de uma incide
  Decisão e justificativa: Seção 8. A ordem decorre das decisões anteriores,
    com um só motivo por item.
  Regra: Seção 8
  ────────────────────────────────────────
  ID: AMB-014
  Texto do RH: Sem texto
  O que não estava claro: Formato da saída
  Decisão e justificativa: Seção 4: quatro status e motivo com código,
    mensagem e regra.
  Regra: RN-012
  ────────────────────────────────────────
  ID: AMB-015
  Texto do RH: Sem texto
  O que não estava claro: Entrada inválida
  Decisão e justificativa: Erro estrutural aborta, erro de item recusa só o
    item. Um item ruim não derruba o cálculo.
  Regra: RN-001

  7. Casos de borda

  ┌────────────────────────────────┬────────────────────────────┬───────────┐
  │              Caso              │   Comportamento esperado   │   Regra   │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Valor exatamente 100,00 sem    │ Segue                      │ RN-007    │
  │ nota (d-003)                   │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Valor 100,01 sem nota (d-004)  │ Recusado                   │ RN-007    │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ 100,004 sem nota               │ Vira 100,00 e segue        │ RN-002,   │
  │                                │                            │ RN-007    │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Valor igual ao saldo do dia    │ Pago por inteiro           │ RN-010    │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Data igual a inicio ou fim     │ Dentro do período          │ RN-006    │
  │ (d-014)                        │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Dois itens que passam do       │ 60,00 e 0,00               │ RN-010    │
  │ limite (d-001, d-002)          │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Três cópias idênticas          │ A primeira é mantida e as  │ RN-008    │
  │                                │ duas outras são DUPLICATA  │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Primeira cópia sem nota e      │                            │ RN-007,   │
  │ segunda com nota (acima de     │ Segunda paga               │ RN-008    │
  │ 100,00)                        │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ tem_nota_fiscal ausente        │ Vale falso                 │ RN-007    │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Hospedagem sem número de       │ N = 1                      │ RN-011    │
  │ diárias                        │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Despesa em 16/07, dia de saída │ Limite base                │ RN-009    │
  │  do hotel                      │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Hospedagem recusada            │ Ainda cobre dias de viagem │ RN-009    │
  │                                │  (d-013)                   │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Categoria em maiúsculas        │ Normalizada                │ RN-003    │
  │ (d-014)                        │                            │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ Item sem valor                 │ DADO_INVALIDO, os demais   │ RN-001    │
  │                                │ seguem                     │           │
  ├────────────────────────────────┼────────────────────────────┼───────────┤
  │ competencia divergente         │ Aborta                     │ RN-001    │
  └────────────────────────────────┴────────────────────────────┴───────────┘

  8. Ordem de aplicação das regras

  ┌───────┬─────────────────────────────────────────────────┬───────────────┐
  │ Etapa │                 O que acontece                  │     Regra     │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 0     │ Validação                                       │ RN-001        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 1     │ Arredondamento e normalização de categoria      │ RN-002,       │
  │       │                                                 │ RN-003        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 2     │ Estorno é ignorado                              │ RN-004        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 3     │ Categoria fora da política é recusada           │ RN-005        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 4     │ Fora do período é recusada                      │ RN-006        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 5     │ Falta de nota é recusada                        │ RN-007        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 6     │ Duplicata, só entre os elegíveis                │ RN-008        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 7     │ Limites: viagem, diárias e consumo na ordem da  │ RN-009 a      │
  │       │ entrada                                         │ RN-011        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 8     │ Total                                           │ RN-012        │
  └───────┴─────────────────────────────────────────────────┴───────────────┘

  Um item que falha em mais de uma regra recebe o motivo da regra de menor
  número. Itens recusados ou ignorados não consomem limite. A cobertura de
  viagem (RN-009) é calculada à parte e só é consumida na etapa 7.

  9. Critérios de aceite

  O sistema está pronto quando:
  - [ ] Para despesas-exemplo.json, o resultado é o da tabela abaixo.
  - [ ] Cada regra de RN-001 a RN-013 tem pelo menos um caso com seus números.
  - [ ] Um erro estrutural não gera resultado e informa o problema.
  - [ ] Todo item recusado, parcial ou ignorado traz um motivo com código,
    mensagem e regra.

  ┌───────┬──────────────────┬──────────┬────────────────────────────┐
  │ Item  │      Status      │ Aprovado │           Motivo           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-001 │ aprovado_parcial │ 60,00    │ LIMITE_DIARIO              │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-002 │ recusado         │ 0,00     │ LIMITE_DIARIO_ESGOTADO     │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-003 │ aprovado_parcial │ 80,00    │ LIMITE_DIARIO              │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-004 │ recusado         │ 0,00     │ SEM_NOTA_FISCAL            │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-005 │ recusado         │ 0,00     │ CATEGORIA_FORA_DA_POLITICA │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-006 │ aprovado         │ 54,90    │ —                          │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-007 │ recusado         │ 0,00     │ DUPLICATA                  │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-008 │ recusado         │ 0,00     │ FORA_DO_PERIODO            │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-009 │ ignorado         │ 0,00     │ ESTORNO_IGNORADO           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-010 │ aprovado         │ 480,00   │ —                          │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-011 │ aprovado         │ 33,33    │ —                          │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-012 │ aprovado         │ 47,20    │ —                          │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-013 │ recusado         │ 0,00     │ SEM_NOTA_FISCAL            │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-014 │ aprovado_parcial │ 60,00    │ LIMITE_DIARIO              │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ Total │                  │ 815,43   │                            │
  └───────┴──────────────────┴──────────┴────────────────────────────┘

  10. O que fica em aberto

  Decididos, com ressalva:
  - A conciliação de estorno com a despesa original está fora de escopo
    (AMB-011).
  - A leitura das diárias depende de texto livre (AMB-003).
  - O dia de saída do hotel não entra na cobertura de viagem (AMB-009).
  - Dois gastos reais idênticos podem ser tratados como duplicata (AMB-004).

  Provisórios, ainda não decididos por você:
  - id, data, categoria e valor obrigatórios, e fornecedor e descricao ausentes
    vistos como vazios.
  - Definição de "divergência de competência".
  - Padrão exato de leitura das diárias.
  - Hospedagens do mesmo dia não se somam.
  - Fornecedor comparado sem diferenciar maiúsculas.
  - Acentos não normalizados na categoria.
  - Lista de despesas vazia gera total 0,00. Valor zero não é tratado de forma
    especial.

  ---

  DECISIONS.md (proposta)

  Em ordem cronológica inversa, como no template. Registro as datas reais. A
  rodada de decisões aconteceu antes de a spec existir, e quero preservar esse
  histórico sem reescrevê-lo.

  D-002 — Refinamento da A4: duplicata entre despesas elegíveis · 2026-12-06

  Gatilho: ao decidir a ordem das regras (A13), percebi que "a primeira
  ocorrência é mantida" recusaria a cópia que tem nota fiscal só porque a
  primeira, sem nota, foi recusada.

  O que mudou na spec: AMB-004 e RN-008 deixaram de dizer "primeira ocorrência
  mantida" e passaram a dizer "primeira ocorrência elegível mantida". A
  comparação é feita só entre despesas que passaram nas RN-003 a RN-007.

  Por quê: recusar uma cópia com nota por causa de uma cópia anterior sem nota
  não tem apoio no texto do RH.

  O que isso invalidou: só a leitura inicial da A4. Ainda não havia código,
  testes nem tasks.

  Tasks afetadas: nenhuma. tasks.md ainda é esqueleto.

  Custo: uma decisão, na mesma sessão.

  D-001 — Decisões iniciais da política (A1 a A15) · 2026-12-06

  Gatilho: a Fase 0 identificou as ambiguidades da política, e elas foram
  decididas uma a uma pelo usuário nas sessões
  docs/sessions/03-decisoes-politica.md e docs/sessions/04-decisoes-finais.md.

  O que mudou na spec: a spec.md era esqueleto e passa à v1.0, com RN-001 a
  RN-013 e AMB-001 a AMB-015.

  Por quê: a política tem ambiguidades de unidade de aplicação, fronteira e dado
  ausente, e a spec é onde elas são resolvidas.

  O que isso invalidou: nada. Não havia código, testes nem decisões anteriores.

  Tasks afetadas: nenhuma ainda. As tasks serão criadas depois da aprovação da
  spec e do plano.

  Custo: 15 decisões em duas sessões.

  ---

  Próximos passos

  Se você aprovar este texto, eu:
  1. Gravo spec.md e DECISIONS.md com as correções que você pedir.
  2. Faço um commit documental, por exemplo docs(spec): registra decisões da
     política e versão 1.0 da spec.
  3. Passo ao plan.md e ao tasks.md, também para revisão antes de implementar.

  Aguardo suas correções, principalmente sobre as 8 lacunas provisórias do
  início.

> A proposta está boa como rascunho, mas você introduziu oito decisões
  provisórias que eu ainda não aprovei. Não grave a spec nem o DECISIONS.md.

  Apresente essas lacunas em grupos pequenos, com alternativas, impacto e
  recomendação. Inclua também a exceção de hospedagem inválida na cobertura de
  viagem e esclareça se motivo é obrigatório ou não para itens aprovados
  integralmente.

  Depois que eu decidir, atualize a proposta. Ainda não faça commit.

● Nenhum arquivo foi gravado e não houve commit. Você tem razão: as oito lacunas
  eram requisitos novos que passei como se estivessem decididos.

  São 11 pontos no total, divididos em três grupos. Este é o grupo 1, sobre
  dados da entrada. Os grupos 2 (hospedagem) e 3 (comparações, motivo e escopo)
  vêm depois da sua resposta.

  Grupo 1: dados da entrada

  L1: campos obrigatórios do item

  A15 já define que faltar valor, data ou categoria torna o item inválido.
  Faltam duas decisões.

  L1a. id ausente.

  ┌───────┬───────────────────────────────────────────────┐
  │ Opção │                  Tratamento                   │
  ├───────┼───────────────────────────────────────────────┤
  │ Sim   │ id é obrigatório. Ausente vira DADO_INVALIDO. │
  ├───────┼───────────────────────────────────────────────┤
  │ Não   │ O item é processado sem id.                   │
  └───────┴───────────────────────────────────────────────┘

  Recomendo "Sim". A saída identifica cada despesa pelo id. Sem ele não dá para
  dizer qual item recebeu qual decisão.

  L1b. fornecedor ausente. O fornecedor só é usado na detecção de duplicata
  (A4). Na proposta, ausente valia texto vazio. Isso tem uma consequência: duas
  despesas com mesma data, categoria e valor, sem fornecedor, seriam tratadas
  como duplicatas.

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Opção    │                        Tratamento                         │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ A           │ Opcional. Ausente vale vazio. Duas despesas iguais sem    │
  │ (proposta)  │ fornecedor são duplicatas.                                │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ B           │ Obrigatório. Ausente vira DADO_INVALIDO.                  │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ C           │ Opcional, mas uma despesa sem fornecedor nunca é          │
  │             │ duplicata.                                                │
  └─────────────┴───────────────────────────────────────────────────────────┘

  Recomendo C. Falta de informação não prova que o fornecedor é o mesmo. C
  também não aumenta a lista de erros de item que você aprovou na A15.

  A descricao ausente continua valendo texto vazio, o que leva a N = 1 na
  hospedagem. Isso não muda nenhum outro resultado.

  L2: o que é "competência divergente"

  A15 define que a divergência é erro estrutural. Falta dizer o que conta como
  divergência.

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Opção    │                           Regra                           │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ A           │ O mês de inicio e o mês de fim precisam ser iguais à      │
  │ (proposta)  │ competencia.                                              │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ B           │ Só o mês de inicio precisa ser igual à competencia.       │
  └─────────────┴───────────────────────────────────────────────────────────┘

  - Com a entrada oficial (2026-07, de 01/07 a 31/07), as duas dão o mesmo
    resultado.
  - Elas só diferem em um período que passa de um mês para outro. Por exemplo,
    competencia "2026-07" com fim em agosto: A aborta, B aceita.
  - Em ambas, uma competencia fora do formato AAAA-MM também é erro estrutural.

  Recomendo A. É mais rígida, mais simples de explicar e de verificar, e evita
  aceitar uma despesa de agosto em uma competência de julho.

  L7: lista vazia e valor zero

  L7a. Lista de despesas vazia.

  ┌──────────────┬──────────────────────────────────────────────────────────┐
  │    Opção     │                        Tratamento                        │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ A (proposta) │ Resultado válido, com total 0,00 e lista de itens vazia. │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ B            │ Erro estrutural.                                         │
  └──────────────┴──────────────────────────────────────────────────────────┘

  Recomendo A. Um colaborador sem despesas no mês é um caso real e não um erro
  de formato. A ausência do campo despesas continua sendo erro estrutural.

  L7b. Valor zero.

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Opção    │                        Tratamento                         │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ A           │ Despesa comum. Passa pelas regras e fica aprovado com     │
  │ (proposta)  │ 0,00.                                                     │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ B           │ Tratada como ignorado, junto com o estorno.               │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ C           │ Tratada como DADO_INVALIDO.                               │
  └─────────────┴───────────────────────────────────────────────────────────┘

  Recomendo A. O RH não disse nada sobre valor zero, e não criar tratamento
  especial evita inventar requisito. O caso fica registrado como ponto em
  aberto.

  O que muda na proposta, conforme sua escolha

  - RN-001: a lista de obrigatórios e a definição de divergência.
  - RN-008: o caso do fornecedor ausente.
  - Seção 4: a coluna "Obrigatório".
  - Seção 7: casos de borda novos.

  Suas escolhas

  1. L1a: id obrigatório, sim ou não?
  2. L1b: A, B ou C?
  3. L2: A ou B?
  4. L7a: A ou B?
  5. L7b: A, B ou C?

  Se concordar com tudo, basta dizer "confirmo as recomendações do grupo 1".

> Confirmo as recomendações do grupo 1.

● Registrado: as recomendações do grupo 1 estão aprovadas. Nenhum arquivo foi
  gravado e não houve commit.

  Aprovado no grupo 1

  - id é obrigatório (ausente vira DADO_INVALIDO).
  - fornecedor é opcional, e uma despesa sem fornecedor nunca é duplicata.
  - descricao ausente vale vazio.
  - Competência divergente: o mês de inicio e o de fim precisam ser iguais à
    competencia.
  - Lista de despesas vazia gera resultado válido, com total 0,00.
  - Valor zero é despesa comum.

  Grupo 2: hospedagem e viagem

  L3: como ler a quantidade de diárias

  A proposta dizia: o primeiro número inteiro maior ou igual a 1 seguido de
  "diária(s)" ou "noite(s)", sem diferenciar maiúsculas e acentos. Caso
  contrário, N = 1.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Só números em algarismos.                                        │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Também números por extenso ("duas diárias"), com uma lista       │
  │       │ fechada (um a dez, por exemplo).                                 │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Detalhes que valem nas duas, e que eu registraria na spec:
  - O espaço entre o número e a palavra é opcional ("2diarias" vale).
  - Com vários números, vale o primeiro ("2 diarias e 1 noite" → 2).
  - "0 noites" não conta como quantidade, então N = 1.

  ┌──────────────────────────┬───────────────────────┬───────────────────────┐
  │        Descrição         │           A           │           B           │
  ├──────────────────────────┼───────────────────────┼───────────────────────┤
  │ "Hotel Rio - 2 diarias"  │ 2                     │ 2                     │
  │ (d-010)                  │                       │                       │
  ├──────────────────────────┼───────────────────────┼───────────────────────┤
  │ "Airbnb 3 noites"        │ 3                     │ 3                     │
  │ (d-013)                  │                       │                       │
  ├──────────────────────────┼───────────────────────┼───────────────────────┤
  │ "Hotel, duas diárias",   │ N = 1, teto 250, paga │ N = 2, teto 500, paga │
  │ 480,00                   │  250,00               │  480,00               │
  └──────────────────────────┴───────────────────────┴───────────────────────┘

  Recomendo A. O exemplo oficial só usa algarismos, e o extenso exigiria um
  vocabulário que o RH não definiu. A fragilidade já está declarada em "o que
  fica em aberto".

  L4: hospedagens no mesmo dia

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Cada despesa de hospedagem tem o seu próprio teto de N × 250,00. │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Hospedagens da mesma data se somam sob um teto único.            │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Com A, duas hospedagens em 14/07, uma com N = 1 e outra com N = 1, pagam até
  250,00 cada. Com B, o teto seria um só, mas teria de se definir como combinar
  os N de cada despesa.

  Recomendo A. O limite do RH é "por diária", e o N já vem de cada despesa. B
  exigiria uma regra de combinação que o RH não descreve. Fica declarado em "o
  que fica em aberto" que estadias sobrepostas não são verificadas entre si. A
  regra de duplicata (A4) continua valendo para despesas idênticas.

  L9: cobertura de viagem com hospedagem recusada

  A9 já diz que uma hospedagem recusada conta como viagem. Faltam duas bordas.

  L9a. Hospedagem inválida (DADO_INVALIDO).

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Opção    │                           Regra                           │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ A           │ Nunca conta. Uma despesa inválida não é usada em nenhum   │
  │ (proposta)  │ cálculo.                                                  │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ B           │ Conta se tiver data e categoria válidas, mesmo que outro  │
  │             │ campo (como o valor) esteja ausente.                      │
  └─────────────┴───────────────────────────────────────────────────────────┘

  - A: é simples, e a regra fica "item inválido não entra em cálculo nenhum".
  - B: é mais fiel à justificativa da A9 (a viagem é um fato sobre o
    colaborador). Mas exige definir quais campos bastam, e a regra fica mais
    difícil de verificar.

  Recomendo A. O custo é que uma hospedagem sem valor não amplia os limites
  daquela estadia.

  L9b. Hospedagem fora do período (FORA_DO_PERIODO). A cobertura de uma
  hospedagem de 30/06 por 3 diárias alcança 01/07 e 02/07.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Conta. É consistente com a A9: recusada por qualquer motivo, a   │
  │       │ hospedagem continua cobrindo dias.                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Não conta quando a hospedagem foi recusada por estar fora do     │
  │       │ período.                                                         │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Recomendo A. A estadia começada em junho continua valendo em julho, e a
  exceção B contradiria a A9.

  O que muda na proposta

  - RN-009: a cobertura de viagem e as exceções de L9a e L9b.
  - RN-011: o padrão de leitura das diárias e a hospedagem isolada.
  - Seção 7: casos de borda novos.
  - Seção 10: a sobreposição de estadias fica como ponto em aberto.

  Suas escolhas

  1. L3: A ou B?
  2. L4: A ou B?
  3. L9a: A ou B?
  4. L9b: A ou B?

  Se concordar com tudo, basta dizer "confirmo as recomendações do grupo 2".

> Confirmo as recomendações do grupo 2.
● Registrado: as recomendações do grupo 2 estão aprovadas. Nenhum arquivo foi
  gravado e não houve commit.

  Aprovado no grupo 2

  - A quantidade de diárias é lida só em algarismos. O espaço entre número e
    palavra é opcional. Com vários números vale o primeiro, e "0" não conta,
    então N = 1.
  - Cada hospedagem tem o seu próprio teto de N × 250,00.
  - Hospedagem com DADO_INVALIDO nunca conta como cobertura de viagem.
  - Hospedagem recusada por FORA_DO_PERIODO ainda cobre os dias de viagem dentro
    do período.

  Grupo 3: comparações, motivo e escopo

  L5: fornecedor na detecção de duplicata

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Opção    │                           Regra                           │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ A           │ Compara sem diferenciar maiúsculas e sem espaços nas      │
  │ (proposta)  │ pontas.                                                   │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ B           │ Compara exatamente.                                       │
  └─────────────┴───────────────────────────────────────────────────────────┘

  Com A, "Bistro Central" e "bistro central" são o mesmo fornecedor. Com B, não
  são.

  Recomendo A. Segue o mesmo critério que você já aprovou para a categoria
  (A10), que ignora maiúsculas e espaços.

  L6: acentos e variações na categoria

  ┌─────────────┬───────────────────────────────────────────────────────────┐
  │    Opção    │                           Regra                           │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ A           │ Só ignora maiúsculas e espaços nas pontas, como aprovado  │
  │ (proposta)  │ na A10.                                                   │
  ├─────────────┼───────────────────────────────────────────────────────────┤
  │ B           │ Também ignora acentos.                                    │
  └─────────────┴───────────────────────────────────────────────────────────┘

  ┌───────────────────────┬───────────────────────────┬────────────────────┐
  │        Entrada        │             A             │         B          │
  ├───────────────────────┼───────────────────────────┼────────────────────┤
  │ ALIMENTACAO (d-014)   │ alimentacao, reconhecida  │ alimentacao,       │
  │                       │                           │ reconhecida        │
  ├───────────────────────┼───────────────────────────┼────────────────────┤
  │ alimentação           │ Categoria fora da         │ Reconhecida        │
  │                       │ política, recusada        │                    │
  ├───────────────────────┼───────────────────────────┼────────────────────┤
  │ transporte urbano,    │ Fora da política          │ Fora da política   │
  │ com espaço            │                           │                    │
  └───────────────────────┴───────────────────────────┴────────────────────┘

  Recomendo A. A categoria é um código definido pelo contrato da entrada. A A10
  aprovou uma normalização mínima, e ampliá-la seria escopo novo. B é igualmente
  defensável e mais tolerante. A diferença só aparece em categorias com acento,
  que o exemplo não traz.

  Motivo: obrigatório para item aprovado integralmente?

  Na proposta, o motivo ficava ausente nos itens aprovados por inteiro. Isso
  conflita com o enunciado, que diz que o motor "decide quanto é reembolsável e
  justifica cada decisão" (DESAFIO.md, "O problema").

  ┌────────────┬────────────────────────────────────────────────────────────┐
  │   Opção    │                           Regra                            │
  ├────────────┼────────────────────────────────────────────────────────────┤
  │ A          │ O motivo fica ausente nos itens aprovado.                  │
  │ (proposta) │                                                            │
  ├────────────┼────────────────────────────────────────────────────────────┤
  │            │ O motivo é sempre presente. Para um item aprovado, o       │
  │ B          │ código é DENTRO_DO_LIMITE, a regra é a RN-010 ou a RN-011  │
  │            │ (todo item aprovado passa por uma delas) e a mensagem      │
  │            │ informa o limite.                                          │
  └────────────┴────────────────────────────────────────────────────────────┘

  Exemplo de item aprovado na opção B, para d-006:

  { "id": "d-006", "status": "aprovado", "valor_aprovado": 54.90,
    "motivo": { "codigo": "DENTRO_DO_LIMITE", "regra": "RN-010",
                "mensagem": "Valor dentro do limite diário de 60,00" } }

  Recomendo B. A saída fica uniforme, todo item é justificado, e o validador não
  precisa tratar "motivo ausente" como caso especial. O custo é um código novo
  e a coluna de motivo na tabela da seção 9 passar a ser preenchida para todos
  os itens.

  L8: itens de escopo negativo que eu acrescentei

  Quatro itens da seção 3 não vieram das suas decisões:
  1. Não verifica a autenticidade da nota fiscal. Usa só o indicador de
     presença.
  2. Processa um colaborador e um período por execução.
  3. Não paga, não aprova manualmente e não integra com sistemas financeiros.
  4. Não altera os limites da política. Os valores são os da v3.

  Escolhas: manter os quatro, manter só alguns, ou tirar todos.

  Recomendo manter os quatro. A rubrica premia escopo negativo declarado, e
  nenhum desses itens muda um resultado. Você pode tirar qualquer um.

  O que muda na proposta

  - Seção 4: o motivo passa a ser obrigatório e ganha o código DENTRO_DO_LIMITE.
  - RN-008 e RN-003: a comparação de fornecedor e as normalizações ficam
    explícitas.
  - Seção 9: a tabela do exemplo oficial traz motivo em todos os itens.
  - Seção 10: ficam em aberto a sobreposição de estadias e o id repetido, que o
    sistema não verifica.

  Suas escolhas

  1. L5: A ou B?
  2. L6: A ou B?
  3. Motivo: A ou B?
  4. L8: manter os quatro, manter só alguns (diga quais) ou tirar todos?

  Se concordar com tudo, basta dizer "confirmo as recomendações do grupo 3".
  Depois disso eu atualizo a proposta completa, ainda sem gravar nada.

> Confirmo as recomendações do grupo 3 e a manutenção dos quatro itens de
  escopo negativo.

● Escrito para: quem nunca viu o projeto e precisa conferir o sistema só pela
  spec (avaliador ou desenvolvedor); você revisa antes de eu gravar qualquer
  coisa.

  Nenhum arquivo foi gravado e não houve commit. Esta é a segunda versão da
  proposta, com as decisões dos grupos 1, 2 e 3 incorporadas.

  O que mudou desde a proposta anterior

  ┌──────────────┬──────────────────────────────────────────────────────────┐
  │     Tema     │                         Mudança                          │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │              │ id obrigatório. fornecedor opcional, e uma despesa sem   │
  │ Campos       │ fornecedor nunca é duplicata. descricao ausente vale     │
  │              │ vazio.                                                   │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ Competência  │ O mês de inicio e o de fim precisam ser iguais à         │
  │              │ competencia.                                             │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ Casos de     │ A lista de despesas vazia é válida, com total 0,00.      │
  │ lista        │ Valor zero é despesa comum.                              │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │              │ Só algarismos, com espaço opcional entre número e        │
  │ Diárias      │ palavra. A primeira ocorrência decide. Cada hospedagem   │
  │              │ tem teto próprio.                                        │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ Viagem       │ Hospedagem DADO_INVALIDO não conta. Hospedagem recusada  │
  │              │ conta, inclusive FORA_DO_PERIODO.                        │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ Comparações  │ O fornecedor ignora maiúsculas e espaços. A categoria só │
  │              │  ignora maiúsculas e espaços, sem acentos.               │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ Saída        │ O motivo é sempre presente. Item aprovado traz           │
  │              │ DENTRO_DO_LIMITE.                                        │
  ├──────────────┼──────────────────────────────────────────────────────────┤
  │ Escopo       │ Os quatro itens de escopo negativo foram mantidos.       │
  └──────────────┴──────────────────────────────────────────────────────────┘

  Duas bordas novas que ainda não decidimos

  Ao integrar, apareceram dois pontos que a proposta anterior não cobria.
  Marquei os dois como provisórios na seção 10 e preciso da sua confirmação:
  1. Estorno de hospedagem (valor negativo): não conta como cobertura de viagem.
     Não é uma estadia. Valor zero conta como hospedagem normal.
  2. "0 noites e 2 diarias": vale só a primeira ocorrência. Como ela é 0, N = 1.
     É a leitura mais literal do que você aprovou no grupo 2.

  ---

  spec.md (proposta, versão 2)

  Spec — Motor de Cálculo de Reembolso

  Versão: 1.0 · Status: proposta para revisão · Última alteração: 2026-12-06

  1. Problema

  Hoje o financeiro confere, numa planilha, cada despesa de cada colaborador
  contra a política de reembolso, item por item. O processo é lento, e a
  política (v3) é ambígua, então analistas diferentes decidem de forma
  diferente.

  2. Objetivo

  Dado o conjunto de despesas de um colaborador num período, o sistema informa
  quanto é reembolsável em cada despesa, o motivo da decisão e o total
  reembolsável. Ele segue a política v3 com as interpretações da seção 6.

  3. Fora de escopo

  - Não concilia estorno com a despesa original (AMB-011).
  - Não considera dia da semana nem o texto da descrição, exceto a quantidade de
    diárias de hospedagem (AMB-012, AMB-003).
  - Não reconhece sinônimos de categoria, nem acentuação ou separadores
    diferentes. Só ignora maiúsculas e espaços nas pontas (AMB-010).
  - Não verifica a autenticidade da nota fiscal. Usa só o indicador de presença.
  - Processa um colaborador e um período por execução.
  - Não paga, não aprova manualmente e não integra com sistemas financeiros.
  - Não altera os limites da política. Os valores são os da v3.

  4. Entrada e saída

  O sistema é acionado por um comando de cálculo que recebe um arquivo de
  entrada e produz um arquivo de resultado.

  Entrada: conforme exemplos/despesas-exemplo.json.

  Campo: colaborador (id, nome, centro_custo)
  Tipo: texto
  Significado: Identificação, só informativa
  Obrigatório: não
  ────────────────────────────────────────
  Campo: periodo.competencia
  Tipo: texto AAAA-MM
  Significado: Mês de competência
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: periodo.inicio, periodo.fim
  Tipo: data
  Significado: Limites do período, inclusivos
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas
  Tipo: lista
  Significado: Despesas do período. Pode ser vazia
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].id
  Tipo: texto
  Significado: Identifica a despesa no resultado
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].data
  Tipo: data
  Significado: Data da despesa. Vale como data de lançamento
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].categoria
  Tipo: texto
  Significado: Categoria da despesa
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].descricao
  Tipo: texto
  Significado: Usada só para ler a quantidade de diárias
  Obrigatório: não (ausente = vazio)
  ────────────────────────────────────────
  Campo: despesas[].fornecedor
  Tipo: texto
  Significado: Usado só na detecção de duplicata
  Obrigatório: não (ausente = a despesa nunca é duplicata)
  ────────────────────────────────────────
  Campo: despesas[].valor
  Tipo: número
  Significado: Valor em reais. Negativo é estorno. Aceita mais de 2 casas
  Obrigatório: sim
  ────────────────────────────────────────
  Campo: despesas[].tem_nota_fiscal
  Tipo: verdadeiro/falso
  Significado: Indica a presença de nota fiscal
  Obrigatório: não (ausente = falso)

  Saída:

  ┌───────────────────────────┬─────────────────────────────────────────────┐
  │           Campo           │                 Significado                 │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ colaborador_id,           │ Repetidos da entrada                        │
  │ competencia               │                                             │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ total_reembolsavel        │ Soma dos valor_aprovado, com 2 casas        │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[]                   │ Uma entrada por despesa, na ordem da        │
  │                           │ entrada                                     │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].id, categoria     │ Identificação e categoria já normalizada    │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].valor_lancado     │ Valor original                              │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].valor_considerado │ Valor após o arredondamento a 2 casas       │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].valor_aprovado    │ Valor reembolsável do item                  │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].status            │ aprovado, aprovado_parcial, recusado ou     │
  │                           │ ignorado                                    │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].motivo            │ Sempre presente: codigo, mensagem e regra   │
  ├───────────────────────────┼─────────────────────────────────────────────┤
  │ itens[].detalhes          │ Quando aplicável: limite_aplicado,          │
  │                           │ dia_de_viagem, diarias_consideradas         │
  └───────────────────────────┴─────────────────────────────────────────────┘

  Status: aprovado quando o aprovado é igual ao considerado (inclusive 0,00 para
  valor zero). aprovado_parcial quando 0 < aprovado < considerado. recusado
  quando o aprovado é 0,00 por uma regra de recusa. ignorado para estorno.

  Códigos de motivo: DENTRO_DO_LIMITE (RN-010 ou RN-011), DADO_INVALIDO
  (RN-001), ESTORNO_IGNORADO (RN-004), CATEGORIA_FORA_DA_POLITICA (RN-005),
  FORA_DO_PERIODO (RN-006), SEM_NOTA_FISCAL (RN-007), DUPLICATA (RN-008),
  LIMITE_DIARIO (RN-010, parcial), LIMITE_DIARIO_ESGOTADO (RN-010, recusado) e
  LIMITE_HOSPEDAGEM (RN-011, parcial).

  Erro estrutural: nenhum resultado é produzido, a execução termina indicando
  falha e informa o problema encontrado.

  Exemplo: três despesas de alimentação de 03/07 e 18/07, sem outras nos dias.

  { "colaborador_id": "c-0417", "competencia": "2026-07", "total_reembolsavel":
  107.20,
    "itens": [
      { "id": "d-001", "categoria": "alimentacao", "valor_lancado": 72.50,
  "valor_considerado": 72.50,
        "valor_aprovado": 60.00, "status": "aprovado_parcial",
        "motivo": { "codigo": "LIMITE_DIARIO", "regra": "RN-010",
                    "mensagem": "Excedente de 12,50 cortado ao limite diário de
  60,00" },
        "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
      { "id": "d-002", "categoria": "alimentacao", "valor_lancado": 38.00,
  "valor_considerado": 38.00,
        "valor_aprovado": 0.00, "status": "recusado",
        "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "regra": "RN-010",
                    "mensagem": "Limite diário de alimentação já consumido" } },
      { "id": "d-012", "categoria": "alimentacao", "valor_lancado": 47.20,
  "valor_considerado": 47.20,
        "valor_aprovado": 47.20, "status": "aprovado",
        "motivo": { "codigo": "DENTRO_DO_LIMITE", "regra": "RN-010",
                    "mensagem": "Valor dentro do limite diário de 60,00" } } ] }

  5. Regras de negócio

  RN-001 — Validação da entrada. (AMB-015)
  - Regra:
    - Erros estruturais abortam tudo: arquivo ilegível ou malformado; periodo
      ausente; competencia fora do formato AAAA-MM; inicio ou fim ausentes ou
      inválidos; inicio posterior a fim; o mês de inicio ou o de fim diferente
      de competencia; despesas ausente. Uma lista vazia é válida e gera total
      0,00, sem itens.
    - Erros de item recusam só o item (DADO_INVALIDO) e os demais seguem: id,
      data, categoria ou valor ausente; valor não numérico; data inválida.
    - Um item DADO_INVALIDO não entra em nenhum cálculo (limites, duplicata,
      viagem).
  - Aceite: um item sem valor é recusado e os outros são calculados. competencia
    "2026-08" com período de julho aborta. despesas vazia gera total 0,00.

  RN-002 — Arredondamento na entrada. (AMB-008)
  - Regra: valor_considerado é o valor lançado arredondado a 2 casas, meio para
    cima. Todas as regras usam o valor considerado.
  - Aceite: 33,333 → 33,33 (d-011). 10,005 → 10,01. 100,004 → 100,00.

  RN-003 — Normalização de categoria. (AMB-010)
  - Regra: a categoria é comparada ignorando maiúsculas e espaços nas pontas, e
    nada além disso. As categorias reconhecidas são alimentacao,
    transporte_urbano e hospedagem.
  - Aceite: ALIMENTACAO (d-014) é tratada como alimentacao. alimentação, com
    acento, não é reconhecida.

  RN-004 — Estorno. (AMB-011)
  - Regra: valor considerado negativo → ignorado, aprovado 0,00,
    ESTORNO_IGNORADO. Não afeta limites, duplicatas nem total.
  - Aceite: d-009 vale 0,00 e o total não muda.

  RN-005 — Categoria fora da política. (Política 9; AMB-010)
  - Regra: categoria não reconhecida → recusado, CATEGORIA_FORA_DA_POLITICA.
  - Aceite: d-005 (coworking, 89,00) é recusado.

  RN-006 — Período de competência. (Política 7; AMB-007)
  - Regra: a despesa só segue se inicio ≤ data ≤ fim, com extremos inclusivos.
    Caso contrário, recusado, FORA_DO_PERIODO.
  - Aceite: d-008 (15/04) é recusado. d-014 (31/07) é aceito. Uma despesa em
    01/07 é aceita.

  RN-007 — Nota fiscal. (Política 5; AMB-005, AMB-006)
  - Regra: se o valor considerado for maior que 100,00 e não houver nota
    (ausente = falso), a despesa é recusada integralmente, SEM_NOTA_FISCAL.
  - Aceite: d-003 (100,00) segue sem nota. d-004 (100,01) e d-013 (690,00) são
    recusados. 100,01 com nota segue.

  RN-008 — Duplicatas. (Política 8; AMB-004)
  - Regra: são duplicatas as despesas de mesma data, mesma categoria, mesmo
    fornecedor (ignorando maiúsculas e espaços nas pontas) e mesmo valor
    considerado. A descrição e o id não contam. A comparação é feita só entre
    despesas elegíveis (que passaram nas RN-003 a RN-007). A primeira, na ordem
    da entrada, é mantida. As seguintes são recusadas, DUPLICATA, com a mensagem
    citando o id mantido. Uma despesa sem fornecedor não participa da detecção:
    nunca é duplicata nem torna outra duplicata.
  - Aceite: d-007 é recusado como duplicata de d-006. Com três cópias idênticas,
    as duas últimas são recusadas. Se a primeira cópia (acima de 100,00) não
    tem nota e a segunda tem, a primeira é recusada por falta de nota e a
    segunda é paga. "Bistro Central" e "bistro central" são o mesmo fornecedor.
    Duas despesas iguais sem fornecedor não são duplicatas.

  RN-009 — Dias de viagem. (Política 6; AMB-009)
  - Regra: um dia é de viagem quando é coberto por uma despesa de hospedagem. A
    cobertura vai da data da despesa por N dias consecutivos, contando a própria
    data. N vem da RN-011. Conta qualquer hospedagem de categoria reconhecida,
    mesmo se for recusada, inclusive por FORA_DO_PERIODO, cuja cobertura pode
    alcançar dias do período. Não contam hospedagem DADO_INVALIDO nem estorno de
    hospedagem (valor negativo). (Estorno: provisório.)
  - Aceite: d-010 cobre 14 e 15/07. Em 16/07, o dia de saída, vale o limite
    base. d-013 cobre 22 a 24/07 mesmo recusada. Uma hospedagem de 30/06 com 3
    diárias, recusada por período, cobre 01 e 02/07. Uma hospedagem sem valor
    não cobre nada.

  RN-010 — Limite diário de alimentação e transporte. (Política 1, 2, 4;
  AMB-001, AMB-002, AMB-009)
  - Regra: o limite base é 60,00 para alimentação e 80,00 para transporte, por
    categoria e por dia. Em dia de viagem, os limites são 90,00 e 120,00. Os
    itens elegíveis do dia consomem o saldo na ordem da entrada. Cada item
    recebe min(valor considerado, saldo), e o saldo diminui do valor aprovado.
    - Aprovado igual ao considerado: aprovado, DENTRO_DO_LIMITE.
    - Aprovado menor que o considerado e maior que 0: aprovado_parcial,
      LIMITE_DIARIO.
    - Aprovado 0 por falta de saldo: recusado, LIMITE_DIARIO_ESGOTADO.
    - Valor igual ao saldo é pago por inteiro.
  - Aceite:
    - 03/07: d-001 60,00 e d-002 0,00.
    - 06/07: d-003 80,00.
    - d-014: 60,00.
    - d-011 (dia de viagem, limite 90): 33,33.
    - d-006: 54,90.
    - d-012: 47,20.

  RN-011 — Hospedagem. (Política 3, 4; AMB-003)
  - Regra: N é lido da descrição. Vale a primeira ocorrência de um número
    inteiro em algarismos seguido, com espaços opcionais, de "diária(s)" ou
    "noite(s)", sem diferenciar maiúsculas e acentos. Se esse número for 0 ou
    não houver ocorrência, N = 1. O teto é N × 250,00. Cada despesa é avaliada
    isoladamente, e a ampliação de viagem não se aplica. Pago = min(valor
    considerado, teto). Sem corte: aprovado, DENTRO_DO_LIMITE. Com corte:
    aprovado_parcial, LIMITE_HOSPEDAGEM.
  - Aceite:
    - d-010 ("2 diarias", 480,00): teto 500,00, pago por inteiro.
    - d-013 lê N = 3.
    - "Hotel, duas diárias" com 480,00 e nota: N = 1, pago 250,00.
    - "0 noites": N = 1.
    - Derivado: 3 diárias por 800,00 com nota paga 750,00.
    - Duas hospedagens na mesma data têm, cada uma, o seu teto.

  RN-012 — Total. (AMB-014)
  - Regra: total_reembolsavel é a soma dos valor_aprovado, com 2 casas.

  RN-013 — Dia da semana e plantão. (AMB-012)
  - Regra: o dia da semana e o texto da descrição, fora a leitura das diárias,
    não alteram nenhum cálculo.
  - Aceite: d-012 (sábado, "plantao", 47,20) é pago por inteiro.

  6. Ambiguidades identificadas e decisões

  ID: AMB-001
  Texto do RH: "R$ 60 por dia" e "R$ 80 por dia"
  O que não estava claro: Limite por despesa ou soma da categoria no dia
  Decisão e justificativa: Soma da categoria por dia. O RH disse "por dia", e
    a soma impede o fracionamento.
  Regra: RN-010
  ────────────────────────────────────────
  ID: AMB-002
  Texto do RH: "reembolsadas parcialmente"
  O que não estava claro: Cortar o excedente ou recusar o item. Qual item
    absorve o corte
  Decisão e justificativa: Corta o excedente, e os itens consomem o limite na
    ordem da entrada. É verificável item a item, como no processo manual.
  Regra: RN-010
  ────────────────────────────────────────
  ID: AMB-003
  Texto do RH: "R$ 250 por diária"
  O que não estava claro: A entrada não tem número de diárias
  Decisão e justificativa: Lido da descrição, em algarismos. Sem número, vale
    1 diária. A quantidade está na descrição, e a reserva segue a política
    literal.
  Regra: RN-011
  ────────────────────────────────────────
  ID: AMB-004
  Texto do RH: "Duplicatas devem ser tratadas"
  O que não estava claro: O que é duplicata e como tratar
  Decisão e justificativa: Mesma data, categoria, fornecedor e valor, entre
    despesas elegíveis. A primeira é paga e as demais são recusadas. Sem
    fornecedor, nunca é duplicata. "Tratar" costuma ser pagar uma vez, e
    recusar a cópia com nota só porque a primeira não tinha seria duro.
  Regra: RN-008
  ────────────────────────────────────────
  ID: AMB-005
  Texto do RH: "acima de R$ 100"
  O que não estava claro: Se 100,00 exige nota. Qual valor se compara
  Decisão e justificativa: Exige quando o valor da despesa é maior que 100,00,
    comparando o valor individual lançado. "Acima de" é literal, e a nota é
    por despesa.
  Regra: RN-007
  ────────────────────────────────────────
  ID: AMB-006
  Texto do RH: "Nota fiscal é obrigatória"
  O que não estava claro: O que fazer sem nota
  Decisão e justificativa: Recusa integral. "Obrigatória" é condição para
    reembolsar.
  Regra: RN-007
  ────────────────────────────────────────
  ID: AMB-007
  Texto do RH: "lançadas dentro do período de competência"
  O que não estava claro: Qual data. Extremos inclusivos. Qual campo define o
    período
  Decisão e justificativa: data é a de lançamento, inicio–fim define o
    período, extremos inclusivos, fora é recusado. É o único dado disponível.
  Regra: RN-006
  ────────────────────────────────────────
  ID: AMB-008
  Texto do RH: Sem texto (d-011 = 33,333)
  O que não estava claro: Quando e como arredondar
  Decisão e justificativa: Na entrada, a 2 casas, meio para cima. Dinheiro
    vive em centavos.
  Regra: RN-002
  ────────────────────────────────────────
  ID: AMB-009
  Texto do RH: "em viagem"
  O que não estava claro: Não há campo de viagem
  Decisão e justificativa: Dias cobertos por hospedagem, inclusive recusada,
    exceto inválida. A ampliação vale só para alimentação e transporte. A
    hospedagem é a única evidência, e ampliar a própria hospedagem seria
    circular.
  Regra: RN-009, RN-010
  ────────────────────────────────────────
  ID: AMB-010
  Texto do RH: "Categorias fora da política"
  O que não estava claro: Maiúsculas e sinônimos (d-005, d-014)
  Decisão e justificativa: Ignora maiúsculas e espaços nas pontas, sem
    sinônimos e sem acentos. Maiúsculas são formato, e sinônimos seriam
    requisito inventado.
  Regra: RN-003, RN-005
  ────────────────────────────────────────
  ID: AMB-011
  Texto do RH: Sem texto (d-009 = −45,00)
  O que não estava claro: O que fazer com valor negativo
  Decisão e justificativa: Ignorado. Não é despesa e não tem vínculo com
    nenhuma despesa original.
  Regra: RN-004
  ────────────────────────────────────────
  ID: AMB-012
  Texto do RH: Sem texto (d-012, sábado e plantão)
  O que não estava claro: Se fim de semana ou plantão muda a regra
  Decisão e justificativa: Não muda. Recusar seria inventar um requisito.
  Regra: RN-013
  ────────────────────────────────────────
  ID: AMB-013
  Texto do RH: Sem texto
  O que não estava claro: Ordem das regras quando mais de uma incide
  Decisão e justificativa: Seção 8. A ordem decorre das decisões anteriores,
    com um só motivo por item.
  Regra: Seção 8
  ────────────────────────────────────────
  ID: AMB-014
  Texto do RH: Sem texto
  O que não estava claro: Formato da saída
  Decisão e justificativa: Seção 4. Quatro status e motivo sempre presente. O
    enunciado pede que cada decisão seja justificada.
  Regra: RN-012
  ────────────────────────────────────────
  ID: AMB-015
  Texto do RH: Sem texto
  O que não estava claro: Entrada inválida
  Decisão e justificativa: Erro estrutural aborta, erro de item recusa só o
    item. Um item ruim não derruba o cálculo.
  Regra: RN-001

  7. Casos de borda

  ┌─────────────────────────────────┬───────────────────────────┬───────────┐
  │              Caso               │  Comportamento esperado   │   Regra   │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Valor exatamente 100,00 sem     │ Segue                     │ RN-007    │
  │ nota (d-003)                    │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Valor 100,01 sem nota (d-004)   │ Recusado                  │ RN-007    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ 100,004 sem nota                │ Vira 100,00 e segue       │ RN-002,   │
  │                                 │                           │ RN-007    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Valor igual ao saldo do dia     │ Pago por inteiro          │ RN-010    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Data igual a inicio ou fim      │ Dentro do período         │ RN-006    │
  │ (d-014)                         │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Dois itens que passam do limite │ 60,00 e 0,00              │ RN-010    │
  │  (d-001, d-002)                 │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │                                 │ A primeira é mantida e as │           │
  │ Três cópias idênticas           │  duas outras são          │ RN-008    │
  │                                 │ DUPLICATA                 │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Primeira cópia sem nota e       │                           │ RN-007,   │
  │ segunda com nota (acima de      │ Segunda paga              │ RN-008    │
  │ 100,00)                         │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Fornecedor diferente só em      │ Mesmo fornecedor          │ RN-008    │
  │ maiúsculas                      │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Duas despesas iguais sem        │ Não são duplicatas        │ RN-008    │
  │ fornecedor                      │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ tem_nota_fiscal ausente         │ Vale falso                │ RN-007    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Categoria em maiúsculas (d-014) │ Normalizada               │ RN-003    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Categoria com acento            │ Fora da política          │ RN-003,   │
  │                                 │                           │ RN-005    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Hospedagem sem número de        │                           │           │
  │ diárias, ou "0 noites", ou      │ N = 1                     │ RN-011    │
  │ "duas diárias"                  │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Duas hospedagens no mesmo dia   │ Cada uma com o seu teto   │ RN-011    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Despesa em 16/07, dia de saída  │ Limite base               │ RN-009    │
  │ do hotel                        │                           │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Hospedagem recusada, inclusive  │ Ainda cobre dias de       │ RN-009    │
  │ fora do período                 │ viagem                    │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Hospedagem DADO_INVALIDO        │ Não cobre nada            │ RN-001,   │
  │                                 │                           │ RN-009    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ id ausente                      │ DADO_INVALIDO, os demais  │ RN-001    │
  │                                 │ seguem                    │           │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ competencia divergente          │ Aborta                    │ RN-001    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ despesas vazia                  │ Resultado válido, total   │ RN-001,   │
  │                                 │ 0,00                      │ RN-012    │
  ├─────────────────────────────────┼───────────────────────────┼───────────┤
  │ Valor zero                      │ Despesa comum, aprovado   │ RN-002,   │
  │                                 │ com 0,00                  │ RN-010    │
  └─────────────────────────────────┴───────────────────────────┴───────────┘

  8. Ordem de aplicação das regras

  ┌───────┬─────────────────────────────────────────────────┬───────────────┐
  │ Etapa │                 O que acontece                  │     Regra     │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 0     │ Validação                                       │ RN-001        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 1     │ Arredondamento e normalização de categoria      │ RN-002,       │
  │       │                                                 │ RN-003        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 2     │ Estorno é ignorado                              │ RN-004        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 3     │ Categoria fora da política é recusada           │ RN-005        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 4     │ Fora do período é recusada                      │ RN-006        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 5     │ Falta de nota é recusada                        │ RN-007        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 6     │ Duplicata, só entre os elegíveis                │ RN-008        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 7     │ Limites: viagem, diárias e consumo na ordem da  │ RN-009 a      │
  │       │ entrada                                         │ RN-011        │
  ├───────┼─────────────────────────────────────────────────┼───────────────┤
  │ 8     │ Total                                           │ RN-012        │
  └───────┴─────────────────────────────────────────────────┴───────────────┘

  Um item que falha em mais de uma regra recebe o motivo da regra de menor
  número. Itens recusados ou ignorados não consomem limite. A cobertura de
  viagem (RN-009) é calculada à parte e só é consumida na etapa 7.

  9. Critérios de aceite

  O sistema está pronto quando:
  - [ ] Para despesas-exemplo.json, o resultado é o da tabela abaixo.
  - [ ] Cada regra de RN-001 a RN-013 tem pelo menos um caso com seus números.
  - [ ] Um erro estrutural não gera resultado e informa o problema.
  - [ ] Todo item traz um motivo com código, mensagem e regra.

  ┌───────┬──────────────────┬──────────┬────────────────────────────┐
  │ Item  │      Status      │ Aprovado │           Motivo           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-001 │ aprovado_parcial │ 60,00    │ LIMITE_DIARIO              │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-002 │ recusado         │ 0,00     │ LIMITE_DIARIO_ESGOTADO     │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-003 │ aprovado_parcial │ 80,00    │ LIMITE_DIARIO              │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-004 │ recusado         │ 0,00     │ SEM_NOTA_FISCAL            │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-005 │ recusado         │ 0,00     │ CATEGORIA_FORA_DA_POLITICA │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-006 │ aprovado         │ 54,90    │ DENTRO_DO_LIMITE           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-007 │ recusado         │ 0,00     │ DUPLICATA                  │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-008 │ recusado         │ 0,00     │ FORA_DO_PERIODO            │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-009 │ ignorado         │ 0,00     │ ESTORNO_IGNORADO           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-010 │ aprovado         │ 480,00   │ DENTRO_DO_LIMITE           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-011 │ aprovado         │ 33,33    │ DENTRO_DO_LIMITE           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-012 │ aprovado         │ 47,20    │ DENTRO_DO_LIMITE           │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-013 │ recusado         │ 0,00     │ SEM_NOTA_FISCAL            │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ d-014 │ aprovado_parcial │ 60,00    │ LIMITE_DIARIO              │
  ├───────┼──────────────────┼──────────┼────────────────────────────┤
  │ Total │                  │ 815,43   │                            │
  └───────┴──────────────────┴──────────┴────────────────────────────┘

  10. O que fica em aberto

  Decididos, com ressalva:
  - A conciliação de estorno com a despesa original está fora de escopo
    (AMB-011).
  - A leitura das diárias depende de texto livre, só em algarismos (AMB-003).
  - O dia de saída do hotel não entra na cobertura de viagem (AMB-009).
  - Dois gastos reais idênticos podem ser tratados como duplicata (AMB-004).
  - Estadias sobrepostas não são verificadas entre si (RN-011).
  - id repetido não é verificado.

  Provisórios, ainda não decididos por você:
  - Estorno de hospedagem (valor negativo) não conta como cobertura de viagem.
    Valor zero conta.
  - Em "0 noites e 2 diarias", vale só a primeira ocorrência, então N = 1.

  ---

  DECISIONS.md (proposta, versão 2)

  D-003 — Fechamento das lacunas da primeira proposta de spec · 2026-12-06

  Gatilho: a primeira proposta de spec.md incluiu oito decisões que o agente
  preencheu sem aprovação do usuário. O usuário as identificou na revisão e as
  decidiu em três grupos: dados da entrada, hospedagem e viagem, e comparações,
  motivo e escopo.

  O que mudou na spec: campos obrigatórios (id, data, categoria, valor);
  fornecedor opcional e sem duplicata quando ausente; competência divergente
  definida por inicio e fim; lista vazia válida; valor zero comum; leitura das
  diárias só em algarismos e com cada hospedagem isolada; hospedagem inválida
  fora da cobertura de viagem, e recusada por período dentro dela; fornecedor
  sem diferenciar maiúsculas; categoria sem acentos; motivo obrigatório, com o
  código DENTRO_DO_LIMITE; quatro itens de escopo negativo mantidos. Afeta
  RN-001, RN-003, RN-008, RN-009, RN-011, AMB-004, AMB-009, AMB-010, AMB-014 e
  AMB-015.

  Por quê: evitar requisito inventado pelo agente. Uma decisão provisória na
  spec é regra de negócio que ninguém aprovou.

  O que isso invalidou: só o texto da primeira proposta. Ainda não havia spec
  gravada, código, testes nem tasks.

  Tasks afetadas: nenhuma. tasks.md ainda é esqueleto.

  Custo: 11 decisões em três grupos, na mesma sessão.

  D-002 — Refinamento da A4: duplicata entre despesas elegíveis · 2026-12-06

  Gatilho: ao decidir a ordem das regras (A13), percebi que "a primeira
  ocorrência é mantida" recusaria a cópia que tem nota fiscal só porque a
  primeira, sem nota, foi recusada.

  O que mudou na spec: AMB-004 e RN-008 deixaram de dizer "primeira ocorrência
  mantida" e passaram a dizer "primeira ocorrência elegível mantida". A
  comparação é feita só entre despesas que passaram nas RN-003 a RN-007.

  Por quê: recusar uma cópia com nota por causa de uma cópia anterior sem nota
  não tem apoio no texto do RH.

  O que isso invalidou: só a leitura inicial da A4. Ainda não havia código,
  testes nem tasks.

  Tasks afetadas: nenhuma. tasks.md ainda é esqueleto.

  Custo: uma decisão, na mesma sessão.

  D-001 — Decisões iniciais da política (A1 a A15) · 2026-12-06

  Gatilho: a Fase 0 identificou as ambiguidades da política, e elas foram
  decididas uma a uma pelo usuário nas sessões
  docs/sessions/03-decisoes-politica.md e docs/sessions/04-decisoes-finais.md.

  O que mudou na spec: a spec.md era esqueleto e passa à v1.0, com RN-001 a
  RN-013 e AMB-001 a AMB-015.

  Por quê: a política tem ambiguidades de unidade de aplicação, fronteira e dado
  ausente, e a spec é onde elas são resolvidas.

  O que isso invalidou: nada. Não havia código, testes nem decisões anteriores.

  Tasks afetadas: nenhuma ainda. As tasks serão criadas depois da aprovação da
  spec e do plano.

  Custo: 15 decisões em duas sessões.

  ---

  Para o seu relatório

  O fato de eu ter introduzido oito decisões provisórias na primeira proposta e
  você ter pego é um caso concreto para a seção de Discernimento. A evidência
  está nas sessões exportadas. A redação é sua, e eu não escrevo reflexões
  pessoais por você.

  Próximos passos, depois da sua aprovação

  1. Eu gravo spec.md e DECISIONS.md com as correções que você pedir.
  2. Dois commits documentais:
     - docs(spec): adiciona sessões 02 a 04 da fase de decisões
     - docs(spec): registra decisões da política e versão 1.0 da spec
  3. Passo ao plan.md e ao tasks.md, também para revisão antes de implementar.

  Decisões que preciso de você

  1. As duas bordas provisórias: estorno de hospedagem e "0 noites e 2 diarias".
     Confirma como estão?
  2. O texto da spec e do DECISIONS tem alguma correção?
  3. Os dois commits propostos estão bem?

> A proposta está quase pronta, mas ainda há quatro pontos de contrato para
  fechar antes de gravar:

  - estorno de hospedagem não cria cobertura de viagem;
  - em “0 noites e 2 diarias”, a primeira ocorrência vale e resulta em N=1;
  - o que acontece na saída quando colaborador está ausente;
  - como representar id ou categoria ausentes em um item DADO_INVALIDO.

  Apresente opções e recomendações para esses quatro pontos. Não grave arquivos
  nem faça commits ainda.

● Nenhum arquivo foi gravado e não houve commit. Seus pontos 1 e 2 já estão
  escritos como as recomendações que eu tinha dado. Mesmo assim, apresento os
  quatro com opções, para você fechar cada um.

  1. Estorno de hospedagem e cobertura de viagem

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ Estorno de hospedagem (valor negativo) não cobre dias de viagem. │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Conta como qualquer hospedagem.                                  │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Exemplo: um estorno de −480,00 "Hotel, 2 diarias" em 14/07, sem nenhuma
  hospedagem positiva.
  - A: os dias 14 e 15/07 continuam com limite base (60 e 80).
  - B: esses dias passam a ter limite ampliado (90 e 120) por causa de um
    reembolso.

  Recomendo A. Um estorno desfaz uma despesa e não prova uma estadia. Se a
  hospedagem original existe, ela já cobre os dias. Valor zero continua contando
  como hospedagem normal.

  2. "0 noites e 2 diarias"

  ┌───────┬─────────────────────────────────────────┬───────────────────────┐
  │ Opção │                  Regra                  │ Resultado, com 480,00 │
  │       │                                         │         e nota        │
  ├───────┼─────────────────────────────────────────┼───────────────────────┤
  │ A     │ Vale só a primeira ocorrência. Como ela │ Teto 250, paga 250,00 │
  │       │  é 0, N = 1.                            │                       │
  ├───────┼─────────────────────────────────────────┼───────────────────────┤
  │ B     │ Vale a primeira ocorrência com número   │ N = 2, teto 500, paga │
  │       │ maior ou igual a 1.                     │  480,00               │
  └───────┴─────────────────────────────────────────┴───────────────────────┘

  "2 diarias e 0 noites" dá N = 2 nas duas opções.

  Recomendo A. É a leitura mais literal do que você aprovou: "com vários números
  vale o primeiro" e "0 não conta, então N = 1". A regra continua simples, sem
  busca condicional.

  3. Saída quando o colaborador está ausente

  Na entrada, colaborador é só informativo e opcional. A saída tem
  colaborador_id. Se faltar colaborador ou o id dele:

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ colaborador_id sai presente, com valor nulo.                     │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ O campo colaborador_id é omitido.                                │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ C     │ colaborador.id passa a ser obrigatório, e a falta dele vira erro │
  │       │  estrutural.                                                     │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Recomendo A. O formato da saída fica sempre igual, e quem lê não precisa
  tratar "campo ausente" como caso especial. C criaria um erro estrutural que
  você não aprovou. B deixa o formato variável. competencia sai sempre presente,
  porque sem ela é erro estrutural.

  4. Item DADO_INVALIDO com id ou categoria ausente

  Na saída cada despesa é identificada pelo id e traz categoria. Com id ausente,
  não há como saber qual item é qual, e vários itens sem id seriam
  indistinguíveis.

  4a. Como identificar um item sem id.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ A     │ id sai nulo, e todo item passa a ter um campo posicao (1, 2, 3…, │
  │       │  a posição na lista de entrada).                                 │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ id sai nulo, sem campo novo. O leitor deduz a posição pela       │
  │       │ ordem.                                                           │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ C     │ O sistema inventa um id ("item-3").                              │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Recomendo A. É um campo a mais, determinístico, que dá rastreabilidade sem
  inventar valores. C criaria um id que parece real e pode colidir com um
  existente. Isso acrescenta um campo ao formato de saída que você aprovou na
  A14. Se preferir manter o formato fechado, escolha B.

  4b. O que sai nos campos ausentes ou inválidos.

  ┌───────┬──────────────────────────────────────────────────────────────────┐
  │ Opção │                              Regra                               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │       │ Campos ausentes ou inválidos saem nulos. valor_considerado sai   │
  │ A     │ nulo, e valor_aprovado sai 0,00. A mensagem do motivo diz qual   │
  │       │ campo falhou ("Campo obrigatório ausente: valor").               │
  ├───────┼──────────────────────────────────────────────────────────────────┤
  │ B     │ Campos inválidos repetem o valor original recebido.              │
  └───────┴──────────────────────────────────────────────────────────────────┘

  Recomendo A. Repetir um valor inválido (por exemplo, o texto "abc" no lugar de
  um número) quebraria o tipo do campo na saída. A categoria, quando existe,
  sai normalizada, mesmo no item inválido.

  O que muda na proposta, conforme sua escolha

  - RN-009: o estorno de hospedagem sai da cobertura (ponto 1).
  - RN-011: a regra da primeira ocorrência (ponto 2).
  - Seção 4: colaborador_id nulo (ponto 3). posicao e os nulos nos itens
    inválidos (ponto 4).
  - RN-001 e seção 7: casos de borda novos.
  - Seção 10: as duas bordas provisórias saem de "ainda não decididas".

  Suas escolhas

  1. Ponto 1: A ou B?
  2. Ponto 2: A ou B?
  3. Ponto 3: A, B ou C?
  4. Ponto 4a: A, B ou C? Ponto 4b: A ou B?

  Se concordar com tudo, basta dizer "confirmo as recomendações dos quatro
  pontos". Depois eu atualizo a proposta, ainda sem gravar nada.

> Confirmo as recomendações dos quatro pontos.

● Registrado: as recomendações dos quatro pontos estão aprovadas. Nenhum arquivo
  foi gravado e não houve commit.

  Em vez de reenviar a spec inteira, mostro só o que muda em relação à versão 2.
  Todo o resto fica como na versão 2, o que a mantém revisável.

  Uma correção de contagem: foram 13 escolhas nos três grupos, e não 11 como eu
  disse antes. Elas e as 5 desta rodada final entram no DECISIONS.md.

  Mudanças na spec.md

  Seção 4, saída

  ┌───────────────────────────┬──────────────────────────────────────────────┐
  │           Campo           │               Novo significado               │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ colaborador_id            │ Repetido da entrada. Nulo quando o           │
  │                           │ colaborador ou o id dele estiver ausente.    │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │                           │ Novo. Posição da despesa na lista de         │
  │ itens[].posicao           │ entrada, começando em 1. Presente em todo    │
  │                           │ item.                                        │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ itens[].id                │ Identificação da despesa. Nulo quando        │
  │                           │ ausente na entrada.                          │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ itens[].categoria         │ Categoria normalizada. Nula quando ausente.  │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ itens[].valor_lancado     │ Valor original. Nulo quando ausente ou       │
  │                           │ inválido.                                    │
  ├───────────────────────────┼──────────────────────────────────────────────┤
  │ itens[].valor_considerado │ Valor após o arredondamento. Nulo quando o   │
  │                           │ valor está ausente ou inválido.              │
  └───────────────────────────┴──────────────────────────────────────────────┘

  Item DADO_INVALIDO: o status é recusado, valor_aprovado é 0,00, e a mensagem
  do motivo diz qual campo falhou (por exemplo, "Campo obrigatório ausente:
  valor").

  No exemplo da seção, cada item ganha posicao: d-001 = 1, d-002 = 2, d-012 = 3.

  RN-001, acréscimo

  - Regra: no item inválido, id, categoria, valor_lancado e valor_considerado
    ausentes ou inválidos saem nulos. A categoria, quando existe, sai
    normalizada. colaborador_id sai nulo quando o colaborador ou o id dele
    falta, e o cálculo segue normalmente.
  - Aceite: dois itens sem id na mesma entrada continuam distinguíveis pela
    posicao. Um item com valor "abc" sai com valor_lancado e valor_considerado
    nulos.

  RN-009, frase final e aceite

  - Regra: "Não contam hospedagem DADO_INVALIDO nem estorno de hospedagem (valor
    negativo). Valor zero conta." (Sem a marca de provisório.)
  - Aceite, acréscimo: um estorno de −480,00 "Hotel, 2 diarias" em 14/07, sem
    hospedagem positiva, não cobre 14 e 15/07. Os limites seguem os da base.

  RN-011, regra e aceite

  - Regra: vale somente a primeira ocorrência de número em algarismos seguido de
    "diária(s)" ou "noite(s)". Se esse número for 0, ou se não houver
    ocorrência, N = 1. Nenhuma outra ocorrência é considerada.
  - Aceite, acréscimo: "0 noites e 2 diarias" com 480,00 e nota gera N = 1 e
    paga 250,00. "2 diarias e 0 noites" gera N = 2.

  Seção 6, linhas ajustadas

  - AMB-014: "Seção 4. Quatro status, motivo sempre presente e posição em todo
    item. O enunciado pede que cada decisão seja justificada."
  - AMB-015: acrescenta "Os campos inválidos saem nulos".

  Seção 7, linhas novas

  ┌─────────────────────────────┬────────────────────────────┬─────────────┐
  │            Caso             │   Comportamento esperado   │    Regra    │
  ├─────────────────────────────┼────────────────────────────┼─────────────┤
  │ Colaborador ou              │ colaborador_id nulo,       │ RN-001      │
  │ colaborador.id ausente      │ cálculo normal             │             │
  ├─────────────────────────────┼────────────────────────────┼─────────────┤
  │ Item sem id                 │ id nulo, identificado pela │ RN-001      │
  │                             │  posicao                   │             │
  ├─────────────────────────────┼────────────────────────────┼─────────────┤
  │ valor não numérico          │ Recusado, valores nulos    │ RN-001      │
  ├─────────────────────────────┼────────────────────────────┼─────────────┤
  │ Estorno de hospedagem       │ Não cobre dias de viagem   │ RN-004,     │
  │                             │                            │ RN-009      │
  ├─────────────────────────────┼────────────────────────────┼─────────────┤
  │ "0 noites e 2 diarias"      │ N = 1                      │ RN-011      │
  ├─────────────────────────────┼────────────────────────────┼─────────────┤
  │ "2 diarias e 0 noites"      │ N = 2                      │ RN-011      │
  └─────────────────────────────┴────────────────────────────┴─────────────┘

  Seção 9, critério novo

  - [ ] Todo item tem posicao, e a posição acompanha a ordem da entrada.

  Seção 10

  - Provisórios, ainda não decididos: nenhum.
  - Os itens decididos com ressalva continuam como estão.

  Mudanças no DECISIONS.md

  A entrada D-003 muda assim:
  - Gatilho: "o usuário as decidiu em três grupos e numa rodada final de quatro
    pontos de contrato".
  - O que mudou na spec: acrescento estorno de hospedagem fora da cobertura,
    primeira ocorrência das diárias, colaborador_id nulo, e posicao e campos
    nulos nos itens inválidos.
  - Custo: "13 escolhas em três grupos e 5 na rodada final de contrato".

  D-002 e D-001 ficam como na versão 2.

  Pendências antes de gravar

  A spec está sem nenhuma decisão provisória. Falta só a sua autorização.

  1. Posso gravar spec.md e DECISIONS.md com estas mudanças? Eu não faço commit
     nesta etapa.
  2. Depois você revisa os dois arquivos no editor. Só depois eu faço os dois
     commits propostos:
     - docs(spec): adiciona sessões 02 a 04 da fase de decisões
     - docs(spec): registra decisões da política e versão 1.0 da spec

  Quando você autorizar, grave esta sessão com /export como 05-.... Eu aviso no
  momento certo.

> Pode gravar spec.md e DECISIONS.md com essas decisões. Não faça commit ainda.

  Read 2 files (ctrl+o to expand)

● Write(specs\001-motor-reembolso\spec.md)
  ⎿  Added 274 lines, removed 42 lines
      1  # Spec — Motor de Cálculo de Reembolso
      2 
      3 -**Versão:** 1.0 · **Status:** rascunho · **Última alteração:** `
        -<data>`                                                         
      3 +**Versão:** 1.0 · **Status:** decisões aprovadas, em revisão fin
        +al do texto · **Última alteração:** 2026-12-06                  
      4 
      5  > **Regra de ouro deste arquivo:** ele descreve o QUÊ e o PORQUÊ
         . Nenhuma linha
      6 -> aqui pode citar linguagem, biblioteca, classe, função ou estru
        -tura de pasta.                                                  
      6 +> aqui cita linguagem, biblioteca, classe, função ou estrutura d
        +e pastas.                                                       
      7  > Se apareceu solução, o lugar dela é o `plan.md`.
      8  >
      9  > **Teste de aceitação da própria spec:** uma pessoa que nunca v
         iu o projeto
     ...
       13 
       14  ## 1. Problema
       15 
       16 -<Duas ou três frases. Quem sofre hoje, com o quê, e por quê is
          -so custa caro.>                                               
       16 +Hoje o financeiro confere, numa planilha, cada despesa de cada
          + colaborador contra a política de reembolso, item por item. O 
          +processo é lento, e a política (v3) é ambígua, então analistas
          + diferentes decidem de forma diferente.                       
       17 
       18  ## 2. Objetivo
       19 
       20 -<Uma frase. O que passa a ser verdade quando isto existir.>   
       20 +Dado o conjunto de despesas de um colaborador num período, o s
          +istema informa quanto é reembolsável em cada despesa, o motivo
          + da decisão e o total reembolsável. Ele segue a política v3 co
          +m as interpretações da seção 6.                               
       21 
       22  ## 3. Fora de escopo
       23 
       24 -<Lista explícita. Este bloco vale ponto: ele impede o agente d
          -e inventar feature                                            
       25 -e impede você de mover a trave depois.>                       
       24 +- Não concilia estorno com a despesa original (AMB-011).      
       25 +- Não considera dia da semana nem o texto da descrição, exceto
          + a quantidade de diárias de hospedagem (AMB-012, AMB-003).    
       26 +- Não reconhece sinônimos de categoria, nem acentuação ou sepa
          +radores diferentes. Só ignora maiúsculas e espaços nas pontas 
          +(AMB-010).                                                    
       27 +- Não verifica a autenticidade da nota fiscal. Usa só o indica
          +dor de presença.                                              
       28 +- Processa um colaborador e um período por execução.          
       29 +- Não paga, não aprova manualmente e não integra com sistemas 
          +financeiros.                                                  
       30 +- Não altera os limites da política. Os valores são os da v3. 
       31 
       27 -- Não faz `<...>`                                             
       28 -- Não faz `<...>`                                             
       29 -                                                              
       32  ## 4. Entrada e saída
       33 
       34 +O sistema é acionado por um comando de cálculo que recebe um a
          +rquivo de entrada e produz um arquivo de resultado.           
       35 +                                                              
       36  **Entrada:** conforme `exemplos/despesas-exemplo.json`. Campos
            e significado:
       37 
       38  | Campo | Tipo | Significado | Obrigatório |
       39  |---|---|---|---|
       36 -| | | | |                                                     
       40 +| `colaborador` (`id`, `nome`, `centro_custo`) | texto | Ident
          +ificação, só informativa | não |                              
       41 +| `periodo.competencia` | texto `AAAA-MM` | Mês de competência
          + | sim |                                                      
       42 +| `periodo.inicio`, `periodo.fim` | data | Limites do período,
          + inclusivos | sim |                                           
       43 +| `despesas` | lista | Despesas do período. Pode ser vazia | s
          +im |                                                          
       44 +| `despesas[].id` | texto | Identifica a despesa no resultado 
          +| sim |                                                       
       45 +| `despesas[].data` | data | Data da despesa. Vale como data d
          +e lançamento | sim |                                          
       46 +| `despesas[].categoria` | texto | Categoria da despesa | sim 
          +|                                                             
       47 +| `despesas[].descricao` | texto | Usada só para ler a quantid
          +ade de diárias | não (ausente = vazio) |                      
       48 +| `despesas[].fornecedor` | texto | Usado só na detecção de du
          +plicata | não (ausente = a despesa nunca é duplicata) |       
       49 +| `despesas[].valor` | número | Valor em reais. Negativo é est
          +orno. Aceita mais de 2 casas | sim |                          
       50 +| `despesas[].tem_nota_fiscal` | verdadeiro/falso | Indica a p
          +resença de nota fiscal | não (ausente = falso) |              
       51 
       52  **Saída:** definida por mim. Estrutura e significado de cada c
           ampo:
       53 
       40 -| Campo | Tipo | Significado |                                
       41 -|---|---|---|                                                 
       42 -| | | |                                                       
       54 +| Campo | Significado |                                       
       55 +|---|---|                                                     
       56 +| `colaborador_id` | Repetido da entrada. Nulo quando o colabo
          +rador ou o `id` dele está ausente |                           
       57 +| `competencia` | Repetida da entrada |                       
       58 +| `total_reembolsavel` | Soma dos `valor_aprovado`, com 2 casa
          +s |                                                           
       59 +| `itens[]` | Uma entrada por despesa, na mesma ordem da entra
          +da |                                                          
       60 +| `itens[].posicao` | Posição da despesa na lista de entrada, 
          +começando em 1. Presente em todo item |                       
       61 +| `itens[].id` | Identificação da despesa. Nulo quando ausente
          + na entrada |                                                 
       62 +| `itens[].categoria` | Categoria já normalizada. Nula quando 
          +ausente |                                                     
       63 +| `itens[].valor_lancado` | Valor original. Nulo quando ausent
          +e ou inválido |                                               
       64 +| `itens[].valor_considerado` | Valor após o arredondamento a 
          +2 casas. Nulo quando o valor está ausente ou inválido |       
       65 +| `itens[].valor_aprovado` | Valor reembolsável do item |     
       66 +| `itens[].status` | `aprovado`, `aprovado_parcial`, `recusado
          +` ou `ignorado` |                                             
       67 +| `itens[].motivo` | Sempre presente: `codigo`, `mensagem` e `
          +regra` |                                                      
       68 +| `itens[].detalhes` | Quando aplicável: `limite_aplicado`, `d
          +ia_de_viagem`, `diarias_consideradas` |                       
       69 
       44 -<Cole um exemplo de saída para uma entrada pequena. Vale mais 
          -que três parágrafos.>                                         
       70 +**Status:**                                                   
       71 +- `aprovado`: o aprovado é igual ao considerado (inclusive 0,0
          +0 para valor zero).                                           
       72 +- `aprovado_parcial`: 0 < aprovado < considerado.             
       73 +- `recusado`: o aprovado é 0,00 por uma regra de recusa.      
       74 +- `ignorado`: estorno.                                        
       75 
       76 +**Item `DADO_INVALIDO`:** o status é `recusado`, `valor_aprova
          +do` é 0,00, e a mensagem do motivo diz qual campo falhou (por 
          +exemplo, "Campo obrigatório ausente: valor").                 
       77 +                                                              
       78 +**Códigos de motivo:**                                        
       79 +- `DENTRO_DO_LIMITE` (RN-010 ou RN-011)                       
       80 +- `DADO_INVALIDO` (RN-001)                                    
       81 +- `ESTORNO_IGNORADO` (RN-004)                                 
       82 +- `CATEGORIA_FORA_DA_POLITICA` (RN-005)                       
       83 +- `FORA_DO_PERIODO` (RN-006)                                  
       84 +- `SEM_NOTA_FISCAL` (RN-007)                                  
       85 +- `DUPLICATA` (RN-008)                                        
       86 +- `LIMITE_DIARIO` (RN-010, parcial)                           
       87 +- `LIMITE_DIARIO_ESGOTADO` (RN-010, recusado)                 
       88 +- `LIMITE_HOSPEDAGEM` (RN-011, parcial)                       
       89 +                                                              
       90 +**Erro estrutural:** nenhum resultado é produzido, a execução 
          +termina indicando falha e informa o problema encontrado.      
       91 +                                                              
       92 +**Exemplo:** três despesas de alimentação, em 03/07 e 18/07, s
          +em outras despesas nesses dias.                               
       93 +                                                              
       94 +```json                                                       
       95 +{ "colaborador_id": "c-0417", "competencia": "2026-07", "total
          +_reembolsavel": 107.20,                                       
       96 +  "itens": [                                                  
       97 +    { "posicao": 1, "id": "d-001", "categoria": "alimentacao",
       98 +      "valor_lancado": 72.50, "valor_considerado": 72.50,     
       99 +      "valor_aprovado": 60.00, "status": "aprovado_parcial",  
      100 +      "motivo": { "codigo": "LIMITE_DIARIO", "regra": "RN-010"
          +,                                                             
      101 +                  "mensagem": "Excedente de 12,50 cortado ao l
          +imite diário de 60,00" },                                     
      102 +      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem":
          + false } },                                                   
      103 +    { "posicao": 2, "id": "d-002", "categoria": "alimentacao",
      104 +      "valor_lancado": 38.00, "valor_considerado": 38.00,     
      105 +      "valor_aprovado": 0.00, "status": "recusado",           
      106 +      "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "regra":
          + "RN-010",                                                    
      107 +                  "mensagem": "Limite diário de alimentação já
          + consumido" } },                                              
      108 +    { "posicao": 3, "id": "d-012", "categoria": "alimentacao",
      109 +      "valor_lancado": 47.20, "valor_considerado": 47.20,     
      110 +      "valor_aprovado": 47.20, "status": "aprovado",          
      111 +      "motivo": { "codigo": "DENTRO_DO_LIMITE", "regra": "RN-0
          +10",                                                          
      112 +                  "mensagem": "Valor dentro do limite diário d
          +e 60,00" } } ] }                                              
      113 +```                                                           
      114 +                                                              
      115  ## 5. Regras de negócio
      116 
      117  Cada regra recebe um ID (`RN-001`, ...). As tasks vão referenc
           iar esses IDs.
      118 
       50 -### RN-001 — <nome da regra>                                  
      119 +### RN-001 — Validação da entrada                             
      120 
       52 -**Regra:** <enunciado sem ambiguidade>                        
       53 -**Origem:** política do RH, item `<n>`                        
       54 -**Aceite:** <como verificar que está implementada — normalment
          -e um caso concreto com números>                               
      121 +**Regra:**                                                    
      122 +- **Erros estruturais** abortam tudo: arquivo ilegível ou malf
          +ormado; `periodo` ausente; `competencia` fora do formato `AAAA
          +-MM`; `inicio` ou `fim` ausentes ou inválidos; `inicio` poster
          +ior a `fim`; o mês de `inicio` ou o de `fim` diferente de `com
          +petencia`; `despesas` ausente. Uma lista vazia é válida e gera
          + total 0,00, sem itens.                                       
      123 +- **Erros de item** recusam só o item (`DADO_INVALIDO`) e os d
          +emais seguem: `id`, `data`, `categoria` ou `valor` ausente; `v
          +alor` não numérico; `data` inválida.                          
      124 +- Um item `DADO_INVALIDO` não entra em nenhum cálculo (limites
          +, duplicata, viagem).                                         
      125 +- No item inválido, `id`, `categoria`, `valor_lancado` e `valo
          +r_considerado` ausentes ou inválidos saem nulos. A categoria, 
          +quando existe, sai normalizada. O colaborador ausente, ou sem 
          +`id`, gera `colaborador_id` nulo, e o cálculo segue normalment
          +e.                                                            
      126 
       56 -### RN-002 — ...                                              
      127 +**Origem:** decisão AMB-015 (a política não trata entrada invá
          +lida).                                                        
      128 +**Aceite:** um item sem `valor` é recusado e os outros são cal
          +culados. `competencia` "2026-08" com período de julho aborta. 
          +`despesas` vazia gera total 0,00. Dois itens sem `id` na mesma
          + entrada continuam distinguíveis pela `posicao`. Um item com `
          +valor` "abc" sai com `valor_lancado` e `valor_considerado` nul
          +os.                                                           
      129 
       58 ----                                                           
      130 +### RN-002 — Arredondamento na entrada                        
      131 
       60 -## 6. Ambiguidades identificadas e decisões                   
      132 +**Regra:** `valor_considerado` é o valor lançado arredondado a
          + 2 casas, meio para cima. Todas as regras usam o valor conside
          +rado.                                                         
      133 +**Origem:** decisão AMB-008 (a política não trata casas decima
          +is).                                                          
      134 +**Aceite:** 33,333 → 33,33 (d-011). 10,005 → 10,01. 100,004 → 
          +100,00.                                                       
      135 
       62 -> **Esta seção é o coração da spec e vale a maior parte dos 25
          - pontos do critério 1.**                                      
       63 -> Uma ambiguidade que você resolveu no código sem registrar aq
          -ui conta como                                                 
       64 -> não resolvida.                                              
      136 +### RN-003 — Normalização de categoria                        
      137 
       66 -### AMB-001 — <o que a política deixou em aberto>             
      138 +**Regra:** a categoria é comparada ignorando maiúsculas e espa
          +ços nas pontas, e nada além disso. As categorias reconhecidas 
          +são `alimentacao`, `transporte_urbano` e `hospedagem`.        
      139 +**Origem:** política do RH, item 9; decisão AMB-010.          
      140 +**Aceite:** `ALIMENTACAO` (d-014) é tratada como `alimentacao`
          +. `alimentação`, com acento, não é reconhecida.               
      141 
       68 -**Texto original do RH:** "<citação literal>"                 
       69 -**O que não está claro:** <as duas ou mais leituras possíveis>
       70 -**Decisão:** <o que o sistema faz>                            
       71 -**Justificativa:** <por quê — uma linha; critério de negócio, 
          -não de conveniência técnica>                                  
       72 -**Regra afetada:** RN-00X                                     
      142 +### RN-004 — Estorno                                          
      143 
       74 -### AMB-002 — ...                                             
      144 +**Regra:** valor considerado negativo → `ignorado`, aprovado 0
          +,00, `ESTORNO_IGNORADO`. Não afeta limites, duplicatas nem tot
          +al.                                                           
      145 +**Origem:** decisão AMB-011 (a política não trata valor negati
          +vo).                                                          
      146 +**Aceite:** d-009 vale 0,00 e o total não muda.               
      147 
       76 -<A política tem no mínimo oito. Se você achou menos, releia   
       77 -`exemplos/despesas-exemplo.json` — cada item daquele arquivo e
          -xiste por um motivo.>                                         
      148 +### RN-005 — Categoria fora da política                       
      149 
      150 +**Regra:** categoria não reconhecida → `recusado`, `CATEGORIA_
          +FORA_DA_POLITICA`.                                            
      151 +**Origem:** política do RH, item 9; decisão AMB-010.          
      152 +**Aceite:** d-005 (`coworking`, 89,00) é recusado.            
      153 +                                                              
      154 +### RN-006 — Período de competência                           
      155 +                                                              
      156 +**Regra:** a despesa só segue se `inicio ≤ data ≤ fim`, com ex
          +tremos inclusivos. Caso contrário, `recusado`, `FORA_DO_PERIOD
          +O`.                                                           
      157 +**Origem:** política do RH, item 7; decisão AMB-007.          
      158 +**Aceite:** d-008 (15/04) é recusado. d-014 (31/07) é aceito. 
          +Uma despesa em 01/07 é aceita.                                
      159 +                                                              
      160 +### RN-007 — Nota fiscal                                      
      161 +                                                              
      162 +**Regra:** se o valor considerado for maior que 100,00 e não h
          +ouver nota (ausente = falso), a despesa é `recusada` integralm
          +ente, `SEM_NOTA_FISCAL`.                                      
      163 +**Origem:** política do RH, item 5; decisões AMB-005 e AMB-006
          +.                                                             
      164 +**Aceite:** d-003 (100,00) segue sem nota. d-004 (100,01) e d-
          +013 (690,00) são recusados. 100,01 com nota segue.            
      165 +                                                              
      166 +### RN-008 — Duplicatas                                       
      167 +                                                              
      168 +**Regra:** são duplicatas as despesas de mesma data, mesma cat
          +egoria, mesmo fornecedor (ignorando maiúsculas e espaços nas p
          +ontas) e mesmo valor considerado. A descrição e o `id` não con
          +tam. A comparação é feita **só entre despesas elegíveis** (que
          + passaram nas RN-003 a RN-007). A primeira, na ordem da entrad
          +a, é mantida. As seguintes são `recusadas`, `DUPLICATA`, com a
          + mensagem citando o `id` mantido. Uma despesa sem `fornecedor`
          + não participa da detecção: nunca é duplicata nem torna outra 
          +duplicata.                                                    
      169 +**Origem:** política do RH, item 8; decisão AMB-004.          
      170 +**Aceite:** d-007 é recusado como duplicata de d-006. Com três
          + cópias idênticas, as duas últimas são recusadas. Se a primeir
          +a cópia (acima de 100,00) não tem nota e a segunda tem, a prim
          +eira é recusada por falta de nota e a segunda é paga. "Bistro 
          +Central" e "bistro central" são o mesmo fornecedor. Duas despe
          +sas iguais sem fornecedor não são duplicatas.                 
      171 +                                                              
      172 +### RN-009 — Dias de viagem                                   
      173 +                                                              
      174 +**Regra:** um dia é de viagem quando é coberto por uma despesa
          + de hospedagem. A cobertura vai da data da despesa por N dias 
          +consecutivos, contando a própria data. N vem da RN-011. Conta 
          +qualquer hospedagem de categoria reconhecida, **mesmo se for r
          +ecusada**, inclusive por `FORA_DO_PERIODO`, cuja cobertura pod
          +e alcançar dias do período. Não contam hospedagem `DADO_INVALI
          +DO` nem estorno de hospedagem (valor negativo). Valor zero con
          +ta.                                                           
      175 +**Origem:** política do RH, item 6; decisão AMB-009.          
      176 +**Aceite:** d-010 cobre 14 e 15/07. Em 16/07, o dia de saída, 
          +vale o limite base. d-013 cobre 22 a 24/07 mesmo recusada. Uma
          + hospedagem de 30/06 com 3 diárias, recusada por período, cobr
          +e 01 e 02/07. Uma hospedagem sem valor não cobre nada. Um esto
          +rno de −480,00 "Hotel, 2 diarias" em 14/07, sem hospedagem pos
          +itiva, não cobre 14 e 15/07: os limites seguem os da base.    
      177 +                                                              
      178 +### RN-010 — Limite diário de alimentação e transporte        
      179 +                                                              
      180 +**Regra:** o limite base é 60,00 para alimentação e 80,00 para
          + transporte, por categoria e por dia. Em dia de viagem, os lim
          +ites são 90,00 e 120,00. Os itens elegíveis do dia consomem o 
          +saldo na ordem da entrada. Cada item recebe `min(valor conside
          +rado, saldo)`, e o saldo diminui do valor aprovado.           
      181 +- Aprovado igual ao considerado: `aprovado`, `DENTRO_DO_LIMITE
          +`.                                                            
      182 +- Aprovado menor que o considerado e maior que 0: `aprovado_pa
          +rcial`, `LIMITE_DIARIO`.                                      
      183 +- Aprovado 0 por falta de saldo: `recusado`, `LIMITE_DIARIO_ES
          +GOTADO`.                                                      
      184 +- Valor igual ao saldo é pago por inteiro.                    
      185 +                                                              
      186 +**Origem:** política do RH, itens 1, 2, 4 e 6; decisões AMB-00
          +1, AMB-002 e AMB-009.                                         
      187 +**Aceite:**                                                   
      188 +- 03/07: d-001 60,00 e d-002 0,00.                            
      189 +- 06/07: d-003 80,00.                                         
      190 +- d-014: 60,00.                                               
      191 +- d-011 (dia de viagem, limite 90): 33,33.                    
      192 +- d-006: 54,90.                                               
      193 +- d-012: 47,20.                                               
      194 +                                                              
      195 +### RN-011 — Hospedagem                                       
      196 +                                                              
      197 +**Regra:** N é lido da descrição. Vale **somente a primeira oc
          +orrência** de um número inteiro em algarismos seguido, com esp
          +aços opcionais, de "diária(s)" ou "noite(s)", sem diferenciar 
          +maiúsculas e acentos. Se esse número for 0, ou se não houver o
          +corrência, N = 1. Nenhuma outra ocorrência é considerada. O te
          +to é N × 250,00. Cada despesa é avaliada isoladamente, e a amp
          +liação de viagem não se aplica. Pago = `min(valor considerado,
          + teto)`. Sem corte: `aprovado`, `DENTRO_DO_LIMITE`. Com corte:
          + `aprovado_parcial`, `LIMITE_HOSPEDAGEM`.                     
      198 +**Origem:** política do RH, itens 3 e 4; decisão AMB-003.     
      199 +**Aceite:**                                                   
      200 +- d-010 ("2 diarias", 480,00): teto 500,00, pago por inteiro. 
      201 +- d-013 lê N = 3.                                             
      202 +- "Hotel, duas diárias" com 480,00 e nota: N = 1, pago 250,00.
      203 +- "0 noites": N = 1.                                          
      204 +- "0 noites e 2 diarias" com 480,00 e nota: N = 1, pago 250,00
          +.                                                             
      205 +- "2 diarias e 0 noites": N = 2.                              
      206 +- Derivado: 3 diárias por 800,00 com nota paga 750,00.        
      207 +- Duas hospedagens na mesma data têm, cada uma, o seu teto.   
      208 +                                                              
      209 +### RN-012 — Total                                            
      210 +                                                              
      211 +**Regra:** `total_reembolsavel` é a soma dos `valor_aprovado`,
          + com 2 casas.                                                 
      212 +**Origem:** decisão AMB-014.                                  
      213 +**Aceite:** o total do exemplo oficial é 815,43.              
      214 +                                                              
      215 +### RN-013 — Dia da semana e plantão                          
      216 +                                                              
      217 +**Regra:** o dia da semana e o texto da descrição, fora a leit
          +ura das diárias, não alteram nenhum cálculo.                  
      218 +**Origem:** decisão AMB-012 (a política é silenciosa).        
      219 +**Aceite:** d-012 (sábado, "plantao", 47,20) é pago por inteir
          +o.                                                            
      220 +                                                              
      221  ---
      222 
      223 +## 6. Ambiguidades identificadas e decisões                   
      224 +                                                              
      225 +> Cada decisão foi tomada pelo responsável do projeto. A justi
          +ficativa é de critério de negócio.                            
      226 +                                                              
      227 +| ID | Texto original do RH | O que não estava claro | Decisão
          + e justificativa | Regra |                                    
      228 +|---|---|---|---|---|                                         
      229 +| AMB-001 | "R$ 60 por dia" e "R$ 80 por dia" | Limite por des
          +pesa ou soma da categoria no dia | Soma da categoria por dia. 
          +O RH disse "por dia", e a soma impede o fracionamento. | RN-01
          +0 |                                                           
      230 +| AMB-002 | "reembolsadas parcialmente" | Cortar o excedente o
          +u recusar o item. Qual item absorve o corte | Corta o excedent
          +e, e os itens consomem o limite na ordem da entrada. É verific
          +ável item a item, como no processo manual. | RN-010 |         
      231 +| AMB-003 | "R$ 250 por diária" | A entrada não tem número de 
          +diárias | Lido da descrição, em algarismos. Sem número, vale 1
          + diária. A quantidade está na descrição, e a reserva segue a p
          +olítica literal. | RN-011 |                                   
      232 +| AMB-004 | "Duplicatas devem ser tratadas" | O que é duplicat
          +a e como tratar | Mesma data, categoria, fornecedor e valor, e
          +ntre despesas elegíveis. A primeira é paga e as demais são rec
          +usadas. Sem fornecedor, nunca é duplicata. "Tratar" costuma se
          +r pagar uma vez, e recusar a cópia com nota só porque a primei
          +ra não tinha seria duro. | RN-008 |                           
      233 +| AMB-005 | "acima de R$ 100" | Se 100,00 exige nota. Qual val
          +or se compara | Exige quando o valor da despesa é maior que 10
          +0,00, comparando o valor individual lançado. "Acima de" é lite
          +ral, e a nota é por despesa. | RN-007 |                       
      234 +| AMB-006 | "Nota fiscal é obrigatória" | O que fazer sem nota
          + | Recusa integral. "Obrigatória" é condição para reembolsar. 
          +| RN-007 |                                                    
      235 +| AMB-007 | "lançadas dentro do período de competência" | Qual
          + data. Extremos inclusivos. Qual campo define o período | `dat
          +a` é a de lançamento, `inicio`–`fim` define o período, extremo
          +s inclusivos, fora é recusado. É o único dado disponível. | RN
          +-006 |                                                        
      236 +| AMB-008 | Sem texto (d-011 = 33,333) | Quando e como arredon
          +dar | Na entrada, a 2 casas, meio para cima. Dinheiro vive em 
          +centavos. | RN-002 |                                          
      237 +| AMB-009 | "em viagem" | Não há campo de viagem | Dias cobert
          +os por hospedagem, inclusive recusada, exceto inválida e estor
          +no. A ampliação vale só para alimentação e transporte. A hospe
          +dagem é a única evidência, e ampliar a própria hospedagem seri
          +a circular. | RN-009, RN-010 |                                
      238 +| AMB-010 | "Categorias fora da política" | Maiúsculas e sinôn
          +imos (d-005, d-014) | Ignora maiúsculas e espaços nas pontas, 
          +sem sinônimos e sem acentos. Maiúsculas são formato, e sinônim
          +os seriam requisito inventado. | RN-003, RN-005 |             
      239 +| AMB-011 | Sem texto (d-009 = −45,00) | O que fazer com valor
          + negativo | Ignorado. Não é despesa e não tem vínculo com nenh
          +uma despesa original. | RN-004 |                              
      240 +| AMB-012 | Sem texto (d-012, sábado e plantão) | Se fim de se
          +mana ou plantão muda a regra | Não muda. Recusar seria inventa
          +r um requisito. | RN-013 |                                    
      241 +| AMB-013 | Sem texto | Ordem das regras quando mais de uma in
          +cide | Seção 8. A ordem decorre das decisões anteriores, com u
          +m só motivo por item. | Seção 8 |                             
      242 +| AMB-014 | Sem texto | Formato da saída | Seção 4. Quatro sta
          +tus, motivo sempre presente e posição em todo item. O enunciad
          +o pede que cada decisão seja justificada. | RN-012 |          
      243 +| AMB-015 | Sem texto | Entrada inválida | Erro estrutural abo
          +rta, erro de item recusa só o item, e os campos inválidos saem
          + nulos. Um item ruim não derruba o cálculo. | RN-001 |        
      244 +                                                              
      245 +---                                                           
      246 +                                                              
      247  ## 7. Casos de borda
      248 
       83 -| Caso | Entrada | Comportamento esperado | Regra |           
       84 -|---|---|---|---|                                             
       85 -| | | | |                                                     
      249 +| Caso | Comportamento esperado | Regra |                     
      250 +|---|---|---|                                                 
      251 +| Valor exatamente 100,00 sem nota (d-003) | Segue | RN-007 | 
      252 +| Valor 100,01 sem nota (d-004) | Recusado | RN-007 |         
      253 +| 100,004 sem nota | Vira 100,00 e segue | RN-002, RN-007 |   
      254 +| Valor igual ao saldo do dia | Pago por inteiro | RN-010 |   
      255 +| Data igual a `inicio` ou `fim` (d-014) | Dentro do período |
          + RN-006 |                                                     
      256 +| Dois itens que passam do limite (d-001, d-002) | 60,00 e 0,0
          +0 | RN-010 |                                                  
      257 +| Três cópias idênticas | A primeira é mantida e as duas outra
          +s são `DUPLICATA` | RN-008 |                                  
      258 +| Primeira cópia sem nota e segunda com nota (acima de 100,00)
          + | Segunda paga | RN-007, RN-008 |                            
      259 +| Fornecedor diferente só em maiúsculas | Mesmo fornecedor | R
          +N-008 |                                                       
      260 +| Duas despesas iguais sem fornecedor | Não são duplicatas | R
          +N-008 |                                                       
      261 +| `tem_nota_fiscal` ausente | Vale falso | RN-007 |           
      262 +| Categoria em maiúsculas (d-014) | Normalizada | RN-003 |    
      263 +| Categoria com acento | Fora da política | RN-003, RN-005 |  
      264 +| Hospedagem sem número de diárias, ou "0 noites", ou "duas di
          +árias" | N = 1 | RN-011 |                                     
      265 +| "0 noites e 2 diarias" | N = 1 | RN-011 |                   
      266 +| "2 diarias e 0 noites" | N = 2 | RN-011 |                   
      267 +| Duas hospedagens no mesmo dia | Cada uma com o seu teto | RN
          +-011 |                                                        
      268 +| Despesa em 16/07, dia de saída do hotel | Limite base | RN-0
          +09 |                                                          
      269 +| Hospedagem recusada, inclusive fora do período | Ainda cobre
          + dias de viagem | RN-009 |                                    
      270 +| Hospedagem `DADO_INVALIDO` | Não cobre nada | RN-001, RN-009
          + |                                                            
      271 +| Estorno de hospedagem | Não cobre dias de viagem | RN-004, R
          +N-009 |                                                       
      272 +| `id` ausente | `DADO_INVALIDO`, `id` nulo, identificado pela
          + `posicao`; os demais seguem | RN-001 |                       
      273 +| `valor` não numérico | Recusado, `valor_lancado` e `valor_co
          +nsiderado` nulos | RN-001 |                                   
      274 +| Colaborador ou `colaborador.id` ausente | `colaborador_id` n
          +ulo, cálculo normal | RN-001 |                                
      275 +| `competencia` divergente | Aborta | RN-001 |                
      276 +| `despesas` vazia | Resultado válido, total 0,00 | RN-001, RN
          +-012 |                                                        
      277 +| Valor zero | Despesa comum, `aprovado` com 0,00 | RN-002, RN
          +-010 |                                                        
      278 
      279  ## 8. Ordem de aplicação das regras
      280 
       89 -<Quando duas regras incidem sobre a mesma despesa, qual vale p
          -rimeiro? A ordem                                              
       90 -muda o resultado. Declarar isso separa spec boa de spec média.
          ->                                                             
      281 +| Etapa | O que acontece | Regra |                            
      282 +|---|---|---|                                                 
      283 +| 0 | Validação | RN-001 |                                    
      284 +| 1 | Arredondamento e normalização de categoria | RN-002, RN-
          +003 |                                                         
      285 +| 2 | Estorno é ignorado | RN-004 |                           
      286 +| 3 | Categoria fora da política é recusada | RN-005 |        
      287 +| 4 | Fora do período é recusada | RN-006 |                   
      288 +| 5 | Falta de nota é recusada | RN-007 |                     
      289 +| 6 | Duplicata, só entre os elegíveis | RN-008 |             
      290 +| 7 | Limites: viagem, diárias e consumo na ordem da entrada |
          + RN-009 a RN-011 |                                            
      291 +| 8 | Total | RN-012 |                                        
      292 
      293 +Um item que falha em mais de uma regra recebe o motivo da regr
          +a de menor número. Itens recusados ou ignorados não consomem l
          +imite. A cobertura de viagem (RN-009) é calculada à parte e só
          + é consumida na etapa 7.                                      
      294 +                                                              
      295  ## 9. Critérios de aceite
      296 
      297  O sistema está pronto quando:
      298 
       96 -- [ ] <critério verificável, sem ler código>                  
       97 -- [ ] <...>                                                   
      299 +- [ ] Para `despesas-exemplo.json`, o resultado é o da tabela 
          +abaixo.                                                       
      300 +- [ ] Cada regra de RN-001 a RN-013 tem pelo menos um caso com
          + seus números.                                                
      301 +- [ ] Um erro estrutural não gera resultado e informa o proble
          +ma.                                                           
      302 +- [ ] Todo item traz um motivo com código, mensagem e regra.  
      303 +- [ ] Todo item tem `posicao`, e a posição acompanha a ordem d
          +a entrada.                                                    
      304 
      305 +| Item | Status | Aprovado | Motivo |                         
      306 +|---|---|---|---|                                             
      307 +| d-001 | aprovado_parcial | 60,00 | LIMITE_DIARIO |          
      308 +| d-002 | recusado | 0,00 | LIMITE_DIARIO_ESGOTADO |          
      309 +| d-003 | aprovado_parcial | 80,00 | LIMITE_DIARIO |          
      310 +| d-004 | recusado | 0,00 | SEM_NOTA_FISCAL |                 
      311 +| d-005 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |      
      312 +| d-006 | aprovado | 54,90 | DENTRO_DO_LIMITE |               
      313 +| d-007 | recusado | 0,00 | DUPLICATA |                       
      314 +| d-008 | recusado | 0,00 | FORA_DO_PERIODO |                 
      315 +| d-009 | ignorado | 0,00 | ESTORNO_IGNORADO |                
      316 +| d-010 | aprovado | 480,00 | DENTRO_DO_LIMITE |              
      317 +| d-011 | aprovado | 33,33 | DENTRO_DO_LIMITE |               
      318 +| d-012 | aprovado | 47,20 | DENTRO_DO_LIMITE |               
      319 +| d-013 | recusado | 0,00 | SEM_NOTA_FISCAL |                 
      320 +| d-014 | aprovado_parcial | 60,00 | LIMITE_DIARIO |          
      321 +| **Total** | | **815,43** | |                                
      322 +                                                              
      323  ## 10. O que fica em aberto
      324 
      101 -<Perguntas que você não conseguiu responder e a decisão provis
          -ória que tomou.                                               
      102 -Honestidade aqui vale ponto — spec que finge não ter buraco é 
          -spec que esconde buraco.>                                     
      325 +Decididos, com ressalva:                                      
      326 +                                                              
      327 +- A conciliação de estorno com a despesa original está fora de
          + escopo (AMB-011).                                            
      328 +- A leitura das diárias depende de texto livre, só em algarism
          +os (AMB-003).                                                 
      329 +- O dia de saída do hotel não entra na cobertura de viagem (AM
          +B-009).                                                       
      330 +- Dois gastos reais idênticos podem ser tratados como duplicat
          +a (AMB-004).                                                  
      331 +- Estadias sobrepostas não são verificadas entre si (RN-011). 
      332 +- `id` repetido não é verificado.                             
      333 +                                                              
      334 +Provisórios, ainda não decididos: nenhum.                     

● Write(specs\001-motor-reembolso\DECISIONS.md)
  ⎿  Added 40 lines, removed 15 lines
      10 
      11  ---
      12 
      13 -## D-002 — <título curto> · `<data>`                           
      13 +## D-003 — Fechamento das lacunas da primeira proposta de spec 
         +· 2026-12-06                                                   
      14 
      15 -**Gatilho:** <o que provocou: envelope lacrado / erro descobert
         -o na implementação /                                           
      16 -ambiguidade que só apareceu ao testar / o Claude apontou uma co
         -ntradição>                                                     
      15 +**Gatilho:** a primeira proposta de `spec.md` incluiu oito deci
         +sões que o agente preencheu sem aprovação do usuário. O usuário
         + as identificou na revisão e as decidiu em três grupos (dados d
         +a entrada, hospedagem e viagem, comparações/motivo/escopo) e nu
         +ma rodada final de quatro pontos de contrato.                  
      16 
      18 -**O que mudou na spec:** <de → para, citando o ID da regra>    
      17 +**O que mudou na spec:**                                       
      18 +- Campos obrigatórios: `id`, `data`, `categoria` e `valor`. `fo
         +rnecedor` opcional, e a despesa sem fornecedor nunca é duplicat
         +a.                                                             
      19 +- Competência divergente definida pelo mês de `inicio` e de `fi
         +m`. Lista vazia válida. Valor zero é despesa comum.            
      20 +- Leitura das diárias só em algarismos, e vale somente a primei
         +ra ocorrência (0 resulta em N = 1). Cada hospedagem tem teto pr
         +óprio.                                                         
      21 +- Cobertura de viagem: hospedagem `DADO_INVALIDO` e estorno de 
         +hospedagem não contam. Hospedagem recusada, inclusive `FORA_DO_
         +PERIODO`, conta.                                               
      22 +- Fornecedor comparado sem diferenciar maiúsculas. Categoria se
         +m normalização de acentos.                                     
      23 +- `motivo` obrigatório em todos os itens, com o código `DENTRO_
         +DO_LIMITE`.                                                    
      24 +- `colaborador_id` nulo quando o colaborador ou o `id` está aus
         +ente. Campo `posicao` em todo item. Campos inválidos saem nulos
         + nos itens `DADO_INVALIDO`.                                    
      25 +- Quatro itens de escopo negativo mantidos.                    
      26 
      20 -**Por quê:**                                                   
      27 +Afeta RN-001, RN-003, RN-008, RN-009, RN-011, AMB-004, AMB-009,
         + AMB-010, AMB-014 e AMB-015.                                   
      28 
      22 -**O que isso invalidou:** <requisitos, decisões técnicas, teste
         -s que caíram>                                                  
      29 +**Por quê:** evitar requisito inventado pelo agente. Uma decisã
         +o provisória na spec é regra de negócio que ninguém aprovou.   
      30 
      24 -**Tasks afetadas:** <as que precisaram ser refeitas + as novas 
         -criadas>                                                       
      31 +**O que isso invalidou:** só o texto da primeira proposta. Aind
         +a não havia spec gravada, código, testes nem tasks. O formato d
         +e saída aprovado na A14 ganhou o campo `posicao` e os valores n
         +ulos.                                                          
      32 
      26 -**Custo:** <quantos arquivos tocados, quanto tempo>            
      33 +**Tasks afetadas:** nenhuma. `tasks.md` ainda é esqueleto.     
      34 
      35 +**Custo:** 13 escolhas nos três grupos e 5 na rodada final de c
         +ontrato, na mesma sessão.                                      
      36 +                                                               
      37  ---
      38 
      30 -## D-001 — <título curto> · `<data>`                           
      39 +## D-002 — Refinamento da A4: duplicata entre despesas elegívei
         +s · 2026-12-06                                                 
      40 
      32 -**Gatilho:**                                                   
      41 +**Gatilho:** ao decidir a ordem das regras (A13), percebi que "
         +a primeira ocorrência é mantida" recusaria a cópia que tem nota
         + fiscal só porque a primeira, sem nota, foi recusada.          
      42 
      34 -**O que mudou na spec:**                                       
      43 +**O que mudou na spec:** AMB-004 e RN-008 deixaram de dizer "pr
         +imeira ocorrência mantida" e passaram a dizer "primeira ocorrên
         +cia **elegível** mantida". A comparação é feita só entre despes
         +as que passaram nas RN-003 a RN-007.                           
      44 
      36 -**Por quê:**                                                   
      45 +**Por quê:** recusar uma cópia com nota por causa de uma cópia 
         +anterior sem nota não tem apoio no texto do RH.                
      46 
      38 -**O que isso invalidou:**                                      
      47 +**O que isso invalidou:** só a leitura inicial da A4. Ainda não
         + havia código, testes nem tasks.                               
      48 
      40 -**Tasks afetadas:**                                            
      49 +**Tasks afetadas:** nenhuma. `tasks.md` ainda é esqueleto.     
      50 
      42 -**Custo:**                                                     
      51 +**Custo:** uma decisão, na mesma sessão.                       
      52 +                                                               
      53 +---                                                            
      54 +                                                               
      55 +## D-001 — Decisões iniciais da política (A1 a A15) · 2026-12-0
         +6                                                              
      56 +                                                               
      57 +**Gatilho:** a Fase 0 identificou as ambiguidades da política, 
         +e elas foram decididas uma a uma pelo usuário nas sessões `docs
         +/sessions/03-decisoes-politica.md` e `docs/sessions/04-decisoes
         +-finais.md`.                                                   
      58 +                                                               
      59 +**O que mudou na spec:** a `spec.md` era esqueleto e passa à v1
         +.0, com RN-001 a RN-013 e AMB-001 a AMB-015.                   
      60 +                                                               
      61 +**Por quê:** a política tem ambiguidades de unidade de aplicaçã
         +o, fronteira e dado ausente, e a spec é onde elas são resolvida
         +s.                                                             
      62 +                                                               
      63 +**O que isso invalidou:** nada. Não havia código, testes nem de
         +cisões anteriores.                                             
      64 +                                                               
      65 +**Tasks afetadas:** nenhuma ainda. As tasks serão criadas depoi
         +s da aprovação da spec e do plano.                             
      66 +                                                               
      67 +**Custo:** 15 decisões em duas sessões.                        

  Ran 1 shell command (ctrl+o to expand)

● Gravei spec.md e DECISIONS.md. Não fiz commit.

  Estado do repositório

   M specs/001-motor-reembolso/DECISIONS.md
   M specs/001-motor-reembolso/spec.md
  ?? docs/sessions/02-fase0-investigacao.md
  ?? docs/sessions/03-decisoes-politica.md
  ?? docs/sessions/04-decisoes-finais.md

  - spec.md: versão 1.0 com as RN-001 a RN-013, as AMB-001 a AMB-015, os casos
    de borda, a ordem das regras, os critérios de aceite e a tabela esperada do
    exemplo oficial (total 815,43).
  - DECISIONS.md: as entradas D-003, D-002 e D-001, em ordem cronológica
    inversa.

  Verificações que fiz

  - Vazamento de solução: procurei por termos como linguagem, biblioteca e
    classe na spec. A única ocorrência é a própria nota do cabeçalho do
    template, que diz o que não pode aparecer.
  - Aviso do Git: ele avisou que vai converter o fim de linha (LF para CRLF) ao
    tocar nos arquivos. É comportamento normal no Windows e não muda o conteúdo.

  O que não verifiquei: não reli os dois arquivos depois de gravar. Confio nas
  mensagens de sucesso e nas duas checagens acima, mas a leitura completa é sua
  revisão.

  Pendências

  Antes do commit, quando você terminar a revisão no editor, preciso da sua
  autorização para os dois commits propostos:
  1. docs(spec): adiciona sessões 02 a 04 da fase de decisões
  2. docs(spec): registra decisões da política e versão 1.0 da spec

  Esta sessão continua. Quando você a exportar novamente, use 05-... como nome.
  Eu aviso quando for o momento.

> Corrija na seção 4 da spec o tipo de colaborador de “texto” para “objeto”.
  Não faça outras alterações e não faça commit.

● Update(specs\001-motor-reembolso\spec.md)
  ⎿  Added 1 line, removed 1 line
      37 
      38  | Campo | Tipo | Significado | Obrigatório |
      39  |---|---|---|---|
      40 -| `colaborador` (`id`, `nome`, `centro_custo`) | texto | Identi
         -ficação, só informativa | não |                                
      40 +| `colaborador` (`id`, `nome`, `centro_custo`) | objeto | Ident
         +ificação, só informativa | não |                               
      41  | `periodo.competencia` | texto `AAAA-MM` | Mês de competência
          | sim |
      42  | `periodo.inicio`, `periodo.fim` | data | Limites do período,
          inclusivos | sim |
      43  | `despesas` | lista | Despesas do período. Pode ser vazia | si
          m |

● Corrigi na seção 4 da spec.md (specs/001-motor-reembolso/spec.md) o tipo de
  colaborador, de "texto" para "objeto". Não alterei mais nada e não fiz commit.

> A revisão final está aprovada.

  Inclua no primeiro commit somente:
  - docs/sessions/02-fase0-investigacao.md
  - docs/sessions/03-decisoes-politica.md
  - docs/sessions/04-decisoes-finais.md
  - docs/sessions/05-spec-e-decisoes.md

  Não inclua spec.md nem DECISIONS.md neste primeiro commit.

  Mostre o git diff --cached --stat e aguarde minha confirmação.

  Ran 2 shell commands · 1 failed (ctrl+o to expand)

● Não consegui preparar o commit: o arquivo docs/sessions/05-spec-e-decisoes.md
  não existe na pasta. O Git recusou o comando inteiro e não colocou nada no
  stage. Conferi o estado depois, e não há nada em stage nem commit.

  Em docs/sessions/ há hoje:

  02-fase0-investigacao.md
  03-decisoes-politica.md
  04-decisoes-finais.md
  2026-12-06-165926-ola.txt

  O que pode ter acontecido

  - O /export da sessão atual ainda não foi feito, ou foi salvo com outro nome
    ou em outra pasta.
  - O export pode ter sido feito antes de a pasta estar acessível.

  Não vou criar nem reconstruir esse arquivo. Só você pode gerá-lo com o
  /export.

  Opções

  1. Exportar e esperar. Você roda o /export e salva como 05-spec-e-decisoes.md.
     Eu faço o stage dos quatro arquivos e mostro o git diff --cached --stat.
  2. Commitar só 02, 03 e 04 agora. O 05 entraria depois, em outro commit. Isso
     muda o que você pediu, então preciso da sua confirmação.

  Em qualquer caso, spec.md e DECISIONS.md ficam fora deste primeiro commit,
  como você pediu.

  Qual opção você prefere?