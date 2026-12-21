package minhagrana.servico;

import static minhagrana.AssercaoNumerica.assertValor;
import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.repositorio.memoria.CategoriaRepositorioMemoria;
import minhagrana.repositorio.memoria.DespesaRepositorioMemoria;
import org.junit.Test;

public class CategoriaServicoTotaisTest {

    @Test
    public void listaTodasAsCategoriasInclusiveSemDespesas() {
        CategoriaRepositorioMemoria categorias = new CategoriaRepositorioMemoria();
        DespesaRepositorioMemoria despesas = new DespesaRepositorioMemoria();
        CategoriaServico servico = new CategoriaServico(categorias, despesas);
        Categoria comida = servico.cadastrar("Comida");
        servico.cadastrar("Vazia");
        despesas.inserir(new Despesa(new BigDecimal("10.50"), LocalDate.of(2026, 12, 1), "A", comida));
        despesas.inserir(new Despesa(new BigDecimal("4.50"), LocalDate.of(2026, 12, 2), "B", comida));

        List<TotalCategoria> totais = servico.listarComTotais();

        assertEquals(2, totais.size());
        TotalCategoria t = totais.stream().filter(x -> x.categoria().getNome().equals("Comida")).findFirst().orElseThrow();
        assertEquals(2, t.quantidade());
        assertValor("15.00", t.total());
        TotalCategoria vazia = totais.stream().filter(x -> x.categoria().getNome().equals("Vazia")).findFirst().orElseThrow();
        assertEquals(0, vazia.quantidade());
        assertValor("0", vazia.total());
    }
}
