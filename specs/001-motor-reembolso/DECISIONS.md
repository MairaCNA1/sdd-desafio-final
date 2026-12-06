# Log de Decisões e Mudanças de Spec

> Uma entrada **toda vez** que a spec mudar. Este arquivo é a prova de que a spec
> foi tratada como artefato vivo e não como cerimônia de abertura.
>
> Spec que não muda em dois dias é spec que ninguém consultou. Mudança não é
> demérito — mudança não registrada é.

Ordem cronológica inversa: a mais recente primeiro.

---

## D-004 — Correções da auditoria de consistência da spec · 2026-12-06

**Gatilho:** a auditoria de consistência da spec v1.0 (cadeia RN → origem → aceite, AMB → regra e valores do exemplo oficial), pedida antes de elaborar o `plan.md`. Ela encontrou cinco problemas (P1 a P5). A auditoria foi feita pelo mesmo agente que escreveu a spec, então a revisão independente do Codex continua pendente.

**O que mudou na spec** (versão 1.0 → 1.1):
- **P1:** a seção 7 ganhou dois casos de aceite que o exemplo oficial não exercita: item que falha em duas regras recebe o motivo da de menor número (`FORA_DO_PERIODO` antes de `SEM_NOTA_FISCAL`), e item recusado não consome limite (150,00 sem nota seguido de 50,00 paga 50,00).
- **P2:** na RN-010, `LIMITE_DIARIO_ESGOTADO` vale só para valor considerado maior que 0. Valor considerado 0,00 é sempre `aprovado`, `DENTRO_DO_LIMITE`. Isso resolve a contradição entre as duas regras da RN-010.
- **P3:** na seção 4, `detalhes` passou a ser definido por categoria. Alimentação e transporte: `limite_aplicado` (limite do dia) e `dia_de_viagem`. Hospedagem: `limite_aplicado` (o teto, N × 250,00) e `diarias_consideradas` (o N).
- **P4:** a origem da RN-012 passou a ser "decisão AMB-014 (total)".
- **P5 (decisão do usuário):** `tem_nota_fiscal` que não seja verdadeiro ou falso, e `fornecedor` ou `descricao` que não sejam texto, tornam o item `DADO_INVALIDO` (RN-001).

**Por quê:** eliminar uma contradição interna da spec, dar a duas regras já escritas um caso de aceite com números, e fechar uma lacuna de validação de entrada. Os resultados esperados dos testes precisam vir da spec.

**O que isso invalidou:** nada. Não havia código, testes nem tasks. O resultado do exemplo oficial (total 815,43) não mudou.

**Tasks afetadas:** nenhuma. `tasks.md` ainda é esqueleto.

**Custo:** dois arquivos tocados (`spec.md` e `DECISIONS.md`) e uma rodada de aprovação (P1 a P5).

---

## D-003 — Fechamento das lacunas da primeira proposta de spec · 2026-12-06

**Gatilho:** a primeira proposta de `spec.md` incluiu oito decisões que o agente preencheu sem aprovação do usuário. O usuário as identificou na revisão e as decidiu em três grupos (dados da entrada, hospedagem e viagem, comparações/motivo/escopo) e numa rodada final de quatro pontos de contrato.

**O que mudou na spec:**
- Campos obrigatórios: `id`, `data`, `categoria` e `valor`. `fornecedor` opcional, e a despesa sem fornecedor nunca é duplicata.
- Competência divergente definida pelo mês de `inicio` e de `fim`. Lista vazia válida. Valor zero é despesa comum.
- Leitura das diárias só em algarismos, e vale somente a primeira ocorrência (0 resulta em N = 1). Cada hospedagem tem teto próprio.
- Cobertura de viagem: hospedagem `DADO_INVALIDO` e estorno de hospedagem não contam. Hospedagem recusada, inclusive `FORA_DO_PERIODO`, conta.
- Fornecedor comparado sem diferenciar maiúsculas. Categoria sem normalização de acentos.
- `motivo` obrigatório em todos os itens, com o código `DENTRO_DO_LIMITE`.
- `colaborador_id` nulo quando o colaborador ou o `id` está ausente. Campo `posicao` em todo item. Campos inválidos saem nulos nos itens `DADO_INVALIDO`.
- Quatro itens de escopo negativo mantidos.

Afeta RN-001, RN-003, RN-008, RN-009, RN-011, AMB-004, AMB-009, AMB-010, AMB-014 e AMB-015.

**Por quê:** evitar requisito inventado pelo agente. Uma decisão provisória na spec é regra de negócio que ninguém aprovou.

**O que isso invalidou:** só o texto da primeira proposta. Ainda não havia spec gravada, código, testes nem tasks. O formato de saída aprovado na A14 ganhou o campo `posicao` e os valores nulos.

**Tasks afetadas:** nenhuma. `tasks.md` ainda é esqueleto.

**Custo:** 13 escolhas nos três grupos e 5 na rodada final de contrato, na mesma sessão.

---

## D-002 — Refinamento da A4: duplicata entre despesas elegíveis · 2026-12-06

**Gatilho:** ao decidir a ordem das regras (A13), percebi que "a primeira ocorrência é mantida" recusaria a cópia que tem nota fiscal só porque a primeira, sem nota, foi recusada.

**O que mudou na spec:** AMB-004 e RN-008 deixaram de dizer "primeira ocorrência mantida" e passaram a dizer "primeira ocorrência **elegível** mantida". A comparação é feita só entre despesas que passaram nas RN-003 a RN-007.

**Por quê:** recusar uma cópia com nota por causa de uma cópia anterior sem nota não tem apoio no texto do RH.

**O que isso invalidou:** só a leitura inicial da A4. Ainda não havia código, testes nem tasks.

**Tasks afetadas:** nenhuma. `tasks.md` ainda é esqueleto.

**Custo:** uma decisão, na mesma sessão.

---

## D-001 — Decisões iniciais da política (A1 a A15) · 2026-12-06

**Gatilho:** a Fase 0 identificou as ambiguidades da política, e elas foram decididas uma a uma pelo usuário nas sessões `docs/sessions/03-decisoes-politica.md` e `docs/sessions/04-decisoes-finais.md`.

**O que mudou na spec:** a `spec.md` era esqueleto e passa à v1.0, com RN-001 a RN-013 e AMB-001 a AMB-015.

**Por quê:** a política tem ambiguidades de unidade de aplicação, fronteira e dado ausente, e a spec é onde elas são resolvidas.

**O que isso invalidou:** nada. Não havia código, testes nem decisões anteriores.

**Tasks afetadas:** nenhuma ainda. As tasks serão criadas depois da aprovação da spec e do plano.

**Custo:** 15 decisões em duas sessões.
