package minhagrana.util;

import static minhagrana.AssercaoNumerica.assertValor;

import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/** Conversão de texto digitado em valor monetário (vários formatos aceitos). */
@RunWith(Parameterized.class)
public class ConversorEntradaValorTest {

    @Parameters(name = "\"{0}\" vira {1}")
    public static Collection<Object[]> casos() {
        return Arrays.asList(new Object[][]{
            {"35", "35.00"},
            {"35.5", "35.50"},
            {"35,5", "35.50"},
            {"35,50", "35.50"},
            {"1.234,56", "1234.56"},
            {"1234.56", "1234.56"},
            {"R$ 10,00", "10.00"},
            {"  7,99  ", "7.99"},
            {"0,005", "0.01"}, // arredonda para duas casas (HALF_UP)
        });
    }

    private final String entrada;
    private final String esperado;

    public ConversorEntradaValorTest(String entrada, String esperado) {
        this.entrada = entrada;
        this.esperado = esperado;
    }

    @Test
    public void converteValorValido() {
        assertValor(esperado, ConversorEntrada.paraValor(entrada));
    }
}
