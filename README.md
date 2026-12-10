# Motor de Cálculo de Reembolso

CLI que lê um JSON de despesas corporativas de um colaborador e grava um JSON com a
decisão sobre cada despesa (aprovada, aprovada em parte, recusada ou ignorada), o
motivo de cada decisão e o total reembolsável.

Projeto do Desafio de Spec Driven Development. As regras de negócio **não** estão
neste arquivo: elas vivem na spec (veja [Documentação](#documentação)).

## Requisitos

- **Java 21** (JDK). O projeto compila com `maven.compiler.release` = 21.
- **Maven 3.9** ou superior.
- Internet na primeira compilação, para o Maven baixar as dependências (JUnit e Jackson).

Confira as versões antes de compilar:

```bash
mvn -v
```

A linha `Java version` deve mostrar `21.x`. Se mostrar outra versão, aponte o terminal
para o JDK 21 e confira de novo (o `JAVA_HOME` global da máquina pode apontar para
outro JDK).

PowerShell:

```powershell
$env:JAVA_HOME = "C:\caminho\do\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
mvn -v
```

Bash:

```bash
export JAVA_HOME=/caminho/do/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"
mvn -v
```

## Compilar e testar

Compila, roda todos os testes e gera o jar executável `target/reembolso.jar`:

```bash
mvn package
```

Só os testes:

```bash
mvn test
```

## Rodar

```bash
java -jar target/reembolso.jar calcular --input <despesas> --politica <politica> [--cambio <cambio>] --output <resultado>
```

| Argumento | Obrigatório | O que é |
|---|---|---|
| `--input` | sim | JSON com o colaborador, o período e as despesas. |
| `--politica` | sim | JSON com os limites de reembolso (padrão e, se houver, uma tabela por centro de custo). Sem ele o comando não roda. |
| `--cambio` | não | JSON com as cotações por data e moeda. Sem ele, só despesas em BRL são calculadas; as de outra moeda saem `recusado` com `TAXA_DE_CAMBIO_AUSENTE`. |
| `--output` | sim | Arquivo onde o resultado é gravado. |

Os argumentos podem vir em qualquer ordem, e cada um aceita uma só ocorrência. Os
formatos de política e de câmbio estão na seção 4 da spec. Ajuda:

```bash
java -jar target/reembolso.jar --help
```

### Exemplos prontos

Os arquivos estão em `exemplos/` e `exemplos/envelope/`. Os totais abaixo são os das
tabelas 9.2 a 9.4 da spec (a 9.1 é o mesmo exemplo sem `centro_custo`, total 815,43).

Exemplo oficial, que traz o centro de custo `CC-ENG-PLATAFORMA` (total **351,43**):

```bash
java -jar target/reembolso.jar calcular --input exemplos/despesas-exemplo.json --politica exemplos/envelope/politica-v4.json --output resultado.json
```

Envelope com moedas estrangeiras, centro de custo `CC-COMERCIAL` (total **1.948,26**):

```bash
java -jar target/reembolso.jar calcular --input exemplos/envelope/despesas-envelope.json --politica exemplos/envelope/politica-v4.json --cambio exemplos/envelope/cambio.json --output resultado-envelope.json
```

Centro de custo que a política não lista, vale o padrão (total **373,76**):

```bash
java -jar target/reembolso.jar calcular --input exemplos/envelope/despesas-envelope-cc-desconhecido.json --politica exemplos/envelope/politica-v4.json --cambio exemplos/envelope/cambio.json --output resultado-cc-desconhecido.json
```

Início do arquivo gravado para o exemplo oficial:

```json
{
  "colaborador_id": "c-0417",
  "competencia": "2026-07",
  "total_reembolsavel": 351.43,
  "politica_aplicada": {
    "versao": "v4",
    "vigencia": "2026-07-01",
    "centro_custo": "CC-ENG-PLATAFORMA",
    "origem": "centro_custo"
  },
  "itens": [
    {
      "posicao": 1,
      "id": "d-001",
      "categoria": "alimentacao",
      "valor_lancado": 72.50,
      "moeda": "BRL",
      "taxa_aplicada": 1.00,
      "valor_considerado": 72.50,
      "valor_aprovado": 72.50,
      "status": "aprovado",
```

Cada item traz `moeda`, `taxa_aplicada`, `status`, `valor_aprovado` e um `motivo` com
`codigo`, `regra` e `mensagem`. A saída informa a política aplicada (`politica_aplicada`).
O formato completo da entrada e da saída está na seção 4 da spec.

## Códigos de saída

| Código | Quando |
|---|---|
| 0 | Resultado gravado. |
| 1 | Erro na entrada, na política ou no câmbio: erro estrutural (por exemplo, `periodo` ausente, `competencia` divergente das datas, política sem `padrao` ou taxa de câmbio menor ou igual a zero), JSON malformado, arquivo vazio, inexistente ou que não é UTF-8, ou falha ao gravar. A mensagem vai para `stderr` e o arquivo de saída **não é criado nem alterado**. |
| 2 | Uso inválido da linha de comando (argumento obrigatório faltando, inclusive `--politica`, repetido, sem valor ou desconhecido). |

Erro em uma despesa isolada (por exemplo, sem `id` ou com `valor` que não é número)
**não** é erro de execução: só aquele item sai como `recusado` com o código
`DADO_INVALIDO`, e os demais são calculados.

## Codificação

Toda leitura e gravação de arquivo é em UTF-8, qualquer que seja a codificação padrão
do sistema (no Windows, costuma ser Cp1252).

## Documentação

| Arquivo | O que define |
|---|---|
| [`specs/001-motor-reembolso/spec.md`](specs/001-motor-reembolso/spec.md) | **O quê**: regras de negócio, entrada e saída, ordem das regras, critérios de aceite. É a fonte da verdade. |
| [`specs/001-motor-reembolso/plan.md`](specs/001-motor-reembolso/plan.md) | **Como**: arquitetura e decisões técnicas. |
| [`specs/001-motor-reembolso/tasks.md`](specs/001-motor-reembolso/tasks.md) | **Em que ordem**: tasks, hashes dos commits e a tabela de cobertura (regra → testes). |
| [`specs/001-motor-reembolso/DECISIONS.md`](specs/001-motor-reembolso/DECISIONS.md) | Registro de cada mudança de interpretação, escopo ou contrato. |
| [`CLAUDE.md`](CLAUDE.md) | Convenções de trabalho do projeto. |
| [`docs/sessions/`](docs/sessions/) | Sessões exportadas do Claude Code, em ordem. |
| [`docs/RELATORIO.md`](docs/RELATORIO.md) | Relatório do desafio. |
| [`DESAFIO.md`](DESAFIO.md), [`RUBRICA.md`](RUBRICA.md), [`FAQ.md`](FAQ.md) | Enunciado, rubrica e perguntas frequentes do desafio. |

## Estrutura do código

```
src/main/java/reembolso/   código (pacote único)
src/test/java/reembolso/   testes JUnit 5, nomeados pela regra (por exemplo rn007_...)
exemplos/                  entrada de referência do desafio
exemplos/envelope/         política (v4), câmbio e despesas do envelope (spec 2.0)
```

`Main` é a única classe que lê e grava arquivos. O núcleo (`Motor` e as etapas) recebe
os dados já lidos (despesas, política e câmbio) e devolve o resultado, sem tocar arquivos.
