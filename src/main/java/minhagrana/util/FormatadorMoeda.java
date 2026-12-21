package minhagrana.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Formata valores em reais (R$ 1.234,56), independente do idioma do sistema. */
public final class FormatadorMoeda {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private FormatadorMoeda() {
    }

    public static String formatar(BigDecimal valor) {
        // NumberFormat não é thread-safe: cria uma instância por chamada.
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }
}
