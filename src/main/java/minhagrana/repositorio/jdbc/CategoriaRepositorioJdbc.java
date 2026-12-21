package minhagrana.repositorio.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import minhagrana.excecao.RepositorioException;
import minhagrana.modelo.Categoria;
import minhagrana.repositorio.CategoriaRepositorio;

/** Persistência de categorias em banco relacional via JDBC. */
public class CategoriaRepositorioJdbc implements CategoriaRepositorio {

    private final FabricaConexao fabrica;

    public CategoriaRepositorioJdbc(FabricaConexao fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public List<Categoria> listarTodas() {
        String sql = "SELECT id, nome FROM categorias ORDER BY nome";
        List<Categoria> lista = new ArrayList<>();
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id"), rs.getString("nome")));
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao listar categorias.", e);
        }
        return lista;
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        String sql = "SELECT id, nome FROM categorias WHERE id = ?";
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Categoria(rs.getInt("id"), rs.getString("nome")));
                }
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao buscar categoria.", e);
        }
        return Optional.empty();
    }

    @Override
    public void inserir(Categoria categoria) {
        String sql = "INSERT INTO categorias (nome) VALUES (?)";
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoria.getNome());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    categoria.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao inserir categoria.", e);
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM categorias WHERE id = ?";
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao excluir categoria.", e);
        }
    }
}
