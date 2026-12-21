package minhagrana.servico;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Receita;
import minhagrana.repositorio.memoria.CategoriaRepositorioMemoria;
import minhagrana.repositorio.memoria.DespesaRepositorioMemoria;
import minhagrana.repositorio.memoria.ReceitaRepositorioMemoria;
import org.junit.Before;
import org.junit.Test;

/** Cadastro de receitas e despesas pelos serviços (sem banco). */
public class LancamentoServicosTest {

    private static final LocalDate DATA = LocalDate.of(2026, 11, 16);

    private ReceitaServico receitaServico;
    private DespesaServico despesaServico;
    private Categoria categoria;

    @Before
    public void preparar() {
        CategoriaRepositorioMemoria categorias = new CategoriaRepositorioMemoria();
        receitaServico = new ReceitaServico(new ReceitaRepositorioMemoria());
        despesaServico = new DespesaServico(new DespesaRepositorioMemoria(), categorias);
        categoria = new Categoria("Alimentacao");
        categorias.inserir(categoria);
    }

    @Test
    public void cadastrarReceitaGeraIdEGuardaNaLista() {
        Receita r = receitaServico.cadastrar("Salario", new BigDecimal("2500.00"), DATA, "Empresa XYZ");
        assertTrue(r.getId() > 0);
        assertEquals(1, receitaServico.listar().size());
    }

    @Test
    public void receitaInvalidaNaoEGravada() {
        assertThrows(ValidacaoException.class,
                () -> receitaServico.cadastrar("Salario", new BigDecimal("-5"), DATA, "Empresa"));
        assertTrue(receitaServico.listar().isEmpty());
    }

    @Test
    public void cadastrarDespesaGuardaACategoria() {
        Despesa d = despesaServico.cadastrar("Almoco", new BigDecimal("35.00"), DATA, categoria.getId());
        assertTrue(d.getId() > 0);
        assertEquals("Alimentacao", d.getDetalhe());
    }

    @Test
    public void despesaComCategoriaInexistenteERecusada() {
        ValidacaoException e = assertThrows(ValidacaoException.class,
                () -> despesaServico.cadastrar("Almoco", new BigDecimal("35.00"), DATA, 999));
        assertEquals("Categoria não encontrada.", e.getMessage());
        assertTrue(despesaServico.listar().isEmpty());
    }

    @Test
    public void despesaInvalidaNaoEGravada() {
        assertThrows(ValidacaoException.class,
                () -> despesaServico.cadastrar("", new BigDecimal("35.00"), DATA, categoria.getId()));
        assertTrue(despesaServico.listar().isEmpty());
    }
}
