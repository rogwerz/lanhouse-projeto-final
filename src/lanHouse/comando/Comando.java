package lanHouse.comando;

import lanHouse.excessoes.LanHouseException;

/**
 * PADRÃO COMPORTAMENTAL - Command.
 * Cada opção do menu é um objeto que sabe se executar. O menu não precisa de um
 * switch: busca o comando pelo número digitado e chama executar().
 * Por ter um único método abstrato, é uma interface funcional: um comando pode
 * ser escrito como lambda, referência a método ou classe.
 */
@FunctionalInterface
public interface Comando {
    void executar() throws LanHouseException;
}
