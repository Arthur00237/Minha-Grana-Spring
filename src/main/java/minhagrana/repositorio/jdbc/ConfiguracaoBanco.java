package minhagrana.repositorio.jdbc;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Parâmetros de conexão com o banco. Nada de credenciais fixas no código:
 * os valores vêm, nesta ordem de prioridade, de (1) variáveis de ambiente
 * MINHAGRANA_DB_URL / _USER / _PASSWORD, (2) arquivo banco.properties
 * na pasta de execução e (3) valores padrão para desenvolvimento local.
 */
public class ConfiguracaoBanco {

    private static final String ARQUIVO = "banco.properties";

    private final String url;
    private final String usuario;
    private final String senha;

    public ConfiguracaoBanco(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    public static ConfiguracaoBanco carregar() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(ARQUIVO)) {
            props.load(in);
        } catch (IOException e) {
            // Arquivo é opcional: segue para variáveis de ambiente e padrões.
        }
        return new ConfiguracaoBanco(
                valor("MINHAGRANA_DB_URL", props, "url", "jdbc:mysql://localhost:3306/minhagrana"),
                valor("MINHAGRANA_DB_USER", props, "usuario", "root"),
                valor("MINHAGRANA_DB_PASSWORD", props, "senha", ""));
    }

    private static String valor(String variavel, Properties props, String chave, String padrao) {
        String doAmbiente = System.getenv(variavel);
        if (doAmbiente != null && !doAmbiente.isEmpty()) {
            return doAmbiente;
        }
        return props.getProperty(chave, padrao);
    }

    public String getUrl() {
        return url;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenha() {
        return senha;
    }
}
