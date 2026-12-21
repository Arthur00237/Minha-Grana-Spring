package minhagrana;

import java.math.BigDecimal;
import org.junit.Assert;

/** Auxiliar de testes: compara BigDecimal pelo valor, ignorando a escala (10 == 10.00). */
public final class AssercaoNumerica {

    private AssercaoNumerica() {
    }

    public static void assertValor(String esperado, BigDecimal obtido) {
        Assert.assertNotNull("valor nulo", obtido);
        Assert.assertEquals("esperado " + esperado + " mas foi " + obtido,
                0, new BigDecimal(esperado).compareTo(obtido));
    }
}
