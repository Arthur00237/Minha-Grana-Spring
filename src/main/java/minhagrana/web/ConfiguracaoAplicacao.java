package minhagrana.web;

import minhagrana.app.Aplicacao;
import minhagrana.repositorio.jdbc.ConfiguracaoBanco;
import minhagrana.servico.CategoriaServico;
import minhagrana.servico.DespesaServico;
import minhagrana.servico.ReceitaServico;
import minhagrana.servico.RelatorioServico;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Liga o núcleo da etapa 6 ao Spring: a raiz de composição {@link Aplicacao}
 * (repositórios JDBC + serviços) vira beans que os controllers recebem por construtor.
 * Os dados de conexão vêm do application.properties (ou de variáveis de ambiente).
 */
@Configuration
public class ConfiguracaoAplicacao {

    @Bean
    public Aplicacao aplicacao(@Value("${minhagrana.db.url}") String url,
                               @Value("${minhagrana.db.usuario}") String usuario,
                               @Value("${minhagrana.db.senha}") String senha) {
        return Aplicacao.comBanco(new ConfiguracaoBanco(url, usuario, senha));
    }

    @Bean
    public CategoriaServico categoriaServico(Aplicacao aplicacao) {
        return aplicacao.categorias();
    }

    @Bean
    public ReceitaServico receitaServico(Aplicacao aplicacao) {
        return aplicacao.receitas();
    }

    @Bean
    public DespesaServico despesaServico(Aplicacao aplicacao) {
        return aplicacao.despesas();
    }

    @Bean
    public RelatorioServico relatorioServico(Aplicacao aplicacao) {
        return aplicacao.relatorios();
    }
}
