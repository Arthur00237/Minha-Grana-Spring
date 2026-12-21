package minhagrana.servico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.repositorio.CategoriaRepositorio;
import minhagrana.repositorio.DespesaRepositorio;

/** Casos de uso relacionados a despesas. */
public class DespesaServico {

    private final DespesaRepositorio despesas;
    private final CategoriaRepositorio categorias;

    public DespesaServico(DespesaRepositorio despesas, CategoriaRepositorio categorias) {
        this.despesas = despesas;
        this.categorias = categorias;
    }

    public List<Despesa> listar() {
        return despesas.listarTodas();
    }

    /** A categoria é localizada pelo id (e não mais pelo nome, como no desktop). */
    public Despesa cadastrar(String descricao, BigDecimal valor, LocalDate data, int categoriaId) {
        Categoria categoria = categorias.buscarPorId(categoriaId)
                .orElseThrow(() -> new ValidacaoException("Categoria não encontrada."));
        Despesa despesa = new Despesa(valor, data, descricao, categoria);
        despesas.inserir(despesa);
        return despesa;
    }
}
