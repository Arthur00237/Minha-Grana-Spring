package minhagrana.web.api.dto;

/** Corpo de POST /api/receitas. */
public record NovaReceitaDto(String descricao, Long valorCent, String dataISO, String origem) {
}
