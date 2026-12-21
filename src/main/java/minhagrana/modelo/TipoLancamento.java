package minhagrana.modelo;

/**
 * Tipo de um lançamento financeiro. Substitui as strings mágicas
 * "Receita" e "Despesa" que estavam espalhadas pelas telas.
 */
public enum TipoLancamento {
    RECEITA("Receita"),
    DESPESA("Despesa");

    private final String rotulo;

    TipoLancamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
