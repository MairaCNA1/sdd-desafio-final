# Spec — Motor de Cálculo de Reembolso

**Versão:** 1.4 · **Status:** decisões aprovadas, em revisão final do texto · **Última alteração:** 2026-12-07

> **Regra de ouro deste arquivo:** ele descreve o QUÊ e o PORQUÊ. Nenhuma linha
> aqui cita linguagem, biblioteca, classe, função ou estrutura de pastas.
> Se apareceu solução, o lugar dela é o `plan.md`.
>
> **Teste de aceitação da própria spec:** uma pessoa que nunca viu o projeto
> consegue, lendo só este arquivo, verificar se o sistema está correto?

---

## 1. Problema

Hoje o financeiro confere, numa planilha, cada despesa de cada colaborador contra a política de reembolso, item por item. O processo é lento, e a política (v3) é ambígua, então analistas diferentes decidem de forma diferente.

## 2. Objetivo

Dado o conjunto de despesas de um colaborador num período, o sistema informa quanto é reembolsável em cada despesa, o motivo da decisão e o total reembolsável. Ele segue a política v3 com as interpretações da seção 6.

## 3. Fora de escopo

- Não concilia estorno com a despesa original (AMB-011).
- Não considera dia da semana nem o texto da descrição, exceto a quantidade de diárias de hospedagem (AMB-012, AMB-003).
- Não reconhece sinônimos de categoria, nem acentuação ou separadores diferentes. Só ignora maiúsculas e espaços nas pontas (AMB-010).
- Não verifica a autenticidade da nota fiscal. Usa só o indicador de presença.
- Processa um colaborador e um período por execução.
- Não paga, não aprova manualmente e não integra com sistemas financeiros.
- Não altera os limites da política. Os valores são os da v3.

## 4. Entrada e saída

O sistema é acionado por um comando de cálculo que recebe um arquivo de entrada e produz um arquivo de resultado.

**Entrada:** conforme `exemplos/despesas-exemplo.json`. Campos e significado:

| Campo | Tipo | Significado | Obrigatório |
|---|---|---|---|
| `colaborador` (`id`, `nome`, `centro_custo`) | objeto | Identificação, só informativa | não |
| `periodo.competencia` | texto `AAAA-MM` | Mês de competência | sim |
| `periodo.inicio`, `periodo.fim` | data | Limites do período, inclusivos | sim |
| `despesas` | lista | Despesas do período. Pode ser vazia | sim |
| `despesas[].id` | texto | Identifica a despesa no resultado | sim |
| `despesas[].data` | data | Data da despesa. Vale como data de lançamento | sim |
| `despesas[].categoria` | texto | Categoria da despesa | sim |
| `despesas[].descricao` | texto | Usada só para ler a quantidade de diárias | não (ausente ou vazia = vazio) |
| `despesas[].fornecedor` | texto | Usado só na detecção de duplicata | não (ausente ou vazio = a despesa nunca é duplicata) |
| `despesas[].valor` | número | Valor em reais. Negativo é estorno. Aceita mais de 2 casas | sim |
| `despesas[].tem_nota_fiscal` | verdadeiro/falso | Indica a presença de nota fiscal | não (ausente = falso) |

**Saída:** definida por mim. Estrutura e significado de cada campo:

| Campo | Significado |
|---|---|
| `colaborador_id` | Repetido da entrada. Nulo quando o colaborador está ausente ou não é um objeto, ou quando o `id` dele está ausente ou não é texto |
| `competencia` | Repetida da entrada |
| `total_reembolsavel` | Soma dos `valor_aprovado`, com 2 casas |
| `itens[]` | Uma entrada por despesa, na mesma ordem da entrada |
| `itens[].posicao` | Posição da despesa na lista de entrada, começando em 1. Presente em todo item |
| `itens[].id` | Identificação da despesa. Nulo quando ausente na entrada |
| `itens[].categoria` | Categoria já normalizada. Nula quando ausente |
| `itens[].valor_lancado` | Valor original, sem arredondar e escrito com no mínimo 2 casas (33,333 sai 33,333; 100 sai 100,00; 72,5 sai 72,50). Nulo quando ausente ou inválido |
| `itens[].valor_considerado` | Valor após o arredondamento a 2 casas. Nulo quando o valor está ausente ou inválido |
| `itens[].valor_aprovado` | Valor reembolsável do item |
| `itens[].status` | `aprovado`, `aprovado_parcial`, `recusado` ou `ignorado` |
| `itens[].motivo` | Sempre presente: `codigo`, `mensagem` e `regra` |
| `itens[].detalhes` | Presente em todo item de alimentação, transporte ou hospedagem que chega às regras de limite (RN-010 e RN-011), seja `aprovado`, `aprovado_parcial` ou `recusado` por `LIMITE_DIARIO_ESGOTADO`. Ausente no item recusado ou ignorado antes dessas regras (RN-001 e RN-004 a RN-008). Alimentação e transporte: `limite_aplicado` (o limite do dia: 60,00 ou 80,00, e 90,00 ou 120,00 em dia de viagem) e `dia_de_viagem`. Hospedagem: `limite_aplicado` (o teto, N × 250,00) e `diarias_consideradas` (o N) |

**Status:**
- `aprovado`: o aprovado é igual ao considerado (inclusive 0,00 para valor zero).
- `aprovado_parcial`: 0 < aprovado < considerado.
- `recusado`: o aprovado é 0,00 por uma regra de recusa.
- `ignorado`: estorno.

**Item `DADO_INVALIDO`:** o status é `recusado`, `valor_aprovado` é 0,00, e a mensagem do motivo diz qual campo falhou (por exemplo, "Campo obrigatório ausente: valor").

**Códigos de motivo:**
- `DENTRO_DO_LIMITE` (RN-010 ou RN-011)
- `DADO_INVALIDO` (RN-001)
- `ESTORNO_IGNORADO` (RN-004)
- `CATEGORIA_FORA_DA_POLITICA` (RN-005)
- `FORA_DO_PERIODO` (RN-006)
- `SEM_NOTA_FISCAL` (RN-007)
- `DUPLICATA` (RN-008)
- `LIMITE_DIARIO` (RN-010, parcial)
- `LIMITE_DIARIO_ESGOTADO` (RN-010, recusado)
- `LIMITE_HOSPEDAGEM` (RN-011, parcial)

**Erro estrutural:** nenhum resultado é produzido, a execução termina indicando falha e informa o problema encontrado.

**Exemplo:** três despesas de alimentação, em 03/07 e 18/07, sem outras despesas nesses dias.

```json
{ "colaborador_id": "c-0417", "competencia": "2026-07", "total_reembolsavel": 107.20,
  "itens": [
    { "posicao": 1, "id": "d-001", "categoria": "alimentacao",
      "valor_lancado": 72.50, "valor_considerado": 72.50,
      "valor_aprovado": 60.00, "status": "aprovado_parcial",
      "motivo": { "codigo": "LIMITE_DIARIO", "regra": "RN-010",
                  "mensagem": "Excedente de 12,50 cortado ao limite diário de 60,00" },
      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
    { "posicao": 2, "id": "d-002", "categoria": "alimentacao",
      "valor_lancado": 38.00, "valor_considerado": 38.00,
      "valor_aprovado": 0.00, "status": "recusado",
      "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "regra": "RN-010",
                  "mensagem": "Limite diário de alimentação já consumido" },
      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
    { "posicao": 3, "id": "d-012", "categoria": "alimentacao",
      "valor_lancado": 47.20, "valor_considerado": 47.20,
      "valor_aprovado": 47.20, "status": "aprovado",
      "motivo": { "codigo": "DENTRO_DO_LIMITE", "regra": "RN-010",
                  "mensagem": "Valor dentro do limite diário de 60,00" },
      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } } ] }
```

## 5. Regras de negócio

Cada regra recebe um ID (`RN-001`, ...). As tasks vão referenciar esses IDs.

### RN-001 — Validação da entrada

**Regra:**
- **Erros estruturais** abortam tudo: arquivo ilegível ou malformado; `periodo` ausente; `competencia` fora do formato `AAAA-MM`; `inicio` ou `fim` ausentes ou inválidos; `inicio` posterior a `fim`; o mês de `inicio` ou o de `fim` diferente de `competencia`; `despesas` ausente. Uma lista vazia é válida e gera total 0,00, sem itens.
- **Erros de item** recusam só o item (`DADO_INVALIDO`) e os demais seguem: `id`, `data`, `categoria` ou `valor` ausente; `valor` não numérico; `data` inválida; `tem_nota_fiscal` que não seja verdadeiro ou falso; `fornecedor` ou `descricao` que não sejam texto.
- Um item `DADO_INVALIDO` não entra em nenhum cálculo (limites, duplicata, viagem).
- No item inválido, `id`, `categoria`, `valor_lancado` e `valor_considerado` ausentes ou inválidos saem nulos. A categoria, quando existe, sai normalizada. O colaborador ausente, ou sem `id`, gera `colaborador_id` nulo, e o cálculo segue normalmente.
- **Tipos, nulos e vazios:**
  - `null`, ou um tipo diferente do declarado na seção 4, em qualquer campo da despesa torna o item `DADO_INVALIDO`. Para `valor`, texto e verdadeiro/falso não são números. `data` precisa ser uma data de calendário existente, no formato `AAAA-MM-DD`.
  - **Texto vazio** (sem caracteres, ou só com espaços): `id` vazio torna o item `DADO_INVALIDO`. `fornecedor` vazio equivale a fornecedor ausente e nunca participa da detecção de duplicata (RN-008). `descricao` vazia equivale a descrição ausente e vale vazio. `categoria` vazia não é reconhecida (RN-005). `data` e `valor` vazios são inválidos.
  - Um elemento de `despesas` que não é um objeto torna-se um item `DADO_INVALIDO` com todos os campos nulos, identificado pela `posicao`.
  - `periodo`, `competencia`, `inicio`, `fim` ou `despesas` ausentes, nulos ou de tipo errado, e `inicio` ou `fim` vazios, são erros estruturais.
  - `colaborador` que não é um objeto, ou com `id` ausente ou que não é texto, gera `colaborador_id` nulo.

**Origem:** decisão AMB-015 (a política não trata entrada inválida).
**Aceite:** um item sem `valor` é recusado e os outros são calculados. `competencia` "2026-08" com período de julho aborta. `despesas` vazia gera total 0,00. Dois itens sem `id` na mesma entrada continuam distinguíveis pela `posicao`. Um item com `valor` "abc" sai com `valor_lancado` e `valor_considerado` nulos. Um item com `tem_nota_fiscal` igual a "sim" é recusado com `DADO_INVALIDO`, e os demais seguem. Um item com `fornecedor` igual a `null` ou a um número é `DADO_INVALIDO`. Um item com `id` vazio ("") é recusado com `DADO_INVALIDO`. Um elemento de `despesas` que é um número vira um item `DADO_INVALIDO` com campos nulos. `colaborador` igual a "abc" gera `colaborador_id` nulo.

### RN-002 — Arredondamento na entrada

**Regra:** `valor_considerado` é o valor lançado arredondado a 2 casas, meio para cima. Todas as regras usam o valor considerado.
**Origem:** decisão AMB-008 (a política não trata casas decimais).
**Aceite:** 33,333 → 33,33 (d-011). 10,005 → 10,01. 100,004 → 100,00.

### RN-003 — Normalização de categoria

**Regra:** a categoria é comparada ignorando maiúsculas e espaços nas pontas, e nada além disso. As categorias reconhecidas são `alimentacao`, `transporte_urbano` e `hospedagem`.
**Origem:** política do RH, item 9; decisão AMB-010.
**Aceite:** `ALIMENTACAO` (d-014) é tratada como `alimentacao`. `alimentação`, com acento, não é reconhecida.

### RN-004 — Estorno

**Regra:** valor considerado negativo → `ignorado`, aprovado 0,00, `ESTORNO_IGNORADO`. Não afeta limites, duplicatas nem total.
**Origem:** decisão AMB-011 (a política não trata valor negativo).
**Aceite:** d-009 vale 0,00 e o total não muda.

### RN-005 — Categoria fora da política

**Regra:** categoria não reconhecida → `recusado`, `CATEGORIA_FORA_DA_POLITICA`.
**Origem:** política do RH, item 9; decisão AMB-010.
**Aceite:** d-005 (`coworking`, 89,00) é recusado.

### RN-006 — Período de competência

**Regra:** a despesa só segue se `inicio ≤ data ≤ fim`, com extremos inclusivos. Caso contrário, `recusado`, `FORA_DO_PERIODO`.
**Origem:** política do RH, item 7; decisão AMB-007.
**Aceite:** d-008 (15/04) é recusado. d-014 (31/07) é aceito. Uma despesa em 01/07 é aceita.

### RN-007 — Nota fiscal

**Regra:** se o valor considerado for maior que 100,00 e não houver nota (ausente = falso), a despesa é `recusada` integralmente, `SEM_NOTA_FISCAL`.
**Origem:** política do RH, item 5; decisões AMB-005 e AMB-006.
**Aceite:** d-003 (100,00) segue sem nota. d-004 (100,01) e d-013 (690,00) são recusados. 100,01 com nota segue.

### RN-008 — Duplicatas

**Regra:** são duplicatas as despesas de mesma data, mesma categoria, mesmo fornecedor (ignorando maiúsculas e espaços nas pontas) e mesmo valor considerado. A descrição e o `id` não contam. A comparação é feita **só entre despesas elegíveis** (que passaram nas RN-003 a RN-007). A primeira, na ordem da entrada, é mantida. As seguintes são `recusadas`, `DUPLICATA`, com a mensagem citando o `id` mantido. Uma despesa sem `fornecedor` (campo ausente ou vazio) não participa da detecção: nunca é duplicata nem torna outra duplicata.
**Origem:** política do RH, item 8; decisão AMB-004.
**Aceite:** d-007 é recusado como duplicata de d-006. Com três cópias idênticas, as duas últimas são recusadas. Se a primeira cópia (acima de 100,00) não tem nota e a segunda tem, a primeira é recusada por falta de nota e a segunda é paga. "Bistro Central" e "bistro central" são o mesmo fornecedor. Duas despesas iguais sem fornecedor não são duplicatas. Duas despesas iguais com fornecedor vazio não são duplicatas.

### RN-009 — Dias de viagem

**Regra:** um dia é de viagem quando é coberto por uma despesa de hospedagem. A cobertura vai da data da despesa por N dias consecutivos, contando a própria data. N vem da RN-011. Conta qualquer hospedagem de categoria reconhecida, **mesmo se for recusada**, inclusive por `FORA_DO_PERIODO`, cuja cobertura pode alcançar dias do período. Não contam hospedagem `DADO_INVALIDO` nem estorno de hospedagem (valor negativo). Valor zero conta.
**Origem:** política do RH, item 6; decisão AMB-009.
**Aceite:** d-010 cobre 14 e 15/07. Em 16/07, o dia de saída, vale o limite base. d-013 cobre 22 a 24/07 mesmo recusada. Uma hospedagem de 30/06 com 3 diárias, recusada por período, cobre 01 e 02/07. Uma hospedagem sem valor não cobre nada. Um estorno de −480,00 "Hotel, 2 diarias" em 14/07, sem hospedagem positiva, não cobre 14 e 15/07: os limites seguem os da base.

### RN-010 — Limite diário de alimentação e transporte

**Regra:** o limite base é 60,00 para alimentação e 80,00 para transporte, por categoria e por dia. Em dia de viagem, os limites são 90,00 e 120,00. Os itens elegíveis do dia consomem o saldo na ordem da entrada. Cada item recebe `min(valor considerado, saldo)`, e o saldo diminui do valor aprovado.
- Aprovado igual ao considerado: `aprovado`, `DENTRO_DO_LIMITE`.
- Aprovado menor que o considerado e maior que 0: `aprovado_parcial`, `LIMITE_DIARIO`.
- Valor considerado maior que 0 e aprovado 0 por falta de saldo: `recusado`, `LIMITE_DIARIO_ESGOTADO`.
- Valor considerado 0,00 é sempre `aprovado`, `DENTRO_DO_LIMITE`, mesmo com o saldo esgotado.
- Valor igual ao saldo é pago por inteiro.

**Origem:** política do RH, itens 1, 2, 4 e 6; decisões AMB-001, AMB-002 e AMB-009.
**Aceite:**
- 03/07: d-001 60,00 e d-002 0,00.
- 06/07: d-003 80,00.
- d-014: 60,00.
- d-011 (dia de viagem, limite 90): 33,33.
- d-006: 54,90.
- d-012: 47,20.
- Um item de 0,00 depois de o saldo do dia esgotar: `aprovado` com 0,00.

### RN-011 — Hospedagem

**Regra:** N é lido da descrição. Vale **somente a primeira ocorrência** de um número inteiro em algarismos seguido, com espaços opcionais, de "diária(s)" ou "noite(s)", sem diferenciar maiúsculas e acentos. Se esse número for 0, ou se não houver ocorrência, N = 1. Nenhuma outra ocorrência é considerada. Um número que faz parte de um decimal (como 1,5 ou 1.5) não é inteiro e não conta. O teto é N × 250,00. Cada despesa é avaliada isoladamente, e a ampliação de viagem não se aplica. Pago = `min(valor considerado, teto)`. Sem corte: `aprovado`, `DENTRO_DO_LIMITE`. Com corte: `aprovado_parcial`, `LIMITE_HOSPEDAGEM`.
**Origem:** política do RH, itens 3 e 4; decisão AMB-003.
**Aceite:**
- d-010 ("2 diarias", 480,00): teto 500,00, pago por inteiro.
- d-013 lê N = 3.
- "Hotel, duas diárias" com 480,00 e nota: N = 1, pago 250,00.
- "0 noites": N = 1.
- "0 noites e 2 diarias" com 480,00 e nota: N = 1, pago 250,00.
- "2 diarias e 0 noites": N = 2.
- "1,5 diarias" com 480,00 e nota: N = 1, pago 250,00.
- Derivado: 3 diárias por 800,00 com nota paga 750,00.
- Duas hospedagens na mesma data têm, cada uma, o seu teto.

### RN-012 — Total

**Regra:** `total_reembolsavel` é a soma dos `valor_aprovado`, com 2 casas.
**Origem:** decisão AMB-014 (total).
**Aceite:** o total do exemplo oficial é 815,43.

### RN-013 — Dia da semana e plantão

**Regra:** o dia da semana e o texto da descrição, fora a leitura das diárias, não alteram nenhum cálculo.
**Origem:** decisão AMB-012 (a política é silenciosa).
**Aceite:** d-012 (sábado, "plantao", 47,20) é pago por inteiro.

---

## 6. Ambiguidades identificadas e decisões

> Cada decisão foi tomada pelo responsável do projeto. A justificativa é de critério de negócio.

| ID | Texto original do RH | O que não estava claro | Decisão e justificativa | Regra |
|---|---|---|---|---|
| AMB-001 | "R$ 60 por dia" e "R$ 80 por dia" | Limite por despesa ou soma da categoria no dia | Soma da categoria por dia. O RH disse "por dia", e a soma impede o fracionamento. | RN-010 |
| AMB-002 | "reembolsadas parcialmente" | Cortar o excedente ou recusar o item. Qual item absorve o corte | Corta o excedente, e os itens consomem o limite na ordem da entrada. É verificável item a item, como no processo manual. | RN-010 |
| AMB-003 | "R$ 250 por diária" | A entrada não tem número de diárias | Lido da descrição, em algarismos. Sem número, vale 1 diária. A quantidade está na descrição, e a reserva segue a política literal. | RN-011 |
| AMB-004 | "Duplicatas devem ser tratadas" | O que é duplicata e como tratar | Mesma data, categoria, fornecedor e valor, entre despesas elegíveis. A primeira é paga e as demais são recusadas. Sem fornecedor, nunca é duplicata. "Tratar" costuma ser pagar uma vez, e recusar a cópia com nota só porque a primeira não tinha seria duro. | RN-008 |
| AMB-005 | "acima de R$ 100" | Se 100,00 exige nota. Qual valor se compara | Exige quando o valor da despesa é maior que 100,00, comparando o valor individual lançado. "Acima de" é literal, e a nota é por despesa. | RN-007 |
| AMB-006 | "Nota fiscal é obrigatória" | O que fazer sem nota | Recusa integral. "Obrigatória" é condição para reembolsar. | RN-007 |
| AMB-007 | "lançadas dentro do período de competência" | Qual data. Extremos inclusivos. Qual campo define o período | `data` é a de lançamento, `inicio`–`fim` define o período, extremos inclusivos, fora é recusado. É o único dado disponível. | RN-006 |
| AMB-008 | Sem texto (d-011 = 33,333) | Quando e como arredondar | Na entrada, a 2 casas, meio para cima. Dinheiro vive em centavos. | RN-002 |
| AMB-009 | "em viagem" | Não há campo de viagem | Dias cobertos por hospedagem, inclusive recusada, exceto inválida e estorno. A ampliação vale só para alimentação e transporte. A hospedagem é a única evidência, e ampliar a própria hospedagem seria circular. | RN-009, RN-010 |
| AMB-010 | "Categorias fora da política" | Maiúsculas e sinônimos (d-005, d-014) | Ignora maiúsculas e espaços nas pontas, sem sinônimos e sem acentos. Maiúsculas são formato, e sinônimos seriam requisito inventado. | RN-003, RN-005 |
| AMB-011 | Sem texto (d-009 = −45,00) | O que fazer com valor negativo | Ignorado. Não é despesa e não tem vínculo com nenhuma despesa original. | RN-004 |
| AMB-012 | Sem texto (d-012, sábado e plantão) | Se fim de semana ou plantão muda a regra | Não muda. Recusar seria inventar um requisito. | RN-013 |
| AMB-013 | Sem texto | Ordem das regras quando mais de uma incide | Seção 8. A ordem decorre das decisões anteriores, com um só motivo por item. | Seção 8 |
| AMB-014 | Sem texto | Formato da saída | Seção 4. Quatro status, motivo sempre presente e posição em todo item. O enunciado pede que cada decisão seja justificada. | RN-012 |
| AMB-015 | Sem texto | Entrada inválida | Erro estrutural aborta, erro de item recusa só o item, e os campos inválidos saem nulos. Um item ruim não derruba o cálculo. | RN-001 |

---

## 7. Casos de borda

| Caso | Comportamento esperado | Regra |
|---|---|---|
| Valor exatamente 100,00 sem nota (d-003) | Segue | RN-007 |
| Valor 100,01 sem nota (d-004) | Recusado | RN-007 |
| 100,004 sem nota | Vira 100,00 e segue | RN-002, RN-007 |
| Valor igual ao saldo do dia | Pago por inteiro | RN-010 |
| Data igual a `inicio` ou `fim` (d-014) | Dentro do período | RN-006 |
| Dois itens que passam do limite (d-001, d-002) | 60,00 e 0,00 | RN-010 |
| Três cópias idênticas | A primeira é mantida e as duas outras são `DUPLICATA` | RN-008 |
| Primeira cópia sem nota e segunda com nota (acima de 100,00) | Segunda paga | RN-007, RN-008 |
| Fornecedor diferente só em maiúsculas | Mesmo fornecedor | RN-008 |
| Duas despesas iguais sem fornecedor | Não são duplicatas | RN-008 |
| `tem_nota_fiscal` ausente | Vale falso | RN-007 |
| Categoria em maiúsculas (d-014) | Normalizada | RN-003 |
| Categoria com acento | Fora da política | RN-003, RN-005 |
| Hospedagem sem número de diárias, ou "0 noites", ou "duas diárias" | N = 1 | RN-011 |
| "0 noites e 2 diarias" | N = 1 | RN-011 |
| "2 diarias e 0 noites" | N = 2 | RN-011 |
| Duas hospedagens no mesmo dia | Cada uma com o seu teto | RN-011 |
| Despesa em 16/07, dia de saída do hotel | Limite base | RN-009 |
| Hospedagem recusada, inclusive fora do período | Ainda cobre dias de viagem | RN-009 |
| Hospedagem `DADO_INVALIDO` | Não cobre nada | RN-001, RN-009 |
| Estorno de hospedagem | Não cobre dias de viagem | RN-004, RN-009 |
| `id` ausente | `DADO_INVALIDO`, `id` nulo, identificado pela `posicao`; os demais seguem | RN-001 |
| `valor` não numérico | Recusado, `valor_lancado` e `valor_considerado` nulos | RN-001 |
| Colaborador ou `colaborador.id` ausente | `colaborador_id` nulo, cálculo normal | RN-001 |
| `competencia` divergente | Aborta | RN-001 |
| `despesas` vazia | Resultado válido, total 0,00 | RN-001, RN-012 |
| Valor zero | Despesa comum, `aprovado` com 0,00 | RN-002, RN-010 |
| Valor zero depois de o saldo do dia esgotar | `aprovado` com 0,00, `DENTRO_DO_LIMITE` | RN-010 |
| Item fora do período e sem nota (acima de 100,00) | Recusado com `FORA_DO_PERIODO`, o motivo da regra de menor número | RN-006, RN-007, Seção 8 |
| Alimentação no mesmo dia: 150,00 sem nota e depois 50,00 | O primeiro é `SEM_NOTA_FISCAL`. O segundo é pago por inteiro (50,00), porque o recusado não consome limite | RN-007, RN-010, Seção 8 |
| `tem_nota_fiscal` que não seja verdadeiro ou falso, ou `fornecedor`/`descricao` que não sejam texto | `DADO_INVALIDO` só no item | RN-001 |
| "1,5 diarias" | N = 1, porque 1,5 não é inteiro | RN-011 |
| `fornecedor` igual a `null` ou a um número | `DADO_INVALIDO` só no item | RN-001 |
| `descricao` igual a `null` | `DADO_INVALIDO` só no item | RN-001 |
| `id` vazio ("") | `DADO_INVALIDO`, `id` nulo, identificado pela `posicao` | RN-001 |
| `categoria` vazia | `CATEGORIA_FORA_DA_POLITICA` | RN-003, RN-005 |
| Duas despesas iguais com fornecedor vazio | Não são duplicatas (fornecedor vazio equivale a ausente) | RN-008 |
| Elemento de `despesas` que não é um objeto | `DADO_INVALIDO`, campos nulos, identificado pela `posicao` | RN-001 |
| `colaborador` que não é objeto, ou com `id` que não é texto | `colaborador_id` nulo, cálculo normal | RN-001 |
| `inicio` ou `fim` vazios, ou `periodo` nulo | Erro estrutural, aborta | RN-001 |
| `valor` 33,333 (d-011) | `valor_lancado` 33,333 (o original) e `valor_considerado` 33,33 | RN-002, Seção 4 |
| `valor` inteiro (100) ou com 1 casa (72,5) | `valor_lancado` sai 100,00 e 72,50 (no mínimo 2 casas) | Seção 4 |
| Item pago por inteiro, ou recusado por limite esgotado | Sai com `detalhes` (limite aplicado e dia de viagem, ou teto e diárias) | RN-010, RN-011, Seção 4 |
| Item recusado ou ignorado antes dos limites (por exemplo, sem nota ou duplicata) | Sai sem `detalhes` | RN-004 a RN-008, Seção 4 |

## 8. Ordem de aplicação das regras

| Etapa | O que acontece | Regra |
|---|---|---|
| 0 | Validação | RN-001 |
| 1 | Arredondamento e normalização de categoria | RN-002, RN-003 |
| 2 | Estorno é ignorado | RN-004 |
| 3 | Categoria fora da política é recusada | RN-005 |
| 4 | Fora do período é recusada | RN-006 |
| 5 | Falta de nota é recusada | RN-007 |
| 6 | Duplicata, só entre os elegíveis | RN-008 |
| 7 | Limites: viagem, diárias e consumo na ordem da entrada | RN-009 a RN-011 |
| 8 | Total | RN-012 |

Um item que falha em mais de uma regra recebe o motivo da regra de menor número. Itens recusados ou ignorados não consomem limite. A cobertura de viagem (RN-009) é calculada à parte e só é consumida na etapa 7.

## 9. Critérios de aceite

O sistema está pronto quando:

- [ ] Para `despesas-exemplo.json`, o resultado é o da tabela abaixo.
- [ ] Cada regra de RN-001 a RN-013 tem pelo menos um caso com seus números.
- [ ] Um erro estrutural não gera resultado e informa o problema.
- [ ] Todo item traz um motivo com código, mensagem e regra.
- [ ] Todo item tem `posicao`, e a posição acompanha a ordem da entrada.

| Item | Status | Aprovado | Motivo |
|---|---|---|---|
| d-001 | aprovado_parcial | 60,00 | LIMITE_DIARIO |
| d-002 | recusado | 0,00 | LIMITE_DIARIO_ESGOTADO |
| d-003 | aprovado_parcial | 80,00 | LIMITE_DIARIO |
| d-004 | recusado | 0,00 | SEM_NOTA_FISCAL |
| d-005 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |
| d-006 | aprovado | 54,90 | DENTRO_DO_LIMITE |
| d-007 | recusado | 0,00 | DUPLICATA |
| d-008 | recusado | 0,00 | FORA_DO_PERIODO |
| d-009 | ignorado | 0,00 | ESTORNO_IGNORADO |
| d-010 | aprovado | 480,00 | DENTRO_DO_LIMITE |
| d-011 | aprovado | 33,33 | DENTRO_DO_LIMITE |
| d-012 | aprovado | 47,20 | DENTRO_DO_LIMITE |
| d-013 | recusado | 0,00 | SEM_NOTA_FISCAL |
| d-014 | aprovado_parcial | 60,00 | LIMITE_DIARIO |
| **Total** | | **815,43** | |

## 10. O que fica em aberto

Decididos, com ressalva:

- A conciliação de estorno com a despesa original está fora de escopo (AMB-011).
- A leitura das diárias depende de texto livre, só em algarismos (AMB-003).
- O dia de saída do hotel não entra na cobertura de viagem (AMB-009).
- Dois gastos reais idênticos podem ser tratados como duplicata (AMB-004).
- Estadias sobrepostas não são verificadas entre si (RN-011).
- `id` repetido não é verificado.

Provisórios, ainda não decididos: nenhum.
