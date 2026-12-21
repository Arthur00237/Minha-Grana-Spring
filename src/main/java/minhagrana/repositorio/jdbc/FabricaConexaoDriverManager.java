package minhagrana.repositorio.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import minhagrana.excecao.RepositorioException;

/** Fábrica simples baseada em {@link DriverManager}. */
public class FabricaConexaoDriverManager implements FabricaConexao {

    private final ConfiguracaoBanco configuracao;

    public FabricaConexaoDriverManager(ConfiguracaoBanco configuracao) {
        this.configuracao = configuracao;
    }

    @Override
    public Connection abrir() {
        try {
            return DriverManager.getConnection(
                    configuracao.getUrl(), configuracao.getUsuario(), configuracao.getSenha());
        } catch (SQLException e) {
            throw new RepositorioException("Falha na conexão com o banco: " + e.getMessage(), e);
        }
    }
}
