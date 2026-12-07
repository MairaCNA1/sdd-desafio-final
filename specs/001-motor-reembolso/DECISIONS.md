# Log de Decisões e Mudanças de Spec

> Uma entrada **toda vez** que a spec mudar. Este arquivo é a prova de que a spec
> foi tratada como artefato vivo e não como cerimônia de abertura.
>
> Spec que não muda em dois dias é spec que ninguém consultou. Mudança não é
> demérito — mudança não registrada é.

Ordem cronológica inversa: a mais recente primeiro.

---

## D-008 — `detalhes` sai em todo item que chega aos limites · 2026-12-07

**Gatilho:** ao começar a T-014 (limite diário), encontrei um conflito dentro da seção 4. A tabela de campos dizia que `itens[].detalhes` existe "quando aplicável", com o conteúdo para cada categoria. O exemplo JSON da mesma seção só trazia `detalhes` no d-001 (`aprovado_parcial`) e o omitia no d-002 (`LIMITE_DIARIO_ESGOTADO`) e no d-012 (`DENTRO_DO_LIMITE`). A implementação foi parada e a pergunta foi feita ao usuário, com as alternativas A (sempre que o item passa pelos limites), B (só no `aprovado_parcial`) e C (outro critério). O usuário escolheu a A.

**O que mudou na spec** (versão 1.3 → 1.4):
- **Seção 4:** `itens[].detalhes` está presente em todo item de alimentação, transporte ou hospedagem que chega às regras de limite, seja `aprovado`, `aprovado_parcial` ou `recusado` por `LIMITE_DIARIO_ESGOTADO`. Fica ausente no item recusado ou ignorado antes dessas regras.
- **Seção 4, exemplo:** o d-002 e o d-012 ganharam `detalhes` (`limite_aplicado` 60,00 e `dia_de_viagem` falso).
- **Seção 7:** duas linhas novas de casos de borda, uma para o item com detalhes e outra para o item sem detalhes.

**O que mudou no plano** (versão 1.2 → 1.3): uma frase no modelo de dados, dizendo que as etapas de limite preenchem os detalhes em todo item que chega a elas.

**Por quê:** os detalhes são a parte da justificativa que mostra o limite que valeu e se o dia era de viagem. Omiti-los no item pago por inteiro esconderia, por exemplo, que o d-011 foi avaliado com o limite de 90,00. O enunciado pede que cada decisão seja justificada (AMB-014).

**O que isso invalidou:** nada. Não há código das T-014 e T-015. O serializador (T-006) já escreve os detalhes quando existem.

**Tasks afetadas:** T-014 e T-015, que passam a testar os detalhes nos três tipos de resultado.

**Custo:** quatro arquivos de documentação tocados (`spec.md`, `plan.md`, `tasks.md` e `DECISIONS.md`) e uma pergunta ao usuário.

---

## D-007 — `valor_lancado` preserva o original, com no mínimo 2 casas · 2026-12-07

**Gatilho:** ao começar a T-006 (estrutura e serialização do resultado), encontrei um conflito. A spec dizia que `valor_lancado` é o "valor original" e que só o `total_reembolsavel` tem "2 casas". O plano (DT-005) e o teste previsto para a T-006 partiam de que todos os valores saem com 2 casas. A diferença aparece no d-011 (33,333) e em entradas como `100` ou `72,5`. A implementação foi parada e a pergunta foi feita ao usuário, com três alternativas: A (exatamente como lido), B (sempre 2 casas, arredondado) e C (original, com no mínimo 2 casas). O usuário escolheu a C.

**O que mudou na spec** (versão 1.2 → 1.3):
- **Seção 4:** `itens[].valor_lancado` é o valor original, sem arredondar, escrito com no mínimo 2 casas. 33,333 sai 33,333, 100 sai 100,00 e 72,5 sai 72,50.
- **Seção 7:** duas linhas novas de casos de borda: o d-011 (`valor_lancado` 33,333 e `valor_considerado` 33,33) e a entrada inteira ou com 1 casa.

**O que mudou no plano** (versão 1.1 → 1.2): a DT-005 e a linha de valores monetários do modelo de dados. O valor lançado guarda a escala original, e a serialização o completa com zeros até 2 casas. `valor_considerado`, `valor_aprovado`, `total_reembolsavel` e `limite_aplicado` saem com escala 2.

**Por quê:** `valor_lancado` e `valor_considerado` existem como dois campos para mostrar o que foi lançado e o que foi considerado. Arredondar os dois a 2 casas apagaria a diferença. Gravar `100` sem casas deixaria o dinheiro com formatos diferentes na mesma saída.

**O que isso invalidou:** nada. Não há código nem testes da T-006. A T-002 já lê o valor em decimal exato e preserva a escala original, e o `Item` da T-004 já guarda o valor lançado assim.

**Tasks afetadas:** T-006, que ganhou o teste `saida_valor_lancado_preserva_o_original_com_no_minimo_duas_casas` e passou a citar a D-007. O cabeçalho do `tasks.md` aponta agora para a spec 1.3 e o plano 1.2.

**Custo:** quatro arquivos de documentação tocados (`spec.md`, `plan.md`, `tasks.md` e `DECISIONS.md`) e uma pergunta ao usuário.

---

## D-006 — DP-A resolvida: JDK 21 instalado, `JAVA_HOME` global ainda no JDK 17 · 2026-12-07

**Gatilho:** o início da T-001 mostrou que o JDK 21 já estava instalado, mas o `JAVA_HOME` global do Windows continuava apontando para o JDK 17.0.2. O plano e as tasks ainda diziam que a DP-A estava em aberto e que o JDK 21 não estava instalado.

**O que mudou na spec:** nada. A spec continua na versão 1.2. Esta é uma decisão de ambiente, e não de negócio.

**O que mudou no plano e nas tasks:**
- **Estado verificado:** o JDK 21 (Corretto 21.0.12.1) está em `C:\Users\mnascias\.jdks\corretto-21.0.12.1`. Java 21.0.12.1 e Maven 3.9.11 foram verificados com `mvn -v`, `mvn test` e `mvn package` na T-001. O `JAVA_HOME` global do Windows ainda aponta para o JDK 17.0.2 (`C:\Users\mnascias\desenv\jdk`) e não foi alterado.
- **Regra de trabalho:** cada terminal define `JAVA_HOME` e `PATH` para o JDK 21 antes de rodar o Maven, e confere com `mvn -v`.
- **`plan.md`:** status do cabeçalho, nota de ambiente da seção 1 (com os comandos para Bash e PowerShell), o risco do JDK errado (que passou de "JDK 21 não instalado" para "terminal com o JDK errado") e a seção 8, que agora não tem pendências em aberto.
- **`tasks.md`:** o pré-requisito da T-001 passou a "atendido" e a dependência da T-001 ficou como "DP-A (resolvida)".

**Por quê:** o plano e as tasks devem refletir o que foi verificado. Dizer que o JDK 21 não está instalado seria falso, e omitir o `JAVA_HOME` global faria o build falhar em um terminal novo, sem explicação.

**O que isso invalidou:** nada. O código e os testes da T-001 (`7d91230`) já foram feitos e verificados com o JDK 21.

**Tasks afetadas:** nenhuma precisa ser refeita. A T-020 (README do projeto) deve avisar da necessidade de definir `JAVA_HOME` e `PATH`.

**Custo:** três arquivos de documentação tocados (`plan.md`, `tasks.md` e `DECISIONS.md`), nenhuma linha de código.

---

## D-005 — "1,5 diarias" e tipos, nulos e vazios · 2026-12-07

**Gatilho:** a revisão do plano técnico (Java 21) mostrou que a RN-001 não dizia o que fazer com `null`, texto vazio e tipo errado em vários campos, e que a RN-011 não dizia o que fazer com um decimal na descrição. O usuário decidiu "1,5 diarias" → N = 1 e aprovou a tabela de tipos, nulos e vazios (DT-009 do plano). A primeira redação desta entrada aceitava `id` vazio e tratava `fornecedor` vazio como fornecedor, contra o que o usuário havia aprovado. O usuário apontou a inconsistência e a D-005 foi corrigida antes do commit.

**O que mudou na spec** (versão 1.1 → 1.2):
- **RN-011:** um número que faz parte de um decimal (1,5 ou 1.5) não é inteiro e não conta. "1,5 diarias" resulta em N = 1. Novo caso de aceite e novo caso de borda.
- **RN-001:** `null`, ou tipo diferente do declarado na seção 4, em qualquer campo da despesa torna o item `DADO_INVALIDO`. Texto vazio: `id` vazio torna o item `DADO_INVALIDO`, `fornecedor` vazio e `descricao` vazia equivalem a ausentes, e `categoria` vazia não é reconhecida. Um elemento de `despesas` que não é objeto vira item `DADO_INVALIDO` com campos nulos. `periodo`, `competencia`, `inicio`, `fim` ou `despesas` ausentes, nulos ou de tipo errado, e `inicio` ou `fim` vazios, são erros estruturais. `colaborador` que não é objeto, ou com `id` ausente ou não texto, gera `colaborador_id` nulo.
- **RN-008:** fornecedor ausente ou vazio nunca participa da detecção de duplicata.
- **Seção 4:** a descrição de `colaborador_id` cobre os casos de colaborador não objeto e `id` não texto.
- **Seção 7:** nove casos de borda novos.

**Por quê:** a spec é onde o comportamento vive. Sem isso, os testes das T-004 e T-012 teriam de inventar o resultado esperado, e o comportamento ficaria só no plano.

**O que isso invalidou:** nada. Não há código nem testes. Os casos já estavam planejados nas T-004 e T-012, e agora têm origem na spec.

**Tasks afetadas:** T-004 e T-012, que ainda não foram iniciadas. A T-004 e a T-012 deixam de depender de uma decisão pendente.

**Decisões de plano fechadas na mesma rodada, que não mudam a spec:** Jackson como biblioteca de JSON e Shade para o jar executável (DP-B), a tabela de tipos, nulos e vazios (DP-C), e o `README.md` do projeto substituindo o do desafio (DP-D). A DP-A, a instalação do JDK 21, continua aberta.

**Custo:** quatro arquivos tocados (`spec.md`, `DECISIONS.md`, `plan.md` e `tasks.md`), uma rodada de aprovação.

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
