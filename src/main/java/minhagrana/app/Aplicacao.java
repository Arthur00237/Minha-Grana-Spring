package minhagrana.app;

import minhagrana.repositorio.CategoriaRepositorio;
import minhagrana.repositorio.DespesaRepositorio;
import minhagrana.repositorio.ReceitaRepositorio;
import minhagrana.repositorio.jdbc.CategoriaRepositorioJdbc;
import minhagrana.repositorio.jdbc.ConfiguracaoBanco;
import minhagrana.repositorio.jdbc.DespesaRepositorioJdbc;
import minhagrana.repositorio.jdbc.FabricaConexao;
import minhagrana.repositorio.jdbc.FabricaConexaoDriverManager;
import minhagrana.repositorio.jdbc.ReceitaRepositorioJdbc;
import minhagrana.repositorio.memoria.CategoriaRepositorioMemoria;
import minhagrana.repositorio.memoria.DespesaRepositorioMemoria;
import minhagrana.repositorio.memoria.ReceitaRepositorioMemoria;
import minhagrana.servico.CategoriaServico;
import minhagrana.servico.DespesaServico;
import minhagrana.servico.ReceitaServico;
import minhagrana.servico.RelatorioServico;

/**
 * "Raiz de composição": único lugar que conhece as implementações concretas
 * e as injeta (por construtor) nos serviços. A futura camada web (servlets,
 * controllers) só precisa pedir os serviços a esta classe.
 */
public class Aplicacao {

    private final CategoriaServico categorias;
    private final ReceitaServico receitas;
    private final DespesaServico despesas;
    private final RelatorioServico relatorios;

    private Aplicacao(CategoriaRepositorio categoriaRepo,
                      ReceitaRepositorio receitaRepo,
                      DespesaRepositorio despesaRepo) {
        this.categorias = new CategoriaServico(categoriaRepo, despesaRepo);
        this.receitas = new ReceitaServico(receitaRepo);
        this.despesas = new DespesaServico(despesaRepo, categoriaRepo);
        this.relatorios = new RelatorioServico(receitaRepo, despesaRepo);
    }

    /** Aplicação com dados apenas em memória (testes e demonstrações). */
    public static Aplicacao emMemoria() {
        return new Aplicacao(new CategoriaRepositorioMemoria(),
                new ReceitaRepositorioMemoria(),
                new DespesaRepositorioMemoria());
    }

    /** Aplicação ligada a um banco relacional via JDBC. */
    public static Aplicacao comBanco(ConfiguracaoBanco configuracao) {
        FabricaConexao fabrica = new FabricaConexaoDriverManager(configuracao);
        return new Aplicacao(new CategoriaRepositorioJdbc(fabrica),
                new ReceitaRepositorioJdbc(fabrica),
                new DespesaRepositorioJdbc(fabrica));
    }

    public CategoriaServico categorias() {
        return categorias;
    }

    public ReceitaServico receitas() {
        return receitas;
    }

    public DespesaServico despesas() {
        return despesas;
    }

    public RelatorioServico relatorios() {
        return relatorios;
    }
}
