package minhagrana.repositorio.memoria;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import minhagrana.modelo.Categoria;
import minhagrana.repositorio.CategoriaRepositorio;

/**
 * Implementação em memória. Substitui a antiga classe estática
 * DadosSimulados: não há estado global, cada instância tem seus dados,
 * o que torna os testes independentes entre si.
 */
public class CategoriaRepositorioMemoria implements CategoriaRepositorio {

    private final List<Categoria> categorias = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public List<Categoria> listarTodas() {
        return new ArrayList<>(categorias);
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        return categorias.stream().filter(c -> c.getId() == id).findFirst();
    }

    @Override
    public void inserir(Categoria categoria) {
        categoria.setId(proximoId++);
        categorias.add(categoria);
    }

    @Override
    public void excluir(int id) {
        categorias.removeIf(c -> c.getId() == id);
    }
}
