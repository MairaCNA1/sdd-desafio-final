# Log de Decisões e Mudanças de Spec

> Uma entrada **toda vez** que a spec mudar. Este arquivo é a prova de que a spec
> foi tratada como artefato vivo e não como cerimônia de abertura.
>
> Spec que não muda em dois dias é spec que ninguém consultou. Mudança não é
> demérito — mudança não registrada é.

Ordem cronológica inversa: a mais recente primeiro.

---

## D-012 — Taxa nula com data inválida e moeda repetida no câmbio · 2026-12-08

**Gatilho:** ao concluir o bloco T-027 a T-030, apontei duas lacunas que a spec 2.0 deixava abertas. (1) A seção 4 dizia `1.00` para `BRL` e, na frase seguinte, "nula quando a data é inválida", sem dizer qual vale para `BRL` com data inválida. Eu havia implementado `1.00`. (2) A RN-015 lista os erros estruturais do arquivo de câmbio e não cobre `usd` e `USD` na mesma data. Eu havia deixado a última taxa vencer, em silêncio. O responsável aprovou a correção das duas.

**O que mudou na spec** (versão 2.0 → 2.1):
- **Seção 4 e RN-015:** a taxa é nula quando a data da despesa é inválida, também para `BRL`. A exceção que eu havia aberto para `BRL` deixa de existir.
- **RN-015:** dois códigos de moeda da mesma data iguais depois de ignorar maiúsculas e espaços nas pontas são erro estrutural.
- **Seção 6:** AMB-030 e AMB-031. **Seção 7:** três linhas novas de borda.

**O que mudou no plano:** só a versão da spec em que ele se baseia (2.0 → 2.1). Nenhuma decisão técnica mudou.

**Por quê:** (1) uma regra só, sem exceção por moeda: a taxa só é registrada quando a data é conhecida, e o item de data inválida não foi avaliado. (2) Duas taxas para a mesma moeda no mesmo dia não têm como ser escolhidas, e escolher uma em silêncio mudaria o valor reembolsado. É o mesmo critério das chaves repetidas da política (RN-014).

**O que isso invalidou:** o comportamento que eu havia implementado nos dois casos. Em (1), um item `BRL` com data inválida saía com `taxa_aplicada` 1,00 (T-029). Em (2), o último código repetido vencia (T-027). Nenhum teste existente afirmava esses comportamentos.

**Tasks afetadas:** T-027 (câmbio repetido) e T-029 (taxa de item com data inválida). O `tasks.md` as mantém `[x]`, com uma linha "Correção posterior" em cada uma. Os commits de correção são `fix(T-027)` e `fix(T-029)`.

**Custo:** quatro linhas de código, três testes novos e uma pergunta ao responsável.

---

## D-011 — Fila de aprovação manual (item C da v4) fora de escopo · 2026-12-08

**Gatilho:** o envelope do Dia 2 (comunicado do RH v4) traz três mudanças: A (política por centro de custo), B (moeda e câmbio) e C (opcional: despesa acima de R$ 500 deixa de ser aprovada automaticamente e vai para uma fila de aprovação manual). O responsável decidiu que C fica fora desta versão.

**O que mudou na spec** (versão 1.4 → 2.0, junto com D-009 e D-010):
- **Seção 3:** novo item de fora de escopo (a fila não é implementada; despesa acima de R$ 500 continua aprovada automaticamente, dentro dos limites).
- **Seção 6:** AMB-028. **Seção 7:** uma linha de borda. **Seção 10:** a lacuna aparece como ressalva conhecida.

**Por quê:** C é opcional no comunicado e muda os estados do resultado (um estado novo, "pendente de aprovação"), o contrato com quem consome a saída. Os arquivos recebidos não definem esse formato. Implementá-lo seria inventar requisito.

**O que isso invalidou:** nada.

**Tasks afetadas:** nenhuma.

**Custo:** só texto. A lacuna fica declarada, não escondida.

---

## D-010 — Moeda e câmbio (item B da v4) · 2026-12-08

**Gatilho:** o comunicado do RH v4, item B: despesas em moeda estrangeira, com um campo `moeda` (ISO 4217, ausente = `BRL`), convertidas pela taxa da data da despesa, com as taxas em `cambio.json`. Os limites são sempre em BRL. Os arquivos `cambio.json` e `despesas-envelope.json` mostram o formato real e os casos (fim de semana, GBP sem taxa, 40,00 USD sem nota).

**O que mudou na spec** (versão 1.4 → 2.0):
- **Nova RN-015** (moeda e câmbio) e **AMB-023 a AMB-027 e AMB-029**.
- **RN-001:** `moeda` inválida é `DADO_INVALIDO`; arquivo de câmbio informado e malformado aborta. **RN-002:** o valor considerado inclui a conversão, arredondada uma só vez. **RN-007, RN-008:** nota fiscal e duplicata comparam o valor considerado em reais, a duplicata inclui a moeda. **RN-012:** o total é em reais.
- **Seção 4:** campo de entrada `moeda`; arquivo de câmbio; na saída, `moeda` e `taxa_aplicada` por item; novo código `TAXA_DE_CAMBIO_AUSENTE`. **Seção 8:** a conversão é a etapa 1, e o item sem taxa é recusado ali.

**Interpretações minhas, dentro das recomendações aprovadas** (a revisar):
- A taxa anterior mais recente vale de qualquer idade, e a data dela não aparece na saída.
- `BRL` vale 1,00 sem consultar o arquivo de câmbio. Sem `--cambio`, só `BRL` é calculada.
- O código de moeda só tem o formato conferido (três letras), não a lista ISO.
- Uma hospedagem em moeda sem taxa, não negativa, ainda cobre dias de viagem (a RN-009 já conta a recusada).
- `moeda_base` diferente de `BRL` num dos arquivos é erro estrutural.

**Por quê:** o comunicado fixa a taxa da data e os limites em BRL, e não diz nada sobre fim de semana, moeda sem taxa, arredondamento ou o que a saída mostra. Cada lacuna foi fechada por uma decisão registrada na seção 6 da spec, nenhuma por inferência silenciosa.

**O que isso invalidou:** a suposição implícita da v3 de que todo valor é em reais. Código afetado: leitura do item, `valor_considerado`, duplicata, nota fiscal e saída.

**Tasks afetadas:** T-002, T-003/T-004, T-006, T-010, T-011, T-017, T-019 e T-021 ganham trabalho novo (ver a Fase 5 do `tasks.md`). Os `[x]` e os hashes delas continuam como estão: o que foi entregue na v3 foi entregue.

**Custo:** as novas T-027 a T-030 e parte da T-031 a T-033.

---

## D-009 — Política por centro de custo, lida de arquivo (item A da v4) · 2026-12-08

**Gatilho:** o comunicado do RH v4, item A: os limites deixam de ser constantes e passam a depender do centro de custo, lidos de um arquivo (`politica-v4.json`). Há também a categoria nova `representacao` e centros que não reembolsam hospedagem. O responsável aprovou as 11 recomendações da análise.

**O que mudou na spec** (versão 1.4 → 2.0):
- **Nova RN-014** (política por centro de custo) e **AMB-016 a AMB-022**.
- **Seção 3:** sai "não altera os limites da política (v3)" e entra "os limites vêm do arquivo de política". **Seção 4:** o arquivo de política (campos) e o `politica_aplicada` na saída.
- **RN-003, RN-005, RN-007, RN-009, RN-010, RN-011:** os números fixos (60, 80, 250, 100, 50%) viram os da política aplicável. **RN-005:** limite 0,00 é categoria não reembolsável. **RN-010:** vale também para `representacao`, sem acréscimo de viagem.
- **Seção 9:** a tabela do exemplo oficial vira 9.1 (política padrão, 815,43) e ganha a 9.2 (`CC-ENG-PLATAFORMA`, 351,43), a 9.3 (`CC-COMERCIAL`, 1.948,26) e a 9.4 (`CC-SUPORTE-N2`, 373,76).

**O que mudou no plano** (versão 1.3 → 2.0): ver D-009 no plano: a DT-004 (política como constantes) é substituída pela DT-012 (política lida do arquivo), com as DT-013 a DT-016.

**Interpretações minhas, dentro das recomendações aprovadas** (a revisar):
- Limite 0,00 recusa também o valor 0,00 (AMB-019).
- Hospedagem que o centro não lista não cobre dias de viagem. Hospedagem com limite 0,00 cobre.
- A `periodicidade` (`dia` ou `diaria`) define o método do limite, mas a cobertura de viagem vem só da categoria `hospedagem`.

**Por quê:** a política passou a mudar sem aviso. Código com constante exige recompilar a cada mudança. Ler de arquivo, com a política padrão dentro dele, põe a regra onde o RH a escreve.

**O que isso invalidou:** o requisito da v3 de política fixa ("os limites são os da v3", spec 1.4, seção 3) e a decisão de plano DT-004 (constantes). O exemplo oficial deixou de ter um único resultado: o 815,43 vale sob a política padrão, e sob o centro de custo que o próprio arquivo traz o total é 351,43.

**Tasks afetadas:** T-002 (`Politica`), T-005, T-008, T-010, T-013, T-014, T-015, T-017, T-019, T-020 e T-021. Novas: T-022 a T-026, T-031 e T-032.

**Custo:** o maior da mudança. A política é lida por cinco etapas, e `Main`, `Motor` e `Contexto` mudam de assinatura. Cada etapa continua isolada, então a mudança é troca de fonte dos números, não de lógica.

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
