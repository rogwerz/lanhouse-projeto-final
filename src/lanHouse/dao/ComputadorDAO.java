package lanHouse.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lanHouse.conexao.ConnectionFactory;
import lanHouse.excessoes.LanHouseException;
import lanHouse.modelo.Computador;
import lanHouse.modelo.ComputadorFactory;
import lanHouse.modelo.StatusComputador;

/**
 * DAO dos computadores. Mapeamento da herança em TABELA ÚNICA:
 * ComputadorComum e ComputadorGamer ficam na tabela computador, e a coluna tipo
 * diz qual subclasse criar (quem cria é a ComputadorFactory).
 * A chave é Integer (wrapper class), pois generics não aceitam o primitivo int.
 */
public class ComputadorDAO implements GenericDAO<Computador, Integer> {

    private static final String COLUNAS       = "SELECT numero, tipo, status, hardware FROM computador";
    private static final String SQL_INSERIR   = "INSERT INTO computador (numero, tipo, status, hardware) VALUES (?, ?, ?, ?)";
    private static final String SQL_BUSCAR    = COLUNAS + " WHERE numero = ?";
    private static final String SQL_LISTAR    = COLUNAS + " ORDER BY numero";
    private static final String SQL_ATUALIZAR = "UPDATE computador SET status = ?, hardware = ? WHERE numero = ?";
    private static final String SQL_DELETAR   = "DELETE FROM computador WHERE numero = ?";

    private static final String SEPARADOR_HARDWARE = ";";

    @Override
    public void inserir(Computador pc) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_INSERIR)) {
            pstm.setInt(1, pc.getNumero());
            pstm.setString(2, pc.getTipo());
            pstm.setString(3, statusParaGravar(pc));
            pstm.setString(4, String.join(SEPARADOR_HARDWARE, pc.getEspecificacoesHardware()));
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao cadastrar computador: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Computador> buscarPorId(Integer numero) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_BUSCAR)) {
            pstm.setInt(1, numero); // Unboxing automático: Integer -> int
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(montarComputador(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao buscar computador: " + e.getMessage(), e);
        }
    }

    @Override
    public Collection<Computador> listarTodos() throws LanHouseException {
        List<Computador> computadores = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                computadores.add(montarComputador(rs));
            }
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao listar computadores: " + e.getMessage(), e);
        }
        return computadores;
    }

    @Override
    public boolean atualizar(Computador pc) throws LanHouseException {
        if (pc == null) {
            return false;
        }
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_ATUALIZAR)) {
            pstm.setString(1, statusParaGravar(pc));
            pstm.setString(2, String.join(SEPARADOR_HARDWARE, pc.getEspecificacoesHardware()));
            pstm.setInt(3, pc.getNumero());
            return pstm.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao atualizar computador: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deletar(Integer numero) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_DELETAR)) {
            pstm.setInt(1, numero);
            return pstm.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao deletar computador: " + e.getMessage(), e);
        }
    }

    /**
     * Mapeamento: uma linha da tabela vira a subclasse certa de Computador.
     * Todo computador nasce LIVRE; se o banco diz EM_MANUTENCAO, a transição é refeita.
     */
    private Computador montarComputador(ResultSet rs) throws SQLException, LanHouseException {
        String[] hardware = rs.getString("hardware").split(SEPARADOR_HARDWARE);
        Computador pc = ComputadorFactory.criar(rs.getString("tipo"), rs.getInt("numero"), hardware);
        if (StatusComputador.EM_MANUTENCAO.name().equals(rs.getString("status"))) {
            pc.iniciarManutencao();
        }
        return pc;
    }

    /** OCUPADO só existe com o programa aberto: no banco a máquina fica LIVRE. */
    private String statusParaGravar(Computador pc) {
        return pc.getStatus() == StatusComputador.EM_MANUTENCAO
                ? StatusComputador.EM_MANUTENCAO.name()
                : StatusComputador.LIVRE.name();
    }
}
