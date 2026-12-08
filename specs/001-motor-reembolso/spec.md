# Spec — Motor de Cálculo de Reembolso

**Versão:** 2.1 · **Status:** política v4 aprovada pelo responsável, texto em revisão · **Última alteração:** 2026-12-08

> **Regra de ouro deste arquivo:** ele descreve o QUÊ e o PORQUÊ. Nenhuma linha
> aqui cita linguagem, biblioteca, classe, função ou estrutura de pastas.
> Se apareceu solução, o lugar dela é o `plan.md`.
>
> **Teste de aceitação da própria spec:** uma pessoa que nunca viu o projeto
> consegue, lendo só este arquivo, verificar se o sistema está correto?

---

## 1. Problema

Hoje o financeiro confere, numa planilha, cada despesa de cada colaborador contra a política de reembolso, item por item. O processo é lento, e a política é ambígua, então analistas diferentes decidem de forma diferente. Desde a v4, os limites variam por centro de custo e há despesas em moeda estrangeira.

## 2. Objetivo

Dado o conjunto de despesas de um colaborador num período, o sistema informa quanto é reembolsável em cada despesa, o motivo da decisão e o total reembolsável. Ele segue a política v4, lida de um arquivo (limites por centro de custo, RN-014), e converte para reais as despesas em moeda estrangeira antes de aplicá-la (RN-015), com as interpretações da seção 6.

## 3. Fora de escopo

- Não concilia estorno com a despesa original (AMB-011).
- Não considera dia da semana nem o texto da descrição, exceto a quantidade de diárias de hospedagem (AMB-012, AMB-003).
- Não reconhece sinônimos de categoria, nem acentuação ou separadores diferentes. Só ignora maiúsculas e espaços nas pontas (AMB-010).
- Não verifica a autenticidade da nota fiscal. Usa só o indicador de presença.
- Processa um colaborador e um período por execução.
- Não paga, não aprova manualmente e não integra com sistemas financeiros.
- Não define os limites: eles vêm do arquivo de política da execução (RN-014). O sistema não altera esse arquivo.
- Não implementa a fila de aprovação manual da v4 (item C do comunicado do RH). Despesa com valor reembolsável acima de R$ 500 continua aprovada automaticamente, dentro dos limites (AMB-028).
- Não estima taxa de câmbio: sem cotação, o item é recusado (AMB-024, AMB-025).
- Não confere o código de moeda contra a lista oficial. Só o formato (AMB-023).

## 4. Entrada e saída

O sistema é acionado por um comando de cálculo que recebe um arquivo de entrada e o arquivo de política, recebe opcionalmente o arquivo de câmbio, e produz um arquivo de resultado.

**Entrada:** conforme `exemplos/despesas-exemplo.json` (e, para a v4, os arquivos de `exemplos/envelope/`). Campos e significado:

| Campo | Tipo | Significado | Obrigatório |
|---|---|---|---|
| `colaborador` (`id`, `nome`, `centro_custo`) | objeto | `id` e `nome` só identificam. O `centro_custo` escolhe a tabela de limites (RN-014) | não |
| `periodo.competencia` | texto `AAAA-MM` | Mês de competência | sim |
| `periodo.inicio`, `periodo.fim` | data | Limites do período, inclusivos | sim |
| `despesas` | lista | Despesas do período. Pode ser vazia | sim |
| `despesas[].id` | texto | Identifica a despesa no resultado | sim |
| `despesas[].data` | data | Data da despesa. Vale como data de lançamento | sim |
| `despesas[].categoria` | texto | Categoria da despesa | sim |
| `despesas[].descricao` | texto | Usada só para ler a quantidade de diárias | não (ausente ou vazia = vazio) |
| `despesas[].fornecedor` | texto | Usado só na detecção de duplicata | não (ausente ou vazio = a despesa nunca é duplicata) |
| `despesas[].valor` | número | Valor na moeda da despesa (em reais quando a moeda é `BRL`). Negativo é estorno. Aceita mais de 2 casas | sim |
| `despesas[].moeda` | texto | Código da moeda do valor (ISO 4217, três letras). Ignora maiúsculas e espaços nas pontas. Ausente ou vazio = `BRL` | não |
| `despesas[].tem_nota_fiscal` | verdadeiro/falso | Indica a presença de nota fiscal | não (ausente = falso) |

**Arquivo de política** (obrigatório em toda execução; RN-014). Campos e significado:

| Campo | Tipo | Significado | Obrigatório |
|---|---|---|---|
| `versao` | texto | Identifica a versão da política. Só informativo | não |
| `vigencia` | data `AAAA-MM-DD` | Início da vigência. Só informativo | não |
| `moeda_base` | texto | Moeda dos limites. Quando presente, precisa ser `BRL` | não |
| `padrao` | objeto | Tabela de limites usada quando o centro de custo não tem tabela própria | sim |
| `centros_custo` | objeto | Uma tabela de limites por centro de custo. A chave é o nome do centro. Pode ser vazio | sim |
| tabela (`padrao` ou de um centro) | objeto | Uma entrada por categoria. A chave é a categoria | |
| `limite` | número, 0 ou mais | Limite em reais. 0,00 significa categoria não reembolsável | sim |
| `periodicidade` | texto | `dia` (limite por dia, RN-010) ou `diaria` (limite por diária, RN-011) | sim |
| `observacao` | texto | Só informativa | não |
| `nota_fiscal_obrigatoria_acima_de` | número, 0 ou mais | Valor, em reais, acima do qual a nota é obrigatória (RN-007). Vale para todos os centros de custo | sim |
| `acrescimo_em_viagem_percentual` | número, 0 ou mais | Acréscimo, em %, sobre os limites de alimentação e transporte em dia de viagem (RN-010). Vale para todos os centros de custo | sim |

**Arquivo de câmbio** (opcional; RN-015). Campos e significado:

| Campo | Tipo | Significado | Obrigatório |
|---|---|---|---|
| `moeda_base` | texto | Moeda de destino das taxas. Quando presente, precisa ser `BRL` | não |
| `fonte`, `observacao` | texto | Só informativos | não |
| `taxas` | objeto | Uma entrada por data `AAAA-MM-DD`, com a taxa de cada moeda (código de três letras) naquela data | sim |
| taxa | número maior que 0 | Reais por uma unidade da moeda | |

**Saída:** definida por mim. Estrutura e significado de cada campo:

| Campo | Significado |
|---|---|
| `colaborador_id` | Repetido da entrada. Nulo quando o colaborador está ausente ou não é um objeto, ou quando o `id` dele está ausente ou não é texto |
| `competencia` | Repetida da entrada |
| `politica_aplicada` | Qual política valeu: `versao` e `vigencia` (as do arquivo, nulas quando ausentes), `centro_custo` (o da entrada, sem espaços nas pontas, nulo quando ausente ou vazio) e `origem` (`centro_custo` quando a tabela dele foi usada, `padrao` caso contrário) |
| `total_reembolsavel` | Soma dos `valor_aprovado`, com 2 casas |
| `itens[]` | Uma entrada por despesa, na mesma ordem da entrada |
| `itens[].posicao` | Posição da despesa na lista de entrada, começando em 1. Presente em todo item |
| `itens[].id` | Identificação da despesa. Nulo quando ausente na entrada |
| `itens[].categoria` | Categoria já normalizada. Nula quando ausente |
| `itens[].valor_lancado` | Valor original, na moeda da despesa, sem arredondar e escrito com no mínimo 2 casas (33,333 sai 33,333; 100 sai 100,00; 72,5 sai 72,50). Nulo quando ausente ou inválido |
| `itens[].moeda` | Código da moeda, em maiúsculas (`BRL` quando ausente ou vazia). Nulo quando a moeda é inválida |
| `itens[].taxa_aplicada` | Taxa usada na conversão, como está no arquivo de câmbio, com no mínimo 2 casas. `1.00` para `BRL`. Nula quando a moeda é inválida, quando não há taxa ou quando a data da despesa é inválida, também para `BRL` |
| `itens[].valor_considerado` | Valor em reais, depois da conversão (RN-015) e do arredondamento a 2 casas. Nulo quando o valor está ausente ou inválido, ou quando não há taxa |
| `itens[].valor_aprovado` | Valor reembolsável do item, em reais |
| `itens[].status` | `aprovado`, `aprovado_parcial`, `recusado` ou `ignorado` |
| `itens[].motivo` | Sempre presente: `codigo`, `mensagem` e `regra` |
| `itens[].detalhes` | Presente em todo item de uma categoria com limite que chega às regras de limite (RN-010 e RN-011), seja `aprovado`, `aprovado_parcial` ou `recusado` por `LIMITE_DIARIO_ESGOTADO`. Ausente no item recusado ou ignorado antes dessas regras (RN-001 e RN-004 a RN-008). Categoria de periodicidade `dia`: `limite_aplicado` (o limite do dia, em reais, já com o acréscimo quando vale) e `dia_de_viagem` (se o dia é coberto por hospedagem, valha ou não o acréscimo à categoria). Categoria de periodicidade `diaria`: `limite_aplicado` (o teto, N × o limite por diária) e `diarias_consideradas` (o N) |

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
- `TAXA_DE_CAMBIO_AUSENTE` (RN-015)

**Erro estrutural:** nenhum resultado é produzido, a execução termina indicando falha e informa o problema encontrado. Vale também para o arquivo de política e para o de câmbio (RN-014, RN-015).

**Exemplo:** três despesas de alimentação, em 03/07 e 18/07, sem outras despesas nesses dias, de um colaborador sem centro de custo (vale a política padrão).

```json
{ "colaborador_id": "c-0417", "competencia": "2026-07", "total_reembolsavel": 107.20,
  "politica_aplicada": { "versao": "v4", "vigencia": "2026-07-01", "centro_custo": null, "origem": "padrao" },
  "itens": [
    { "posicao": 1, "id": "d-001", "categoria": "alimentacao",
      "valor_lancado": 72.50, "moeda": "BRL", "taxa_aplicada": 1.00, "valor_considerado": 72.50,
      "valor_aprovado": 60.00, "status": "aprovado_parcial",
      "motivo": { "codigo": "LIMITE_DIARIO", "regra": "RN-010",
                  "mensagem": "Excedente de 12,50 cortado ao limite diário de 60,00" },
      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
    { "posicao": 2, "id": "d-002", "categoria": "alimentacao",
      "valor_lancado": 38.00, "moeda": "BRL", "taxa_aplicada": 1.00, "valor_considerado": 38.00,
      "valor_aprovado": 0.00, "status": "recusado",
      "motivo": { "codigo": "LIMITE_DIARIO_ESGOTADO", "regra": "RN-010",
                  "mensagem": "Limite diário de alimentação já consumido" },
      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } },
    { "posicao": 3, "id": "d-012", "categoria": "alimentacao",
      "valor_lancado": 47.20, "moeda": "BRL", "taxa_aplicada": 1.00, "valor_considerado": 47.20,
      "valor_aprovado": 47.20, "status": "aprovado",
      "motivo": { "codigo": "DENTRO_DO_LIMITE", "regra": "RN-010",
                  "mensagem": "Valor dentro do limite diário de 60,00" },
      "detalhes": { "limite_aplicado": 60.00, "dia_de_viagem": false } } ] }
```

## 5. Regras de negócio

Cada regra recebe um ID (`RN-001`, ...). As tasks vão referenciar esses IDs.

### RN-001 — Validação da entrada

**Regra:**
- **Erros estruturais** abortam tudo: arquivo ilegível ou malformado; `periodo` ausente; `competencia` fora do formato `AAAA-MM`; `inicio` ou `fim` ausentes ou inválidos; `inicio` posterior a `fim`; o mês de `inicio` ou o de `fim` diferente de `competencia`; `despesas` ausente. Abortam também o arquivo de política ausente, ilegível ou fora do formato da seção 4 (RN-014) e o arquivo de câmbio informado, mas ilegível ou fora do formato (RN-015). Uma lista vazia é válida e gera total 0,00, sem itens.
- **Erros de item** recusam só o item (`DADO_INVALIDO`) e os demais seguem: `id`, `data`, `categoria` ou `valor` ausente; `valor` não numérico; `data` inválida; `tem_nota_fiscal` que não seja verdadeiro ou falso; `fornecedor` ou `descricao` que não sejam texto; `moeda` que não seja texto ou que, sem os espaços das pontas, não tenha exatamente três letras (RN-015).
- Um item `DADO_INVALIDO` não entra em nenhum cálculo (limites, duplicata, viagem).
- No item inválido, `id`, `categoria`, `valor_lancado` e `valor_considerado` ausentes ou inválidos saem nulos. A categoria, quando existe, sai normalizada. O colaborador ausente, ou sem `id`, gera `colaborador_id` nulo, e o cálculo segue normalmente.
- **Tipos, nulos e vazios:**
  - `null`, ou um tipo diferente do declarado na seção 4, em qualquer campo da despesa torna o item `DADO_INVALIDO`. Para `valor`, texto e verdadeiro/falso não são números. `data` precisa ser uma data de calendário existente, no formato `AAAA-MM-DD`.
  - **Texto vazio** (sem caracteres, ou só com espaços): `id` vazio torna o item `DADO_INVALIDO`. `fornecedor` vazio equivale a fornecedor ausente e nunca participa da detecção de duplicata (RN-008). `descricao` vazia equivale a descrição ausente e vale vazio. `moeda` vazia equivale a moeda ausente e vale `BRL` (RN-015). `categoria` vazia não é reconhecida (RN-005). `data` e `valor` vazios são inválidos.
  - Um elemento de `despesas` que não é um objeto torna-se um item `DADO_INVALIDO` com todos os campos nulos, identificado pela `posicao`.
  - `periodo`, `competencia`, `inicio`, `fim` ou `despesas` ausentes, nulos ou de tipo errado, e `inicio` ou `fim` vazios, são erros estruturais.
  - `colaborador` que não é um objeto, ou com `id` ausente ou que não é texto, gera `colaborador_id` nulo.
  - `centro_custo` ausente, nulo, vazio ou que não seja texto não é erro: vale a política padrão (RN-014).

**Origem:** decisão AMB-015 (a política não trata entrada inválida) e AMB-023 (moeda).
**Aceite:** um item sem `valor` é recusado e os outros são calculados. `competencia` "2026-08" com período de julho aborta. `despesas` vazia gera total 0,00. Dois itens sem `id` na mesma entrada continuam distinguíveis pela `posicao`. Um item com `valor` "abc" sai com `valor_lancado` e `valor_considerado` nulos. Um item com `tem_nota_fiscal` igual a "sim" é recusado com `DADO_INVALIDO`, e os demais seguem. Um item com `fornecedor` igual a `null` ou a um número é `DADO_INVALIDO`. Um item com `id` vazio ("") é recusado com `DADO_INVALIDO`. Um elemento de `despesas` que é um número vira um item `DADO_INVALIDO` com campos nulos. `colaborador` igual a "abc" gera `colaborador_id` nulo. Um item com `moeda` igual a 123, ou a "EURO", é `DADO_INVALIDO`. Um item com `moeda` "eur" vale `EUR`, e com `moeda` vazia vale `BRL`. Uma política sem `padrao` aborta.

### RN-002 — Arredondamento na entrada

**Regra:** `valor_considerado` é o valor lançado, convertido para reais quando a moeda não é `BRL` (RN-015), arredondado a 2 casas, meio para cima. A conversão e o arredondamento são feitos uma só vez, sobre o valor exato. Todas as regras usam o valor considerado.
**Origem:** decisão AMB-008 (a política não trata casas decimais) e AMB-026 (conversão).
**Aceite:** 33,333 → 33,33 (d-011). 10,005 → 10,01. 100,004 → 100,00. 22,00 EUR com taxa 5,93 → 130,46.

### RN-003 — Normalização de categoria

**Regra:** a categoria é comparada ignorando maiúsculas e espaços nas pontas, e nada além disso. As categorias reconhecidas são as que constam na tabela de limites aplicável (RN-014), comparadas do mesmo modo. Na política padrão da v4, são `alimentacao`, `transporte_urbano` e `hospedagem`.
**Origem:** política do RH, item 9; decisão AMB-010.
**Aceite:** `ALIMENTACAO` (d-014) é tratada como `alimentacao`. `alimentação`, com acento, não é reconhecida.

### RN-004 — Estorno

**Regra:** valor considerado negativo → `ignorado`, aprovado 0,00, `ESTORNO_IGNORADO`. Não afeta limites, duplicatas nem total.
**Origem:** decisão AMB-011 (a política não trata valor negativo).
**Aceite:** d-009 vale 0,00 e o total não muda.

### RN-005 — Categoria fora da política

**Regra:** categoria que não consta na tabela aplicável (RN-014), ou que consta com limite 0,00 (categoria não reembolsável), → `recusado`, `CATEGORIA_FORA_DA_POLITICA`, inclusive para valor 0,00. A mensagem diz qual é a categoria e, quando a tabela é a de um centro de custo, qual é o centro.
**Origem:** política do RH, item 9; decisões AMB-010, AMB-018 e AMB-019.
**Aceite:** d-005 (`coworking`, 89,00) é recusado. Sob o centro de custo `CC-ENG-PLATAFORMA` (hospedagem com limite 0,00), d-010 e d-013 são recusadas. `representacao` sob a política padrão (f-003) é recusada. Hospedagem sob `CC-ADM`, que não a lista, é recusada, sem herdar o limite do padrão.

### RN-006 — Período de competência

**Regra:** a despesa só segue se `inicio ≤ data ≤ fim`, com extremos inclusivos. Caso contrário, `recusado`, `FORA_DO_PERIODO`.
**Origem:** política do RH, item 7; decisão AMB-007.
**Aceite:** d-008 (15/04) é recusado. d-014 (31/07) é aceito. Uma despesa em 01/07 é aceita.

### RN-007 — Nota fiscal

**Regra:** se o valor considerado, já em reais, for maior que o valor da política (`nota_fiscal_obrigatoria_acima_de`, 100,00 na v4, igual para todos os centros de custo) e não houver nota (ausente = falso), a despesa é `recusada` integralmente, `SEM_NOTA_FISCAL`.
**Origem:** política do RH, item 5; decisões AMB-005, AMB-006, AMB-020 e AMB-029.
**Aceite:** d-003 (100,00) segue sem nota. d-004 (100,01) e d-013 (690,00) são recusados. 100,01 com nota segue. 40,00 USD com taxa 5,50 (220,00 em reais) sem nota é recusado.

### RN-008 — Duplicatas

**Regra:** são duplicatas as despesas de mesma data, mesma categoria, mesmo fornecedor (ignorando maiúsculas e espaços nas pontas), mesma moeda e mesmo valor considerado (em reais). A descrição e o `id` não contam. A comparação é feita **só entre despesas elegíveis** (que passaram nas etapas 1 a 5 da seção 8). A primeira, na ordem da entrada, é mantida. As seguintes são `recusadas`, `DUPLICATA`, com a mensagem citando o `id` mantido. Uma despesa sem `fornecedor` (campo ausente ou vazio) não participa da detecção: nunca é duplicata nem torna outra duplicata.
**Origem:** política do RH, item 8; decisões AMB-004 e AMB-029.
**Aceite:** d-007 é recusado como duplicata de d-006. Com três cópias idênticas, as duas últimas são recusadas. Se a primeira cópia (acima de 100,00) não tem nota e a segunda tem, a primeira é recusada por falta de nota e a segunda é paga. "Bistro Central" e "bistro central" são o mesmo fornecedor. Duas despesas iguais sem fornecedor não são duplicatas. Duas despesas iguais com fornecedor vazio não são duplicatas. Duas despesas iguais, em moedas diferentes, não são duplicatas.

### RN-009 — Dias de viagem

**Regra:** um dia é de viagem quando é coberto por uma despesa de hospedagem. A cobertura vai da data da despesa por N dias consecutivos, contando a própria data. N vem da RN-011. Conta qualquer hospedagem de categoria que conste na tabela aplicável (inclusive com limite 0,00), **mesmo se for recusada**: por `FORA_DO_PERIODO`, cuja cobertura pode alcançar dias do período, por `CATEGORIA_FORA_DA_POLITICA` (limite 0,00) ou por `TAXA_DE_CAMBIO_AUSENTE`. Não contam hospedagem `DADO_INVALIDO`, hospedagem de uma categoria que a tabela aplicável não lista, nem estorno de hospedagem (valor negativo). Valor zero conta.
**Origem:** política do RH, item 6; decisões AMB-009 e AMB-019.
**Aceite:** d-010 cobre 14 e 15/07. Em 16/07, o dia de saída, vale o limite base. d-013 cobre 22 a 24/07 mesmo recusada. Uma hospedagem de 30/06 com 3 diárias, recusada por período, cobre 01 e 02/07. Uma hospedagem sem valor não cobre nada. Um estorno de −480,00 "Hotel, 2 diarias" em 14/07, sem hospedagem positiva, não cobre 14 e 15/07: os limites seguem os da base. Uma hospedagem sob `CC-ENG-PLATAFORMA` (limite 0,00), recusada, ainda cobre os seus dias. Uma hospedagem sob `CC-ADM`, que não a lista, não cobre nada.

### RN-010 — Limite diário

**Regra:** cada categoria de periodicidade `dia` tem, na tabela aplicável (RN-014), um limite por dia, somado entre todos os itens da categoria no dia (na política padrão da v4: 60,00 para alimentação e 80,00 para transporte). Em dia de viagem, o limite de alimentação e o de transporte recebem o acréscimo percentual da política (50% na v4: 90,00 e 120,00 no padrão). Representação e as demais categorias de periodicidade `dia` não recebem acréscimo. Os itens elegíveis do dia consomem o saldo na ordem da entrada. Cada item recebe `min(valor considerado, saldo)`, e o saldo diminui do valor aprovado.
- Aprovado igual ao considerado: `aprovado`, `DENTRO_DO_LIMITE`.
- Aprovado menor que o considerado e maior que 0: `aprovado_parcial`, `LIMITE_DIARIO`.
- Valor considerado maior que 0 e aprovado 0 por falta de saldo: `recusado`, `LIMITE_DIARIO_ESGOTADO`.
- Valor considerado 0,00 é sempre `aprovado`, `DENTRO_DO_LIMITE`, mesmo com o saldo esgotado.
- Valor igual ao saldo é pago por inteiro.

**Origem:** política do RH, itens 1, 2, 4 e 6; decisões AMB-001, AMB-002 e AMB-009 (v3), e AMB-020 e AMB-021 (v4).
**Aceite:**
- 03/07: d-001 60,00 e d-002 0,00.
- 06/07: d-003 80,00.
- d-014: 60,00.
- d-011 (dia de viagem, limite 90): 33,33.
- d-006: 54,90.
- d-012: 47,20.
- Um item de 0,00 depois de o saldo do dia esgotar: `aprovado` com 0,00.
- Sob `CC-COMERCIAL`: representação de 340,00 em 13/07 recebe 300,00 (e-001). Alimentação de 95,00 em 23/07, dia de viagem (limite 90,00 × 1,5 = 135,00), é paga por inteiro (e-008). Alimentação de 130,46 em 14/07 recebe 90,00 (e-002).
- Sob `CC-ENG-PLATAFORMA`: d-001 (72,50) é paga por inteiro (limite 75,00) e d-002 (38,00) recebe 2,50.

### RN-011 — Hospedagem

**Regra:** N é lido da descrição. Vale **somente a primeira ocorrência** de um número inteiro em algarismos seguido, com espaços opcionais, de "diária(s)" ou "noite(s)", sem diferenciar maiúsculas e acentos. Se esse número for 0, ou se não houver ocorrência, N = 1. Nenhuma outra ocorrência é considerada. Um número que faz parte de um decimal (como 1,5 ou 1.5) não é inteiro e não conta. O teto é N × o limite por diária da categoria de periodicidade `diaria` na tabela aplicável (250,00 no padrão da v4 e 400,00 no `CC-COMERCIAL`). Cada despesa é avaliada isoladamente, e a ampliação de viagem não se aplica. Pago = `min(valor considerado, teto)`. Sem corte: `aprovado`, `DENTRO_DO_LIMITE`. Com corte: `aprovado_parcial`, `LIMITE_HOSPEDAGEM`.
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
- Sob `CC-COMERCIAL`, "3 noites" por 1.200,00 com nota (e-007): teto 3 × 400,00 = 1.200,00, pago por inteiro.
- Sob a política padrão, "1 diaria" por 310,00 com nota (f-002): teto 250,00, pago 250,00.

### RN-012 — Total

**Regra:** `total_reembolsavel` é a soma dos `valor_aprovado` (todos em reais), com 2 casas.
**Origem:** decisão AMB-014 (total).
**Aceite:** o total do exemplo oficial sob a política padrão é 815,43 (seção 9).

### RN-013 — Dia da semana e plantão

**Regra:** o dia da semana e o texto da descrição, fora a leitura das diárias, não alteram nenhum cálculo.
**Origem:** decisão AMB-012 (a política é silenciosa).
**Aceite:** d-012 (sábado, "plantao", 47,20) é pago por inteiro.

### RN-014 — Política por centro de custo

**Regra:**
- A política é lida de um arquivo da execução e nunca fica embutida no sistema. Ela vale para todo o período processado: a tabela lida vale para todas as despesas, sem versão por data.
- A tabela aplicável é a do centro de custo do colaborador (`colaborador.centro_custo`), quando ele consta em `centros_custo`. Caso contrário, é `padrao`. Vale `padrao` quando o centro de custo está ausente, nulo, vazio, não é texto, ou não consta na política. A comparação do centro de custo ignora maiúsculas e espaços nas pontas.
- A tabela de um centro de custo **substitui** a padrão por inteiro, sem herdar: uma categoria que ela não lista não é reconhecida (RN-005).
- Cada categoria tem um `limite` (0 ou mais, em reais) e uma `periodicidade`: `dia` (RN-010) ou `diaria` (RN-011). Limite 0,00 significa categoria não reembolsável (RN-005).
- `nota_fiscal_obrigatoria_acima_de` (RN-007) e `acrescimo_em_viagem_percentual` (RN-010) são da política, iguais para todos os centros de custo.
- `versao` e `vigencia` são só informativas: vão para a saída (`politica_aplicada`) e não bloqueiam o cálculo, nem quando a competência é anterior à vigência.
- **Erro estrutural** (RN-001): arquivo de política ausente, ilegível ou malformado; `padrao` ou `centros_custo` ausente ou que não seja objeto; `nota_fiscal_obrigatoria_acima_de` ou `acrescimo_em_viagem_percentual` ausente, não numérico ou negativo; categoria com `limite` ausente, não numérico ou negativo; `periodicidade` ausente ou diferente de `dia` e `diaria`; `moeda_base` presente e diferente de `BRL`; dois centros de custo, ou duas categorias de uma mesma tabela, com o mesmo nome depois de ignorar maiúsculas e espaços nas pontas.

**Origem:** comunicado do RH v4, item A; decisões AMB-016 a AMB-022.
**Aceite:** o colaborador de `CC-COMERCIAL` usa os limites 90,00, 150,00 e 400,00 por diária, e a categoria `representacao` (300,00). "cc-comercial " (minúsculas e espaço no fim) usa a mesma tabela. O colaborador de `CC-SUPORTE-N2`, que não consta, usa o padrão e a saída traz `origem` `padrao`. Sem `centro_custo`, com `centro_custo` vazio ou igual a 7, vale o padrão. `CC-ADM` não lista hospedagem: uma hospedagem sua é recusada. Uma política sem `padrao`, ou com limite negativo, aborta.

### RN-015 — Moeda e câmbio

**Regra:**
- `moeda` ausente ou vazia vale `BRL`. O código ignora maiúsculas e espaços nas pontas e sai em maiúsculas. Um valor que não é texto, ou que não tem exatamente três letras, torna o item `DADO_INVALIDO` (RN-001). O sistema não confere o código contra a lista oficial.
- `BRL` não é convertida: a taxa é 1,00 e nenhum arquivo de câmbio é consultado. Se a data da despesa é inválida, a taxa fica nula, inclusive para `BRL` (AMB-030).
- Outra moeda é convertida com a taxa da **data da despesa**: valor considerado = valor lançado × taxa, arredondado uma só vez a 2 casas, meio para cima (RN-002). A taxa é a de reais por uma unidade da moeda. Não se tratam as casas decimais próprias de cada moeda.
- Quando a moeda não tem taxa na data da despesa (fim de semana ou feriado), vale a taxa mais recente anterior que traga aquela moeda, de qualquer idade.
- Quando não há taxa nenhuma assim, quando a moeda não consta no arquivo de câmbio, ou quando o arquivo de câmbio não foi informado, o item é `recusado` com `TAXA_DE_CAMBIO_AUSENTE`, e o `valor_considerado` é nulo. O sistema nunca estima uma taxa. Esse item é recusado na etapa 1 (seção 8), antes de qualquer outra regra: não é avaliado como estorno nem como duplicata.
- A partir da conversão, todas as regras usam reais: nota fiscal, duplicata, limites e total. Os limites da política são sempre em reais.
- **Erro estrutural** (RN-001), quando o arquivo de câmbio é informado: ilegível ou malformado; `taxas` ausente ou que não seja objeto; chave de `taxas` que não é uma data de calendário existente; código de moeda que não tem três letras; dois códigos de moeda da mesma data que sejam iguais depois de ignorar maiúsculas e espaços nas pontas (AMB-031); taxa não numérica ou menor ou igual a 0; `moeda_base` presente e diferente de `BRL`.

**Origem:** comunicado do RH v4, item B; decisões AMB-023 a AMB-027 e AMB-029 a AMB-031.
**Aceite:** 22,00 EUR em 14/07 (taxa 5,93) → 130,46. 14,50 EUR em 15/07 (5,88) → 85,26. 30,00 EUR em sábado, 18/07, sem cotação no dia, usa a de sexta, 17/07 (5,96) → 178,80. 40,00 USD em 20/07 (5,50) → 220,00, e sem nota é recusado por `SEM_NOTA_FISCAL`. 55,00 GBP em 21/07, sem GBP no arquivo de câmbio → `TAXA_DE_CAMBIO_AUSENTE`. Despesa sem `moeda` vale `BRL`. Com o arquivo de câmbio não informado, uma despesa em EUR é recusada e uma em BRL é calculada. Uma despesa em `BRL` com data inválida é `DADO_INVALIDO` e sai com `taxa_aplicada` nula. Um arquivo de câmbio com `usd` e `USD` na mesma data aborta.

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
| AMB-016 | "Os limites não são mais constantes... O motor precisa ler a política de fora" | Onde mora a política e como ela chega ao sistema | Um arquivo da execução, obrigatório e lido a cada cálculo. A política padrão é uma entrada do próprio arquivo, então nada fica embutido no sistema. O arquivo muda sem aviso, e ler a cada execução evita limite velho. | RN-014 |
| AMB-017 | "Alguns centros de custo não têm entrada na tabela. Nesse caso, aplica-se a política padrão" | O que é "não ter entrada": centro ausente, vazio, de tipo errado, ou com outras maiúsculas | Vale o padrão quando o centro de custo está ausente, nulo, vazio, não é texto ou não consta. A comparação ignora maiúsculas e espaços nas pontas, como na categoria. Uma despesa sem centro de custo não pode travar o cálculo, e a saída diz qual tabela valeu. | RN-014 |
| AMB-018 | Sem texto (centro de custo com tabela própria que não lista uma categoria) | A tabela do centro herda a padrão ou a substitui | Substitui, sem herdar. Uma categoria que ela não lista não é reconhecida. Herdar faria uma omissão valer um limite que ninguém escreveu para aquele centro. | RN-014, RN-005 |
| AMB-019 | "`CC-ENG-PLATAFORMA` não reembolsa `hospedagem` de forma alguma" | Como é a recusa, e se essa hospedagem ainda indica viagem | Limite 0,00 é categoria não reembolsável: recusa com `CATEGORIA_FORA_DA_POLITICA`, também para valor 0,00. A hospedagem recusada ainda cobre dias de viagem, porque a estadia ocorreu (a RN-009 já conta a recusada). Hospedagem que o centro nem lista não cobre. | RN-005, RN-009 |
| AMB-020 | Sem texto (nota fiscal e acréscimo de viagem no arquivo) | Se também variam por centro de custo, e a que categorias vale o acréscimo | São da política, iguais para todos os centros, como o arquivo traz. O acréscimo vale só para alimentação e transporte, como na AMB-009. | RN-007, RN-010 |
| AMB-021 | "`representacao`... limite de R$ 300 por dia" | Se o limite é por despesa ou por dia somado, e se amplia em viagem | Soma do dia por categoria, como a alimentação (AMB-001). Sem acréscimo de viagem (AMB-020). | RN-010 |
| AMB-022 | "Vigência imediata, retroativa à competência atual" | O que fazer com a vigência do arquivo | É informativa. A tabela lida vale para todo o período, sem versão por data, e a vigência vai para a saída. | RN-014 |
| AMB-023 | "um campo `moeda` (ISO 4217). Quando ausente, assume-se `BRL`" | Moeda vazia, em minúsculas, de tipo errado ou inexistente | Vazia vale `BRL`, como o fornecedor vazio. Ignora maiúsculas e espaços nas pontas. Tipo errado ou sem três letras é `DADO_INVALIDO`. A lista oficial não é conferida: um código de três letras sem taxa vira recusa por falta de taxa. | RN-015, RN-001 |
| AMB-024 | "a **taxa da data da despesa**" | Que taxa vale quando não há cotação no dia (fim de semana, feriado) | A mais recente anterior para a moeda, de qualquer idade. A cotação de dia útil vale até a próxima, como na prática do mercado. Sem anterior, o item é recusado. | RN-015 |
| AMB-025 | "As taxas estão em `cambio.json`" | Moeda sem taxa, arquivo de câmbio não informado, e `BRL` | Item recusado com `TAXA_DE_CAMBIO_AUSENTE`, e o cálculo segue. Estimar uma taxa seria inventar um valor. O arquivo é opcional: sem ele, só `BRL` é calculada. `BRL` vale 1,00. | RN-015 |
| AMB-026 | "Uma despesa em EUR é convertida antes de ser comparada ao limite" | Quando arredondar | Converte o valor exato e arredonda uma só vez a 2 casas, meio para cima. Arredondar antes e depois acumularia erro. | RN-002, RN-015 |
| AMB-027 | Sem texto (saída de despesa em moeda estrangeira) | O que o resultado mostra | `valor_lancado` fica na moeda original (D-007). `valor_considerado`, `valor_aprovado` e o total ficam em reais. `moeda`, `taxa_aplicada` e `politica_aplicada` tornam a decisão verificável. | Seção 4 |
| AMB-028 | "(Opcional) Fila de aprovação manual" | Se entra nesta versão | Fora de escopo. Despesa acima de R$ 500 continua aprovada automaticamente, dentro dos limites. O item muda os estados do resultado, e decidi não fazê-lo sem base nos arquivos recebidos. | Seção 3 |
| AMB-029 | "Os limites da política são sempre em BRL" | Em que moeda valem a nota fiscal e a duplicata | Em reais: o limite de nota compara o valor considerado, já convertido, e a duplicata compara a moeda e o valor considerado. 40,00 USD são 220,00 em reais, e é isso que a política limita. | RN-007, RN-008 |
| AMB-030 | Sem texto (taxa de um item `BRL` com data inválida) | Se `BRL` mantém a taxa 1,00 quando a data da despesa é inválida | Não: a taxa fica nula, para qualquer moeda. A taxa só é registrada quando a data é conhecida, e o item de data inválida não foi avaliado. Uma regra só, sem exceção para `BRL`. | RN-015, Seção 4 |
| AMB-031 | Sem texto (códigos de moeda repetidos no arquivo de câmbio) | O que fazer com `usd` e `USD` na mesma data | Erro estrutural, como as chaves repetidas da política (RN-014). Duas taxas para a mesma moeda no mesmo dia não têm como ser escolhidas, e escolher uma em silêncio mudaria o valor reembolsado. | RN-001, RN-015 |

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
| `centro_custo` ausente, nulo, vazio ou número | Política padrão, `origem` `padrao` | RN-001, RN-014 |
| `centro_custo` com outras maiúsculas ou espaços nas pontas | Mesma tabela do centro | RN-014 |
| Centro de custo que não consta na política (`CC-SUPORTE-N2`) | Política padrão | RN-014 |
| Centro de custo sem hospedagem na tabela (`CC-ADM`) | Hospedagem recusada como fora da política, sem herdar o padrão | RN-014, RN-005 |
| Hospedagem sob centro com limite 0,00 (`CC-ENG-PLATAFORMA`) | Recusada com `CATEGORIA_FORA_DA_POLITICA`, e ainda cobre dias de viagem | RN-005, RN-009 |
| `representacao` fora do `CC-COMERCIAL` | `CATEGORIA_FORA_DA_POLITICA` | RN-005, RN-014 |
| Representação acima de 300,00 no dia (`CC-COMERCIAL`) | Cortada em 300,00, sem acréscimo de viagem | RN-010 |
| `moeda` ausente ou vazia | `BRL` | RN-015 |
| `moeda` "eur" ou " EUR " | `EUR` | RN-015 |
| `moeda` número, nula ou sem três letras | `DADO_INVALIDO`, `moeda` nula | RN-001, RN-015 |
| Despesa em sábado ou feriado, sem cotação no dia | Usa a cotação anterior mais recente | RN-015 |
| Moeda sem taxa (GBP), ou arquivo de câmbio não informado | `TAXA_DE_CAMBIO_AUSENTE`, `valor_considerado` nulo | RN-015 |
| 40,00 USD, sem nota, taxa 5,50 | Vira 220,00 e é recusado por `SEM_NOTA_FISCAL` | RN-007, RN-015 |
| Duas despesas iguais em moedas diferentes | Não são duplicatas | RN-008 |
| Estorno em moeda estrangeira | Convertido, negativo e ignorado | RN-004, RN-015 |
| Política sem `padrao`, com limite negativo ou periodicidade desconhecida | Erro estrutural, aborta | RN-001, RN-014 |
| Câmbio informado e malformado, ou com taxa menor ou igual a 0 | Erro estrutural, aborta | RN-001, RN-015 |
| Câmbio com `usd` e `USD` (ou ` usd `) na mesma data | Erro estrutural, aborta | RN-001, RN-015 |
| Despesa em `BRL` com `data` ausente ou inválida | `DADO_INVALIDO`, `moeda` `BRL`, `taxa_aplicada` nula | RN-001, RN-015 |
| Competência anterior à `vigencia` da política | Calcula normalmente | RN-014 |
| Despesa com valor reembolsável acima de R$ 500 | Aprovada automaticamente, dentro dos limites (sem fila de aprovação) | Seção 3 |

## 8. Ordem de aplicação das regras

| Etapa | O que acontece | Regra |
|---|---|---|
| 0 | Validação (entrada e arquivos de apoio) e escolha da tabela de limites | RN-001, RN-014 |
| 1 | Conversão para reais (o item sem taxa é recusado aqui), arredondamento e normalização de categoria | RN-015, RN-002, RN-003 |
| 2 | Estorno é ignorado | RN-004 |
| 3 | Categoria fora da política (não consta na tabela, ou limite 0,00) é recusada | RN-005 |
| 4 | Fora do período é recusada | RN-006 |
| 5 | Falta de nota é recusada | RN-007 |
| 6 | Duplicata, só entre os elegíveis | RN-008 |
| 7 | Limites: viagem, diárias e consumo na ordem da entrada | RN-009 a RN-011 |
| 8 | Total | RN-012 |

Um item que falha em mais de uma regra recebe o motivo da etapa que vem primeiro na tabela (nas etapas 2 a 6, é a regra de menor número). O item sem taxa de câmbio é recusado na etapa 1, antes das demais. Itens recusados ou ignorados não consomem limite. A cobertura de viagem (RN-009) é calculada à parte e só é consumida na etapa 7.

## 9. Critérios de aceite

O sistema está pronto quando:

- [ ] Para `despesas-exemplo.json`, o resultado é o da tabela 9.1 sob a política padrão (a mesma entrada, sem `centro_custo`) e o da tabela 9.2 sob o centro de custo que o arquivo traz.
- [ ] Para os arquivos de `exemplos/envelope/` e a política `politica-v4.json`, o resultado é o das tabelas 9.3 e 9.4.
- [ ] Cada regra de RN-001 a RN-015 tem pelo menos um caso com seus números.
- [ ] Um erro estrutural, inclusive de política ou de câmbio, não gera resultado e informa o problema.
- [ ] Todo item traz um motivo com código, mensagem e regra.
- [ ] Todo item tem `posicao`, e a posição acompanha a ordem da entrada.
- [ ] A saída informa a política aplicada e, em todo item, a moeda e a taxa.

**9.1 — `despesas-exemplo.json` sob a política padrão** (o comportamento da v3 e a regressão da v4):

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

**9.2 — `despesas-exemplo.json` sob `CC-ENG-PLATAFORMA`** (alimentação 75,00, transporte 80,00 e hospedagem com limite 0,00):

| Item | Status | Aprovado | Motivo |
|---|---|---|---|
| d-001 | aprovado | 72,50 | DENTRO_DO_LIMITE |
| d-002 | aprovado_parcial | 2,50 | LIMITE_DIARIO |
| d-003 | aprovado_parcial | 80,00 | LIMITE_DIARIO |
| d-004 | recusado | 0,00 | SEM_NOTA_FISCAL |
| d-005 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |
| d-006 | aprovado | 54,90 | DENTRO_DO_LIMITE |
| d-007 | recusado | 0,00 | DUPLICATA |
| d-008 | recusado | 0,00 | FORA_DO_PERIODO |
| d-009 | ignorado | 0,00 | ESTORNO_IGNORADO |
| d-010 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |
| d-011 | aprovado | 33,33 | DENTRO_DO_LIMITE |
| d-012 | aprovado | 47,20 | DENTRO_DO_LIMITE |
| d-013 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |
| d-014 | aprovado | 61,00 | DENTRO_DO_LIMITE |
| **Total** | | **351,43** | |

**9.3 — `despesas-envelope.json` sob `CC-COMERCIAL`** (alimentação 90,00, transporte 150,00, hospedagem 400,00 por diária e representação 300,00):

| Item | Valor considerado | Status | Aprovado | Motivo |
|---|---|---|---|---|
| e-001 | 340,00 | aprovado_parcial | 300,00 | LIMITE_DIARIO |
| e-002 | 130,46 | aprovado_parcial | 90,00 | LIMITE_DIARIO |
| e-003 | 85,26 | aprovado | 85,26 | DENTRO_DO_LIMITE |
| e-004 | 178,80 | aprovado_parcial | 90,00 | LIMITE_DIARIO |
| e-005 | 220,00 | recusado | 0,00 | SEM_NOTA_FISCAL |
| e-006 | nulo | recusado | 0,00 | TAXA_DE_CAMBIO_AUSENTE |
| e-007 | 1.200,00 | aprovado | 1.200,00 | DENTRO_DO_LIMITE |
| e-008 | 95,00 | aprovado | 95,00 | DENTRO_DO_LIMITE |
| e-009 | 120,00 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |
| e-010 | 88,00 | aprovado | 88,00 | DENTRO_DO_LIMITE |
| **Total** | | | **1.948,26** | |

**9.4 — `despesas-envelope-cc-desconhecido.json`** (`CC-SUPORTE-N2` não consta na política, vale o padrão):

| Item | Valor considerado | Status | Aprovado | Motivo |
|---|---|---|---|---|
| f-001 | 58,00 | aprovado | 58,00 | DENTRO_DO_LIMITE |
| f-002 | 310,00 | aprovado_parcial | 250,00 | LIMITE_HOSPEDAGEM |
| f-003 | 190,00 | recusado | 0,00 | CATEGORIA_FORA_DA_POLITICA |
| f-004 | 65,76 | aprovado | 65,76 | DENTRO_DO_LIMITE |
| **Total** | | | **373,76** | |

## 10. O que fica em aberto

Decididos, com ressalva:

- A conciliação de estorno com a despesa original está fora de escopo (AMB-011).
- A leitura das diárias depende de texto livre, só em algarismos (AMB-003).
- O dia de saída do hotel não entra na cobertura de viagem (AMB-009).
- Dois gastos reais idênticos podem ser tratados como duplicata (AMB-004).
- Estadias sobrepostas não são verificadas entre si (RN-011).
- `id` repetido não é verificado.
- A taxa mais recente anterior vale de qualquer idade: uma moeda sem cotação por muitos dias usa uma taxa antiga (AMB-024). A data da cotação usada não aparece na saída.
- Do código de moeda só se confere o formato (AMB-023). Um código de três letras que não existe é tratado como moeda sem taxa.
- A periodicidade do arquivo define o método do limite (`dia`: RN-010, `diaria`: RN-011), mas a cobertura de viagem vem só da categoria `hospedagem` (RN-009).
- A fila de aprovação manual da v4 (item C do comunicado) não foi implementada (AMB-028). O comunicado diz que despesa acima de R$ 500 deixa de ser aprovada automaticamente. Aqui ela continua aprovada. É uma lacuna conhecida, decidida como fora de escopo.

Provisórios, ainda não decididos: nenhum.
