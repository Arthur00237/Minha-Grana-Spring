package minhagrana.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;

/**
 * Lançamento financeiro (classe base de {@link Receita} e {@link Despesa}).
 *
 * As regras de integridade (descrição obrigatória, valor positivo, data
 * informada) ficam aqui, no domínio, e não nas telas. Assim valem para
 * qualquer interface que reutilize esta classe (desktop, web, API).
 *
 * As diferenças entre receita e despesa são expressas por polimorfismo
 * ({@link #getTipo()}, {@link #getValorComSinal()}, {@link #getDetalhe()}),
 * eliminando os "instanceof" do código original.
 */
public abstract class Lancamento {

    private int id;
    private BigDecimal valor;
    private LocalDate data;
    private String descricao;

    protected Lancamento(BigDecimal valor, LocalDate data, String descricao) {
        setValor(valor);
        setData(data);
        setDescricao(descricao);
    }

    /** Tipo do lançamento (receita ou despesa). */
    public abstract TipoLancamento getTipo();

    /** Valor com sinal: positivo para receitas, negativo para despesas. */
    public abstract BigDecimal getValorComSinal();

    /** Informação complementar: origem (receita) ou nome da categoria (despesa). */
    public abstract String getDetalhe();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public final void setValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new ValidacaoException("O valor deve ser maior que zero.");
        }
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public final void setData(LocalDate data) {
        if (data == null) {
            throw new ValidacaoException("A data é obrigatória.");
        }
        this.data = data;
    }

    public String getDescricao() {
        return descricao;
    }

    public final void setDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValidacaoException("A descrição é obrigatória.");
        }
        this.descricao = descricao.trim();
    }
}
