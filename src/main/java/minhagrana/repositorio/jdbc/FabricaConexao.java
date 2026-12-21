package minhagrana.repositorio.jdbc;

import java.sql.Connection;

/**
 * Abstração para obtenção de conexões. Os repositórios JDBC dependem desta
 * interface (e não de DriverManager/MySQL), podendo receber uma fábrica com
 * pool de conexões na versão web sem alteração.
 */
public interface FabricaConexao {

    /** Abre uma nova conexão. Quem recebe é responsável por fechá-la. */
    Connection abrir();
}
