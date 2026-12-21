package minhagrana.web.api;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.TipoLancamento;
import minhagrana.servico.FiltroPeriodo;

/** Converte os parâmetros de texto da URL em objetos do núcleo, com mensagens claras. */
final class Parametros {

    private Parametros() {
    }

    static FiltroPeriodo filtro(String tipo, String de, String ate) {
        return new FiltroPeriodo(tipo(tipo), data(de, "inicial"), data(ate, "final"));
    }

    static TipoLancamento tipo(String texto) {
        if (texto == null || texto.isBlank() || texto.equalsIgnoreCase("todos")) {
            return null;
        }
        try {
            return TipoLancamento.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Tipo inválido. Use receita ou despesa.");
        }
    }

    static LocalDate data(String texto, String qual) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return dataObrigatoria(texto, "A data " + qual + " é inválida. Use o formato aaaa-mm-dd.");
    }

    static LocalDate dataObrigatoria(String texto, String mensagem) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacaoException(mensagem);
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new ValidacaoException(mensagem);
        }
    }
}
