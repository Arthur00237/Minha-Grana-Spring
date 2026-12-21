package minhagrana.util;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import org.junit.Test;

public class FormatadorMoedaTest {

    /** O NumberFormat usa espaço não separável após "R$"; normaliza para comparar. */
    private static String formatar(String valor) {
        return FormatadorMoeda.formatar(new BigDecimal(valor)).replace(' ', ' ');
    }

    @Test
    public void formataComMilharEVirgula() {
        assertEquals("R$ 1.234,56", formatar("1234.56"));
    }

    @Test
    public void completaDuasCasasDecimais() {
        assertEquals("R$ 35,00", formatar("35"));
        assertEquals("R$ 35,50", formatar("35.5"));
    }

    @Test
    public void formataZero() {
        assertEquals("R$ 0,00", formatar("0"));
    }

    @Test
    public void formataValorNegativo() {
        String texto = formatar("-10.5");
        assertEquals(true, texto.contains("10,50") && texto.contains("-"));
    }
}
