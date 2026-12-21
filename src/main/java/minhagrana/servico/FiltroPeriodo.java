package minhagrana.servico;

import java.time.LocalDate;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Lancamento;
import minhagrana.modelo.TipoLancamento;

/**
 * Filtro do relatório: tipo (opcional) e período (datas opcionais, inclusivas).
 * Valores nulos significam "sem restrição".
 */
public record FiltroPeriodo(TipoLancamento tipo, LocalDate de, LocalDate ate) {

    public static final FiltroPeriodo SEM_FILTRO = new FiltroPeriodo(null, null, null);

    public FiltroPeriodo {
        if (de != null && ate != null && ate.isBefore(de)) {
            throw new ValidacaoException("A data final não pode ser anterior à data inicial.");
        }
    }

    public boolean aceita(Lancamento l) {
        return (tipo == null || l.getTipo() == tipo)
                && (de == null || !l.getData().isBefore(de))
                && (ate == null || !l.getData().isAfter(ate));
    }
}
