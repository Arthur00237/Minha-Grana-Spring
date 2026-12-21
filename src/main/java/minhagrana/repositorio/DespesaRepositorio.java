package minhagrana.repositorio;

import java.util.List;
import minhagrana.modelo.Despesa;

/** Contrato de persistência de despesas. */
public interface DespesaRepositorio {

    List<Despesa> listarTodas();

    /** Persiste a despesa e preenche o id gerado. */
    void inserir(Despesa despesa);

    /** Indica se existe alguma despesa usando a categoria informada. */
    boolean existeComCategoria(int categoriaId);
}
