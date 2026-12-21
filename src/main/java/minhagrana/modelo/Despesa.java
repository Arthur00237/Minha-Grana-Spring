package minhagrana.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;

/** Saída de dinheiro, sempre associada a uma {@link Categoria}. */
public class Despesa extends Lancamento {

    private Categoria categoria;

    public Despesa(BigDecimal valor, LocalDate data, String descricao, Categoria categoria) {
        super(valor, data, descricao);
        setCategoria(categoria);
    }

    @Override
    public TipoLancamento getTipo() {
        return TipoLancamento.DESPESA;
    }

    @Override
    public BigDecimal getValorComSinal() {
        return getValor().negate();
    }

    @Override
    public String getDetalhe() {
        return categoria.getNome();
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public final void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new ValidacaoException("A categoria da despesa é obrigatória.");
        }
        this.categoria = categoria;
    }
}
