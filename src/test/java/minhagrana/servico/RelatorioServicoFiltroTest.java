package minhagrana.servico;

import static minhagrana.AssercaoNumerica.assertValor;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Lancamento;
import minhagrana.modelo.Receita;
import minhagrana.modelo.TipoLancamento;
import minhagrana.repositorio.memoria.CategoriaRepositorioMemoria;
import minhagrana.repositorio.memoria.DespesaRepositorioMemoria;
import minhagrana.repositorio.memoria.ReceitaRepositorioMemoria;
import org.junit.Before;
import org.junit.Test;

/** Consultas com filtro usadas pela API web (etapa 9). */
public class RelatorioServicoFiltroTest {

    private RelatorioServico relatorio;

    @Before
    public void preparar() {
        ReceitaRepositorioMemoria receitas = new ReceitaRepositorioMemoria();
        DespesaRepositorioMemoria despesas = new DespesaRepositorioMemoria();
        CategoriaRepositorioMemoria categorias = new CategoriaRepositorioMemoria();
        Categoria alimentacao = new Categoria("Alimentação");
        Categoria lazer = new Categoria("Lazer");
        categorias.inserir(alimentacao);
        categorias.inserir(lazer);
        receitas.inserir(new Receita(new BigDecimal("1000.00"), LocalDate.of(2026, 11, 5), "Salário", "Empresa"));
        receitas.inserir(new Receita(new BigDecimal("500.00"), LocalDate.of(2026, 12, 5), "Freela", "Cliente"));
        despesas.inserir(new Despesa(new BigDecimal("200.00"), LocalDate.of(2026, 11, 6), "Mercado", alimentacao));
        despesas.inserir(new Despesa(new BigDecimal("50.00"), LocalDate.of(2026, 12, 6), "Cinema", lazer));
        despesas.inserir(new Despesa(new BigDecimal("100.00"), LocalDate.of(2026, 12, 7), "Jantar", alimentacao));
        relatorio = new RelatorioServico(receitas, despesas);
    }

    @Test
    public void semFiltroTrazTodosDoMaisRecenteAoMaisAntigo() {
        List<Lancamento> lista = relatorio.listarLancamentos(FiltroPeriodo.SEM_FILTRO);
        assertEquals(5, lista.size());
        assertEquals("Jantar", lista.get(0).getDescricao());
        assertEquals("Salário", lista.get(4).getDescricao());
    }

    @Test
    public void filtraDezembro() {
        FiltroPeriodo dez = new FiltroPeriodo(null, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertEquals(3, relatorio.listarLancamentos(dez).size());
        ResumoFinanceiro r = relatorio.resumo(dez);
        assertValor("500.00", r.totalReceitas());
        assertValor("150.00", r.totalDespesas());
        assertValor("350.00", r.saldo());
    }

    @Test
    public void filtroSoDespesasZeraReceitas() {
        ResumoFinanceiro r = relatorio.resumo(new FiltroPeriodo(TipoLancamento.DESPESA, null, null));
        assertValor("0", r.totalReceitas());
        assertValor("350.00", r.totalDespesas());
    }

    @Test
    public void filtroSemResultadoDaResumoZerado() {
        FiltroPeriodo vazio = new FiltroPeriodo(null, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31));
        assertTrue(relatorio.listarLancamentos(vazio).isEmpty());
        assertValor("0", relatorio.resumo(vazio).saldo());
        assertTrue(relatorio.totaisPorCategoria(vazio).isEmpty());
    }

    @Test
    public void totaisPorCategoriaOrdenadosDoMaiorParaMenor() {
        List<TotalCategoria> totais = relatorio.totaisPorCategoria(FiltroPeriodo.SEM_FILTRO);
        assertEquals(2, totais.size());
        assertEquals("Alimentação", totais.get(0).categoria().getNome());
        assertValor("300.00", totais.get(0).total());
        assertEquals(2, totais.get(0).quantidade());
        assertEquals("Lazer", totais.get(1).categoria().getNome());
        assertValor("50.00", totais.get(1).total());
    }

    @Test
    public void totaisPorCategoriaRespeitamOPeriodo() {
        FiltroPeriodo nov = new FiltroPeriodo(null, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        List<TotalCategoria> totais = relatorio.totaisPorCategoria(nov);
        assertEquals(1, totais.size());
        assertValor("200.00", totais.get(0).total());
    }
}
