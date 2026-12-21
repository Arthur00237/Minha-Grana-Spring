package minhagrana.web.api;

import minhagrana.excecao.RepositorioException;
import minhagrana.excecao.ValidacaoException;
import minhagrana.web.api.dto.ErroDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduz exceções em respostas JSON {"mensagem": "..."}:
 * regra de negócio violada = 400; falha de banco = 500 (sem vazar detalhes técnicos).
 */
@RestControllerAdvice
public class ErroApiHandler {

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<ErroDto> regraDeNegocio(ValidacaoException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroDto(e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroDto> corpoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroDto("Dados inválidos: confira o formato enviado."));
    }

    @ExceptionHandler(RepositorioException.class)
    public ResponseEntity<ErroDto> banco(RepositorioException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroDto("Não foi possível acessar o banco de dados. Tente novamente."));
    }
}
