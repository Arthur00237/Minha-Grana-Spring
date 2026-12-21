package minhagrana.servico;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Lancamento;
import minhagrana.repositorio.DespesaRepositorio;
import minhagrana.repositorio.ReceitaRepositorio;

/**
 * Consolida receitas e despesas para o dashboard e o relatório.
 * Único lugar do sistema que calcula totais e saldo.
 */
public class RelatorioServico {

    private final ReceitaRepositorio receitas;
    private final DespesaRepositorio despesas;

    public RelatorioServico(ReceitaRepositorio receitas, DespesaRepositorio despesas) {
        this.receitas = receitas;
        this.despesas = despesas;
    }

    /** Todos os lançamentos, do mais recente para o mais antigo. */
    public List<Lancamento> listarLancamentos() {
        List<Lancamento> todos = new ArrayList<>();
        todos.addAll(receitas.listarTodas());
        todos.addAll(despesas.listarTodas());
        todos.sort(Comparator.comparing(Lancamento::getData)
                .thenComparingInt(Lancamento::getId)
                .reversed());
        return todos;
    }

    /** Os {@code limite} lançamentos mais recentes (dashboard). */
    public List<Lancamento> ultimosLancamentos(int limite) {
        List<Lancamento> todos = listarLancamentos();
        return todos.subList(0, Math.min(limite, todos.size()));
    }

    public ResumoFinanceiro resumo() {
        return new ResumoFinanceiro(
                somarValores(receitas.listarTodas()),
                somarValores(despesas.listarTodas()));
    }

    /** Total gasto em cada categoria, da maior para a menor (relatório). */
    public Map<String, BigDecimal> totalDespesasPorCategoria() {
        return agruparPorCategoria(despesas.listarTodas());
    }

    /**
     * Soma os valores (sempre positivos) dos lançamentos. Método puro, sem
     * acesso a banco, para poder ser testado isoladamente.
     */
    public static BigDecimal somarValores(List<? extends Lancamento> lancamentos) {
        return lancamentos.stream()
                .map(Lancamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Agrupa despesas pelo nome da categoria e soma os valores. O resultado
     * vem ordenado do maior total para o menor (empates em ordem alfabética).
     * Método puro, sem acesso a banco.
     */
    public static Map<String, BigDecimal> agruparPorCategoria(List<Despesa> lista) {
        Map<String, BigDecimal> totais = new TreeMap<>();
        for (Despesa d : lista) {
            totais.merge(d.getCategoria().getNome(), d.getValor(), BigDecimal::add);
        }
        Map<String, BigDecimal> ordenado = new LinkedHashMap<>();
        totais.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> ordenado.put(e.getKey(), e.getValue()));
        return ordenado;
    }
}
