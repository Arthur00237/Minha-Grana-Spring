package minhagrana.repositorio;

import java.util.List;
import minhagrana.modelo.Receita;

/** Contrato de persistência de receitas. */
public interface ReceitaRepositorio {

    List<Receita> listarTodas();

    /** Persiste a receita e preenche o id gerado. */
    void inserir(Receita receita);
}
