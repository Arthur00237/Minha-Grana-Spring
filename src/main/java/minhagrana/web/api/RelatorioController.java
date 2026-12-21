package minhagrana.web.api;

import java.util.List;
import minhagrana.servico.FiltroPeriodo;
import minhagrana.servico.RelatorioServico;
import minhagrana.web.api.dto.LancamentoDto;
import minhagrana.web.api.dto.ResumoDto;
import minhagrana.web.api.dto.TotalCategoriaDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de consultas (painel e relatórios). Todos os endpoints aceitam os
 * filtros opcionais tipo (receita|despesa), de e ate (aaaa-mm-dd).
 */
@RestController
@RequestMapping("/api")
public class RelatorioController {

    private final RelatorioServico servico;

    public RelatorioController(RelatorioServico servico) {
        this.servico = servico;
    }

    @GetMapping("/lancamentos")
    public List<LancamentoDto> lancamentos(@RequestParam(name = "tipo", required = false) String tipo,
                                           @RequestParam(name = "de", required = false) String de,
                                           @RequestParam(name = "ate", required = false) String ate) {
        return servico.listarLancamentos(Parametros.filtro(tipo, de, ate)).stream()
                .map(LancamentoDto::de).toList();
    }

    @GetMapping("/resumo")
    public ResumoDto resumo(@RequestParam(name = "tipo", required = false) String tipo,
                            @RequestParam(name = "de", required = false) String de,
                            @RequestParam(name = "ate", required = false) String ate) {
        FiltroPeriodo filtro = Parametros.filtro(tipo, de, ate);
        return ResumoDto.de(servico.resumo(filtro), servico.listarLancamentos(filtro).size());
    }

    @GetMapping("/relatorios/categorias")
    public List<TotalCategoriaDto> porCategoria(@RequestParam(name = "tipo", required = false) String tipo,
                                                @RequestParam(name = "de", required = false) String de,
                                                @RequestParam(name = "ate", required = false) String ate) {
        return servico.totaisPorCategoria(Parametros.filtro(tipo, de, ate)).stream()
                .map(TotalCategoriaDto::de).toList();
    }
}
