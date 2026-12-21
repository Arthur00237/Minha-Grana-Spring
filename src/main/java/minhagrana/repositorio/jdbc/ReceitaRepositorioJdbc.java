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
import minhagrana.modelo.Receita;
import minhagrana.repositorio.ReceitaRepositorio;

/** Persistência de receitas em banco relacional via JDBC. */
public class ReceitaRepositorioJdbc implements ReceitaRepositorio {

    private final FabricaConexao fabrica;

    public ReceitaRepositorioJdbc(FabricaConexao fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public List<Receita> listarTodas() {
        String sql = "SELECT id, descricao, valor, data, origem FROM receitas ORDER BY data DESC, id DESC";
        List<Receita> lista = new ArrayList<>();
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Receita r = new Receita(rs.getBigDecimal("valor"),
                        rs.getDate("data").toLocalDate(),
                        rs.getString("descricao"),
                        rs.getString("origem"));
                r.setId(rs.getInt("id"));
                lista.add(r);
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao listar receitas.", e);
        }
        return lista;
    }

    @Override
    public void inserir(Receita receita) {
        String sql = "INSERT INTO receitas (descricao, valor, data, origem) VALUES (?,?,?,?)";
        try (Connection conn = fabrica.abrir();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, receita.getDescricao());
            ps.setBigDecimal(2, receita.getValor());
            ps.setDate(3, Date.valueOf(receita.getData()));
            ps.setString(4, receita.getOrigem());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    receita.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RepositorioException("Erro ao inserir receita.", e);
        }
    }
}
