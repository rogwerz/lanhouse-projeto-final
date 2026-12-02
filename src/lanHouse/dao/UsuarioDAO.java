package lanHouse.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import lanHouse.conexao.ConnectionFactory;
import lanHouse.excessoes.LanHouseException;
import lanHouse.modelo.Usuario;

/**
 * DAO dos clientes: faz o mapeamento entre a classe Usuario e a tabela usuario.
 * Toda conexão é pedida à ConnectionFactory e fechada pelo try-with-resources.
 */
public class UsuarioDAO implements GenericDAO<Usuario, String> {

    private static final String SQL_INSERIR   = "INSERT INTO usuario (login, senha, saldo_minutos) VALUES (?, ?, ?)";
    // A collation do banco não diferencia maiúsculas: "Ana" encontra "ana"
    private static final String SQL_BUSCAR    = "SELECT login, senha, saldo_minutos FROM usuario WHERE login = ?";
    private static final String SQL_LISTAR    = "SELECT login, senha, saldo_minutos FROM usuario";
    private static final String SQL_ATUALIZAR = "UPDATE usuario SET senha = ?, saldo_minutos = ? WHERE login = ?";
    private static final String SQL_DELETAR   = "DELETE FROM usuario WHERE login = ?";

    @Override
    public void inserir(Usuario usuario) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_INSERIR)) {
            pstm.setString(1, usuario.getLogin());
            pstm.setString(2, usuario.getSenha());
            pstm.setInt(3, usuario.getSaldoMinutos());
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao cadastrar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(String login) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_BUSCAR)) {
            pstm.setString(1, login);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(montarUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao buscar cliente: " + e.getMessage(), e);
        }
    }

    /**
     * Devolve os clientes num HashSet: o equals/hashCode do Usuario
     * (login sem diferenciar maiúsculas) garante que não há repetidos.
     */
    @Override
    public Collection<Usuario> listarTodos() throws LanHouseException {
        Set<Usuario> usuarios = new HashSet<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                usuarios.add(montarUsuario(rs));
            }
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao listar clientes: " + e.getMessage(), e);
        }
        return usuarios;
    }

    @Override
    public boolean atualizar(Usuario usuario) throws LanHouseException {
        if (usuario == null) {
            return false;
        }
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_ATUALIZAR)) {
            pstm.setString(1, usuario.getSenha());
            pstm.setInt(2, usuario.getSaldoMinutos());
            pstm.setString(3, usuario.getLogin());
            return pstm.executeUpdate() > 0; // 0 linhas: o cliente não existe (atualizar não cadastra)
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao atualizar cliente: " + e.getMessage(), e);
        }
    }

    /** O histórico do cliente é apagado junto (ON DELETE CASCADE na tabela sessao). */
    @Override
    public boolean deletar(String login) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_DELETAR)) {
            pstm.setString(1, login);
            return pstm.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao deletar cliente: " + e.getMessage(), e);
        }
    }

    // Mapeamento: uma linha da tabela usuario vira um objeto Usuario
    private Usuario montarUsuario(ResultSet rs) throws SQLException, LanHouseException {
        return new Usuario(rs.getString("login"), rs.getString("senha"), rs.getInt("saldo_minutos"));
    }
}
