package reembolso;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Valida a árvore do arquivo de câmbio e a transforma em {@link Cambio} (spec 2.0, seção 4 e RN-015).
 * Não faz I/O: quem lê o arquivo é {@link Main}. Todo problema é {@link ErroEstrutural}.
 *
 * <p>São erros: arquivo malformado; {@code taxas} ausente ou que não seja objeto; chave de {@code taxas}
 * que não é uma data de calendário existente; código de moeda sem três letras; código de moeda repetido
 * na mesma data, ignorando maiúsculas e espaços (AMB-031); taxa não numérica ou
 * menor ou igual a 0; {@code moeda_base} presente e diferente de {@code BRL}. O resto é informativo.
 */
public final class LeitorCambio {

    private static final Pattern FORMATO_DATA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    private static final Pattern FORMATO_MOEDA = Pattern.compile("[A-Za-z]{3}");

    private LeitorCambio() {
    }

    /** Lê o câmbio a partir do texto do arquivo. */
    public static Cambio ler(String json) {
        return de(LeitorJson.ler(json));
    }

    public static Cambio de(JsonNode raiz) {
        if (!raiz.isObject()) {
            throw erro("o arquivo precisa ser um objeto JSON");
        }
        JsonNode moedaBase = raiz.get("moeda_base");
        if (moedaBase != null && !moedaBase.isNull()
                && !(moedaBase.isTextual() && moedaBase.asText().strip().equalsIgnoreCase(Cambio.BRL))) {
            throw erro("moeda_base precisa ser BRL");
        }
        JsonNode nosTaxas = raiz.get("taxas");
        if (nosTaxas == null || !nosTaxas.isObject()) {
            throw erro("taxas ausente ou não é um objeto");
        }

        TreeMap<LocalDate, Map<String, BigDecimal>> taxas = new TreeMap<>();
        Iterator<Map.Entry<String, JsonNode>> datas = nosTaxas.fields();
        while (datas.hasNext()) {
            Map.Entry<String, JsonNode> entrada = datas.next();
            LocalDate data = data(entrada.getKey());
            if (!entrada.getValue().isObject()) {
                throw erro("taxas." + entrada.getKey() + " precisa ser um objeto");
            }
            taxas.put(data, cotacao(entrada.getKey(), entrada.getValue()));
        }
        return new Cambio(taxas);
    }

    private static LocalDate data(String chave) {
        if (FORMATO_DATA.matcher(chave).matches()) {
            try {
                return LocalDate.parse(chave);
            } catch (DateTimeParseException e) {
                // cai no erro abaixo: o formato é de data, mas o dia não existe
            }
        }
        throw erro("taxas." + chave + " não é uma data existente no formato AAAA-MM-DD");
    }

    private static Map<String, BigDecimal> cotacao(String data, JsonNode no) {
        Map<String, BigDecimal> porMoeda = new HashMap<>();
        Iterator<Map.Entry<String, JsonNode>> moedas = no.fields();
        while (moedas.hasNext()) {
            Map.Entry<String, JsonNode> moeda = moedas.next();
            String local = "taxas." + data + "." + moeda.getKey();
            String codigo = moeda.getKey().strip();
            if (!FORMATO_MOEDA.matcher(codigo).matches()) {
                throw erro(local + ": o código da moeda precisa ter três letras");
            }
            JsonNode valor = moeda.getValue();
            if (!valor.isNumber() || valor.decimalValue().signum() <= 0) {
                throw erro(local + ": a taxa precisa ser um número maior que 0");
            }
            String chave = codigo.toUpperCase(Locale.ROOT);
            if (porMoeda.containsKey(chave)) {
                throw erro("taxas." + data + ": código de moeda repetido (ignorando maiúsculas e espaços): " + chave);
            }
            porMoeda.put(chave, valor.decimalValue());
        }
        return porMoeda;
    }

    private static ErroEstrutural erro(String mensagem) {
        return new ErroEstrutural("Câmbio inválido: " + mensagem);
    }
}
