# Plano Técnico — Motor de Cálculo de Reembolso

**Versão:** 1.3 · **Baseado na spec:** 1.4 · **Status:** proposta revisada, sem pendências em aberto (DP-A resolvida em 2026-12-07)

> Aqui mora o COMO. Este arquivo pode e deve falar de linguagem, biblioteca e
> arquitetura. O que ele **não** pode é introduzir regra de negócio nova — se
> apareceu uma, ela pertence à `spec.md`.

---

## 1. Stack

| Escolha | O quê | Por quê | O que descartei e por quê |
|---|---|---|---|
| Linguagem | Java 21 (`maven.compiler.release` = 21) | Stack definida pelo responsável do projeto | Python e Node: fora da stack escolhida |
| Build | Maven (3.9.11 instalado) | Stack definida. Um só comando compila, testa e empacota | Gradle: fora da stack escolhida |
| Testes | JUnit 5 (Jupiter), executado pelo plugin Surefire | Stack definida. Classes e métodos com o nome da regra | JUnit 4 e TestNG: mais antigos ou desnecessários |
| Parsing/validação | `jackson-databind`, só o modelo de árvore (`JsonNode`), mais validação escrita à mão | A biblioteca padrão do Java não lê JSON. A RN-001 exige distinguir campo ausente, nulo e de tipo errado, e a árvore mostra isso | Mapeamento automático para classes (não distingue ausente de nulo nem tipo errado). `Gson` e `org.json` (equivalentes, sem ganho). Parser próprio (risco sem ganho) |
| Aritmética monetária | `BigDecimal` com `RoundingMode.HALF_UP` | Exata. A RN-002 exige 10,005 → 10,01 e 100,004 → 100,00 | `double`: 10.005 é guardado como 10.00499999…, e a RN-002 falharia |
| Empacotamento | Plugin Shade, gerando `target/reembolso.jar` executável | Roda com `java -jar`, sem instalar nada | `exec-maven-plugin`: passa argumentos de forma frágil no Windows |

**Dependências de execução:** `jackson-databind` e suas transitivas. **Dependências de teste:** `junit-jupiter`. As versões exatas são fixadas na T-001.

**Comandos:** `mvn test` roda os testes. `mvn package` compila, testa e gera o jar. O comando do sistema é `java -jar target/reembolso.jar calcular --input <arquivo> --output <arquivo>`.

**Ambiente (DP-A, resolvida):** o JDK 21 está instalado em `C:\Users\mnascias\.jdks\corretto-21.0.12.1`. Java 21.0.12.1 e Maven 3.9.11 foram verificados com sucesso (`mvn -v`, `mvn test` e `mvn package`). O `JAVA_HOME` global do Windows **ainda aponta para o JDK 17.0.2** (`C:\Users\mnascias\desenv\jdk`), e o ambiente global não foi alterado. Por isso cada terminal precisa definir `JAVA_HOME` e `PATH` para o JDK 21 antes de rodar o Maven:

- Bash: `export JAVA_HOME="/c/Users/mnascias/.jdks/corretto-21.0.12.1"` e `export PATH="$JAVA_HOME/bin:$PATH"`
- PowerShell: `$env:JAVA_HOME = "C:\Users\mnascias\.jdks\corretto-21.0.12.1"` e `$env:Path = "$env:JAVA_HOME\bin;$env:Path"`
- Conferência: `mvn -v` deve mostrar `Java version: 21.0.12.1`.

## 2. Arquitetura

```
arquivo de entrada
   → leitura como árvore, com decimais exatos
   → etapa 0: validação (RN-001)             erro estrutural aborta
   → etapa 1: arredondamento e categoria (RN-002, RN-003)
   → etapas 2 a 6: estorno, categoria, período, nota, duplicata (RN-004 a RN-008)
   → viagem: dias cobertos por hospedagem (RN-009)
   → etapa 7: limites (RN-010, RN-011)
   → etapa 8: total (RN-012)
   → montagem da saída (spec, seção 4)
   → arquivo de resultado
```

Pacote `reembolso`, em `src/main/java`:

| Peça | Responsabilidade | Regras |
|---|---|---|
| `Main` | Argumentos, leitura e gravação de arquivos, código de saída | Seção 4 |
| `Motor` | Orquestra as etapas na ordem da seção 8 | Seção 8 |
| `ValidadorEntrada` | Valida a árvore e cria os itens | RN-001 |
| `Normalizacao` | Arredonda valores e normaliza categoria | RN-002, RN-003 |
| `Etapa` e implementações (`EtapaEstorno`, `EtapaCategoria`, `EtapaPeriodo`, `EtapaNotaFiscal`, `EtapaDuplicata`) | Uma etapa por regra de recusa | RN-004 a RN-008 |
| `LeitorDiarias` | Lê o número de diárias da descrição | RN-011 |
| `CoberturaViagem` | Intervalos de dias cobertos por hospedagem | RN-009 |
| `LimiteDiario`, `LimiteHospedagem` | Limite diário e teto de hospedagem | RN-010, RN-011 |
| `ResultadoCalculo`, `SerializadorResultado` | Monta a saída, o total e escreve números com 2 casas | RN-012, seção 4 |
| `Politica` | Constantes da política v3 e códigos de motivo | Política do RH |
| `ErroEstrutural` | Exceção que aborta o cálculo | RN-001 |

**Fronteiras:**
- **Núcleo:** tudo, exceto `Main`. `Motor.calcular` recebe a árvore já lida e devolve o resultado. Não lê nem grava arquivos.
- **Borda de I/O:** só `Main` toca arquivos e o console.
- **Por que essa linha:** a mudança do Dia 2 é desconhecida. Regras novas viram uma etapa nova ou uma constante nova no núcleo, sem mexer em I/O.

## 3. Modelo de dados

- **Item (uma despesa):** posição na lista (a partir de 1), `id`, categoria original e normalizada, data, descrição, fornecedor, valor lançado, valor considerado, indicador de nota, e a marca de inválido com a mensagem do campo que falhou.
- **Decisão do item:** `Status` (enum), `valor_aprovado`, `Motivo` (código, regra e mensagem) e detalhes. Um item sem decisão está "em avaliação". Os detalhes (limite aplicado e dia de viagem, ou teto e diárias) são preenchidos pelas etapas de limite em todo item que chega a elas, inclusive o pago por inteiro e o recusado por limite esgotado (D-008). Os demais itens ficam sem detalhes.
- **Período:** competência, início e fim.
- **Contexto de execução:** período, `colaborador_id` e a cobertura de viagem.
- **Valores monetários:** sempre `BigDecimal`, com escala 2 depois da etapa 1. Nunca `double`. O valor lançado guarda a escala original, e a serialização o completa até 2 casas (DT-005, D-007).
- **Justificativa:** carregada pelo `Motivo`. Um item aprovado também tem motivo (`DENTRO_DO_LIMITE`).

## 4. Como a política é representada

Constantes num único lugar (`Politica`): categorias reconhecidas, limite diário por categoria (60,00 e 80,00), teto por diária de hospedagem (250,00), fator de viagem (1,5) e limite da nota fiscal (100,00). Os códigos de motivo, com a regra de cada um, ficam num enum.

Se a política mudar, é uma edição num lugar só. Um arquivo de configuração externo foi descartado: seria uma generalização para uma mudança que ninguém conhece, e a FAQ do desafio recomenda não fazer isso.

## 5. Decisões técnicas

### DT-001 — Decimal exato desde a leitura

**Contexto:** a RN-002 testa 10,005 → 10,01 e 100,004 → 100,00.
**Decisão:** o leitor lê números não inteiros como `BigDecimal` (`USE_BIG_DECIMAL_FOR_FLOATS`), e o arredondamento é `setScale(2, HALF_UP)`. Booleano e texto não são número, mesmo que pareçam.
**Alternativa descartada:** `double` com arredondamento posterior.
**Consequência:** a leitura exige configuração explícita e um teste que a protege (T-002).

### DT-002 — Núcleo sem I/O

**Contexto:** a mudança do Dia 2 é desconhecida, e os testes devem rodar sem arquivos.
**Decisão:** `Motor.calcular` não faz I/O. `Main` lê, chama o motor e grava.
**Alternativa descartada:** lógica dentro de `Main`.
**Consequência:** os testes de regra chamam o núcleo direto. Poucos testes exercitam `Main`.

### DT-003 — Etapas em ordem fixa, e a primeira decisão vence

**Contexto:** a seção 8 da spec exige uma ordem, e um item que falha em várias regras recebe o motivo da de menor número.
**Decisão:** cada `Etapa` só decide itens ainda "em avaliação". A ordem é uma lista única em `Motor`. Como as regras RN-004 a RN-008 estão em ordem crescente, "primeira decisão vence" equivale a "motivo da regra de menor número".
**Alternativa descartada:** cada regra checando as anteriores.
**Consequência:** regra nova é uma etapa nova. Itens decididos não consomem limite, porque a etapa 7 só olha itens em avaliação.

### DT-004 — Política como constantes

Ver a seção 4. **Alternativa descartada:** arquivo de configuração.

### DT-005 — Saída com 2 casas

**Contexto:** a spec pede `total_reembolsavel` "com 2 casas", e o exemplo mostra `60.00`. O `valor_lancado` é o valor original, que pode ter mais de 2 casas (d-011 = 33,333). A D-007 decidiu que ele preserva o original, com no mínimo 2 casas.
**Decisão:** os valores são `BigDecimal`, gravados em notação simples (sem expoente) e sem remoção de zeros finais. `valor_considerado`, `valor_aprovado`, `total_reembolsavel` e `limite_aplicado` saem com escala 2. `valor_lancado` sai com a escala original, completada com zeros até no mínimo 2 casas (33.333 → `33.333`, 100 → `100.00`, 72.5 → `72.50`), sem arredondar. Campos nulos saem como `null`.
**Alternativa descartada:** `double` (sairia `60.0` e `54.9`) ou texto (`"60.00"`, que deixaria de ser número). Também descartei arredondar o `valor_lancado` a 2 casas (perderia o original) e gravá-lo exatamente como lido (`100` sem casas).
**Consequência:** a configuração do gerador de JSON é testada pelo texto produzido, não só pelo valor (T-006).

### DT-006 — Leitura de diárias por expressão regular

**Contexto:** a RN-011 lê a quantidade na descrição, só em algarismos, e a primeira ocorrência vale.
**Decisão:** o texto é normalizado (minúsculas, sem acentos) e procura-se `(?<![\d.,])(\d+)\s*(?:diarias?|noites?)\b`. A primeira ocorrência decide. Se o número for 0, ou não houver ocorrência, N = 1.
- Um decimal como "1,5 diarias" não casa e vale N = 1. Decisão do usuário, registrada na spec 1.2 (D-005).
- N é lido como número inteiro sem limite. O teto usa `BigDecimal`.

**Alternativa descartada:** aceitar números por extenso, que a spec deixou de fora.
**Consequência:** a regra é frágil a textos fora do padrão. Isso já está em "o que fica em aberto" na spec.

### DT-007 — Cobertura de viagem por intervalos

**Contexto:** a RN-009 considera hospedagens mesmo recusadas, e ela é consumida só na etapa 7. Um N enorme não deve travar o cálculo.
**Decisão:** `CoberturaViagem` guarda, para cada hospedagem que não é inválida nem estorno, um **intervalo** de datas (da data até N − 1 dias depois, limitado ao maior dia que o calendário aceita). Um dia é de viagem se cai em algum intervalo. Nenhum dia é enumerado.
**Alternativa descartada:** montar o conjunto de todos os dias.
**Consequência:** o resultado não depende do status da hospedagem.

### DT-008 — Erro estrutural por exceção

**Contexto:** a RN-001 exige que nenhum resultado seja produzido.
**Decisão:** `ErroEstrutural` carrega a mensagem. `Main` a captura (inclusive o JSON ilegível), escreve a mensagem em `stderr`, sai com código 1 e **não cria nem altera** o arquivo de saída.
**Alternativa descartada:** gravar um arquivo de erro.
**Consequência:** a spec fala em "terminar indicando falha", e o código de saída 1 cumpre isso.

### DT-009 — Tipos, nulos e vazios

**Contexto:** a spec define o tipo de cada campo (seção 4) e os erros de item (RN-001), mas não diz tudo sobre `null` e texto vazio.
**Decisão:** o validador segue a tabela abaixo. A coluna "Origem" mostra o que é literal da spec e o que vem do tipo declarado.

| Campo | Ausente | `null` ou tipo errado | Texto vazio | Origem |
|---|---|---|---|---|
| `periodo`, `competencia`, `inicio`, `fim`, `despesas` | Estrutural | Estrutural | `inicio` e `fim` vazios: estrutural | RN-001 |
| `colaborador`, `colaborador.id` | `colaborador_id` nulo | `colaborador_id` nulo | texto vazio é copiado | Spec 1.2, RN-001 e seção 4 (informativo) |
| Elemento de `despesas` que não é objeto | — | `DADO_INVALIDO`, campos nulos | — | Spec 1.2, RN-001 |
| `id` | `DADO_INVALIDO` | `DADO_INVALIDO` | `DADO_INVALIDO` | RN-001 e spec 1.2 |
| `data` | `DADO_INVALIDO` | `DADO_INVALIDO` | `DADO_INVALIDO` | RN-001 |
| `categoria` | `DADO_INVALIDO` | `DADO_INVALIDO` | texto sem reconhecimento: `CATEGORIA_FORA_DA_POLITICA` | RN-001 e RN-003 |
| `valor` | `DADO_INVALIDO` | `DADO_INVALIDO` (texto e booleano também) | `DADO_INVALIDO` | RN-001 |
| `descricao` | vazio | `DADO_INVALIDO` | equivale a ausente (vale vazio) | RN-001 e seção 4 |
| `fornecedor` | a despesa nunca é duplicata | `DADO_INVALIDO` | equivale a ausente: nunca é duplicata | RN-001 e RN-008 (spec 1.2) |
| `tem_nota_fiscal` | falso | `DADO_INVALIDO` | — | RN-001 |

**Alternativa descartada:** tratar `null` como ausente. A spec diz "que não seja verdadeiro ou falso" e "que não sejam texto", e `null` não é nenhum dos dois.
**Consequência:** a tabela foi confirmada pelo usuário (DP-C) e registrada na spec 1.2 (D-005). Os testes das T-004 e T-012 têm origem na spec.

### DT-010 — Estratégia de commits

**Contexto:** a rastreabilidade exige commits compatíveis com as tasks, e o `tasks.md` precisa do hash de cada uma.
**Decisão:** dois commits por task. O primeiro, `feat(T-00X)` (ou `test(T-00X)` quando a task só tem testes), leva o código e os testes. O segundo, `docs(tasks): conclui T-00X (<hash>)`, atualiza o `tasks.md` com o hash do primeiro, imediatamente depois.
**Alternativa descartada:** registrar o hash na task seguinte. Atrasa o registro.
**Consequência:** com 21 tasks, o histórico tem cerca de 42 commits (21 de implementação e 21 de registro do hash), fora os documentais da spec. O hash de um commit só é conhecido depois dele, por isso o segundo commit.

### DT-011 — Codificação UTF-8 explícita

**Contexto:** o ambiente usa Cp1252 como codificação padrão, e a entrada e a saída têm acentos.
**Decisão:** toda leitura e gravação de arquivos e de console usa UTF-8 de forma explícita.
**Alternativa descartada:** depender da codificação padrão da plataforma.
**Consequência:** há um teste com acentos (T-019).

## 6. Estratégia de testes

- **Nível:** unitário para cada regra, chamando o núcleo direto (a maior parte dos testes). Um teste de integração com o exemplo oficial completo (14 itens e total 815,43). Poucos testes de ponta a ponta de `Main`.
- **Cada `RN-NNN` da spec tem teste?** Sim. A tabela "Cobertura" do `tasks.md` mapeia cada RN e cada AMB a uma task e a testes pelo nome.
- **Casos de borda da seção 7:** cada linha vira um teste, na task da regra correspondente. Os que cruzam regras ficam na T-018.
- **Nomenclatura:** uma classe por regra (`Rn007NotaFiscalTest`), e métodos como `rn007_d003_100_00_sem_nota_segue`. O prefixo `rnNNN` remete à regra e, quando aplicável, o nome cita a ambiguidade (`amb002`).
- **De onde vêm os resultados esperados:** da spec e do exemplo oficial, escritos à mão. A tabela do exemplo oficial é transcrita da seção 9 da spec para um arquivo de teste, **nunca** gerada rodando o código. A entrada usada é o arquivo oficial em `exemplos/despesas-exemplo.json`, não uma cópia.
- **Execução:** `mvn test`.

## 7. Riscos

| Risco | Probabilidade | O que faço se acontecer |
|---|---|---|
| **Terminal com o JDK errado.** O JDK 21 está instalado, mas o `JAVA_HOME` global do Windows ainda aponta para o 17.0.2 (DP-A) | Alta | Definir `JAVA_HOME` e `PATH` para o JDK 21 em cada terminal e conferir com `mvn -v` antes de compilar. O `README.md` (T-020) e o `CLAUDE.md` avisam disso |
| Jackson remove zeros finais ou usa notação científica | Média | Teste do texto gerado (T-006) e configuração explícita |
| Maven sem rede para baixar dependências na primeira execução | Média | O README diz que a primeira compilação precisa de internet |
| Codificação Cp1252 estraga acentos | Média | UTF-8 explícito (DT-011) e teste com acentos |
| Teste que repete a lógica do código | Média | Resultados esperados só da spec, e revisão task a task |
| Leitura de diárias fora do padrão | Média | Regra explícita (DT-006), declarada na spec |
| Mudança do Dia 2 que a arquitetura não absorve | Média | Núcleo sem I/O e política em constantes. Ao chegar: spec → DECISIONS → tasks → código |
| Esquecer de exportar sessões | Média | Aviso ao fim de cada sessão de trabalho |
| Histórico com poucos commits ou commits em bloco | Média | DT-010: um commit de implementação por task, mais o de registro do hash |

## 8. Pendências de aprovação

Nenhuma pendência em aberto.

**Resolvidas:**
- **DP-A:** o JDK 21 (Corretto 21.0.12.1) está instalado em `C:\Users\mnascias\.jdks\corretto-21.0.12.1`. Java 21 e Maven 3.9.11 foram verificados. O `JAVA_HOME` global do Windows continua apontando para o JDK 17.0.2, e cada terminal define `JAVA_HOME` e `PATH` para o JDK 21 (ver seção 1). Registrada no `DECISIONS.md` (D-006).
- A stack (Java 21, Maven e JUnit 5).
- **DP-B:** `jackson-databind` e o plugin Shade foram aprovados.
- **DP-C:** a tabela de tipos, nulos e vazios (DT-009) foi confirmada.
- **DP-D:** o `README.md` do desafio é substituído pelo do projeto, como pede o enunciado. O original fica no histórico do Git.
- **D-005:** "1,5 diarias" → N = 1 e a tabela da DT-009 estão registrados na spec 1.2 e no `DECISIONS.md`.
- A estratégia de commits (DT-010).
