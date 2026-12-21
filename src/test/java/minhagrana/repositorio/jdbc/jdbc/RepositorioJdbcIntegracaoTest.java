package minhagrana.repositorio.jdbc;

import static minhagrana.AssercaoNumerica.assertValor;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import minhagrana.app.Aplicacao;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Receita;
import minhagrana.servico.FiltroPeriodo;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/**
 * Teste de integração com o banco MySQL/MariaDB real (tabelas do banco/schema.sql).
 * Se o banco não estiver acessível o teste é ignorado (Assume), para que o
 * "mvn test" funcione em qualquer máquina. Atenção: APAGA os dados do banco configurado.
 * Use um banco de teste: -Dminhagrana.db.url=jdbc:mysql://localhost:3306/minhagrana_teste
 */
public class RepositorioJdbcIntegracaoTest {

    private Aplicacao app;

    @Before
    public void prepararBanco() throws Exception {
        ConfiguracaoBanco cfg = new ConfiguracaoBanco(
                System.getProperty("minhagrana.db.url", "jdbc:mysql://localhost:3306/minhagrana_teste"),
                System.getProperty("minhagrana.db.usuario", "root"),
                System.getProperty("minhagrana.db.senha", ""));
        FabricaConexao fabrica = new FabricaConexaoDriverManager(cfg);
        try (Connection c = fabrica.abrir(); Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM despesas");
            st.executeUpdate("DELETE FROM receitas");
            st.executeUpdate("DELETE FROM categorias");
        } catch (Exception e) {
            Assume.assumeNoException("Banco de teste indisponível; teste de integração ignorado.", e);
        }
        app = Aplicacao.comBanco(cfg);
    }

    @Test
    public void gravaELeCategoriaComIdGerado() {
        Categoria c = app.categorias().cadastrar("Alimentação");
        assertTrue(c.getId() > 0);
        assertEquals("Alimentação", app.categorias().listar().get(0).getNome());
    }

    @Test
    public void guardaValorExatoDeDuasCasas() {
        app.receitas().cadastrar("Salário", new BigDecimal("1234.56"), LocalDate.of(2026, 12, 5), "Empresa");
        Receita r = app.receitas().listar().get(0);
        assertValor("1234.56", r.getValor());
        assertEquals(LocalDate.of(2026, 12, 5), r.getData());
    }

    @Test
    public void despesaGuardaCategoriaERecusaExcluirEmUso() {
        Categoria c = app.categorias().cadastrar("Lazer");
        app.despesas().cadastrar("Cinema", new BigDecimal("48.00"), LocalDate.of(2026, 12, 14), c.getId());
        Despesa d = app.despesas().listar().get(0);
        assertEquals("Lazer", d.getCategoria().getNome());
        try {
            app.categorias().excluir(c.getId());
            org.junit.Assert.fail("Deveria recusar a exclusão");
        } catch (ValidacaoException e) {
            assertTrue(e.getMessage().contains("há despesas"));
        }
    }

    @Test
    public void relatorioComFiltroUsandoBanco() {
        Categoria c = app.categorias().cadastrar("Moradia");
        app.receitas().cadastrar("Salário", new BigDecimal("1000.00"), LocalDate.of(2026, 12, 5), "Empresa");
        app.despesas().cadastrar("Aluguel", new BigDecimal("400.00"), LocalDate.of(2026, 11, 2), c.getId());
        app.despesas().cadastrar("Condomínio", new BigDecimal("100.00"), LocalDate.of(2026, 12, 2), c.getId());
        FiltroPeriodo dez = new FiltroPeriodo(null, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertValor("900.00", app.relatorios().resumo(dez).saldo());
        assertValor("500.00", app.relatorios().resumo().totalDespesas());
    }

    @Test
    public void duasCategoriasComMesmoNomeSaoBarradasPeloBanco() {
        app.categorias().cadastrar("Saúde");
        List<Categoria> antes = app.categorias().listar();
        try {
            app.categorias().cadastrar("saúde");
            org.junit.Assert.fail("Deveria recusar nome repetido");
        } catch (ValidacaoException e) {
            assertEquals(antes.size(), app.categorias().listar().size());
        }
    }
}
