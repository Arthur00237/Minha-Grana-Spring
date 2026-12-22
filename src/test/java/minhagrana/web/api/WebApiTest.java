package minhagrana.web.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;
import minhagrana.app.Aplicacao;
import minhagrana.excecao.RepositorioException;
import minhagrana.excecao.ValidacaoException;
import minhagrana.web.api.dto.CategoriaDto;
import minhagrana.web.api.dto.Dinheiro;
import minhagrana.web.api.dto.ErroDto;
import minhagrana.web.api.dto.LancamentoDto;
import minhagrana.web.api.dto.NovaCategoriaDto;
import minhagrana.web.api.dto.NovaDespesaDto;
import minhagrana.web.api.dto.NovaReceitaDto;
import minhagrana.web.api.dto.ResumoDto;
import minhagrana.web.api.dto.TotalCategoriaDto;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Testes da camada web sem subir o servidor: os controllers são objetos Java comuns
 * ligados ao núcleo com repositórios em memória.
 */
public class WebApiTest {

    private CategoriaController categorias;
    private ReceitaController receitas;
    private DespesaController despesas;
    private RelatorioController relatorio;

    @Before
    public void preparar() {
        Aplicacao app = Aplicacao.emMemoria();
        categorias = new CategoriaController(app.categorias());
        receitas = new ReceitaController(app.receitas());
        despesas = new DespesaController(app.despesas());
        relatorio = new RelatorioController(app.relatorios());
    }

    private static void esperaErro(Runnable acao, String trechoMensagem) {
        try {
            acao.run();
            fail("Era esperada ValidacaoException: " + trechoMensagem);
        } catch (ValidacaoException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(trechoMensagem));
        }
    }

    // ----- dinheiro -----

    @Test
    public void converteCentavosParaBigDecimalESolta() {
        assertEquals("1234.56", Dinheiro.deCentavos(123456L).toPlainString());
        assertEquals(123456L, Dinheiro.paraCentavos(Dinheiro.deCentavos(123456L)));
        assertEquals(5L, Dinheiro.paraCentavos(new java.math.BigDecimal("0.05")));
    }

    @Test(expected = ValidacaoException.class)
    public void valorAusenteEInvalido() {
        Dinheiro.deCentavos(null);
    }

    // ----- parâmetros -----

    @Test
    public void tipoAceitaTodosEVazio() {
        assertEquals(null, Parametros.tipo(null));
        assertEquals(null, Parametros.tipo(""));
        assertEquals(null, Parametros.tipo("todos"));
        assertEquals("DESPESA", Parametros.tipo("despesa").name());
    }

    @Test
    public void tipoDesconhecidoEErro() {
        esperaErro(() -> Parametros.tipo("outro"), "Tipo inválido");
    }

    @Test
    public void dataInvalidaEErro() {
        esperaErro(() -> Parametros.data("31/12/2026", "inicial"), "inicial");
        esperaErro(() -> Parametros.data("2026-02-30", "final"), "final");
    }

    // ----- categorias -----

    @Test
    public void cadastraEListaCategoriasEmOrdemAlfabetica() {
        categorias.cadastrar(new NovaCategoriaDto("Transporte"));
        CategoriaDto c = categorias.cadastrar(new NovaCategoriaDto("alimentação"));
        assertTrue(c.id() > 0);
        assertTrue(c.cor() >= 1 && c.cor() <= 9);
        List<CategoriaDto> lista = categorias.listar();
        assertEquals("alimentação", lista.get(0).nome());
        assertEquals("Transporte", lista.get(1).nome());
    }

    @Test
    public void categoriaDuplicadaEmOutraCaixaEErro() {
        categorias.cadastrar(new NovaCategoriaDto("Lazer"));
        esperaErro(() -> categorias.cadastrar(new NovaCategoriaDto("LAZER")), "Já existe");
    }

    @Test
    public void categoriaSemNomeEErro() {
        esperaErro(() -> categorias.cadastrar(new NovaCategoriaDto("   ")), "obrigatório");
    }

    @Test
    public void naoExcluiCategoriaEmUsoMasExcluiLivre() {
        CategoriaDto usada = categorias.cadastrar(new NovaCategoriaDto("Usada"));
        CategoriaDto livre = categorias.cadastrar(new NovaCategoriaDto("Livre"));
        despesas.cadastrar(new NovaDespesaDto("Teste", 1000L, "2026-12-01", usada.id()));

        esperaErro(() -> categorias.excluir(usada.id()), "há despesas");
        categorias.excluir(livre.id());
        assertEquals(1, categorias.listar().size());
    }

    @Test
    public void excluirCategoriaInexistenteEErro() {
        esperaErro(() -> categorias.excluir(999), "não encontrada");
    }

    @Test
    public void totaisPorCategoriaIncluemQuantidadeEValor() {
        CategoriaDto a = categorias.cadastrar(new NovaCategoriaDto("A"));
        categorias.cadastrar(new NovaCategoriaDto("B"));
        despesas.cadastrar(new NovaDespesaDto("x", 1050L, "2026-12-01", a.id()));
        despesas.cadastrar(new NovaDespesaDto("y", 450L, "2026-12-02", a.id()));
        List<CategoriaDto> lista = categorias.listarComTotais();
        CategoriaDto ta = lista.stream().filter(c -> c.nome().equals("A")).findFirst().orElseThrow();
        assertEquals(2, ta.quantidade());
        assertEquals(1500L, ta.totalCent());
    }

    // ----- receitas -----

    @Test
    public void cadastraReceitaEDevolveEmCentavos() {
        LancamentoDto r = receitas.cadastrar(new NovaReceitaDto("Salário", 250000L, "2026-12-05", "Empresa"));
        assertEquals("receita", r.tipo());
        assertEquals(250000L, r.valorCent());
        assertEquals("2026-12-05", r.dataISO());
        assertEquals("Empresa", r.detalhe());
        assertEquals(0, r.categoriaId());
        assertEquals(1, receitas.listar().size());
    }

    @Test
    public void receitaInvalidaNaoEGravada() {
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("", 100L, "2026-12-05", "X")), "descrição");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 0L, "2026-12-05", "X")), "maior que zero");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", -5L, "2026-12-05", "X")), "maior que zero");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", null, "2026-12-05", "X")), "valor");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, "05/12/2026", "X")), "data");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, null, "X")), "data");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, "2026-12-05", " ")), "origem");
        assertTrue(receitas.listar().isEmpty());
    }

    // ----- despesas -----

    @Test
    public void cadastraDespesaComCategoria() {
        CategoriaDto c = categorias.cadastrar(new NovaCategoriaDto("Lazer"));
        LancamentoDto d = despesas.cadastrar(new NovaDespesaDto("Cinema", 4800L, "2026-12-14", c.id()));
        assertEquals("despesa", d.tipo());
        assertEquals("Lazer", d.detalhe());
        assertEquals(c.id(), d.categoriaId());
        assertEquals(c.cor(), d.cor());
    }

    @Test
    public void despesaExigeCategoriaExistente() {
        esperaErro(() -> despesas.cadastrar(new NovaDespesaDto("A", 100L, "2026-12-05", null)), "categoria");
        esperaErro(() -> despesas.cadastrar(new NovaDespesaDto("A", 100L, "2026-12-05", 77)), "não encontrada");
        assertTrue(despesas.listar().isEmpty());
    }

    // ----- relatório -----

    private void dadosDeExemplo() {
        CategoriaDto alim = categorias.cadastrar(new NovaCategoriaDto("Alimentação"));
        CategoriaDto lazer = categorias.cadastrar(new NovaCategoriaDto("Lazer"));
        receitas.cadastrar(new NovaReceitaDto("Salário", 100000L, "2026-11-05", "Empresa"));
        receitas.cadastrar(new NovaReceitaDto("Freela", 50000L, "2026-12-05", "Cliente"));
        despesas.cadastrar(new NovaDespesaDto("Mercado", 20000L, "2026-11-06", alim.id()));
        despesas.cadastrar(new NovaDespesaDto("Cinema", 5000L, "2026-12-06", lazer.id()));
        despesas.cadastrar(new NovaDespesaDto("Jantar", 10000L, "2026-12-07", alim.id()));
    }

    @Test
    public void resumoSemFiltro() {
        dadosDeExemplo();
        ResumoDto r = relatorio.resumo(null, null, null);
        assertEquals(150000L, r.receitasCent());
        assertEquals(35000L, r.despesasCent());
        assertEquals(115000L, r.saldoCent());
        assertEquals(23.3, r.percentualGasto(), 0.0001);
        assertEquals(5, r.quantidade());
    }

    @Test
    public void resumoComPeriodoETipo() {
        dadosDeExemplo();
        ResumoDto dez = relatorio.resumo(null, "2026-12-01", "2026-12-31");
        assertEquals(50000L, dez.receitasCent());
        assertEquals(15000L, dez.despesasCent());
        ResumoDto soDespesas = relatorio.resumo("despesa", null, null);
        assertEquals(0L, soDespesas.receitasCent());
        assertEquals(-35000L, soDespesas.saldoCent());
        assertEquals(0.0, soDespesas.percentualGasto(), 0.0001);
    }

    @Test
    public void lancamentosVemDoMaisRecenteAoMaisAntigo() {
        dadosDeExemplo();
        List<LancamentoDto> lista = relatorio.lancamentos(null, null, null);
        assertEquals("Jantar", lista.get(0).descricao());
        assertEquals("Salário", lista.get(4).descricao());
        assertEquals(2, relatorio.lancamentos("receita", null, null).size());
    }

    @Test
    public void relatorioPorCategoria() {
        dadosDeExemplo();
        List<TotalCategoriaDto> lista = relatorio.porCategoria(null, null, null);
        assertEquals("Alimentação", lista.get(0).nome());
        assertEquals(30000L, lista.get(0).totalCent());
        assertEquals("Lazer", lista.get(1).nome());
    }

    @Test
    public void periodoInvertidoEErro() {
        esperaErro(() -> relatorio.resumo(null, "2026-12-31", "2026-12-01"), "anterior");
    }

    @Test
    public void bancoVazioDaResumoZerado() {
        ResumoDto r = relatorio.resumo(null, null, null);
        assertEquals(0L, r.saldoCent());
        assertEquals(0, r.quantidade());
    }

    // ----- regressões de bugs encontrados na etapa 9 -----

    @Test
    public void bug02LimitesDeTamanhoViramErro400NaoErro500() {
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("x".repeat(101), 100L, "2026-12-01", "O")), "no máximo 100");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, "2026-12-01", "x".repeat(60))), "no máximo 50");
        esperaErro(() -> categorias.cadastrar(new NovaCategoriaDto("x".repeat(60))), "no máximo 50");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 99999999999999L, "2026-12-01", "O")), "no máximo");
        assertTrue(receitas.listar().isEmpty());
    }

    @Test
    public void bug03DataInvalidaENaoObrigatoria() {
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, "2026-02-30", "O")), "inválida");
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, "", "O")), "obrigatória");
    }

    @Test
    public void bug05DataAnteriorA1900ERecusada() {
        esperaErro(() -> receitas.cadastrar(new NovaReceitaDto("A", 100L, "0001-01-01", "O")), "1900");
    }

    // ----- tratamento de erros -----

    @Test
    public void erroDeNegocioViraHttp400ComMensagem() {
        ResponseEntity<ErroDto> r = new ErroApiHandler().regraDeNegocio(new ValidacaoException("Mensagem X"));
        assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        assertEquals("Mensagem X", r.getBody().mensagem());
    }

    @Test
    public void erroDeBancoViraHttp500SemDetalhesTecnicos() {
        ResponseEntity<ErroDto> r = new ErroApiHandler().banco(new RepositorioException("select * from segredo", new RuntimeException("senha")));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r.getStatusCode());
        assertNotNull(r.getBody().mensagem());
        assertTrue(!r.getBody().mensagem().contains("segredo"));
    }
}
