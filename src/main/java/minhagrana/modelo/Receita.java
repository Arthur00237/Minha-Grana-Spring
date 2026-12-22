package minhagrana.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;

/** Entrada de dinheiro (salário, freelance, ...). */
public class Receita extends Lancamento {

    public static final int ORIGEM_MAXIMA = 50;

    private String origem;

    public Receita(BigDecimal valor, LocalDate data, String descricao, String origem) {
        super(valor, data, descricao);
        setOrigem(origem);
    }

    @Override
    public TipoLancamento getTipo() {
        return TipoLancamento.RECEITA;
    }

    @Override
    public BigDecimal getValorComSinal() {
        return getValor();
    }

    @Override
    public String getDetalhe() {
        return origem;
    }

    public String getOrigem() {
        return origem;
    }

    public final void setOrigem(String origem) {
        if (origem == null || origem.trim().isEmpty()) {
            throw new ValidacaoException("A origem da receita é obrigatória.");
        }
        if (origem.trim().length() > ORIGEM_MAXIMA) {
            throw new ValidacaoException("A origem deve ter no máximo " + ORIGEM_MAXIMA + " caracteres.");
        }
        this.origem = origem.trim();
    }
}
