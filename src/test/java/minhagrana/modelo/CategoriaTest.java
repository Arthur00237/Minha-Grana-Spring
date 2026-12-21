package minhagrana.modelo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import minhagrana.excecao.ValidacaoException;
import org.junit.Test;

public class CategoriaTest {

    @Test
    public void nomeEGravadoSemEspacosNasPontas() {
        assertEquals("Lazer", new Categoria("  Lazer  ").getNome());
    }

    @Test
    public void categoriaNovaAindaNaoTemId() {
        assertEquals(0, new Categoria("Lazer").getId());
    }

    @Test
    public void nomeVazioERecusado() {
        assertThrows(ValidacaoException.class, () -> new Categoria(""));
    }

    @Test
    public void nomeApenasComEspacosERecusado() {
        assertThrows(ValidacaoException.class, () -> new Categoria("   "));
    }

    @Test
    public void nomeNuloERecusado() {
        assertThrows(ValidacaoException.class, () -> new Categoria(null));
    }
}
