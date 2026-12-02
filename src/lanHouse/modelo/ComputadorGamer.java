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
 * Especialização da classe Computador representando uma máquina de alto desempenho.
 */
public class ComputadorGamer extends Computador {

    /**
     * Construtor que configura especificações avançadas para a máquina gamer.
     */
    public ComputadorGamer(int numero) throws LanHouseException {
        super(numero, new String[]{"Intel i7", "32GB RAM", "RTX 4060", "SSD 1TB"});
    }

    /** Usado ao carregar do banco: o hardware vem da coluna hardware. */
    public ComputadorGamer(int numero, String[] hardware) throws LanHouseException {
        super(numero, hardware);
    }

    /**
     * Implementação Polimórfica do cálculo de custo.
     * Por ser uma máquina premium, o consumo de créditos é acelerado (fator de 1.5x).
     * @param minutosBrutos Tempo de uso.
     * @return Custo acrescido em 50% sobre o tempo gasto.
     */
    @Override
    public int calcularCustoMinutos(int minutosBrutos) {
        return (int) (minutosBrutos * 1.5);
    }

    @Override
    public int calcularMinutosDisponiveis(int saldoMinutos) {
        // Primeiro minuto em que o custo (1.5x) alcança o saldo, arredondando para cima
        return (int) Math.ceil(saldoMinutos / 1.5);
    }

    @Override
    public String getTipo() {
        return "GAMER";
    }
}