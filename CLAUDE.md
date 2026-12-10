# CLAUDE.md

> Este arquivo é lido pelo Claude Code no início de toda sessão. É onde moram as
> convenções que você não quer repetir em todo prompt.

## O projeto

Motor de cálculo de reembolso de despesas corporativas. CLI que lê um JSON de
despesas e emite um JSON com o valor reembolsável e a justificativa de cada item.

## Fonte da verdade

`specs/001-motor-reembolso/spec.md` define **o que** o sistema faz.
`specs/001-motor-reembolso/plan.md` define **como**.
`specs/001-motor-reembolso/tasks.md` define **em que ordem**.

Quando o código e a spec discordarem, a spec está certa e o código é o bug —
a menos que a spec esteja errada, e nesse caso corrigimos a spec primeiro e
registramos em `DECISIONS.md`.

**Antes de implementar qualquer coisa, leia a task correspondente em `tasks.md`.**
Se o que eu pedi não está coberto por nenhuma task, me avise em vez de implementar.

## Regras de trabalho

- Toda regra de negócio vive na spec, não no chat e não em comentário de código.
- Se eu te explicar uma regra que não está na spec, **pare e me diga isso** antes
  de escrever código. Isso é um bug de spec.
- Todo commit referencia uma task: `feat(T-003): <descrição>`.
  Mudanças de documentação: `docs(spec):`, `docs(plan):`, `docs(tasks):`.
- Nenhuma regra de negócio entra sem teste.
- Uma task por vez, sem acumular várias tasks em um commit. Protocolo de dois
  commits por task (DT-010 do plano): `feat(T-00X)` (ou `test(T-00X)`) com código
  e testes, e em seguida `docs(tasks): conclui T-00X (<hash>)` com o hash no `tasks.md`.
- Resultado esperado de teste vem da spec ou do exemplo oficial, nunca só do
  comportamento atual do código. Não declare teste executado sem ter executado.
- Só commito depois de mostrar o diff e receber confirmação.
- Mudança de interpretação, escopo ou contrato: registre em `DECISIONS.md`.
- Nunca commitar `instrutor/` nem `PARECER-*.md` (já no `.gitignore`).

## Stack e comandos

- Linguagem: Java 21 (`maven.compiler.release` = 21). Build: Maven. Testes: JUnit 5.
- Dependência de execução: `jackson-databind` (só o modelo de árvore, `JsonNode`).
- Empacotamento: Shade gera `target/reembolso.jar` executável.
- Rodar: `java -jar target/reembolso.jar calcular --input <arquivo> --politica <arquivo> [--cambio <arquivo>] --output <arquivo>`
  (`--politica` é obrigatório; sem `--cambio` só despesas em BRL são calculadas, DT-014)
- Ajuda: `java -jar target/reembolso.jar --help`
- Testes: `mvn test`
- Build completo (compila, testa e gera o jar): `mvn package`
- Lint/format: nenhum configurado. Não inventar um sem uma task.
- Ambiente: o `JAVA_HOME` global pode apontar para outro JDK. Antes de rodar o
  Maven, confira com `mvn -v` que o Java é o 21.

## Convenções de código

- Pacote único `reembolso`, em `src/main/java`. Testes em `src/test/java`, no mesmo pacote.
- `Main` é a única classe que faz I/O (arquivos e console). O núcleo (`Motor` e o
  resto) recebe dados já lidos e devolve o resultado, sem tocar arquivos (DT-002).
- Regras de recusa são etapas (`Etapa`) em ordem fixa, e a primeira decisão vence (spec, seção 8).
- A política (limites por categoria, valor da nota fiscal, acréscimo de viagem) é dado lido de arquivo
  (`--politica`), validado por `LeitorPolitica` e guardado em `PoliticaReembolso`; o câmbio vem de
  `--cambio`, via `LeitorCambio` (DT-012, DT-014). Nenhum limite fica fixo no código. Os códigos de
  motivo ficam em `CodigoMotivo`.
- Erro estrutural de entrada: exceção `ErroEstrutural`. `Main` escreve em `stderr`,
  sai com código 1 e não cria nem altera o arquivo de saída (DT-008). Vale também para política e câmbio inválidos.
- Teste nomeado pela regra: `rn007_d004_100_01_sem_nota_e_recusado`, em classes como `Rn007NotaFiscalTest`.
- Codificação: UTF-8 explícito em toda leitura e gravação (DT-011). O ambiente padrão é Cp1252.
- Valores monetários: `BigDecimal` com `RoundingMode.HALF_UP`, lidos como decimal
  exato (nunca `double`). Saída sempre com 2 casas, sem notação científica (DT-001, DT-005).

## Fora de escopo

Resumo da spec, seção 3 (o texto completo vale):

- Não concilia estorno com a despesa original.
- Não considera dia da semana nem o texto da descrição, exceto a quantidade de diárias de hospedagem.
- Não reconhece sinônimos de categoria, acentuação ou separadores diferentes.
- Não verifica a autenticidade da nota fiscal. Usa só o indicador de presença.
- Processa um colaborador e um período por execução.
- Não paga, não aprova manualmente e não integra com sistemas financeiros.
- Não define os limites: vêm do arquivo de política da execução, que o sistema não altera.
- Não implementa a fila de aprovação manual (item C do envelope).
- Não estima taxa de câmbio: sem cotação, o item é recusado. Não confere o código de moeda contra a lista oficial.

Regra que não está na spec: pare e pergunte, não implemente.
