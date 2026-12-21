package minhagrana.servico;

import static minhagrana.AssercaoNumerica.assertValor;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Lancamento;
import minhagrana.modelo.Receita;
import minhagrana.repositorio.memoria.CategoriaRepositorioMemoria;
import minhagrana.repositorio.memoria.DespesaRepositorioMemoria;
import minhagrana.repositorio.memoria.ReceitaRepositorioMemoria;
import org.junit.Before;
import org.junit.Test;

/**
 * Testes de RelatorioServico. Usam os repositórios em memória no lugar do
 * banco de dados (por isso rodam em milissegundos e sem MySQL).
 */
public class RelatorioServicoTest {

    private ReceitaRepositorioMemoria receitas;
    private DespesaRepositorioMemoria despesas;
    private RelatorioServico relatorio;
    private Categoria alimentacao;
    private Categoria transporte;

    @Before
    public void preparar() {
        receitas = new ReceitaRepositorioMemoria();
        despesas = new DespesaRepositorioMemoria();
        relatorio = new RelatorioServico(receitas, despesas);
        alimentacao = new Categoria(1, "Alimentacao");
        transporte = new Categoria(2, "Transporte");
    }

    private static BigDecimal v(String s) {
        return new BigDecimal(s);
    }

    private static LocalDate dia(int d) {
        return LocalDate.of(2026, 11, d);
    }

    private void receita(String valor, int dia) {
        receitas.inserir(new Receita(v(valor), dia(dia), "Receita", "Origem"));
    }

    private void despesa(String valor, int dia, Categoria cat) {
        despesas.inserir(new Despesa(v(valor), dia(dia), "Despesa", cat));
    }

    // ----- resumo -----

    @Test
    public void resumoSemLancamentosEhZero() {
        ResumoFinanceiro r = relatorio.resumo();
        assertValor("0", r.totalReceitas());
        assertValor("0", r.totalDespesas());
        assertValor("0", r.saldo());
    }

    @Test
    public void resumoSomaReceitasEDespesasSeparadamente() {
        receita("2500.00", 1);
        receita("100.50", 2);
        despesa("35.00", 3, alimentacao);
        despesa("15.25", 4, transporte);

        ResumoFinanceiro r = relatorio.resumo();
        assertValor("2600.50", r.totalReceitas());
        assertValor("50.25", r.totalDespesas());
        assertValor("2550.25", r.saldo());
    }

    @Test
    public void somarValoresNaoPerdeCentavos() {
        List<Receita> lista = Arrays.asList(
                new Receita(v("0.10"), dia(1), "a", "x"),
                new Receita(v("0.20"), dia(1), "b", "x"));
        // Com double, 0.1 + 0.2 daria 0.30000000000000004; com BigDecimal é exato.
        assertEquals(0, v("0.30").compareTo(RelatorioServico.somarValores(lista)));
    }

    @Test
    public void somarValoresDeListaVaziaEZero() {
        assertValor("0", RelatorioServico.somarValores(new ArrayList<Receita>()));
    }

    // ----- listagem e ordenação -----

    @Test
    public void lancamentosVemDoMaisRecenteParaOMaisAntigo() {
        receita("10.00", 5);
        despesa("20.00", 9, alimentacao);
        receita("30.00", 1);

        List<Lancamento> todos = relatorio.listarLancamentos();
        assertEquals(3, todos.size());
        assertEquals(dia(9), todos.get(0).getData());
        assertEquals(dia(5), todos.get(1).getData());
        assertEquals(dia(1), todos.get(2).getData());
    }

    @Test
    public void ultimosLancamentosRespeitaOLimite() {
        for (int i = 1; i <= 8; i++) {
            receita("10.00", i);
        }
        List<Lancamento> ultimos = relatorio.ultimosLancamentos(5);
        assertEquals(5, ultimos.size());
        assertEquals(dia(8), ultimos.get(0).getData());
        assertEquals(dia(4), ultimos.get(4).getData());
    }

    @Test
    public void ultimosLancamentosComPoucosRegistrosDevolveTodos() {
        receita("10.00", 1);
        assertEquals(1, relatorio.ultimosLancamentos(5).size());
    }

    @Test
    public void ultimosLancamentosSemRegistrosDevolveListaVazia() {
        assertTrue(relatorio.ultimosLancamentos(5).isEmpty());
    }

    // ----- totais por categoria -----

    @Test
    public void agrupaDespesasPorCategoriaSomandoOsValores() {
        List<Despesa> lista = Arrays.asList(
                new Despesa(v("35.00"), dia(1), "Almoco", alimentacao),
                new Despesa(v("20.00"), dia(2), "Onibus", transporte),
                new Despesa(v("15.50"), dia(3), "Lanche", alimentacao));

        Map<String, BigDecimal> totais = RelatorioServico.agruparPorCategoria(lista);
        assertEquals(2, totais.size());
        assertValor("50.50", totais.get("Alimentacao"));
        assertValor("20.00", totais.get("Transporte"));
    }

    @Test
    public void totaisPorCategoriaVemDoMaiorParaOMenor() {
        List<Despesa> lista = Arrays.asList(
                new Despesa(v("20.00"), dia(1), "a", transporte),
                new Despesa(v("90.00"), dia(2), "b", alimentacao));

        List<String> ordem = new ArrayList<>(RelatorioServico.agruparPorCategoria(lista).keySet());
        assertEquals(Arrays.asList("Alimentacao", "Transporte"), ordem);
    }

    @Test
    public void empateNosTotaisDesempataPeloNomeEmOrdemAlfabetica() {
        List<Despesa> lista = Arrays.asList(
                new Despesa(v("10.00"), dia(1), "a", transporte),
                new Despesa(v("10.00"), dia(2), "b", alimentacao));

        List<String> ordem = new ArrayList<>(RelatorioServico.agruparPorCategoria(lista).keySet());
        assertEquals(Arrays.asList("Alimentacao", "Transporte"), ordem);
    }

    @Test
    public void semDespesasOAgrupamentoEVazio() {
        assertTrue(RelatorioServico.agruparPorCategoria(new ArrayList<Despesa>()).isEmpty());
    }

    @Test
    public void totalDespesasPorCategoriaUsaOsDadosDoRepositorio() {
        despesa("35.00", 1, alimentacao);
        despesa("15.00", 2, alimentacao);
        despesa("20.00", 3, transporte);

        Map<String, BigDecimal> totais = relatorio.totalDespesasPorCategoria();
        assertValor("50.00", totais.get("Alimentacao"));
        assertValor("20.00", totais.get("Transporte"));
    }
}
