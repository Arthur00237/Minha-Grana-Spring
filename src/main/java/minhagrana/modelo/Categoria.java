package minhagrana.modelo;

import minhagrana.excecao.ValidacaoException;

/**
 * Categoria de despesas (Alimentação, Transporte, ...).
 * O id é 0 enquanto a categoria ainda não foi persistida.
 */
public class Categoria {

    public static final int NOME_MAXIMO = 50;

    private int id;
    private String nome;

    public Categoria(String nome) {
        this(0, nome);
    }

    public Categoria(int id, String nome) {
        this.id = id;
        setNome(nome);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidacaoException("O nome da categoria é obrigatório.");
        }
        if (nome.trim().length() > NOME_MAXIMO) {
            throw new ValidacaoException("O nome da categoria deve ter no máximo " + NOME_MAXIMO + " caracteres.");
        }
        this.nome = nome.trim();
    }

    @Override
    public String toString() {
        return nome;
    }
}
