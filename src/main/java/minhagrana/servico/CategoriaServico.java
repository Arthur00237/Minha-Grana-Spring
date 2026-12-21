package minhagrana.servico;

import java.util.List;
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
