package minhagrana.servico;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.repositorio.memoria.CategoriaRepositorioMemoria;
import minhagrana.repositorio.memoria.DespesaRepositorioMemoria;
import org.junit.Before;
import org.junit.Test;

/** Regras de negócio das categorias, sem banco de dados. */
public class CategoriaServicoTest {

    private CategoriaRepositorioMemoria categoriaRepo;
    private DespesaRepositorioMemoria despesaRepo;
    private CategoriaServico servico;
    private DespesaServico despesaServico;

    @Before
    public void preparar() {
        categoriaRepo = new CategoriaRepositorioMemoria();
        despesaRepo = new DespesaRepositorioMemoria();
        servico = new CategoriaServico(categoriaRepo, despesaRepo);
        despesaServico = new DespesaServico(despesaRepo, categoriaRepo);
    }

    @Test
    public void cadastrarGeraIdEAdicionaNaLista() {
        Categoria c = servico.cadastrar("Lazer");
        assertTrue(c.getId() > 0);
        assertEquals(1, servico.listar().size());
    }

    @Test
    public void nomeDuplicadoIgnorandoMaiusculasERecusado() {
        servico.cadastrar("Lazer");
        ValidacaoException e = assertThrows(ValidacaoException.class, () -> servico.cadastrar("LAZER"));
        assertTrue(e.getMessage().contains("Já existe"));
        assertEquals(1, servico.listar().size());
    }

    @Test
    public void nomeVazioERecusado() {
        assertThrows(ValidacaoException.class, () -> servico.cadastrar("  "));
    }

    @Test
    public void excluirCategoriaSemUsoFunciona() {
        Categoria c = servico.cadastrar("Lazer");
        servico.excluir(c.getId());
        assertTrue(servico.listar().isEmpty());
    }

    @Test
    public void excluirCategoriaEmUsoERecusado() {
        Categoria c = servico.cadastrar("Alimentacao");
        despesaServico.cadastrar("Almoco", new BigDecimal("35.00"), LocalDate.now(), c.getId());

        ValidacaoException e = assertThrows(ValidacaoException.class, () -> servico.excluir(c.getId()));
        assertTrue(e.getMessage().contains("despesas"));
        assertEquals(1, servico.listar().size());
    }

    @Test
    public void excluirCategoriaInexistenteERecusado() {
        assertThrows(ValidacaoException.class, () -> servico.excluir(999));
    }
}
