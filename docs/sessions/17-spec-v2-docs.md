
● Agora a spec 2.0. Escrevo o script de edição em arquivo, com cada substituição
  conferida (se um trecho não casar exatamente, ele para).

● Write(c:\Users\mnascias\AppData\Local\Temp\spec20.py)
  ⎿  Wrote 369 lines to c:\Users\mnascias\AppData\Local\Temp\spec20.py
      1 import re
      2 P = r"c:\LATAM\Anthropic Academy\Desafio Sdd Final\sdd-desafio-fi
        nal\specs\001-motor-reembolso\spec.md"
      3 t = open(P, encoding="utf-8").read()
      4
      5
      6 def sub(old, new):
      7     global t
      8     assert t.count(old) == 1, ("trecho nao encontrado ou repetido
        ", old[:80], t.count(old))
     … +361 lines (ctrl+o to expand)

  Ran 1 shell command (ctrl+o to expand)
  ⎿  Referenced file ..\..\..\..\Users\mnascias\AppData\Local\Temp\spec20.py
  ⎿  Referenced file specs\001-motor-reembolso\tasks.md
  ⎿  Read ..\..\..\..\Users\mnascias\AppData\Local\Temp\cobertura.py (51 lines)
  ⎿  Read src\test\java\reembolso\ExemploOficialTest.java (184 lines)
  ⎿  Read README.md (132 lines)

● Spec 2.0 aplicada. Agora DECISIONS.md, tasks.md e plan.md. Leio os trechos
  exatos antes de editar.

  Searched for 1 pattern, read 2 files (ctrl+o to expand)

● Update(DECISIONS.md)
  ⎿  Added 71 lines
      10 
      11  ---
      12 
      13 +## D-011 — Fila de aprovação manual (item C da v4) fora de esco
         +po · 2026-12-08                                                
      14 +                                                               
      15 +**Gatilho:** o envelope do Dia 2 (comunicado do RH v4) traz trê
         +s mudanças: A (política por centro de custo), B (moeda e câmbio
         +) e C (opcional: despesa acima de R$ 500 deixa de ser aprovada 
         +automaticamente e vai para uma fila de aprovação manual). O res
         +ponsável decidiu que C fica fora desta versão.                 
      16 +                                                               
      17 +**O que mudou na spec** (versão 1.4 → 2.0, junto com D-009 e D-
         +010):                                                          
      18 +- **Seção 3:** novo item de fora de escopo (a fila não é implem
         +entada; despesa acima de R$ 500 continua aprovada automaticamen
         +te, dentro dos limites).                                       
      19 +- **Seção 6:** AMB-028. **Seção 7:** uma linha de borda. **Seçã
         +o 10:** a lacuna aparece como ressalva conhecida.              
      20 +                                                               
      21 +**Por quê:** C é opcional no comunicado e muda os estados do re
         +sultado (um estado novo, "pendente de aprovação"), o contrato c
         +om quem consome a saída. Os arquivos recebidos não definem esse
         + formato. Implementá-lo seria inventar requisito.              
      22 +                                                               
      23 +**O que isso invalidou:** nada.                                
      24 +                                                               
      25 +**Tasks afetadas:** nenhuma.                                   
      26 +                                                               
      27 +**Custo:** só texto. A lacuna fica declarada, não escondida.   
      28 +                                                               
      29 +---                                                            
      30 +                                                               
      31 +## D-010 — Moeda e câmbio (item B da v4) · 2026-12-08          
      32 +                                                               
      33 +**Gatilho:** o comunicado do RH v4, item B: despesas em moeda e
         +strangeira, com um campo `moeda` (ISO 4217, ausente = `BRL`), c
         +onvertidas pela taxa da data da despesa, com as taxas em `cambi
         +o.json`. Os limites são sempre em BRL. Os arquivos `cambio.json
         +` e `despesas-envelope.json` mostram o formato real e os casos 
         +(fim de semana, GBP sem taxa, 40,00 USD sem nota).             
      34 +                                                               
      35 +**O que mudou na spec** (versão 1.4 → 2.0):                    
      36 +- **Nova RN-015** (moeda e câmbio) e **AMB-023 a AMB-027 e AMB-
         +029**.                                                         
      37 +- **RN-001:** `moeda` inválida é `DADO_INVALIDO`; arquivo de câ
         +mbio informado e malformado aborta. **RN-002:** o valor conside
         +rado inclui a conversão, arredondada uma só vez. **RN-007, RN-0
         +08:** nota fiscal e duplicata comparam o valor considerado em r
         +eais, a duplicata inclui a moeda. **RN-012:** o total é em reai
         +s.                                                             
      38 +- **Seção 4:** campo de entrada `moeda`; arquivo de câmbio; na 
         +saída, `moeda` e `taxa_aplicada` por item; novo código `TAXA_DE
         +_CAMBIO_AUSENTE`. **Seção 8:** a conversão é a etapa 1, e o ite
         +m sem taxa é recusado ali.                                     
      39 +                                                               
      40 +**Interpretações minhas, dentro das recomendações aprovadas** (
         +a revisar):                                                    
      41 +- A taxa anterior mais recente vale de qualquer idade, e a data
         + dela não aparece na saída.                                    
      42 +- `BRL` vale 1,00 sem consultar o arquivo de câmbio. Sem `--cam
         +bio`, só `BRL` é calculada.                                    
      43 +- O código de moeda só tem o formato conferido (três letras), n
         +ão a lista ISO.                                                
      44 +- Uma hospedagem em moeda sem taxa, não negativa, ainda cobre d
         +ias de viagem (a RN-009 já conta a recusada).                  
      45 +- `moeda_base` diferente de `BRL` num dos arquivos é erro estru
         +tural.                                                         
      46 +                                                               
      47 +**Por quê:** o comunicado fixa a taxa da data e os limites em B
         +RL, e não diz nada sobre fim de semana, moeda sem taxa, arredon
         +damento ou o que a saída mostra. Cada lacuna foi fechada por um
         +a decisão registrada na seção 6 da spec, nenhuma por inferência
         + silenciosa.                                                   
      48 +                                                               
      49 +**O que isso invalidou:** a suposição implícita da v3 de que to
         +do valor é em reais. Código afetado: leitura do item, `valor_co
         +nsiderado`, duplicata, nota fiscal e saída.                    
      50 +                                                               
      51 +**Tasks afetadas:** T-002, T-003/T-004, T-006, T-010, T-011, T-
         +017, T-019 e T-021 ganham trabalho novo (ver a Fase 5 do `tasks
         +.md`). Os `[x]` e os hashes delas continuam como estão: o que f
         +oi entregue na v3 foi entregue.                                
      52 +                                                               
      53 +**Custo:** as novas T-027 a T-030 e parte da T-031 a T-033.    
      54 +                                                               
      55 +---                                                            
      56 +                                                               
      57 +## D-009 — Política por centro de custo, lida de arquivo (item 
         +A da v4) · 2026-12-08                                          
      58 +                                                               
      59 +**Gatilho:** o comunicado do RH v4, item A: os limites deixam d
         +e ser constantes e passam a depender do centro de custo, lidos 
         +de um arquivo (`politica-v4.json`). Há também a categoria nova 
         +`representacao` e centros que não reembolsam hospedagem. O resp
         +onsável aprovou as 11 recomendações da análise.                
      60 +                                                               
      61 +**O que mudou na spec** (versão 1.4 → 2.0):                    
      62 +- **Nova RN-014** (política por centro de custo) e **AMB-016 a 
         +AMB-022**.                                                     
      63 +- **Seção 3:** sai "não altera os limites da política (v3)" e e
         +ntra "os limites vêm do arquivo de política". **Seção 4:** o ar
         +quivo de política (campos) e o `politica_aplicada` na saída.   
      64 +- **RN-003, RN-005, RN-007, RN-009, RN-010, RN-011:** os número
         +s fixos (60, 80, 250, 100, 50%) viram os da política aplicável.
         + **RN-005:** limite 0,00 é categoria não reembolsável. **RN-010
         +:** vale também para `representacao`, sem acréscimo de viagem. 
      65 +- **Seção 9:** a tabela do exemplo oficial vira 9.1 (política p
         +adrão, 815,43) e ganha a 9.2 (`CC-ENG-PLATAFORMA`, 351,43), a 9
         +.3 (`CC-COMERCIAL`, 1.948,26) e a 9.4 (`CC-SUPORTE-N2`, 373,76)
         +.                                                              
      66 +                                                               
      67 +**O que mudou no plano** (versão 1.3 → 2.0): ver D-009 no plano
         +: a DT-004 (política como constantes) é substituída pela DT-012
         + (política lida do arquivo), com as DT-013 a DT-016.           
      68 +                                                               
      69 +**Interpretações minhas, dentro das recomendações aprovadas** (
         +a revisar):                                                    
      70 +- Limite 0,00 recusa também o valor 0,00 (AMB-019).            
      71 +- Hospedagem que o centro não lista não cobre dias de viagem. H
         +ospedagem com limite 0,00 cobre.                               
      72 +- A `periodicidade` (`dia` ou `diaria`) define o método do limi
         +te, mas a cobertura de viagem vem só da categoria `hospedagem`.
      73 +                                                               
      74 +**Por quê:** a política passou a mudar sem aviso. Código com co
         +nstante exige recompilar a cada mudança. Ler de arquivo, com a 
         +política padrão dentro dele, põe a regra onde o RH a escreve.  
      75 +                                                               
      76 +**O que isso invalidou:** o requisito da v3 de política fixa ("
         +os limites são os da v3", spec 1.4, seção 3) e a decisão de pla
         +no DT-004 (constantes). O exemplo oficial deixou de ter um únic
         +o resultado: o 815,43 vale sob a política padrão, e sob o centr
         +o de custo que o próprio arquivo traz o total é 351,43.        
      77 +                                                               
      78 +**Tasks afetadas:** T-002 (`Politica`), T-005, T-008, T-010, T-
         +013, T-014, T-015, T-017, T-019, T-020 e T-021. Novas: T-022 a 
         +T-026, T-031 e T-032.                                          
      79 +                                                               
      80 +**Custo:** o maior da mudança. A política é lida por cinco etap
         +as, e `Main`, `Motor` e `Contexto` mudam de assinatura. Cada et
         +apa continua isolada, então a mudança é troca de fonte dos núme
         +ros, não de lógica.                                            
      81 +                                                               
      82 +---                                                            
      83 +                                                               
      84  ## D-008 — `detalhes` sai em todo item que chega aos limites ·
          2026-12-07
      85 
      86  **Gatilho:** ao começar a T-014 (limite diário), encontrei um c
          onflito dentro da seção 4. A tabela de campos dizia que `itens[
          ].detalhes` existe "quando aplicável", com o conteúdo para cada
           categoria. O exemplo JSON da mesma seção só trazia `detalhes`
          no d-001 (`aprovado_parcial`) e o omitia no d-002 (`LIMITE_DIAR
          IO_ESGOTADO`) e no d-012 (`DENTRO_DO_LIMITE`). A implementação
          foi parada e a pergunta foi feita ao usuário, com as alternativ
          as A (sempre que o item passa pelos limites), B (só no `aprovad
          o_parcial`) e C (outro critério). O usuário escolheu a A.

● Write(c:\Users\mnascias\AppData\Local\Temp\tasks20.py)
  ⎿  Wrote 154 lines to c:\Users\mnascias\AppData\Local\Temp\tasks20.py
      1 P = r"c:\LATAM\Anthropic Academy\Desafio Sdd Final\sdd-desafio-fi
        nal\specs\001-motor-reembolso\tasks.md"
      2 t = open(P, encoding="utf-8").read()
      3
      4
      5 def sub(old, new):
      6     global t
      7     assert t.count(old) == 1, (old[:70], t.count(old))
      8     t = t.replace(old, new)
      9
     … +145 lines (ctrl+o to expand)

  Read 1 file, ran 1 shell command (ctrl+o to expand)

● Write(c:\Users\mnascias\AppData\Local\Temp\plan20.py)
  ⎿  Wrote 120 lines to c:\Users\mnascias\AppData\Local\Temp\plan20.py
      1 P = r"c:\LATAM\Anthropic Academy\Desafio Sdd Final\sdd-desafio-fi
        nal\specs\001-motor-reembolso\plan.md"
      2 t = open(P, encoding="utf-8").read()
      3
      4
      5 def sub(old, new):
      6     global t
      7     assert t.count(old) == 1, (old[:70], t.count(old))
      8     t = t.replace(old, new)
      9
     … +111 lines (ctrl+o to expand)

  Ran 1 shell command (ctrl+o to expand)

● Corrigindo um trecho do script do plano (maiúscula inicial errada) e
  reaplicando; nada foi gravado ainda.

  Ran 2 shell commands (ctrl+o to expand)

● A etapa documental está pronta, sem código e sem commits. Parei para a sua
  revisão. Não rodei mvn, porque nenhum código mudou, e não conferi se os
  exemplos de entrada dão mesmo as tabelas 9.2 a 9.4. Esses totais (351,43,
  1.948,26, 373,76) são cálculos meus à mão e só serão verificados na T-032.

  O que mudou

  git diff --stat: 4 arquivos, +460/−76, mais os 4 arquivos do envelope novos
  (cópias idênticas, conferidas por sha256).

  Arquivo: spec.md (1.4 → 2.0)
  Mudança: RN-014 (política por centro de custo) e RN-015 (moeda e câmbio)
    novas. AMB-016 a AMB-029. Seções 1, 2, 3, 4, 7, 8 e 10 atualizadas.
    RN-001, 002, 003, 005, 007, 008, 009, 010, 011 e 012 ajustadas. Seção 9
    com quatro tabelas: 9.1 padrão (815,43), 9.2 CC-ENG-PLATAFORMA (351,43),
    9.3 CC-COMERCIAL (1.948,26), 9.4 CC-SUPORTE-N2 (373,76).
  ────────────────────────────────────────
  Arquivo: DECISIONS.md
  Mudança: D-009 (política por centro de custo), D-010 (moeda e câmbio) e
    D-011 (fila manual fora de escopo).
  ────────────────────────────────────────
  Arquivo: tasks.md
  Mudança: Cabeçalho para spec 2.0 / plano 2.0. Fase 5 com T-022 a T-033, cada
    uma com Atende, Depende de, Aceite e Commit pendente. Tabela das tasks
    antigas afetadas, sem desmarcar nenhuma. Grafo de dependências e plano de
    cobertura.
  ────────────────────────────────────────
  Arquivo: plan.md (1.3 → 2.0)
  Mudança: DT-004 substituída pela DT-012. DT-013 a DT-016 novas. Arquitetura,
    modelo de dados, riscos e pendências atualizados.
  ────────────────────────────────────────
  Arquivo: exemplos/envelope/
  Mudança: Os quatro arquivos do envelope.

  Interpretações minhas para você aceitar ou corrigir

  Estão dentro das 11 recomendações aprovadas, mas não estavam escritas nelas.
  Todas estão marcadas no DECISIONS.md e na seção 10 da spec.

  1. Limite 0,00 recusa também o valor 0,00 (AMB-019).
  2. Hospedagem que o centro de custo não lista não cobre dias de viagem.
     Hospedagem com limite 0,00 cobre (no exemplo, o d-010 recusado ainda cobre
     14 e 15/07).
  3. A hospedagem sem taxa de câmbio, se não for negativa, ainda cobre viagem.
  4. A taxa anterior mais recente vale de qualquer idade, e a data dela não
     aparece na saída.
  5. moeda_base diferente de BRL, em qualquer um dos dois arquivos, é erro
     estrutural.
  6. A periodicidade do arquivo define o método do limite. A cobertura de viagem
     vem só da categoria hospedagem.
  7. Para moeda só se confere o formato de três letras, não a lista ISO.

  Pontos de atenção

  - Spec: mantive a regra de que ela não cita linguagem nem classes. As siglas
    de arquivo (politica-v4.json) aparecem só como exemplos.
  - Tasks: ficaram 12 abertas (T-022 a T-033), todas com Commit: <hash
    preenchido depois>. O número de commits previsto no plano passa de cerca de
    42 para cerca de 66.
  - Terminal: esta sessão agora está com o diretório de trabalho em
    specs/001-motor-reembolso. Os próximos comandos devem usar caminhos
    absolutos.

  Próximos passos

  1. Revise o diff (git diff).
  2. Execute /export. Nome sugerido: docs/sessions/17-spec-v2-docs.md. A sessão
     16 já existe como untracked.
  3. Quando autorizar, faço os commits documentais separados (docs(spec),
     docs(plan), docs(tasks), mais o do DECISIONS.md e dos exemplos), e só
     depois começo a T-022.