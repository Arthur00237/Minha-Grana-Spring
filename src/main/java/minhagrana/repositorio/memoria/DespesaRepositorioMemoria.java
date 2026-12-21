package minhagrana.repositorio.memoria;

import java.util.ArrayList;
import java.util.List;
import minhagrana.modelo.Despesa;
import minhagrana.repositorio.DespesaRepositorio;

/** Implementação em memória de {@link DespesaRepositorio}. */
public class DespesaRepositorioMemoria implements DespesaRepositorio {

    private final List<Despesa> despesas = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public List<Despesa> listarTodas() {
        return new ArrayList<>(despesas);
    }

    @Override
    public void inserir(Despesa despesa) {
        despesa.setId(proximoId++);
        despesas.add(despesa);
    }

    @Override
    public boolean existeComCategoria(int categoriaId) {
        return despesas.stream().anyMatch(d -> d.getCategoria().getId() == categoriaId);
    }
}
