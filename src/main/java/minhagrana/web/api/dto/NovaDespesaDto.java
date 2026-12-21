package minhagrana.web.api.dto;

/** Corpo de POST /api/despesas. */
public record NovaDespesaDto(String descricao, Long valorCent, String dataISO, Integer categoriaId) {
}
