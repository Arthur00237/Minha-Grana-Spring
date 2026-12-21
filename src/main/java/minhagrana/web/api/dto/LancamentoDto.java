package minhagrana.web.api.dto;

import minhagrana.modelo.Despesa;
import minhagrana.modelo.Lancamento;

/**
 * Lançamento (receita ou despesa). "detalhe" é a origem da receita ou o nome da
 * categoria da despesa. categoriaId e cor só existem nas despesas (0 nas receitas).
 */
public record LancamentoDto(String tipo, int id, String descricao, long valorCent, String dataISO,
                            String detalhe, int categoriaId, int cor) {

    public static LancamentoDto de(Lancamento l) {
        String tipo = l.getTipo().name().toLowerCase();
        int categoriaId = 0;
        int cor = 0;
        if (l instanceof Despesa d) {
            categoriaId = d.getCategoria().getId();
            cor = CategoriaDto.corDe(categoriaId);
        }
        return new LancamentoDto(tipo, l.getId(), l.getDescricao(), Dinheiro.paraCentavos(l.getValor()),
                l.getData().toString(), l.getDetalhe(), categoriaId, cor);
    }
}
