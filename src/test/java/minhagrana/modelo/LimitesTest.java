package minhagrana.modelo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import org.junit.Test;

/** Limites que espelham as colunas do banco (regressão dos BUG-02 e BUG-05). */
public class LimitesTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    private static String letras(int n) {
        return "x".repeat(n);
    }

    private static void recusa(Runnable acao, String trecho) {
        try {
            acao.run();
            fail("Era esperada ValidacaoException com: " + trecho);
        } catch (ValidacaoException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(trecho));
        }
    }

    @Test
    public void descricaoComExatamente100CaracteresEAceita() {
        assertEquals(100, new Receita(BigDecimal.TEN, HOJE, letras(100), "O").getDescricao().length());
    }

    @Test
    public void descricaoComMaisDe100CaracteresERecusada() {
        recusa(() -> new Receita(BigDecimal.TEN, HOJE, letras(101), "O"), "no máximo 100");
    }

    @Test
    public void espacosNasPontasNaoContamNoLimite() {
        assertEquals(100, new Receita(BigDecimal.TEN, HOJE, "  " + letras(100) + "  ", "O").getDescricao().length());
    }

    @Test
    public void origemComExatamente50CaracteresEAceitaEComMaisERecusada() {
        assertEquals(50, new Receita(BigDecimal.TEN, HOJE, "D", letras(50)).getOrigem().length());
        recusa(() -> new Receita(BigDecimal.TEN, HOJE, "D", letras(51)), "no máximo 50");
    }

    @Test
    public void nomeDeCategoriaAte50CaracteresEAceito() {
        assertEquals(50, new Categoria(letras(50)).getNome().length());
        recusa(() -> new Categoria(letras(51)), "no máximo 50");
    }

    @Test
    public void valorMaximoDoBancoEAceitoEUmCentavoAMaisERecusado() {
        new Receita(new BigDecimal("9999999999.99"), HOJE, "D", "O");
        recusa(() -> new Receita(new BigDecimal("10000000000.00"), HOJE, "D", "O"), "no máximo");
    }

    @Test
    public void dataAnteriorA1900ERecusada() {
        new Receita(BigDecimal.TEN, LocalDate.of(1900, 1, 1), "D", "O");
        recusa(() -> new Receita(BigDecimal.TEN, LocalDate.of(1899, 12, 31), "D", "O"), "1900");
        recusa(() -> new Receita(BigDecimal.TEN, LocalDate.of(1, 1, 1), "D", "O"), "1900");
    }
}
