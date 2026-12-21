package minhagrana.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import minhagrana.excecao.ValidacaoException;

/**
 * Converte textos digitados pelo usuário (formulário desktop ou web) em
 * valores tipados. Antes, esse código ficava dentro dos botões "Salvar"
 * e quebrava com exceção não tratada em caso de entrada inválida.
 */
public final class ConversorEntrada {

    private static final DateTimeFormatter DATA_BR =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private ConversorEntrada() {
    }

    /** Aceita "35", "35.50", "35,50" e "1.234,56". */
    public static BigDecimal paraValor(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("O valor é obrigatório.");
        }
        String limpo = texto.trim().replace("R$", "").trim();
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(limpo).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Valor inválido: \"" + texto + "\".");
        }
    }

    /** Aceita datas no formato dd/MM/aaaa. */
    public static LocalDate paraData(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("A data é obrigatória.");
        }
        try {
            return LocalDate.parse(texto.trim(), DATA_BR);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data inválida: \"" + texto + "\". Use o formato dd/MM/aaaa.");
        }
    }
}
