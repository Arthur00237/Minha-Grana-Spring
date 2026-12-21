package minhagrana.modelo;

import static minhagrana.AssercaoNumerica.assertValor;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import org.junit.Before;
import org.junit.Test;

/** Testes de Receita, Despesa e das regras de integridade de Lancamento. */
public class LancamentoTest {

    private static final LocalDate DATA = LocalDate.of(2026, 11, 16);
    private Categoria alimentacao;

    @Before
    public void preparar() {
        alimentacao = new Categoria(1, "Alimentacao");
    }

    @Test
    public void receitaTemTipoReceitaEValorPositivo() {
        Receita r = new Receita(new BigDecimal("2500.00"), DATA, "Salario", "Empresa XYZ");
        assertEquals(TipoLancamento.RECEITA, r.getTipo());
        assertValor("2500.00", r.getValorComSinal());
    }

    @Test
    public void despesaTemTipoDespesaEValorNegativo() {
        Despesa d = new Despesa(new BigDecimal("35.00"), DATA, "Almoco", alimentacao);
        assertEquals(TipoLancamento.DESPESA, d.getTipo());
        assertValor("-35.00", d.getValorComSinal());
    }

    @Test
    public void detalheDaReceitaEOrigemEDaDespesaECategoria() {
        assertEquals("Empresa XYZ",
                new Receita(BigDecimal.TEN, DATA, "Salario", "Empresa XYZ").getDetalhe());
        assertEquals("Alimentacao",
                new Despesa(BigDecimal.TEN, DATA, "Almoco", alimentacao).getDetalhe());
    }

    @Test
    public void descricaoEOrigemSaoGravadasSemEspacosNasPontas() {
        Receita r = new Receita(BigDecimal.TEN, DATA, "  Salario  ", "  Empresa  ");
        assertEquals("Salario", r.getDescricao());
        assertEquals("Empresa", r.getOrigem());
    }

    @Test
    public void valorZeroERecusado() {
        assertThrows(ValidacaoException.class,
                () -> new Receita(BigDecimal.ZERO, DATA, "X", "Y"));
    }

    @Test
    public void valorNegativoERecusado() {
        assertThrows(ValidacaoException.class,
                () -> new Despesa(new BigDecimal("-0.01"), DATA, "X", alimentacao));
    }

    @Test
    public void valorNuloERecusado() {
        assertThrows(ValidacaoException.class, () -> new Receita(null, DATA, "X", "Y"));
    }

    @Test
    public void descricaoVaziaERecusada() {
        assertThrows(ValidacaoException.class,
                () -> new Receita(BigDecimal.TEN, DATA, "   ", "Y"));
    }

    @Test
    public void dataNulaERecusada() {
        assertThrows(ValidacaoException.class,
                () -> new Receita(BigDecimal.TEN, null, "X", "Y"));
    }

    @Test
    public void receitaSemOrigemERecusada() {
        assertThrows(ValidacaoException.class,
                () -> new Receita(BigDecimal.TEN, DATA, "X", ""));
    }

    @Test
    public void despesaSemCategoriaERecusada() {
        assertThrows(ValidacaoException.class,
                () -> new Despesa(BigDecimal.TEN, DATA, "X", null));
    }

    @Test
    public void mensagemDeErroEClaraParaOUsuario() {
        ValidacaoException e = assertThrows(ValidacaoException.class,
                () -> new Receita(BigDecimal.ZERO, DATA, "X", "Y"));
        assertEquals("O valor deve ser maior que zero.", e.getMessage());
    }
}
