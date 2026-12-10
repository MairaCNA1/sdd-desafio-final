# Tasks — Motor de Cálculo de Reembolso

> Cada task é pequena o bastante para virar **um commit**. Se você não consegue
> descrever o critério de aceite como "o teste X passa", a task está grande demais.
>
> Marque `[x]` conforme conclui — ao longo do caminho, não tudo no fim. O histórico
> de quando cada task foi marcada é lido na correção.

**Baseado na spec:** 2.1 · **Plano:** 2.0 · **Status:** em execução (T-001 concluída, `7d91230`; T-002 concluída, `27913be`; T-003 concluída, `1b15bf3`; T-004 concluída, `9f011fb`; T-005 concluída, `2cf0e23`; T-006 concluída, `ae7503b`; T-007 concluída, `e4a1477`; T-008 concluída, `d929c11`; T-009 concluída, `c4e9732`; T-010 concluída, `12fb97d`; T-011 concluída, `6b1b899`; T-012 concluída, `1b576f0`; T-013 concluída, `ab77e64`; T-014 concluída, `d804ddc`; T-015 concluída, `c4828fb`; T-016 concluída, `ed7bfdc`; T-017 concluída, `4025707`; T-018 concluída, `ef26253`; T-019 concluída, `820bf55`; T-020 concluída, `744d138`; T-021 concluída, `891344c`; T-022 concluída, `3975bff`; T-023 concluída, `87ca8ac`; T-024 concluída, `6da3628`; T-025 concluída, `55901f3`; T-026 concluída, `161dd0e`; T-027 concluída, `f0d3159`; T-028 concluída, `ca21d0a`; T-029 concluída, `c95626d`; T-030 concluída, `9e9553a`; T-031 concluída, `9f09860`; T-032 concluída, `54a20a5`; T-033 concluída, `b86a8fb`; parada para /export)

**Formato do commit:** `feat(T-003): <descrição>` · `test(T-003): <descrição>` · `docs(tasks): conclui T-003 (<hash>)`

**Protocolo por task** (DT-010 do plano):
1. Ler a task e confirmar que a spec cobre o que será feito. Se não cobre, parar e avisar.
2. Implementar e escrever os testes. Os resultados esperados vêm da spec.
3. Rodar `mvn test` (a suíte inteira) e ler o diff.
4. **Commit de implementação:** `feat(T-00X): ...` (ou `test(T-00X): ...` quando a task só tem testes), com o código e os testes da task.
5. **Commit documental imediato:** `docs(tasks): conclui T-00X (<hash>)`, com `tasks.md` atualizado (`[x]` e o hash do commit do passo 4).
6. Ao fim de cada sessão de trabalho: `/export` para `docs/sessions/NN-descricao.md`.

**Pré-requisito da T-001 (atendido):** DP-A resolvida. O JDK 21 está em `C:\Users\mnascias\.jdks\corretto-21.0.12.1`, com Java 21 e Maven 3.9.11 verificados. O `JAVA_HOME` global do Windows ainda aponta para o JDK 17.0.2, então **cada terminal define `JAVA_HOME` e `PATH` para o JDK 21** antes de rodar o Maven (comandos no plano, seção 1) e confere com `mvn -v`. As demais pendências (DP-B, DP-C, DP-D e D-005) também estão resolvidas. Ver D-006 no `DECISIONS.md`.

---

## Fase 1 — Fundação

- [x] **T-001** — Projeto Maven, pacote base e comando base
  - **Atende:** plano, seções 1 e 2 (infraestrutura, sem regra de negócio)
  - **Depende de:** DP-A (resolvida)
  - **Aceite:** `mvn test` compila com Java 21 e passa o teste `infra_pacote_carrega`. `mvn package` gera `target/reembolso.jar`, e `java -jar target/reembolso.jar --help` termina com código 0 e lista o subcomando `calcular`.
  - **Commit:** `7d91230`

- [x] **T-002** — Política v3, leitura decimal exata e arredondamento
  - **Atende:** RN-002, AMB-008
  - **Depende de:** T-001
  - **Aceite:** `rn002_arredonda_33_333_para_33_33`, `rn002_arredonda_10_005_para_10_01`, `rn002_arredonda_100_004_para_100_00`, `rn002_leitura_preserva_casas_decimais_da_entrada`.
  - **Commit:** `27913be`

- [x] **T-003** — Validação estrutural da entrada
  - **Atende:** RN-001 (erros estruturais), AMB-015, AMB-007 (competência divergente)
  - **Depende de:** T-001
  - **Aceite:** `rn001_arquivo_malformado_aborta`, `rn001_periodo_ausente_aborta`, `rn001_competencia_fora_do_formato_aborta`, `rn001_inicio_posterior_a_fim_aborta`, `rn001_competencia_2026_08_com_periodo_de_julho_aborta`, `rn001_despesas_ausente_aborta`, `rn001_despesas_vazia_e_valida`.
  - **Commit:** `1b15bf3`

- [x] **T-004** — Validação de item e `DADO_INVALIDO`
  - **Atende:** RN-001 (erros de item, tipos, nulos e vazios), AMB-015, D-004 (P5), D-005
  - **Depende de:** T-002, T-003
  - **Aceite:** `rn001_item_sem_id_e_dado_invalido_e_demais_seguem`, `rn001_item_sem_valor_e_dado_invalido`, `rn001_item_sem_data_ou_categoria_e_dado_invalido`, `rn001_valor_abc_deixa_valores_nulos`, `rn001_valor_booleano_e_dado_invalido`, `rn001_valor_null_e_dado_invalido`, `rn001_data_inexistente_e_dado_invalido`, `rn001_nota_fiscal_sim_e_dado_invalido`, `rn001_nota_fiscal_null_e_dado_invalido`, `rn001_fornecedor_numerico_e_dado_invalido`, `rn001_descricao_null_e_dado_invalido`, `rn001_campos_opcionais_ausentes_sao_validos`, `rn001_id_vazio_e_dado_invalido`, `rn001_descricao_vazia_equivale_a_ausente`, `rn001_elemento_que_nao_e_objeto_e_dado_invalido`, `rn001_dois_itens_sem_id_distinguem_por_posicao`.
  - **Commit:** `9f011fb`

- [x] **T-005** — Normalização de categoria
  - **Atende:** RN-003, AMB-010
  - **Depende de:** T-001
  - **Aceite:** `rn003_alimentacao_maiuscula_vira_alimentacao` (d-014), `rn003_espacos_nas_pontas_sao_ignorados`, `rn003_categoria_com_acento_nao_e_reconhecida`, `rn003_separador_diferente_nao_e_reconhecido`.
  - **Commit:** `2cf0e23`

- [x] **T-006** — Estrutura do resultado e serialização
  - **Atende:** spec seção 4, AMB-014, D-004 (P3), D-007, DT-005
  - **Depende de:** T-002
  - **Aceite:** `saida_numeros_sempre_com_duas_casas_no_texto`, `saida_valor_lancado_preserva_o_original_com_no_minimo_duas_casas` (33,333 → `33.333`, 100 → `100.00`, 72,5 → `72.50`), `saida_sem_notacao_cientifica`, `saida_campos_ausentes_saem_nulos`, `saida_colaborador_id_nulo_quando_ausente`, `saida_itens_na_ordem_da_entrada_com_posicao`, `saida_motivo_sempre_presente`, `saida_detalhes_de_hospedagem_e_de_alimentacao`.
  - **Commit:** `ae7503b`

## Fase 2 — Regras de negócio

- [x] **T-007** — Pipeline de etapas e estorno ignorado
  - **Atende:** RN-004, AMB-011, AMB-013 (ordem e primeira decisão vence)
  - **Depende de:** T-004, T-005, T-006
  - **Aceite:** `rn004_estorno_d009_e_ignorado_com_zero`, `rn004_estorno_nao_afeta_total_nem_limite`, `secao8_primeira_regra_decide_o_motivo`.
  - **Commit:** `e4a1477`

- [x] **T-008** — Categoria fora da política
  - **Atende:** RN-005, AMB-010
  - **Depende de:** T-007
  - **Aceite:** `rn005_coworking_d005_e_recusado`, `rn005_categoria_desconhecida_tem_motivo_e_regra`, `rn005_categoria_vazia_e_fora_da_politica`.
  - **Commit:** `d929c11`

- [x] **T-009** — Período de competência
  - **Atende:** RN-006, AMB-007
  - **Depende de:** T-007
  - **Aceite:** `rn006_d008_de_abril_e_recusado`, `rn006_d014_em_31_07_e_aceito`, `rn006_data_igual_ao_inicio_e_aceita`, `rn006_um_dia_depois_do_fim_e_recusado`.
  - **Commit:** `c4e9732`

- [x] **T-010** — Nota fiscal obrigatória
  - **Atende:** RN-007, AMB-005, AMB-006, D-004 (P1)
  - **Depende de:** T-009
  - **Aceite:** `rn007_d003_100_00_sem_nota_segue`, `rn007_d004_100_01_sem_nota_e_recusado`, `rn007_d013_690_sem_nota_e_recusado`, `rn007_100_004_arredonda_e_dispensa_nota`, `rn007_nota_ausente_vale_falso`, `rn007_100_01_com_nota_segue`, `rn007_fora_do_periodo_e_sem_nota_recebe_fora_do_periodo`.
  - **Commit:** `12fb97d`

- [x] **T-011** — Duplicatas entre despesas elegíveis
  - **Atende:** RN-008, AMB-004, D-002
  - **Depende de:** T-010
  - **Aceite:** `rn008_d007_e_duplicata_de_d006`, `rn008_tres_copias_mantem_so_a_primeira`, `rn008_primeira_sem_nota_e_segunda_com_nota_paga_a_segunda`, `rn008_fornecedor_ignora_maiusculas`, `rn008_sem_fornecedor_nunca_e_duplicata`, `rn008_fornecedor_vazio_equivale_a_ausente_e_nunca_e_duplicata`, `rn008_descricao_diferente_ainda_e_duplicata`.
  - **Commit:** `6b1b899`

- [x] **T-012** — Leitura da quantidade de diárias
  - **Atende:** RN-011 (leitura de N), AMB-003, D-005
  - **Depende de:** T-001
  - **Aceite:** `rn011_d010_2_diarias_le_2`, `rn011_d013_3_noites_le_3`, `rn011_duas_diarias_por_extenso_vale_1`, `rn011_0_noites_vale_1`, `rn011_0_noites_e_2_diarias_vale_1`, `rn011_2_diarias_e_0_noites_vale_2`, `rn011_sem_numero_vale_1`, `rn011_maiusculas_e_acentos_sao_ignorados`, `rn011_1_virgula_5_diarias_vale_1`, `rn011_numero_enorme_de_diarias_nao_estoura`.
  - **Commit:** `1b576f0`

- [x] **T-013** — Cobertura de dias de viagem
  - **Atende:** RN-009, AMB-009, DT-007
  - **Depende de:** T-012, T-004
  - **Aceite:** `rn009_d010_cobre_14_e_15_de_julho`, `rn009_dia_de_saida_16_nao_e_viagem`, `rn009_d013_recusada_ainda_cobre_22_a_24`, `rn009_hospedagem_fora_do_periodo_cobre_dias_do_periodo`, `rn009_hospedagem_invalida_nao_cobre`, `rn009_estorno_de_hospedagem_nao_cobre`, `rn009_hospedagem_de_valor_zero_cobre`, `rn009_numero_enorme_de_diarias_nao_enumera_dias`.
  - **Commit:** `ab77e64`

- [x] **T-014** — Limite diário de alimentação e transporte
  - **Atende:** RN-010, AMB-001, AMB-002, AMB-009, D-004 (P1, P2), D-008
  - **Depende de:** T-010, T-011, T-013
  - **Aceite:** `rn010_amb002_d001_60_e_d002_zero`, `rn010_d003_transporte_80`, `rn010_d014_61_corta_para_60`, `rn010_d011_em_dia_de_viagem_limite_90`, `rn010_d006_54_90_integral`, `rn010_d012_47_20_integral`, `rn010_valor_igual_ao_saldo_e_pago_inteiro`, `rn010_transporte_em_viagem_limite_120`, `rn010_item_recusado_nao_consome_limite_150_sem_nota_e_50`, `rn010_valor_zero_com_saldo_esgotado_e_aprovado`, `rn010_detalhes_em_aprovado_parcial_e_esgotado` (D-008: `limite_aplicado` e `dia_de_viagem` nos três resultados), `rn010_item_recusado_antes_nao_tem_detalhes`.
  - **Commit:** `d804ddc`

- [x] **T-015** — Teto de hospedagem
  - **Atende:** RN-011 (teto), AMB-003, D-008
  - **Depende de:** T-012, T-010
  - **Aceite:** `rn011_d010_480_com_2_diarias_pago_inteiro`, `rn011_duas_diarias_por_extenso_paga_250`, `rn011_3_diarias_por_800_paga_750`, `rn011_duas_hospedagens_no_mesmo_dia_tem_teto_proprio`, `rn011_hospedagem_em_viagem_nao_amplia_o_teto`, `rn011_numero_enorme_de_diarias_paga_o_valor_integral`, `rn011_detalhes_trazem_teto_e_diarias_no_pago_inteiro_e_no_parcial` (D-008).
  - **Commit:** `c4828fb`

- [x] **T-016** — Total reembolsável
  - **Atende:** RN-012, AMB-014
  - **Depende de:** T-006, T-014, T-015
  - **Aceite:** `rn012_total_soma_so_valores_aprovados`, `rn012_total_de_lista_vazia_e_zero`, `rn012_total_com_duas_casas`.
  - **Commit:** `ed7bfdc`

## Fase 3 — Casos de borda e integração

- [x] **T-017** — Orquestração do motor e exemplo oficial completo
  - **Atende:** RN-001 a RN-013, AMB-013, AMB-014, seção 9 da spec
  - **Depende de:** T-007 a T-016
  - **Aceite:** `exemplo_oficial_resultado_por_item` (os 14 itens da tabela da seção 9, com status, valor aprovado e código de motivo), `exemplo_oficial_total_815_43`, `exemplo_oficial_ordem_e_posicao_dos_itens`.
  - **Commit:** `4025707`

- [x] **T-018** — Casos de borda que cruzam regras
  - **Atende:** spec seção 7 (linhas ainda não cobertas), RN-013, AMB-012, AMB-013
  - **Depende de:** T-017
  - **Aceite:** `rn013_d012_sabado_e_plantao_nao_muda_o_calculo`, `secao7_itens_invalidos_nao_derrubam_o_calculo_dos_demais`, `secao7_colaborador_ausente_gera_colaborador_id_nulo`, `secao7_item_valor_zero_e_despesa_comum`, `secao7_mensagem_da_duplicata_cita_o_id_mantido`.
  - **Commit:** `ef26253`

## Fase 4 — Saída e CLI

- [x] **T-019** — Comando `calcular`
  - **Atende:** spec seção 4 (comando), RN-001 (falha estrutural), DT-008, DT-011
  - **Depende de:** T-017
  - **Aceite:** `cli_calcular_exemplo_oficial_grava_resultado`, `cli_erro_estrutural_sai_com_codigo_1_e_nao_cria_arquivo`, `cli_arquivo_de_entrada_inexistente_falha`, `cli_json_ilegivel_falha_sem_criar_arquivo`, `cli_le_e_grava_em_utf8_com_acentos`.
  - **Commit:** `820bf55`

- [x] **T-020** — README do projeto
  - **Atende:** rubrica (README que permite rodar), DP-D
  - **Depende de:** T-019
  - **Aceite:** os comandos do README (`mvn package` e `java -jar target/reembolso.jar calcular ...`), copiados literalmente num diretório limpo, rodam o exemplo oficial e os testes com sucesso. O resultado da execução é registrado na sessão.
  - **Commit:** `744d138`

- [x] **T-021** — Fechamento: cobertura e rastreabilidade
  - **Atende:** todas as RN e AMB
  - **Depende de:** T-001 a T-020
  - **Aceite:** a tabela "Cobertura" abaixo está preenchida com os hashes e nomes reais de testes, toda RN tem pelo menos um teste, e `mvn test` passa na suíte completa.
  - **Commit:** `891344c`

---

## Fase 5 — Envelope do Dia 2 (spec 2.0: política por centro de custo e moeda)

Numeração continua de onde parou (T-022). As tasks T-001 a T-021 não foram renumeradas
nem desmarcadas: o que a v3 entregou foi entregue. A spec 2.0 muda o que algumas delas
produziram, e as novas tasks refazem essas partes, sempre pelo motivo registrado em
D-009 e D-010. O item C do comunicado (fila manual) está fora de escopo (D-011).

**Tasks antigas cujo resultado a v4 altera** (o trabalho está nas tasks novas):

| Antiga | O que a v4 altera | Refeita em |
|---|---|---|
| T-002 | `Politica` como constantes, arredondamento do valor lido | T-022, T-028, T-029 |
| T-003, T-004 | validação da entrada: `moeda`, `centro_custo`, arquivos de apoio | T-022, T-027, T-028, T-031 |
| T-005, T-008 | categorias reconhecidas vêm da tabela; limite 0,00 recusa | T-024 |
| T-006 | saída: `politica_aplicada`, `moeda`, `taxa_aplicada` | T-030 |
| T-010 | limite de nota fiscal lido da política, valor em reais | T-026, T-029 |
| T-011 | duplicata inclui a moeda | T-029 |
| T-013 | cobertura de viagem com tabela por centro | T-026 |
| T-014, T-015 | limites e teto lidos da tabela aplicável, representação, acréscimo percentual | T-025 |
| T-017 | orquestração recebe política e câmbio | T-031 |
| T-019, T-020 | comando `--politica` e `--cambio`, README | T-031, T-033 |
| T-021 | tabela de cobertura | T-033 |

### Política por centro de custo (RN-014)

- [x] **T-022** — Ler e validar o arquivo de política
  - **Atende:** RN-014 (formato e erros estruturais), AMB-016, AMB-022, D-009
  - **Depende de:** T-021
  - **Aceite:** o `politica-v4.json` de `exemplos/envelope/` é lido para um modelo imutável (padrão, centros, nota fiscal, acréscimo, versão e vigência), sem constantes no código. Testes: `rn014_le_politica_v4_do_envelope`, `rn014_politica_sem_padrao_aborta`, `rn014_limite_negativo_aborta`, `rn014_periodicidade_desconhecida_aborta`, `rn014_nota_fiscal_ausente_ou_negativa_aborta`, `rn014_acrescimo_nao_numerico_aborta`, `rn014_moeda_base_diferente_de_brl_aborta`, `rn014_centros_duplicados_apos_normalizar_abortam`, `rn014_json_malformado_aborta`.
  - **Desvio temporário de nome:** o modelo imutável se chama `PoliticaReembolso` (e o leitor, `LeitorPolitica`), não `Politica` como no plano (DT-012), porque `Politica` ainda é a classe de constantes da v3, usada pelas etapas. Ela sai quando as T-024 a T-026 migrarem as etapas para a política lida do arquivo. A renomeação final é decidida na T-033.
  - **Commit:** `3975bff`

- [x] **T-023** — Escolher a tabela do centro de custo
  - **Atende:** RN-014 (tabela aplicável), AMB-017, AMB-018
  - **Depende de:** T-022
  - **Aceite:** `rn014_cc_comercial_usa_tabela_propria`, `rn014_cc_ignora_maiusculas_e_espacos`, `rn014_cc_desconhecido_usa_padrao`, `rn014_cc_ausente_nulo_vazio_ou_numero_usa_padrao`, `rn014_tabela_do_cc_nao_herda_do_padrao`, `rn014_origem_registra_padrao_ou_centro_custo`.
  - **Commit:** `87ca8ac`

- [x] **T-024** — Categoria pela política (RN-003 e RN-005 generalizadas)
  - **Atende:** RN-003, RN-005, AMB-010, AMB-018, AMB-019
  - **Depende de:** T-023
  - **Aceite:** `rn005_categoria_que_a_tabela_nao_lista_e_recusada`, `rn005_limite_zero_e_categoria_nao_reembolsavel`, `rn005_limite_zero_recusa_tambem_valor_zero`, `rn005_mensagem_cita_categoria_e_centro_de_custo`, `rn005_representacao_sob_padrao_e_recusada` (f-003), `rn005_cc_adm_sem_hospedagem_recusa_sem_herdar`, mais as regressões das tabelas 9.1 e 9.2 para d-005, d-010 e d-013.
  - **Commit:** `6da3628`

- [x] **T-025** — Limite diário e teto de hospedagem pela política
  - **Atende:** RN-010, RN-011, AMB-020, AMB-021
  - **Depende de:** T-023, T-024
  - **Aceite:** `rn010_cc_comercial_representacao_300_por_dia` (e-001), `rn010_representacao_nao_recebe_acrescimo_de_viagem`, `rn010_acrescimo_percentual_vem_da_politica`, `rn010_e008_95_em_dia_de_viagem_com_limite_135`, `rn010_cc_eng_alimentacao_75` (d-001 e d-002 sob 9.2), `rn011_cc_comercial_3_noites_1200` (e-007), `rn011_padrao_310_em_1_diaria_paga_250` (f-002), `rn011_detalhes_com_limite_da_tabela`.
  - **Commit:** `55901f3`

- [x] **T-026** — Nota fiscal e cobertura de viagem pela política
  - **Atende:** RN-007, RN-009, AMB-019, AMB-020
  - **Depende de:** T-023
  - **Aceite:** `rn007_valor_vem_da_politica`, `rn007_limite_da_politica_diferente_de_100`, `rn009_hospedagem_com_limite_zero_ainda_cobre_dias`, `rn009_hospedagem_que_o_cc_nao_lista_nao_cobre`, `rn009_d010_ainda_cobre_14_e_15_sob_cc_eng` (o efeito é observado em `detalhes` do d-011, em 15/07, com limite 112,50; o d-014 da tabela 9.2 não depende da cobertura).
  - **Commit:** `161dd0e`

### Moeda e câmbio (RN-015)

- [x] **T-027** — Ler, validar e consultar o arquivo de câmbio
  - **Atende:** RN-015 (arquivo e taxa), AMB-024, AMB-025
  - **Depende de:** T-021
  - **Aceite:** o `cambio.json` do envelope é lido. Testes: `rn015_taxa_do_dia_quando_ha_cotacao`, `rn015_sabado_usa_a_cotacao_anterior_de_sexta`, `rn015_sem_cotacao_anterior_nao_ha_taxa`, `rn015_moeda_que_nao_consta_nao_ha_taxa` (GBP), `rn015_brl_vale_1_sem_consultar_a_tabela`, `rn015_cambio_malformado_aborta`, `rn015_taxas_ausente_aborta`, `rn015_data_invalida_aborta`, `rn015_taxa_zero_ou_negativa_aborta`, `rn015_cambio_moeda_base_diferente_de_brl_aborta`.
  - **Commit:** `f0d3159`
  - **Correção posterior (D-012, AMB-031):** chaves de moeda repetidas na mesma data, depois de ignorar maiúsculas e espaços, são erro estrutural. Teste: `rn015_moeda_repetida_apos_normalizar_aborta`. Commit: `b0a40c5`

- [x] **T-028** — Validar e normalizar a moeda do item
  - **Atende:** RN-001, RN-015 (moeda), AMB-023
  - **Depende de:** T-021
  - **Aceite:** `rn015_moeda_ausente_ou_vazia_vale_brl`, `rn015_moeda_minuscula_e_espacos_viram_maiusculas`, `rn001_moeda_numero_e_dado_invalido`, `rn001_moeda_sem_tres_letras_e_dado_invalido`, `rn015_moeda_invalida_sai_com_moeda_nula`.
  - **Commit:** `ca21d0a`

- [x] **T-029** — Conversão para reais na etapa 1
  - **Atende:** RN-002, RN-007, RN-008, RN-009, RN-015, AMB-026, AMB-029
  - **Depende de:** T-027, T-028, T-026
  - **Aceite:** `rn015_converte_valor_exato_e_arredonda_uma_vez` (22 EUR × 5,93 → 130,46), `rn015_14_50_eur_vira_85_26`, `rn015_e004_usa_cotacao_de_17_07`, `rn015_sem_taxa_e_recusado_com_taxa_de_cambio_ausente` (e-006), `rn015_sem_arquivo_de_cambio_so_brl_e_calculada`, `rn015_item_sem_taxa_nao_e_avaliado_como_estorno_nem_duplicata`, `rn007_40_usd_vira_220_e_sem_nota_e_recusado` (e-005), `rn008_moedas_diferentes_nao_sao_duplicatas`, `rn004_estorno_em_moeda_estrangeira_e_convertido_e_ignorado`, `rn009_hospedagem_sem_taxa_ainda_cobre_viagem`.
  - **Commit:** `c95626d`
  - **Correção posterior (D-012, AMB-030):** a taxa do item com data inválida fica nula, também em `BRL`. Testes: `rn015_brl_com_data_invalida_sai_sem_taxa`, `saida_data_invalida_deixa_taxa_nula_ate_em_brl`. Commit: `d696b75`

### Saída, CLI e fechamento

- [x] **T-030** — Saída com política aplicada, moeda e taxa
  - **Atende:** seção 4 da spec 2.0 (saída), AMB-027, D-010
  - **Depende de:** T-023, T-029
  - **Aceite:** `saida_traz_politica_aplicada_na_raiz`, `saida_politica_aplicada_origem_padrao_e_centro_custo_nulo`, `saida_item_traz_moeda_e_taxa_aplicada`, `saida_taxa_brl_e_1_00`, `saida_item_sem_taxa_tem_valor_considerado_nulo`, `saida_valor_lancado_fica_na_moeda_original`, `calcular_reproduz_o_exemplo_da_secao_4_da_spec_2_0` (o exemplo JSON da spec 2.0).
  - **Commit:** `9e9553a`

- [x] **T-031** — Orquestração e comando com `--politica` e `--cambio`
  - **Atende:** seção 4 (comando), RN-001, RN-014, RN-015, DT-008, DT-014
  - **Depende de:** T-025, T-026, T-029, T-030
  - **Aceite:** `cli_politica_e_obrigatoria`, `cli_cambio_e_opcional`, `cli_politica_invalida_sai_com_codigo_1_e_nao_cria_arquivo`, `cli_cambio_invalido_sai_com_codigo_1_e_nao_cria_arquivo`, `cli_politica_inexistente_falha`, `cli_help_lista_politica_e_cambio`, `cli_le_politica_e_cambio_em_utf8`.
  - **Commit:** `9f09860`

- [x] **T-032** — Exemplos do envelope e regressão (seção 9 da spec 2.0)
  - **Atende:** seção 9 (tabelas 9.1 a 9.4), AMB-013, D-009, D-010
  - **Depende de:** T-031
  - **Aceite:** `exemplo_oficial_sem_centro_custo_total_815_43` (9.1, regressão da v3), `exemplo_oficial_cc_eng_plataforma_total_351_43` (9.2), `envelope_cc_comercial_resultado_por_item_total_1948_26` (9.3), `envelope_cc_desconhecido_resultado_por_item_total_373_76` (9.4), `envelope_sem_cambio_so_brl_e_calculada`. O esperado vem das tabelas da spec, não do código.
  - **Commit:** `54a20a5`

- [x] **T-033** — README, CLAUDE.md e fechamento da cobertura
  - **Atende:** rubrica (README que permite rodar), DP-D, todas as RN-001 a RN-015 e AMB-016 a AMB-029
  - **Depende de:** T-032
  - **Aceite:** o README descreve `--politica` e `--cambio` e traz os comandos do envelope, rodados literalmente num diretório limpo. O CLAUDE.md troca a menção a `Politica` (constantes, DT-004) pela política lida de arquivo (DT-012) e os comandos de execução. A tabela "Cobertura" ganha RN-014 e RN-015 com hashes e nomes reais, e `mvn test` e `mvn package` passam na suíte completa.
  - **Commit:** `b86a8fb`

---

## Dependências

```
DP-A ─ T-001 ─┬─ T-002 ─┬─ T-004 ─┐
                    │         └─ T-006 ─┤
                    ├─ T-003 ─ T-004    │
                    ├─ T-005 ───────────┤
                    └─ T-012            │
                                        ▼
                                      T-007 ─ T-008
                                        └──── T-009 ─ T-010 ─ T-011
T-004, T-012 ─ T-013
T-010, T-011, T-013 ─ T-014
T-012, T-010 ─ T-015
T-006, T-014, T-015 ─ T-016
T-007..T-016 ─ T-017 ─ T-018, T-019 ─ T-020 ─ T-021

Fase 5 (spec 2.0):
T-021 ─ T-022 ─ T-023 ─┬─ T-024 ─┬─ T-025 ──────────────┐
                       │         └─ T-026 ─┐            │
T-021 ─ T-027 ─────────┼───────────────────┼─ T-029 ──┐ │
T-021 ─ T-028 ─────────┘                   │          │ │
                                  T-026 ───┘          ▼ ▼
                               T-023, T-029 ─ T-030 ─ T-031 ─ T-032 ─ T-033
```

Caminho crítico: T-001 → T-002 → T-004 → T-007 → T-009 → T-010 → T-011 → T-014 → T-016 → T-017 → T-019 → T-021 → T-022 → T-023 → T-024 → T-026 → T-029 → T-030 → T-031 → T-032 → T-033.

## Cobertura

Preenchida no fechamento (T-021). É a rastreabilidade de cada regra da spec até as
tasks, os commits e os testes que de fato existem e passam. Os nomes dos testes
citados são reais (conferidos contra o código em 2026-12-07); a lista completa de
cada task está no campo **Aceite** dela.

| Regra da spec | Tasks (commit) | Classe de teste · nº de testes | Exemplos de testes reais |
|---|---|---|---|
| RN-001 / AMB-015 | T-003 (`1b15bf3`), T-004 (`9f011fb`) | `Rn001ValidacaoTest` · 43 | `rn001_arquivo_malformado_aborta`, `rn001_periodo_ausente_aborta` |
| RN-002 / AMB-008 | T-002 (`27913be`) | `Rn002ArredondamentoTest` · 5 | `rn002_*` (33,333 → 33,33; 10,005 → 10,01; 100,004 → 100,00) |
| RN-003 / AMB-010 | T-005 (`2cf0e23`) | `Rn003CategoriaTest` · 10 | `rn003_*` (maiúsculas e espaços; acento não é reconhecido) |
| RN-004 / AMB-011 | T-007 (`e4a1477`) | `Rn004EstornoTest` · 5 | `rn004_estorno_nao_afeta_total_nem_limite` |
| RN-005 / AMB-010 | T-008 (`d929c11`) | `Rn005CategoriaForaTest` · 8 | `rn005_item_recusado_pela_categoria_nao_segue_para_as_proximas_etapas` |
| RN-006 / AMB-007 | T-009 (`c4e9732`) | `Rn006PeriodoTest` · 11 | `rn006_d014_em_31_07_e_aceito`, `rn006_data_igual_ao_inicio_e_aceita` |
| RN-007 / AMB-005, AMB-006 | T-010 (`12fb97d`) | `Rn007NotaFiscalTest` · 12 | `rn007_d003_100_00_sem_nota_segue`, `rn007_d004_100_01_sem_nota_e_recusado` |
| RN-008 / AMB-004 | T-011 (`6b1b899`) | `Rn008DuplicataTest` · 16 | `rn008_d007_e_duplicata_de_d006`, `rn008_tres_copias_mantem_so_a_primeira` |
| RN-009 / AMB-009 | T-013 (`ab77e64`) | `Rn009ViagemTest` · 15 | `rn009_d010_cobre_14_e_15_de_julho`, `rn009_numero_enorme_de_diarias_nao_enumera_dias` |
| RN-010 / AMB-001, AMB-002 | T-014 (`d804ddc`) | `Rn010LimiteDiarioTest` · 24 | `rn010_amb002_d001_60_e_d002_zero`, `rn010_d011_em_dia_de_viagem_limite_90` |
| RN-011 / AMB-003 | T-012 (`1b576f0`), T-015 (`c4828fb`) | `Rn011HospedagemTest` · 32 | `rn011_0_noites_e_2_diarias_vale_1`, `rn011_3_diarias_por_800_paga_750` |
| RN-012 / AMB-014 | T-016 (`ed7bfdc`) | `Rn012TotalTest` · 8 | `rn012_total_soma_so_valores_aprovados`, `rn012_total_de_lista_vazia_e_zero` |
| RN-013 / AMB-012 | T-018 (`ef26253`) | `Rn013DiaDaSemanaTest` · 4 | `rn013_d012_sabado_e_plantao_nao_muda_o_calculo` |
| AMB-013 (ordem das regras) | T-007 (`e4a1477`), T-010 (`12fb97d`), T-017 (`4025707`) | `Secao8OrdemTest` · 6, `ExemploOficialTest` · 10 | `rn007_fora_do_periodo_e_sem_nota_recebe_fora_do_periodo`, `exemplo_oficial_resultado_por_item` |
| Seção 4 (saída) e RN-012 (total 815,43) | T-006 (`ae7503b`), T-017 (`4025707`), T-019 (`820bf55`) | `SaidaResultadoTest` · 18, `CliCalcularTest` · 13, `ExemploOficialTest` · 10 | `saida_reproduz_o_exemplo_da_spec`, `exemplo_oficial_total_815_43`, `cli_calcular_exemplo_oficial_grava_resultado` |
| Seção 7 (casos de borda) | T-018 (`ef26253`) | `Secao7BordaTest` · 10 | `secao7_itens_invalidos_nao_derrubam_o_calculo_dos_demais`, `secao7_mensagem_da_duplicata_cita_o_id_mantido` |
| Seção 9 (critérios de aceite) | T-017 (`4025707`), T-019 (`820bf55`) | `ExemploOficialTest` · 10, `CliCalcularTest` · 13 | `exemplo_oficial_ordem_e_posicao_dos_itens`, `cli_erro_estrutural_sai_com_codigo_1_e_nao_cria_arquivo` |
| D-004 (P1 a P5) | T-004, T-006, T-010, T-014 | ver as tasks | `rn007_*`, `rn010_*`, `saida_*` |
| D-007 (`valor_lancado`) | T-006 (`ae7503b`) | `SaidaResultadoTest` | `saida_valor_lancado_preserva_o_original_com_no_minimo_duas_casas` |
| D-008 (`detalhes`) | T-014 (`d804ddc`), T-015 (`c4828fb`) | `Rn010LimiteDiarioTest`, `Rn011HospedagemTest` | `rn010_detalhes_em_aprovado_parcial_e_esgotado`, `rn011_detalhes_trazem_teto_e_diarias_no_pago_inteiro_e_no_parcial` |
| Infraestrutura e política v3 | T-001 (`7d91230`), T-002 (`27913be`) | `InfraTest` · 2, `PoliticaTest` · 3 | `infra_ajuda_lista_o_subcomando_calcular_e_termina_com_zero`, `politica_v3_limites_conforme_a_spec` |
| README (DP-D) | T-020 (`744d138`) | verificação manual, sem teste automático | `mvn package` e `java -jar target/reembolso.jar calcular ...` rodados literalmente em um clone limpo (253 testes, total 815.43) |

### Cobertura da spec 2.0 (fase 5)

Preenchida no fechamento da T-033. Os nomes de teste foram conferidos contra o código em
2026-12-10 (nº de testes por classe, no `mvn test` do fechamento).

| Regra da spec 2.0 | Tasks (commit) | Classe de teste · nº de testes | Exemplos de testes reais |
|---|---|---|---|
| RN-014 / AMB-016 a AMB-022 (política lida de arquivo, tabela por centro de custo) | T-022 (`3975bff`), T-023 (`87ca8ac`), T-024 (`6da3628`), T-025 (`55901f3`), T-026 (`161dd0e`) | `Rn014PoliticaArquivoTest` · 18, `Rn014TabelaTest` · 8, `Rn005PoliticaTest` · 11, `Rn007Rn009PoliticaTest` · 8, `Rn010Rn011PoliticaTest` · 15 | `rn014_le_politica_v4_do_envelope`, `rn014_cc_desconhecido_usa_padrao`, `rn005_limite_zero_e_categoria_nao_reembolsavel`, `rn007_valor_vem_da_politica`, `rn010_cc_comercial_representacao_300_por_dia` |
| RN-015 / AMB-023 a AMB-027, AMB-029 (moeda e câmbio) | T-027 (`f0d3159`; correção `b0a40c5`), T-028 (`ca21d0a`), T-029 (`c95626d`; correção `d696b75`) | `Rn015MoedaTest` · 11, `Rn015CambioTest` · 23, `Rn015ConversaoTest` · 25 | `rn015_moeda_minuscula_e_espacos_viram_maiusculas`, `rn015_sabado_usa_a_cotacao_anterior_de_sexta`, `rn015_a_conversao_e_feita_antes_do_arredondamento`, `rn015_sem_taxa_e_recusado_com_taxa_de_cambio_ausente` |
| Seção 4 (saída 2.0), AMB-027 | T-030 (`9e9553a`) | `SaidaV4Test` · 16 | `saida_traz_politica_aplicada_na_raiz`, `saida_politica_aplicada_origem_padrao_e_centro_custo_nulo` |
| Seção 4 (comando com `--politica` e `--cambio`), DT-014 | T-031 (`9f09860`) | `CliCalcularTest` · 13, `CliPoliticaCambioTest` · 21 | `cli_politica_e_obrigatoria`, `cli_cambio_e_opcional`, `cli_politica_invalida_sai_com_codigo_1_e_nao_cria_arquivo`, `cli_le_politica_e_cambio_em_utf8` |
| Seção 9 (9.1 a 9.4) | T-032 (`54a20a5`) | `Secao9RegressaoTest` · 5 | `exemplo_oficial_sem_centro_custo_total_815_43`, `exemplo_oficial_cc_eng_plataforma_total_351_43`, `envelope_cc_comercial_resultado_por_item_total_1948_26`, `envelope_cc_desconhecido_resultado_por_item_total_373_76`, `envelope_sem_cambio_so_brl_e_calculada` |
| README (DP-D, spec 2.0) | T-033 | verificação manual, sem teste automático | os comandos do README rodados literalmente num diretório limpo (ver a verificação abaixo) |
| AMB-028 (fila manual fora de escopo) | nenhuma | declarada fora de escopo (D-011) | — |

### Verificação do fechamento

Feita em 2026-12-07, com Java 21 (Corretto 21.0.12.1) e Maven 3.9.11:

- **`mvn test` e `mvn package`:** 254 testes, 0 falhas, 0 erros, 0 ignorados, `BUILD SUCCESS`.
- **Toda RN tem teste:** RN-001 a RN-013 têm, ao todo, 193 testes com o prefixo `rnNNN_`, e nenhuma está sem teste.
- **Aceites das tasks:** os 117 nomes de teste citados nos campos **Aceite** das tasks existem no código. Nenhum está sem método correspondente.
- **Exemplo oficial:** os 14 itens batem com a tabela da seção 9 da spec (status, valor aprovado e código de motivo), o total é 815,43, e o motor reproduz o exemplo da seção 4 (total 107,20) com os `detalhes` da spec 1.4.
- **Comando `calcular`:** o jar real grava o resultado do exemplo oficial (total 815.43) e produz o mesmo arquivo com a codificação padrão forçada para Cp1252.
- **Limite da evidência:** os testes são do próprio projeto. O conjunto oculto do instrutor não foi executado.

### Verificação do fechamento da fase 5 (T-033)

Feita em 2026-12-10, com Java 21 (Corretto 21.0.12.1) e Maven 3.9.11, num clone limpo do repositório (`git clone` em diretório novo):

- **`mvn package`:** 416 testes, 0 falhas, 0 erros, 0 ignorados, `BUILD SUCCESS`.
- **Comandos do README, rodados literalmente com o jar gerado:** os três comandos de "Exemplos prontos" saíram com código 0 e gravaram os totais 351.43 (exemplo oficial sob `CC-ENG-PLATAFORMA`), 1948.26 (envelope `CC-COMERCIAL`) e 373.76 (`CC-SUPORTE-N2`, política padrão), os das tabelas 9.2, 9.3 e 9.4. `--help` lista `--politica` e `--cambio`.
- **Tabelas 9.1 a 9.4:** conferidas item a item por `Secao9RegressaoTest` (5 testes).
- **Toda regra RN-014 e RN-015 tem teste**, com as classes e os hashes da tabela acima.
- **Limite da evidência:** os testes são do próprio projeto. O conjunto oculto do instrutor não foi executado. A classe `Politica` (constantes da v3) segue no código só como apoio de testes e construtores legados; a CLI não a usa.
