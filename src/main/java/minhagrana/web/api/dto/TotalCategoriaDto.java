package minhagrana.web.api.dto;

import minhagrana.servico.TotalCategoria;

/** Linha do relatório "Gasto por categoria". */
public record TotalCategoriaDto(int categoriaId, String nome, int cor, long totalCent) {

    public static TotalCategoriaDto de(TotalCategoria t) {
        int id = t.categoria().getId();
        return new TotalCategoriaDto(id, t.categoria().getNome(), CategoriaDto.corDe(id),
                Dinheiro.paraCentavos(t.total()));
    }
}
