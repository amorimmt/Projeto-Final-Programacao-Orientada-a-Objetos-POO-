package servico;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilitário para formatação de valores monetários e datas no padrão brasileiro.
 */
public final class Formatador {

    private static final Locale LOCALE_PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formatador() {
    }

    public static String moeda(double valor) {
        return String.format(LOCALE_PT_BR, "R$ %.2f", valor);
    }

    public static String data(LocalDate d) {
        if (d == null) {
            return "";
        }
        return d.format(FORMATO_DATA);
    }
}
