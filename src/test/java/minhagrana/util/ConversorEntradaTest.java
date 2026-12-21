package minhagrana.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import org.junit.Test;

/** Conversão de texto digitado em valor e em data (casos de erro e datas). */
public class ConversorEntradaTest {

    @Test
    public void valorVazioERecusado() {
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraValor(""));
    }

    @Test
    public void valorNuloERecusado() {
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraValor(null));
    }

    @Test
    public void valorComLetrasERecusado() {
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraValor("abc"));
    }

    @Test
    public void dataValidaELida() {
        assertEquals(LocalDate.of(2026, 11, 16), ConversorEntrada.paraData("16/11/2026"));
    }

    @Test
    public void anoBissextoAceita29DeFevereiro() {
        assertEquals(LocalDate.of(2028, 2, 29), ConversorEntrada.paraData("29/02/2028"));
    }

    @Test
    public void dataInexistenteERecusada() {
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraData("31/02/2026"));
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraData("29/02/2027"));
    }

    @Test
    public void dataEmFormatoErradoERecusada() {
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraData("2026-11-16"));
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraData("16/11/26"));
    }

    @Test
    public void dataVaziaERecusada() {
        assertThrows(ValidacaoException.class, () -> ConversorEntrada.paraData("  "));
    }
}
