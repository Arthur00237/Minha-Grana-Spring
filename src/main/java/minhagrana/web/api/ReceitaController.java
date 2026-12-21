package minhagrana.web.api;

import java.util.List;
import minhagrana.servico.ReceitaServico;
import minhagrana.web.api.dto.Dinheiro;
import minhagrana.web.api.dto.LancamentoDto;
import minhagrana.web.api.dto.NovaReceitaDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** API REST de receitas: GET e POST /api/receitas. */
@RestController
@RequestMapping("/api/receitas")
public class ReceitaController {

    private final ReceitaServico servico;

    public ReceitaController(ReceitaServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<LancamentoDto> listar() {
        return servico.listar().stream().map(LancamentoDto::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoDto cadastrar(@RequestBody NovaReceitaDto corpo) {
        return LancamentoDto.de(servico.cadastrar(
                corpo.descricao(),
                Dinheiro.deCentavos(corpo.valorCent()),
                Parametros.dataObrigatoria(corpo.dataISO(), "A data é obrigatória (aaaa-mm-dd)."),
                corpo.origem()));
    }
}
