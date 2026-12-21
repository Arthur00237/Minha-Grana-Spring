package minhagrana.repositorio;

import java.util.List;
import java.util.Optional;
import minhagrana.modelo.Categoria;

/** Contrato de persistência de categorias (independente de tecnologia). */
public interface CategoriaRepositorio {

    List<Categoria> listarTodas();

    Optional<Categoria> buscarPorId(int id);

    /** Persiste a categoria e preenche o id gerado. */
    void inserir(Categoria categoria);

    void excluir(int id);
}
