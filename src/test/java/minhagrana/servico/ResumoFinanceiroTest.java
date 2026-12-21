package minhagrana.servico;

import static minhagrana.AssercaoNumerica.assertValor;
import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;
import org.junit.Test;

/** Testes dos cálculos de saldo e de percentual gasto (cálculos simples, sem banco). */
public class ResumoFinanceiroTest {

    private static ResumoFinanceiro resumo(String receitas, String despesas) {
        return new ResumoFinanceiro(new BigDecimal(receitas), new BigDecimal(despesas));
    }

    @Test
    public void saldoEReceitasMenosDespesas() {
        assertValor("2465.00", resumo("2500.00", "35.00").saldo());
    }

    @Test
    public void saldoPodeSerNegativo() {
        assertValor("-150.00", resumo("100.00", "250.00").saldo());
    }

    @Test
    public void saldoZeradoQuandoNaoHaLancamentos() {
        assertValor("0", resumo("0", "0").saldo());
    }

    @Test
    public void percentualGastoDeUmQuarto() {
        assertValor("25.0", resumo("2500.00", "625.00").percentualGasto());
    }

    @Test
    public void percentualGastoArredondaParaUmaCasa() {
        assertValor("33.3", resumo("300.00", "100.00").percentualGasto());
        assertValor("66.7", resumo("300.00", "200.00").percentualGasto());
    }

    @Test
    public void percentualGastoSemDespesasEZero() {
        assertValor("0.0", resumo("1000.00", "0").percentualGasto());
    }

    @Test
    public void percentualGastoSemReceitasEZeroEvitandoDivisaoPorZero() {
        assertValor("0.0", resumo("0", "50.00").percentualGasto());
    }

    @Test
    public void percentualGastoPassaDeCemQuandoHaDeficit() {
        assertValor("250.0", resumo("100.00", "250.00").percentualGasto());
    }

    @Test
    public void totaisNulosSaoRecusados() {
        assertThrows(NullPointerException.class, () -> new ResumoFinanceiro(null, BigDecimal.ZERO));
        assertThrows(NullPointerException.class, () -> new ResumoFinanceiro(BigDecimal.ZERO, null));
    }
}
