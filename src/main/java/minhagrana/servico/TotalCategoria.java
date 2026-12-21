package minhagrana.servico;

import java.math.BigDecimal;
import minhagrana.modelo.Categoria;

/** Total gasto em uma categoria (relatório "Gasto por categoria"). */
public record TotalCategoria(Categoria categoria, int quantidade, BigDecimal total) {
}
