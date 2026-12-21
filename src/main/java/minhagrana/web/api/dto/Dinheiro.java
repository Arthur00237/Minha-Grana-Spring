package minhagrana.web.api.dto;

import java.math.BigDecimal;
import minhagrana.excecao.ValidacaoException;

/** Conversão entre BigDecimal (núcleo Java) e centavos inteiros (JSON do front-end). */
public final class Dinheiro {

    private Dinheiro() {
    }

    public static long paraCentavos(BigDecimal valor) {
        return valor.movePointRight(2).longValueExact();
    }

    public static BigDecimal deCentavos(Long centavos) {
        if (centavos == null) {
            throw new ValidacaoException("O valor é obrigatório.");
        }
        return BigDecimal.valueOf(centavos, 2);
    }
}
