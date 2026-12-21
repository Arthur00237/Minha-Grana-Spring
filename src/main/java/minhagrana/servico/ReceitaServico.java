package minhagrana.servico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import minhagrana.modelo.Receita;
import minhagrana.repositorio.ReceitaRepositorio;

/** Casos de uso relacionados a receitas. */
public class ReceitaServico {

    private final ReceitaRepositorio receitas;

    public ReceitaServico(ReceitaRepositorio receitas) {
        this.receitas = receitas;
    }

    public List<Receita> listar() {
        return receitas.listarTodas();
    }

    /** Valida (via construtor do domínio) e grava uma nova receita. */
    public Receita cadastrar(String descricao, BigDecimal valor, LocalDate data, String origem) {
        Receita receita = new Receita(valor, data, descricao, origem);
        receitas.inserir(receita);
        return receita;
    }
}
