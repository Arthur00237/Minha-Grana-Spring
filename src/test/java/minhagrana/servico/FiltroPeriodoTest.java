package minhagrana.servico;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Receita;
import minhagrana.modelo.TipoLancamento;
import org.junit.Test;

public class FiltroPeriodoTest {

    private static final Receita RECEITA = new Receita(new BigDecimal("10"), LocalDate.of(2026, 12, 10), "R", "O");
    private static final Despesa DESPESA = new Despesa(new BigDecimal("5"), LocalDate.of(2026, 12, 20), "D", new Categoria(1, "Lazer"));

    @Test
    public void semFiltroAceitaTudo() {
        assertTrue(FiltroPeriodo.SEM_FILTRO.aceita(RECEITA));
        assertTrue(FiltroPeriodo.SEM_FILTRO.aceita(DESPESA));
    }

    @Test
    public void filtraPorTipo() {
        FiltroPeriodo f = new FiltroPeriodo(TipoLancamento.DESPESA, null, null);
        assertFalse(f.aceita(RECEITA));
        assertTrue(f.aceita(DESPESA));
    }

    @Test
    public void periodoEInclusivoNasDuasPontas() {
        FiltroPeriodo f = new FiltroPeriodo(null, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 20));
        assertTrue(f.aceita(RECEITA));
        assertTrue(f.aceita(DESPESA));
    }

    @Test
    public void foraDoPeriodoNaoPassa() {
        assertFalse(new FiltroPeriodo(null, LocalDate.of(2026, 12, 11), null).aceita(RECEITA));
        assertFalse(new FiltroPeriodo(null, null, LocalDate.of(2026, 12, 19)).aceita(DESPESA));
    }

    @Test(expected = ValidacaoException.class)
    public void dataFinalAnteriorADataInicialEInvalida() {
        new FiltroPeriodo(null, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1));
    }
}
