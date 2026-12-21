package minhagrana.excecao;

/**
 * Lançada quando ocorre uma falha de persistência (conexão, SQL, etc.).
 * Substitui o antigo hábito de apenas imprimir o erro com System.out.println
 * e continuar a execução como se nada tivesse acontecido.
 */
public class RepositorioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
