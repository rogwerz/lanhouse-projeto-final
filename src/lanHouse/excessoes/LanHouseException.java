package lanHouse.excessoes;

/**
 * Exceção customizada para capturar erros de regras de negócio e de banco de dados.
 * Garante o tratamento de exceções para que o sistema não aborte em execução.
 */
public class LanHouseException extends Exception {

    /**
     * Construtor da exceção.
     * @param msg Mensagem de erro explicativa.
     */
    public LanHouseException(String msg) {
        super(msg);
    }

    /**
     * Usado pelos DAOs para transformar uma SQLException numa LanHouseException,
     * guardando o erro original (causa).
     * @param msg Mensagem de erro explicativa.
     * @param causa Exceção original.
     */
    public LanHouseException(String msg, Throwable causa) {
        super(msg, causa);
    }
}
