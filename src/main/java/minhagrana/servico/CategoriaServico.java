package minhagrana.servico;

import java.math.BigDecimal;
import java.util.List;
import minhagrana.modelo.Despesa;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.repositorio.CategoriaRepositorio;
import minhagrana.repositorio.DespesaRepositorio;

/** Casos de uso relacionados a categorias. */
public class CategoriaServico {

    private final CategoriaRepositorio categorias;
    private final DespesaRepositorio despesas;

    public CategoriaServico(CategoriaRepositorio categorias, DespesaRepositorio despesas) {
        this.categorias = categorias;
        this.despesas = despesas;
    }

    public List<Categoria> listar() {
        return categorias.listarTodas();
    }

    /** Cada categoria com a quantidade de despesas e o total gasto (inclui as sem despesas). */
    public List<TotalCategoria> listarComTotais() {
        List<Despesa> todas = despesas.listarTodas();
        return categorias.listarTodas().stream().map(c -> {
            List<Despesa> suas = todas.stream().filter(d -> d.getCategoria().getId() == c.getId()).toList();
            BigDecimal total = suas.stream().map(Despesa::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new TotalCategoria(c, suas.size(), total);
        }).toList();
    }

    /** Cadastra uma categoria nova, recusando nomes repetidos (sem diferenciar maiúsculas). */
    public Categoria cadastrar(String nome) {
        Categoria nova = new Categoria(nome); // valida nome vazio
        boolean duplicada = categorias.listarTodas().stream()
                .anyMatch(c -> c.getNome().equalsIgnoreCase(nova.getNome()));
        if (duplicada) {
            throw new ValidacaoException("Já existe uma categoria chamada \"" + nova.getNome() + "\".");
        }
        categorias.inserir(nova);
        return nova;
    }

    /** Exclui a categoria, desde que nenhuma despesa a utilize. */
    public void excluir(int id) {
        if (categorias.buscarPorId(id).isEmpty()) {
            throw new ValidacaoException("Categoria não encontrada.");
        }
        if (despesas.existeComCategoria(id)) {
            throw new ValidacaoException("Não é possível excluir: há despesas usando esta categoria.");
        }
        categorias.excluir(id);
    }
}
