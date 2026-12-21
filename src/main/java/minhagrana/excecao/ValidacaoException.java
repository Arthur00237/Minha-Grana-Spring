package minhagrana.excecao;

/**
 * Lançada quando uma regra de negócio ou de validação de entrada é violada
 * (campo vazio, valor negativo, categoria duplicada, etc.).
 * É independente de qualquer interface (Swing, web, console): quem chama
 * decide como exibir a mensagem.
 */
public class ValidacaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
