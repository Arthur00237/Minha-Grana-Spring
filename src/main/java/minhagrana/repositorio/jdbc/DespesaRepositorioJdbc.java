package minhagrana.repositorio.jdbc;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import minhagrana.excecao.RepositorioException;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.repositorio.DespesaRepositorio;

/** Persistência de despesas em banco relacional via JDBC. */
public class DespesaRepositorioJdbc implements DespesaRepositorio {

    private final FabricaConexao fabrica;

    public DespesaRepositorioJdbc(FabricaConexao fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public List<Despesa> listarTodas() {
        String sql = "SELECT d.id, d.descricao, d.valor, d.data, c.id AS cat_id, c.nome AS cat_nome "
                + "FROM despesas d JOIN categorias c ON d.categoria_id = c.id "
                + "ORDER BY d.data DESC, d.id DESC";
        List<Despesa> lista = new ArrayList<>();
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categoria categoria = new Categoria(rs.getInt("cat_id"), rs.getString("cat_nome"));
                Despesa d = new Despesa(rs.getBigDecimal("valor"),
                        rs.getDate("data").toLocalDate(),
                        rs.getString("descricao"),
                        categoria);
                d.setId(rs.getInt("id"));
                lista.add(d);
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao listar despesas.", e);
        }
        return lista;
    }

    @Override
    public void inserir(Despesa despesa) {
        String sql = "INSERT INTO despesas (descricao, valor, data, categoria_id) VALUES (?,?,?,?)";
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, despesa.getDescricao());
            ps.setBigDecimal(2, despesa.getValor());
            ps.setDate(3, Date.valueOf(despesa.getData()));
            ps.setInt(4, despesa.getCategoria().getId());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    despesa.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao inserir despesa.", e);
        }
    }

    @Override
    public boolean existeComCategoria(int categoriaId) {
        String sql = "SELECT 1 FROM despesas WHERE categoria_id = ? LIMIT 1";
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoriaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao verificar uso da categoria.", e);
        }
    }
}
