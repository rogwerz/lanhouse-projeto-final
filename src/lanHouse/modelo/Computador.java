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
 * Classe Abstrata que serve como Generalização para os tipos de estações de trabalho.
 * Demonstra o uso de Arrays nativos e Encapsulamento.
 * A herança se justifica porque cada subclasse cobra o tempo de uso de uma forma
 * diferente (calcularCustoMinutos), e a Sessao usa essa regra por polimorfismo.
 */
public abstract class Computador {
    private int numero;
    private StatusComputador status;
    private String[] especificacoesHardware; // Uso de Arrays nativos do Java

    /**
     * Construtor da classe abstrata Computador.
     * @param numero Número de identificação da máquina.
     * @param specs Array contendo as peças de hardware do computador.
     * @throws LanHouseException se o número ou o hardware forem inválidos.
     */
    public Computador(int numero, String[] specs) throws LanHouseException {
        if (numero <= 0) {
            throw new LanHouseException("Erro: O numero do computador deve ser maior que zero.");
        }
        if (specs == null || specs.length == 0) {
            throw new LanHouseException("Erro: Informe o hardware do computador.");
        }
        String[] copia = specs.clone(); // Cópia: alterar o array original não afeta o computador
        for (String peca : copia) {
            if (peca == null || peca.trim().isEmpty()) {
                throw new LanHouseException("Erro: O hardware nao pode ter itens vazios.");
            }
        }
        this.numero = numero;
        this.status = StatusComputador.LIVRE;
        this.especificacoesHardware = copia;
    }

    public int getNumero() { return numero; }
    public StatusComputador getStatus() { return status; }
    public String[] getEspecificacoesHardware() { return especificacoesHardware.clone(); }

    // Não existe setStatus: o estado só muda pelos métodos abaixo, que validam a transição.

    /**
     * LIVRE -> OCUPADO. Sem modificador de acesso (visível só no pacote modelo),
     * pois quem ocupa um computador é a Sessao.
     */
    void ocupar() throws LanHouseException {
        if (status != StatusComputador.LIVRE) {
            throw new LanHouseException("Erro: Esta maquina esta ocupada ou em manutencao.");
        }
        status = StatusComputador.OCUPADO;
    }

    /**
     * OCUPADO -> LIVRE. Também restrito ao pacote: só o encerramento da Sessao libera a máquina.
     */
    void liberar() throws LanHouseException {
        if (status != StatusComputador.OCUPADO) {
            throw new LanHouseException("Erro: Esta maquina nao esta ocupada.");
        }
        status = StatusComputador.LIVRE;
    }

    /** LIVRE -> EM_MANUTENCAO. */
    public void iniciarManutencao() throws LanHouseException {
        if (status != StatusComputador.LIVRE) {
            throw new LanHouseException("Erro: Somente uma maquina livre pode entrar em manutencao.");
        }
        status = StatusComputador.EM_MANUTENCAO;
    }

    /** EM_MANUTENCAO -> LIVRE. */
    public void finalizarManutencao() throws LanHouseException {
        if (status != StatusComputador.EM_MANUTENCAO) {
            throw new LanHouseException("Erro: Esta maquina nao esta em manutencao.");
        }
        status = StatusComputador.LIVRE;
    }

    /**
     * Método Abstrato que será implementado via Polimorfismo pelas subclasses.
     * @param minutosBrutos Tempo real que o usuário permaneceu sentado jogando.
     * @return O custo convertido em minutos que será debitado do saldo do usuário.
     */
    public abstract int calcularCustoMinutos(int minutosBrutos);

    /**
     * Calcula quanto tempo real o saldo permite usar nesta máquina.
     * É o limite usado para encerrar a sessão automaticamente.
     * @param saldoMinutos Saldo atual do cliente.
     * @return Minutos reais de uso até o saldo acabar.
     */
    public abstract int calcularMinutosDisponiveis(int saldoMinutos);

    /**
     * Cada subclasse informa o próprio tipo, dispensando o uso de instanceof.
     * @return Nome do tipo para exibição.
     */
    public abstract String getTipo();

    @Override
    public String toString() {
        return String.format("PC N%d (%s) [%s] Hardware: [%s]",
                numero, getTipo(), status, String.join("] [", especificacoesHardware));
    }
}