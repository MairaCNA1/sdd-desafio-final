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
java -jar target/reembolso.jar calcular --input exemplos/despesas-exemplo.json --output resultado.json
```

O comando lê o arquivo de `--input`, calcula e grava o resultado em `--output`.
Os argumentos podem vir em qualquer ordem. Ajuda:

```bash
java -jar target/reembolso.jar --help
```

### Exemplo oficial

Com `exemplos/despesas-exemplo.json`, o resultado tem 14 itens e
`"total_reembolsavel": 815.43`. Início do arquivo gravado:

```json
{
  "colaborador_id": "c-0417",
  "competencia": "2026-07",
  "total_reembolsavel": 815.43,
  "itens": [
    {
      "posicao": 1,
      "id": "d-001",
      "categoria": "alimentacao",
      "valor_lancado": 72.50,
      "valor_considerado": 72.50,
      "valor_aprovado": 60.00,
      "status": "aprovado_parcial",
```

Cada item traz `status`, `valor_aprovado` e um `motivo` com `codigo`, `regra` e
`mensagem`. O formato completo da entrada e da saída está na seção 4 da spec.

## Códigos de saída

| Código | Quando |
|---|---|
| 0 | Resultado gravado. |
| 1 | Erro na entrada: erro estrutural (por exemplo, `periodo` ausente ou `competencia` divergente das datas), JSON malformado, arquivo vazio, inexistente ou que não é UTF-8, ou falha ao gravar. A mensagem vai para `stderr` e o arquivo de saída **não é criado nem alterado**. |
| 2 | Uso inválido da linha de comando (argumento faltando, repetido ou desconhecido). |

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
```

`Main` é a única classe que lê e grava arquivos. O núcleo (`Motor` e as etapas) recebe
os dados já lidos e devolve o resultado, sem tocar arquivos.
