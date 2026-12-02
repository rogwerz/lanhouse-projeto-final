package lanHouse.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lanHouse.conexao.ConnectionFactory;
import lanHouse.dto.SessaoDTO;
import lanHouse.excessoes.LanHouseException;
import lanHouse.modelo.Sessao;

/**
 * DAO do histórico de sessões (tabela sessao).
 * Não implementa o GenericDAO porque o histórico só é gravado e consultado:
 * uma sessão encerrada não é alterada nem volta a ser uma Sessao ativa
 * (criar uma Sessao ocuparia o computador). Por isso a consulta devolve
 * diretamente DTOs, montados com um JOIN entre sessao e computador.
 */
public class SessaoDAO {

    private static final String SQL_INSERIR =
            "INSERT INTO sessao (login, numero_pc, inicio, fim, minutos_debitados) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR_POR_LOGIN =
            "SELECT s.login, s.numero_pc, c.tipo, s.inicio, s.fim, s.minutos_debitados "
            + "FROM sessao s JOIN computador c ON c.numero = s.numero_pc "
            + "WHERE s.login = ? ORDER BY s.inicio";

    /**
     * Grava uma sessão já encerrada no histórico.
     * @param sessao Sessão encerrada (com data de fim).
     */
    public void inserir(Sessao sessao) throws LanHouseException {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_INSERIR)) {
            pstm.setString(1, sessao.getUsuario().getLogin());
            pstm.setInt(2, sessao.getComputador().getNumero());
            // setObject aceita LocalDateTime (coluna DATETIME), como visto em aula com LocalDate
            pstm.setObject(3, sessao.getDataHoraInicio());
            pstm.setObject(4, sessao.getDataHoraFim());
            pstm.setInt(5, sessao.getMinutosConsumidos());
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao gravar o historico: " + e.getMessage(), e);
        }
    }

    /**
     * @param login Cliente cujo histórico será consultado.
     * @return Sessões do cliente, da mais antiga para a mais recente.
     */
    public List<SessaoDTO> listarPorLogin(String login) throws LanHouseException {
        List<SessaoDTO> historico = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement pstm = con.prepareStatement(SQL_LISTAR_POR_LOGIN)) {
            pstm.setString(1, login);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    historico.add(new SessaoDTO(
                            rs.getString("login"),
                            rs.getInt("numero_pc"),
                            rs.getString("tipo"),
                            rs.getObject("inicio", LocalDateTime.class),
                            rs.getObject("fim", LocalDateTime.class),
                            rs.getInt("minutos_debitados")));
                }
            }
        } catch (SQLException e) {
            throw new LanHouseException("Erro no banco ao consultar o historico: " + e.getMessage(), e);
        }
        return historico;
    }
}
