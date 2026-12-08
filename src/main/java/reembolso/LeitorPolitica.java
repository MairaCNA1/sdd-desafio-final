package reembolso;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Valida a árvore do arquivo de política e a transforma em {@link PoliticaReembolso}
 * (spec 2.0, seção 4 e RN-014). Não faz I/O: quem lê o arquivo é {@link Main}.
 * Todo problema é {@link ErroEstrutural}, e a mensagem diz onde ele está.
 */
public final class LeitorPolitica {

    private LeitorPolitica() {
    }

    /** Lê a política a partir do texto do arquivo. */
    public static PoliticaReembolso ler(String json) {
        return de(LeitorJson.ler(json));
    }

    public static PoliticaReembolso de(JsonNode raiz) {
        if (!raiz.isObject()) {
            throw erro("a política precisa ser um objeto JSON");
        }
        JsonNode moedaBase = raiz.get("moeda_base");
        if (moedaBase != null && !moedaBase.isNull()
                && !(moedaBase.isTextual() && moedaBase.asText().strip().equalsIgnoreCase("BRL"))) {
            throw erro("moeda_base precisa ser BRL");
        }
        Map<String, PoliticaReembolso.Regra> padrao = tabela(objeto(raiz, "padrao"), "padrao");
        Map<String, Map<String, PoliticaReembolso.Regra>> centros = new HashMap<>();
        Iterator<Map.Entry<String, JsonNode>> campos = objeto(raiz, "centros_custo").fields();
        while (campos.hasNext()) {
            Map.Entry<String, JsonNode> centro = campos.next();
            String chave = PoliticaReembolso.chaveCentroCusto(centro.getKey());
            if (!centro.getValue().isObject()) {
                throw erro("centros_custo." + centro.getKey() + " precisa ser um objeto");
            }
            if (centros.containsKey(chave)) {
                throw erro("centro de custo repetido (ignorando maiúsculas e espaços): " + centro.getKey());
            }
            centros.put(chave, tabela(centro.getValue(), "centros_custo." + centro.getKey()));
        }
        BigDecimal nota = naoNegativo(raiz, "nota_fiscal_obrigatoria_acima_de", "");
        BigDecimal acrescimo = naoNegativo(raiz, "acrescimo_em_viagem_percentual", "");
        return new PoliticaReembolso(texto(raiz, "versao"), texto(raiz, "vigencia"), padrao, centros, nota, acrescimo);
    }

    private static Map<String, PoliticaReembolso.Regra> tabela(JsonNode no, String onde) {
        Map<String, PoliticaReembolso.Regra> tabela = new HashMap<>();
        Iterator<Map.Entry<String, JsonNode>> categorias = no.fields();
        while (categorias.hasNext()) {
            Map.Entry<String, JsonNode> categoria = categorias.next();
            String local = onde + "." + categoria.getKey();
            String chave = Normalizacao.normalizarCategoria(categoria.getKey());
            if (!categoria.getValue().isObject()) {
                throw erro(local + " precisa ser um objeto");
            }
            if (tabela.containsKey(chave)) {
                throw erro("categoria repetida (ignorando maiúsculas e espaços): " + local);
            }
            BigDecimal limite = naoNegativo(categoria.getValue(), "limite", local + ".");
            tabela.put(chave, new PoliticaReembolso.Regra(limite, periodicidade(categoria.getValue(), local)));
        }
        return tabela;
    }

    private static PoliticaReembolso.Periodicidade periodicidade(JsonNode no, String local) {
        JsonNode valor = no.get("periodicidade");
        if (valor != null && valor.isTextual()) {
            switch (valor.asText()) {
                case "dia":
                    return PoliticaReembolso.Periodicidade.DIA;
                case "diaria":
                    return PoliticaReembolso.Periodicidade.DIARIA;
                default:
                    break;
            }
        }
        throw erro(local + ".periodicidade precisa ser \"dia\" ou \"diaria\"");
    }

    private static BigDecimal naoNegativo(JsonNode no, String campo, String prefixo) {
        JsonNode valor = no.get(campo);
        if (valor == null || !valor.isNumber()) {
            throw erro(prefixo + campo + " ausente ou não numérico");
        }
        BigDecimal numero = valor.decimalValue();
        if (numero.signum() < 0) {
            throw erro(prefixo + campo + " não pode ser negativo");
        }
        return numero;
    }

    private static JsonNode objeto(JsonNode raiz, String campo) {
        JsonNode valor = raiz.get(campo);
        if (valor == null || !valor.isObject()) {
            throw erro(campo + " ausente ou não é um objeto");
        }
        return valor;
    }

    private static String texto(JsonNode raiz, String campo) {
        JsonNode valor = raiz.get(campo);
        return valor != null && valor.isTextual() ? valor.asText() : null;
    }

    private static ErroEstrutural erro(String mensagem) {
        return new ErroEstrutural("Política inválida: " + mensagem);
    }
}
