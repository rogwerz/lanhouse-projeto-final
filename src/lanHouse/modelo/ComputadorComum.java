/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author a
 */
package lanHouse.modelo;

import lanHouse.excessoes.LanHouseException;

/**
 * Especialização da classe Computador representando uma máquina padrão.
 */
public class ComputadorComum extends Computador {

    /**
     * Construtor que repassa os dados para a superclasse abstrata.
     */
    public ComputadorComum(int numero) throws LanHouseException {
        super(numero, new String[]{"Intel i3", "8GB RAM", "SSD 240GB"});
    }

    /** Usado ao carregar do banco: o hardware vem da coluna hardware. */
    public ComputadorComum(int numero, String[] hardware) throws LanHouseException {
        super(numero, hardware);
    }

    /**
     * Implementação Polimórfica do cálculo de custo.
     * No PC comum, 1 minuto de uso equivale exatamente a 1 minuto debitado do saldo.
     * @param minutosBrutos Tempo de uso.
     * @return Custo exato em minutos.
     */
    @Override
    public int calcularCustoMinutos(int minutosBrutos) {
        return minutosBrutos;
    }

    @Override
    public int calcularMinutosDisponiveis(int saldoMinutos) {
        return saldoMinutos; // 1 minuto de saldo = 1 minuto de uso
    }

    @Override
    public String getTipo() {
        return "COMUM";
    }
}