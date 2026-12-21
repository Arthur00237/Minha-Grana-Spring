package minhagrana.web.api.dto;

import minhagrana.modelo.Categoria;
import minhagrana.servico.TotalCategoria;

/** Categoria como o front-end a recebe. "cor" (1 a 9) escolhe a cor na paleta do CSS. */
public record CategoriaDto(int id, String nome, int cor, int quantidade, long totalCent) {

    public static final int NUM_CORES = 9;

    public static int corDe(int id) {
        return ((Math.max(id, 1) - 1) % NUM_CORES) + 1;
    }

    public static CategoriaDto de(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNome(), corDe(c.getId()), 0, 0);
    }

    public static CategoriaDto de(TotalCategoria t) {
        return new CategoriaDto(t.categoria().getId(), t.categoria().getNome(),
                corDe(t.categoria().getId()), t.quantidade(), Dinheiro.paraCentavos(t.total()));
    }
}
