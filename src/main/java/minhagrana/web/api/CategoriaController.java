package minhagrana.web.api;

import java.util.Comparator;
import java.util.List;
import minhagrana.modelo.Categoria;
import minhagrana.servico.CategoriaServico;
import minhagrana.web.api.dto.CategoriaDto;
import minhagrana.web.api.dto.NovaCategoriaDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** API REST de categorias: GET/POST /api/categorias, GET /api/categorias/totais, DELETE /api/categorias/{id}. */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaServico servico;

    public CategoriaController(CategoriaServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<CategoriaDto> listar() {
        return servico.listar().stream()
                .sorted(Comparator.comparing(Categoria::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(CategoriaDto::de).toList();
    }

    /** Categorias com quantidade de despesas e total gasto (tela Categorias). */
    @GetMapping("/totais")
    public List<CategoriaDto> listarComTotais() {
        return servico.listarComTotais().stream().map(CategoriaDto::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaDto cadastrar(@RequestBody NovaCategoriaDto corpo) {
        return CategoriaDto.de(servico.cadastrar(corpo.nome()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable("id") int id) {
        servico.excluir(id);
    }
}
