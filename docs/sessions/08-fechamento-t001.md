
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

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\docs\sessions\06-plan-e-tasks-java.md in the IDE.
  This may or may not be related to the current task.</ide_opened_file>

> Registre a sessão 06 em um commit documental. Inclua somente
  docs/sessions/06-plan-e-tasks-java.md. Mostre o stage e aguarde minha
  confirmação antes de commitar.

  Ran 1 shell command (ctrl+o to expand)

● Só o arquivo da sessão 06 está em stage, como arquivo novo (A): 83 inserções.
  Não há outras mudanças na árvore.

  A  docs/sessions/06-plan-e-tasks-java.md

  Mensagem que proponho, no padrão dos commits de sessão anteriores:

  docs(spec): adiciona sessão 06 do plano e das tasks em Java

  O CLAUDE.md pede docs(spec):, docs(plan): ou docs(tasks): e não prevê um
  prefixo só para sessões. Usei docs(spec): porque foi o que usamos no commit
  das sessões 02 a 05. Se preferir outro, me diga.

  Confirma o commit com essa mensagem? Só commito depois do seu "confirmo".

> Confirmo. Faça o commit com a mensagem:

  docs(spec): adiciona sessão 06 do plano e das tasks em Java

  Depois mostre o hash e git status --short.

  Ran 1 shell command (ctrl+o to expand)

● Commit feito.

  - Hash: b418c1b
  - git status --short: vazio, com a árvore limpa.

  Nada foi enviado ao GitHub (sem push).

  Pendências antes da T-001:
  1. DP-A: instalar o JDK 21 e apontar o JAVA_HOME. Preciso da sua autorização.
  2. Auditoria do Codex: continua pendente para spec, plan e tasks.
  3. Cabeçalho do CLAUDE.md: ainda é o esqueleto do template, sem stack nem
     comandos. Pretendo preenchê-lo junto com a T-001, se você concordar.

> O ambiente está pronto com Java 21 e Maven.

  Comece a T-001 conforme tasks.md. Trabalhe autonomamente apenas nessa task:
  - preencher o CLAUDE.md com as convenções reais do projeto;
  - criar a base Maven em Java 21;
  - configurar o projeto para JUnit 5;
  - criar o teste mínimo da infraestrutura;
  - configurar o comando base e verificar --help;
  - executar os testes, mvn package e o comando de ajuda.

  Não avance para a T-002. Não faça commit ainda.

  Quando terminar, mostre os arquivos alterados, os comandos executados e os
  resultados reais. Depois pare e peça que eu execute /export.

∷ API Error: Connection refused — a firewall or proxy may be blocking it
  (ECONNREFUSED)

> tenta de novo

∷ API Error: Connection refused — a firewall or proxy may be blocking it
  (ECONNREFUSED)

> tenta novamente

● Vou começar pela T-001: leio a task e o plano, e confirmo o ambiente.

  Searched for 1 pattern, ran 1 shell command (ctrl+o to expand)

● O Bash ainda mostra o JDK 17. Vou procurar o JDK 21 e ver como o PowerShell
  enxerga o ambiente.

  Read 1 file, ran 1 shell command (ctrl+o to expand)

● O ambiente ainda não está pronto: o JAVA_HOME aponta para desenv\jdk, que é o
  JDK 17.0.2, tanto no Bash quanto no PowerShell. Vou procurar um JDK 21
  instalado em outro lugar.

  Ran 1 shell command (ctrl+o to expand)

● Há um Corretto 21 em C:\Users\mnascias\.jdks, mas o JAVA_HOME global não
  aponta para ele. Vou usar esse JDK 21 só nos meus comandos, definindo
  JAVA_HOME por processo, sem alterar a configuração da máquina. · summary

  Read 1 file, ran 2 shell commands (ctrl+o to expand)

● JDK 21 funcionando com o Maven. Vou ver quais versões de plugins já estão no
  cache local do Maven, para escolher versões estáveis que não dependam de rede.

  Ran 1 shell command (ctrl+o to expand)

● Escolhi versões já em cache local (Jackson 2.19.4, JUnit 5.12.2, compiler
  3.13.0, Surefire 3.5.4, Shade 3.6.0, Jar 3.4.2); agora crio o pom.xml, a Main
  e o teste mínimo. · summary

● Write(pom.xml)
  ⎿  Wrote 96 lines to pom.xml
       1 <?xml version="1.0" encoding="UTF-8"?>
       2 <project xmlns="http://maven.apache.org/POM/4.0.0"
       3          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       4          xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 h
         ttp://maven.apache.org/xsd/maven-4.0.0.xsd">
       5   <modelVersion>4.0.0</modelVersion>
       6
       7   <groupId>reembolso</groupId>
       8   <artifactId>reembolso</artifactId>
       9   <version>1.0.0</version>
     … +87 lines (ctrl+o to expand)
● Write(src\main\java\reembolso\Main.java)
  ⎿  Wrote 48 lines to src\main\java\reembolso\Main.java
       1 package reembolso;
       2
       3 import java.io.PrintStream;
       4 import java.nio.charset.StandardCharsets;
       5
       6 /**
       7  * Ponto de entrada da linha de comando. É a única classe que to
         ca o console
       8  * (plan.md, seção 2). Nesta etapa (T-001) só existe a ajuda; o
         subcomando
     … +40 lines (ctrl+o to expand)

● Write(src\test\java\reembolso\InfraTest.java)
  ⎿  Wrote 35 lines to src\test\java\reembolso\InfraTest.java
      1 package reembolso;
      2
      3 import static org.junit.jupiter.api.Assertions.assertEquals;
      4 import static org.junit.jupiter.api.Assertions.assertTrue;
      5
      6 import java.io.ByteArrayOutputStream;
      7 import java.io.PrintStream;
      8 import java.nio.charset.StandardCharsets;
      9 import org.junit.jupiter.api.Test;
     … +26 lines (ctrl+o to expand)

● Agora preencho o CLAUDE.md com as convenções reais, tiradas do plano e da
  spec. Não invento regra.

● Update(CLAUDE.md)
  ⎿  Removed 2 lines
      2 
      3  > Este arquivo é lido pelo Claude Code no início de toda sessão.
          É onde moram as
      4  > convenções que você não quer repetir em todo prompt.
      5 -> Substitua os `<...>` e apague o que não usar. Mantenha curto —
        - CLAUDE.md longo                                                
      6 -> é CLAUDE.md ignorado.                                         
      5 
      6  ## O projeto
      7 

● Update(CLAUDE.md)
  ⎿  Added 32 lines, removed 7 lines
      29  - Todo commit referencia uma task: `feat(T-003): <descrição>`.
      30    Mudanças de documentação: `docs(spec):`, `docs(plan):`, `docs
          (tasks):`.
      31  - Nenhuma regra de negócio entra sem teste.
      32 +- Uma task por vez, sem acumular várias tasks em um commit. Pro
         +tocolo de dois                                                 
      33 +  commits por task (DT-010 do plano): `feat(T-00X)` (ou `test(T
         +-00X)`) com código                                             
      34 +  e testes, e em seguida `docs(tasks): conclui T-00X (<hash>)` 
         +com o hash no `tasks.md`.                                      
      35 +- Resultado esperado de teste vem da spec ou do exemplo oficial
         +, nunca só do                                                  
      36 +  comportamento atual do código. Não declare teste executado se
         +m ter executado.                                               
      37 +- Só commito depois de mostrar o diff e receber confirmação.   
      38 +- Mudança de interpretação, escopo ou contrato: registre em `DE
         +CISIONS.md`.                                                   
      39 +- Nunca commitar `instrutor/` nem `PARECER-*.md` (já no `.gitig
         +nore`).                                                        
      40 
      41  ## Stack e comandos
      42 
      35 -- Linguagem: `<...>`                                           
      36 -- Rodar: `<comando>`                                           
      37 -- Testes: `<comando>`                                          
      38 -- Lint/format: `<comando>`                                     
      43 +- Linguagem: Java 21 (`maven.compiler.release` = 21). Build: Ma
         +ven. Testes: JUnit 5.                                          
      44 +- Dependência de execução: `jackson-databind` (só o modelo de á
         +rvore, `JsonNode`).                                            
      45 +- Empacotamento: Shade gera `target/reembolso.jar` executável. 
      46 +- Rodar: `java -jar target/reembolso.jar calcular --input <arqu
         +ivo> --output <arquivo>`                                       
      47 +- Ajuda: `java -jar target/reembolso.jar --help`               
      48 +- Testes: `mvn test`                                           
      49 +- Build completo (compila, testa e gera o jar): `mvn package`  
      50 +- Lint/format: nenhum configurado. Não inventar um sem uma task
         +.                                                              
      51 +- Ambiente: o `JAVA_HOME` global pode apontar para outro JDK. A
         +ntes de rodar o                                                
      52 +  Maven, confira com `mvn -v` que o Java é o 21.               
      53 
      54  ## Convenções de código
      55 
      42 -- `<nomenclatura, estrutura de pastas, tratamento de erro, o qu
         -e for relevante>`                                              
      43 -- Valores monetários: `<como são representados — decimal, centa
         -vos em inteiro, etc.>`                                         
      56 +- Pacote único `reembolso`, em `src/main/java`. Testes em `src/
         +test/java`, no mesmo pacote.                                   
      57 +- `Main` é a única classe que faz I/O (arquivos e console). O n
         +úcleo (`Motor` e o                                             
      58 +  resto) recebe dados já lidos e devolve o resultado, sem tocar
         + arquivos (DT-002).                                            
      59 +- Regras de recusa são etapas (`Etapa`) em ordem fixa, e a prim
         +eira decisão vence (spec, seção 8).                            
      60 +- Política (limites, constantes e códigos de motivo) vive em `P
         +olitica`, não espalhada (DT-004).                              
      61 +- Erro estrutural de entrada: exceção `ErroEstrutural`. `Main` 
         +escreve em `stderr`,                                           
      62 +  sai com código 1 e não cria nem altera o arquivo de saída (DT
         +-008).                                                         
      63 +- Teste nomeado pela regra: `rn007_d004_100_01_sem_nota_e_recus
         +ado`, em classes como `Rn007NotaFiscalTest`.                   
      64 +- Codificação: UTF-8 explícito em toda leitura e gravação (DT-0
         +11). O ambiente padrão é Cp1252.                               
      65 +- Valores monetários: `BigDecimal` com `RoundingMode.HALF_UP`, 
         +lidos como decimal                                             
      66 +  exato (nunca `double`). Saída sempre com 2 casas, sem notação
         + científica (DT-001, DT-005).                                  
      67 
      68  ## Fora de escopo
      69 
      47 -- `<o que este projeto explicitamente não faz — evita que o age
         -nte invente feature>`                                          
      70 +- Interface gráfica, servidor, banco de dados e qualquer serviç
         +o externo.                                                     
      71 +- Qualquer regra de negócio que não esteja na spec. Em caso de 
         +dúvida, pare e pergunte.                                       
      72 +- Detalhes completos de escopo negativo: `specs/001-motor-reemb
         +olso/spec.md`, seção 3.                                        

● Citei a seção 3 da spec como fonte do escopo negativo. Vou conferir se o que
  escrevi corresponde ao texto dela, para não inventar nada.

  Searched for 1 pattern (ctrl+o to expand)

● Minha lista de "Fora de escopo" no CLAUDE.md inventou itens (interface
  gráfica, servidor, banco de dados) que não estão na spec. Vou trocá-la pelo
  escopo negativo real.

● Update(CLAUDE.md)
  ⎿  Added 11 lines, removed 3 lines
      67 
      68  ## Fora de escopo
      69 
      70 -- Interface gráfica, servidor, banco de dados e qualquer serviç
         -o externo.                                                     
      71 -- Qualquer regra de negócio que não esteja na spec. Em caso de 
         -dúvida, pare e pergunte.                                       
      72 -- Detalhes completos de escopo negativo: `specs/001-motor-reemb
         -olso/spec.md`, seção 3.                                        
      70 +Resumo da spec, seção 3 (o texto completo vale):               
      71 +                                                               
      72 +- Não concilia estorno com a despesa original.                 
      73 +- Não considera dia da semana nem o texto da descrição, exceto 
         +a quantidade de diárias de hospedagem.                         
      74 +- Não reconhece sinônimos de categoria, acentuação ou separador
         +es diferentes.                                                 
      75 +- Não verifica a autenticidade da nota fiscal. Usa só o indicad
         +or de presença.                                                
      76 +- Processa um colaborador e um período por execução.           
      77 +- Não paga, não aprova manualmente e não integra com sistemas f
         +inanceiros.                                                    
      78 +- Não altera os limites da política (v3).                      
      79 +                                                               
      80 +Regra que não está na spec: pare e pergunte, não implemente.   

  Ran 1 shell command (ctrl+o to expand)

● Os 2 testes passaram. Agora o mvn package e o comando de ajuda, no mesmo JDK
  21, com o código de saída capturado de verdade.

  Ran 1 shell command (ctrl+o to expand)

● O build passou. Vou ver quais são os avisos de recursos sobrepostos do Shade e
  conferir o estado do git.

  Ran 1 shell command (ctrl+o to expand)

● A T-001 está pronta e testada, sem commit e sem avançar para a T-002. Falta
  rodar o /export.

  Ambiente

  O JDK 21 estava instalado, mas o JAVA_HOME global ainda aponta para o JDK
  17.0.2 (C:\Users\mnascias\desenv\jdk), tanto no Bash quanto no PowerShell.
  Encontrei o Corretto 21 em C:\Users\mnascias\.jdks\corretto-21.0.12.1 e usei
  JAVA_HOME e PATH só nos meus comandos. Não alterei nada na máquina.

  Para rodar fora deste ambiente, você precisa apontar o JAVA_HOME para o JDK
  21. Confirme com mvn -v.

  Arquivos

  Segundo o git status --short:
   M CLAUDE.md
  ?? pom.xml
  ?? src/
  - pom.xml (novo):
    - Java 21 (maven.compiler.release = 21), UTF-8 e finalName reembolso.
    - jackson-databind 2.19.4 e junit-jupiter 5.12.2 (teste).
    - Compiler 3.13.0, Surefire 3.5.4, Jar 3.4.2 e Shade 3.6.0 com Main-Class
      reembolso.Main.
    - Escolhi as versões entre as que já estavam no cache local do Maven.
  - src/main/java/reembolso/Main.java (novo): só a ajuda. --help ou -h lista o
    calcular e sai com 0. Qualquer outro argumento escreve em stderr e sai
    com 2. O calcular em si não existe ainda, é a T-019.
  - src/test/java/reembolso/InfraTest.java (novo):
    - infra_pacote_carrega, o teste de aceite da T-001.
    - Um segundo teste,
      infra_ajuda_lista_o_subcomando_calcular_e_termina_com_zero, para a ajuda.
  - CLAUDE.md (alterado): stack, comandos, convenções do plano (DT-001, DT-002,
    DT-004, DT-005, DT-008, DT-010, DT-011) e escopo negativo.

  Na primeira versão do CLAUDE.md coloquei "interface gráfica, servidor, banco
  de dados" como fora de escopo. Isso não está na spec, então troquei pelo
  resumo real da seção 3 da spec.

  Comandos e resultados reais (todos com Java 21.0.12.1)

  ┌───────────────────────────────┬─────────────────────────────────────────┐
  │            Comando            │                Resultado                │
  ├───────────────────────────────┼─────────────────────────────────────────┤
  │ mvn test                      │ Tests run: 2, Failures: 0, Errors: 0,   │
  │                               │ Skipped: 0, BUILD SUCCESS               │
  ├───────────────────────────────┼─────────────────────────────────────────┤
  │                               │ 2 testes passaram, BUILD SUCCESS,       │
  │ mvn package                   │ target/reembolso.jar com 2.343.479      │
  │                               │ bytes                                   │
  ├───────────────────────────────┼─────────────────────────────────────────┤
  │ java -jar                     │ imprimiu a ajuda com o calcular, código │
  │ target/reembolso.jar --help   │  de saída 0                             │
  ├───────────────────────────────┼─────────────────────────────────────────┤
  │ java -jar                     │ mensagem de uso inválido, código de     │
  │ target/reembolso.jar (sem     │ saída 2                                 │
  │ argumentos)                   │                                         │
  └───────────────────────────────┴─────────────────────────────────────────┘

  O target/ está no .gitignore e não aparece no status.

  O Shade avisa de recursos sobrepostos: META-INF/LICENSE, META-INF/NOTICE e
  META-INF/MANIFEST.MF. São só avisos e não afetam a execução. Deixei como está.

  Pontos para sua decisão

  1. O comando calcular ainda não existe. Pelo aceite da T-001, ele só precisa
     aparecer no --help. Hoje, java -jar target/reembolso.jar calcular ... cai
     em "uso inválido" (código 2). A T-019 implementa o comando.
  2. CLAUDE.md: sugiro um commit separado de docs, ou junto da T-001 com a
     mensagem feat(T-001): .... Decida você.

  Agora rode /export. Depois me diga como quer o commit e eu mostro o diff
  staged antes de commitar.

> <ide_opened_file>The user opened the file c:\LATAM\Anthropic Academy\Desafio
  Sdd Final\sdd-desafio-final\docs\sessions\07-t001.md in the IDE. This may or
  may not be related to the current task.</ide_opened_file>

> salvei a sessão 07, prepare o commit da T-001 incluindo CLAUDE.md, pom.xml e
  src/. Não inclua target/. Mostre o diff staged e aguarde minha confirmação.
  feat(T-001): prepara projeto Maven Java 21 e ajuda da CLI

  Ran 1 shell command (ctrl+o to expand)

● Está em stage só o que você pediu. Nada foi commitado.

  M  CLAUDE.md
  A  pom.xml
  A  src/main/java/reembolso/Main.java
  A  src/test/java/reembolso/InfraTest.java
  Total: 4 arquivos, 219 inserções e 9 remoções. O target/ não entrou, porque
  está no .gitignore.

  O docs/sessions/07-t001.md aparece como não rastreado (??) e ficou fora do
  stage, como você pediu. Ele precisa de um commit próprio.

  O git avisou que o LF vai virar CRLF no pom.xml, no Main.java e no
  InfraTest.java. É a conversão automática de fim de linha no Windows. Não afeta
  o build, e não alterei essa configuração.

  O diff completo está acima. Todo ele já foi testado: mvn test e mvn package
  passaram, e o --help saiu com código 0.

  Mensagem proposta:

  feat(T-001): prepara projeto Maven Java 21 e ajuda da CLI

  Duas observações sobre o CLAUDE.md, que vai junto neste commit:
  - Ele passa a ser o do projeto, com stack e convenções, e deixa de ser o
    esqueleto do template.
  - O protocolo da DT-010 manda registrar o hash no tasks.md num segundo commit,
    docs(tasks): conclui T-001 (<hash>). Faço isso logo depois, se você
    confirmar.

  Confirma o commit com essa mensagem? Só commito depois do seu "confirmo".

> Confirmo. Faça o commit com a mensagem:

  feat(T-001): prepara projeto Maven Java 21 e ajuda da CLI

  Depois mostre o hash e o status.

  Ran 1 shell command (ctrl+o to expand)

● Commit feito.

  - Hash: 7d91230
  - git status --short: só ?? docs/sessions/07-t001.md, o arquivo da sessão 07,
    que ainda não foi commitado.

  Nada foi enviado ao GitHub (sem push).

  Pela DT-010, falta o segundo commit da T-001. Ele marca a task como [x] no
  tasks.md e registra o hash 7d91230, com a mensagem docs(tasks): conclui T-001
  (7d91230). Também falta commitar a sessão 07. Prefere os dois commits
  separados, ou o docs/sessions/07-t001.md junto com o tasks.md? Prepare o que
  escolher e eu mostro o diff staged antes de commitar.

> A partir de agora, conduza este projeto como o agente principal do Desafio
  SDD Final. Trabalhe com autonomia dentro do escopo aprovado e não espere uma
  nova instrução para cada arquivo ou comando.

  A spec é a fonte da verdade. Não invente requisitos, não tome decisões de
  negócio silenciosamente e não deixe regras importantes apenas no chat. Se
  encontrar conflito, lacuna ou mudança de comportamento, pare e me consulte.

  O projeto usa Java 21, Maven, JUnit 5, Jackson e BigDecimal. A spec, o
  plan.md e o tasks.md já foram aprovados. Respeite a arquitetura e a
  rastreabilidade descritas neles.

  Para cada task:

  1. Leia a task, a spec, as dependências e os critérios de aceite.
  2. Implemente somente essa task.
  3. Escreva os testes correspondentes, usando resultados esperados derivados
  da spec ou dos exemplos oficiais.
  4. Execute os testes e os comandos de verificação reais.
  5. Não declare sucesso sem mostrar o comando executado e o resultado.
  6. Se houver falha, corrija antes de avançar.
  7. Não altere outra task por conveniência.
  8. Atualize tasks.md quando a task estiver concluída.
  9. Faça você mesmo o commit da implementação e dos testes, com uma mensagem
  que contenha a task, por exemplo:
     feat(T-002): implementa arredondamento monetário
  10. Mostre o hash e o resultado dos testes.
  11. Pare e peça que eu execute /export.

  O /export é manual. Você não precisa tentar executá-lo. Quando parar, informe
  o nome sugerido, por exemplo:

  docs/sessions/07-t001.md

  Só continue depois que eu confirmar que a sessão foi salva.

  Depois da confirmação do export, faça o commit documental previsto pela
  DT-010, atualizando tasks.md com o hash do commit de implementação:

  docs(tasks): conclui T-002 (<hash>)

  Mostre esse commit e pare novamente para o próximo export. Não avance para a
  próxima task até concluir esse ciclo.

  Não acumule várias tasks em um commit. Não crie commits sem referência à
  task. Não reescreva o histórico para esconder erros. Preserve as sessões
  exportadas em docs/sessions/.

  No fim de cada sessão de trabalho, pare para o export. Se uma sessão terminar
  no meio de uma task, informe exatamente o que foi feito, o que falta e qual
  arquivo deve ser exportado.

  Se houver uma decisão de negócio, apresente as alternativas, os impactos e
  uma recomendação. Aguarde minha decisão. Eu sou responsável pelas decisões de
  negócio e pelo aceite final; você é responsável pela execução técnica.

  Quando o envelope lacrado do Dia 2 estiver disponível, trate-o como uma nova
  fase:

  1. Pare a execução atual.
  2. Leia o envelope e explique o requisito recebido.
  3. Compare a mudança com a spec, o plan.md, as tasks e o código existente.
  4. Liste o que muda, quais decisões precisam de aprovação e quais tasks serão
  afetadas.
  5. Não escreva código nem altere documentos nessa primeira análise.
  6. Pare e peça que eu execute /export.
  7. Só continue depois que eu confirmar que a sessão foi salva.
  8. Atualize primeiro spec.md, DECISIONS.md, plan.md e tasks.md.
  9. Mostre as alterações e aguarde minha aprovação.
  10. Só depois implemente o impacto no código e nos testes.
  11. Execute as verificações reais, faça os commits por task e pare novamente
  para o export.

  Não avance para a próxima task, não abra o envelope antes do momento oficial
  e não declare o projeto concluído apenas porque compila ou porque os testes
  passam. Ao final, mantenha a cadeia:

  requisito → decisão → task → código → teste → commit → sessão exportada.

● Retomo o ciclo da T-001 pela DT-010: a sessão 07 já foi exportada e a
  implementação foi commitada em 7d91230. Falta o commit documental. Vou ler o
  trecho da T-001 no tasks.md.

  Searched for 1 pattern (ctrl+o to expand)

● Update(specs\001-motor-reembolso\tasks.md)
  ⎿  Added 2 lines, removed 2 lines
      24 
      25  ## Fase 1 — Fundação
      26 
      27 -- [ ] **T-001** — Projeto Maven, pacote base e comando base    
      27 +- [x] **T-001** — Projeto Maven, pacote base e comando base    
      28    - **Atende:** plano, seções 1 e 2 (infraestrutura, sem regra
          de negócio)
      29    - **Depende de:** DP-A
      30    - **Aceite:** `mvn test` compila com Java 21 e passa o teste
          `infra_pacote_carrega`. `mvn package` gera `target/reembolso.ja
          r`, e `java -jar target/reembolso.jar --help` termina com códig
          o 0 e lista o subcomando `calcular`.
      31 -  - **Commit:** `<hash preenchido depois>`                     
      31 +  - **Commit:** `7d91230`                                      
      32 
      33  - [ ] **T-002** — Política v3, leitura decimal exata e arredond
          amento
      34    - **Atende:** RN-002, AMB-008

  Ran 1 shell command (ctrl+o to expand)

● O ciclo da T-001 está fechado, com dois commits novos. A árvore está limpa e
  nada foi enviado ao GitHub (sem push).

  ┌─────────────────────────────┬─────────┬─────────────────────────────────┐
  │           Commit            │  Hash   │            Conteúdo             │
  ├─────────────────────────────┼─────────┼─────────────────────────────────┤
  │ feat(T-001): prepara        │         │ código, testes, pom.xml e       │
  │ projeto Maven Java 21 e     │ 7d91230 │ CLAUDE.md                       │
  │ ajuda da CLI                │         │                                 │
  ├─────────────────────────────┼─────────┼─────────────────────────────────┤
  │ docs(tasks): conclui T-001  │ da9cc67 │ tasks.md: T-001 marcada [x],    │
  │ (7d91230)                   │         │ hash registrado                 │
  ├─────────────────────────────┼─────────┼─────────────────────────────────┤
  │ docs(tasks): adiciona       │ afab0b8 │ docs/sessions/07-t001.md        │
  │ sessão 07 da T-001          │         │                                 │
  └─────────────────────────────┴─────────┴─────────────────────────────────┘

  O commit da sessão 07 não estava previsto no protocolo. Fiz separado porque o
  arquivo estava solto na árvore, e assim a sessão fica rastreada.

  A cadeia da T-001 ficou assim: plano (seções 1 e 2) → task T-001 → pom.xml,
  Main e InfraTest → mvn test (2 testes passaram), mvn package e --help (código
  0) → 7d91230 → sessão 07.

  Duas inconsistências que não corrigi, por estarem fora do escopo da T-001:
  1. DP-A: o plan.md (seção 8) e a linha "Pré-requisito antes da T-001" do
     tasks.md ainda dizem que a DP-A está em aberto. Ela está resolvida, com o
     Corretto 21 em C:\Users\mnascias\.jdks. O JAVA_HOME global ainda aponta
     para o JDK 17, e eu só usei o 21 por comando. Posso atualizar esses dois
     textos, junto com um registro no DECISIONS.md. Eles são documentos
     aprovados, então só mexo com a sua autorização.
  2. Ambiente: em outra máquina, ou depois de abrir um terminal novo, o mvn -v
     pode mostrar o Java 17 e o build falhar. O CLAUDE.md já avisa disso.

  Como você pediu, não avancei para a T-002. Quando quiser seguir:
  1. Rode o /export desta parte e salve em docs/sessions/08-fechamento-t001.md,
     ou pule isso se preferir juntar com a sessão da T-002.
  2. Me diga se autoriza a correção da DP-A nos dois textos.
  3. Diga "pode seguir" e eu começo a T-002 (política v3, leitura decimal exata
     e arredondamento), com o ciclo completo e o /export no fim.