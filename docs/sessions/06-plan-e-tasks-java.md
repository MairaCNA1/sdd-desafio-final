
● Update(specs\001-motor-reembolso\plan.md)
  ⎿  Added 1 line
      197  | ID | Pendência | Recomendação |
      198  |---|---|---|
      199  | **DP-A** | O JDK instalado é o 17.0.2, e o plano usa Java 21
           . É preciso instalar um JDK 21 e apontar `JAVA_HOME` antes da
           T-001. Eu não instalo nada sem a sua autorização | Instalar um
            JDK 21 (Temurin, por exemplo) |
      200 +                                                              
      201  **Resolvidas:**
      202  - A stack (Java 21, Maven e JUnit 5).
      203  - **DP-B:** `jackson-databind` e o plugin Shade foram aprovado
           s.

  Ran 1 shell command (ctrl+o to expand)
  ⎿  Referenced file specs\001-motor-reembolso\plan.md
  ⎿  Referenced file specs\001-motor-reembolso\spec.md
  ⎿  Referenced file specs\001-motor-reembolso\tasks.md
  ⎿  Read specs\001-motor-reembolso\DECISIONS.md (111 lines)
  ⎿  Read template\specs\001-motor-reembolso\spec.md (102 lines)

● plan.md e tasks.md estão em stage e nada foi commitado. O diff staged tem 2
  arquivos, 341 inserções e 50 remoções.

  Antes de re-adicionar, corrigi uma linha em branco que faltava antes de
  "Resolvidas:" na seção 8 do plan.md. Depois disso, o git status --short mostra
  só estes dois arquivos modificados em stage:

  M  specs/001-motor-reembolso/plan.md
  M  specs/001-motor-reembolso/tasks.md

  tasks.md (o diff que tinha sido truncado, agora completo):
  - Cabeçalho com spec 1.2, plano 1.0 e o protocolo por task (DT-010): dois
    commits por task, feat(T-00X) e depois docs(tasks): conclui T-00X (<hash>).
  - 21 tasks (T-001 a T-021), todas [ ]. Cada uma traz Atende, Depende de e
    Aceite com testes nomeados rnNNN_..., e Commit <hash preenchido depois>.
  - Diagrama de dependências e caminho crítico.
  - Tabela de Cobertura com testes planejados. Nenhum foi escrito nem executado.
  - Pré-requisito antes da T-001: DP-A (JDK 21).

  plan.md (diff mostrado antes, em parte):
  - Java 21, Maven, JUnit 5, Jackson e Shade.
  - Arquitetura, DT-001 a DT-011 e tabela DT-009 de tipos, nulos e vazios.
  - DP-B, DP-C e DP-D resolvidas. Só a DP-A continua em aberto.

  Confirma o commit com esta mensagem?

  docs(plan): fecha DP-B, DP-C e DP-D e adota Java 21 com Maven e JUnit 5

  Só commito depois do seu "confirmo". Em seguida mostro o hash, o git status
  --short e o git log -3 --oneline. A DP-A continua pendente antes da T-001: não
  instalo o JDK 21 sem a sua autorização.

> Confirmo. Faça o commit com a mensagem:

  docs(plan): fecha DP-B, DP-C e DP-D e adota Java 21 com Maven e JUnit 5

  Depois mostre o hash, git status --short e git log -3 --oneline.

  Ran 1 shell command (ctrl+o to expand)

● Commit feito.

  - Hash: 4dea49a
  - git status --short: vazio, com a árvore limpa.
  - git log -3 --oneline:
  4dea49a docs(plan): fecha DP-B, DP-C e DP-D e adota Java 21 com Maven e JUnit
  5
  8d4a708 docs(spec): registra D-005 com tipos, nulos e vazios e "1,5 diarias"
  (spec 1.2)
  5b1a355 docs(spec): corrige inconsistências da auditoria da spec (D-004)

  Nada foi enviado ao GitHub (sem push).

  Pendências antes da T-001:
  1. DP-A: o JDK instalado é o 17.0.2 e o plano exige Java 21. Preciso da sua
     autorização para instalar um JDK 21 (por exemplo, Temurin) e apontar o
     JAVA_HOME. Não instalo nada sem ela.
  2. /export: esta sessão rendeu decisões e commits novos. Rode o /export e
     salve em docs/sessions/06-plan-e-tasks-java.md, ou o nome que preferir.
     Depois eu preparo o commit desse arquivo.
  3. Auditoria do Codex: continua pendente para spec, plan e tasks.