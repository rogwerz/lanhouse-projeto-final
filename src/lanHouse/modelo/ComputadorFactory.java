package lanHouse.modelo;

import lanHouse.excessoes.LanHouseException;

/**
 * Fábrica de computadores (padrão Factory, como no slide da aula).
 * Na tabela única "computador", a coluna tipo diz qual subclasse instanciar:
 * quem chama não precisa saber que existem ComputadorComum e ComputadorGamer.
 */
public final class ComputadorFactory {

    private ComputadorFactory() { }

    /**
     * @param tipo "COMUM" ou "GAMER" (valor da coluna tipo).
     * @param numero Número da máquina.
     * @param hardware Peças da máquina.
     * @return A subclasse correta de Computador.
     * @throws LanHouseException se o tipo for desconhecido ou os dados forem inválidos.
     */
    public static Computador criar(String tipo, int numero, String[] hardware) throws LanHouseException {
        switch (tipo) {
            case "COMUM":
                return new ComputadorComum(numero, hardware);
            case "GAMER":
                return new ComputadorGamer(numero, hardware);
            default:
                throw new LanHouseException("Erro: Tipo de computador desconhecido: " + tipo);
        }
    }
}
