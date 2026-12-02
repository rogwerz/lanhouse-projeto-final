package lanHouse.conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PADRÃO CRIACIONAL - Factory.
 * Centraliza a criação das conexões com o banco: os DAOs apenas pedem uma conexão,
 * sem saber a URL, o usuário, a senha ou o driver. Para trocar de banco,
 * só esta classe muda.
 */
public final class ConnectionFactory {

    private static final String DRIVER  = "com.mysql.cj.jdbc.Driver";
    private static final String URL     = "jdbc:mysql://localhost:3306/lanhouse";
    // Usuário criado no final do banco.sql (tem acesso só ao banco lanhouse)
    private static final String USUARIO = "lanhouse";
    private static final String SENHA   = "lanhouse123";

    // Construtor privado: a classe só tem métodos estáticos, não deve ser instanciada
    private ConnectionFactory() { }

    /**
     * Cria uma nova conexão. Quem chama deve fechá-la (try-with-resources).
     * @return Conexão aberta com o banco lanhouse.
     * @throws SQLException se o driver não estiver no projeto ou o MySQL não responder.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER); // Registra o driver, como visto em aula
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver do MySQL nao encontrado. Adicione o mysql-connector-j ao projeto.");
        }
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
