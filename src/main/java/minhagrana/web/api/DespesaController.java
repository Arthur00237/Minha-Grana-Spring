package minhagrana.web.api;

import java.util.List;
import minhagrana.excecao.ValidacaoException;
import minhagrana.servico.DespesaServico;
import minhagrana.web.api.dto.Dinheiro;
import minhagrana.web.api.dto.LancamentoDto;
import minhagrana.web.api.dto.NovaDespesaDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** API REST de despesas: GET e POST /api/despesas. */
@RestController
@RequestMapping("/api/despesas")
public class DespesaController {

    private final DespesaServico servico;

    public DespesaController(DespesaServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<LancamentoDto> listar() {
        return servico.listar().stream().map(LancamentoDto::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoDto cadastrar(@RequestBody NovaDespesaDto corpo) {
        if (corpo.categoriaId() == null) {
            throw new ValidacaoException("Escolha uma categoria.");
        }
        return LancamentoDto.de(servico.cadastrar(
                corpo.descricao(),
                Dinheiro.deCentavos(corpo.valorCent()),
                Parametros.dataObrigatoria(corpo.dataISO(), "A data é obrigatória (aaaa-mm-dd)."),
                corpo.categoriaId()));
    }
}
