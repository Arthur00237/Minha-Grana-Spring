package minhagrana.repositorio.memoria;

import java.util.ArrayList;
import java.util.List;
import minhagrana.modelo.Receita;
import minhagrana.repositorio.ReceitaRepositorio;

/** Implementação em memória de {@link ReceitaRepositorio}. */
public class ReceitaRepositorioMemoria implements ReceitaRepositorio {

    private final List<Receita> receitas = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public List<Receita> listarTodas() {
        return new ArrayList<>(receitas);
    }

    @Override
    public void inserir(Receita receita) {
        receita.setId(proximoId++);
        receitas.add(receita);
    }
}
