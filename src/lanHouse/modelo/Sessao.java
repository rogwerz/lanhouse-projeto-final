/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author a
 */
package lanHouse.modelo;

import java.time.LocalDateTime;
import java.util.function.LongSupplier;
import lanHouse.excessoes.LanHouseException;

/**
 * Classe que controla o atendimento na estação.
 * Demonstra a relação de COMPOSIÇÃO/AGREGAÇÃO, unindo Usuario e Computador.
 */
public class Sessao {
    private Usuario usuario;       // Agregação de Usuario
    private Computador computador; // Agregação de Computador
    private int minutosConsumidos;
    private boolean ativa;         // Impede que a mesma sessão seja encerrada duas vezes
    private final LongSupplier relogio; // Fornece o tempo atual em milissegundos
    private final long inicio;          // Momento em que a sessão começou (usado para medir o tempo)
    // Data e hora reais, gravadas no histórico (colunas inicio e fim da tabela sessao)
    private final LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraFim;

    private static final long MILIS_POR_MINUTO = 60_000L;

    /**
     * Construtor que inicia a sessão e atualiza o estado do computador de forma automática.
     * @param usuario Cliente que efetuou o login.
     * @param computador Máquina onde o login foi feito.
     * @throws LanHouseException se faltarem dados, o cliente não tiver saldo ou a máquina não estiver livre.
     */
    public Sessao(Usuario usuario, Computador computador) throws LanHouseException {
        // nanoTime não é afetado se alguém mudar a hora do computador
        this(usuario, computador, () -> System.nanoTime() / 1_000_000);
    }

    /**
     * Permite informar outro relógio, para testar o tempo sem precisar esperar.
     * @param relogio Fonte do tempo atual em milissegundos.
     */
    public Sessao(Usuario usuario, Computador computador, LongSupplier relogio) throws LanHouseException {
        if (usuario == null || computador == null || relogio == null) {
            throw new LanHouseException("Erro: A sessao precisa de um usuario e de um computador.");
        }
        if (usuario.getSaldoMinutos() <= 0) {
            throw new LanHouseException("Erro: Cliente sem saldo. Faca uma recarga.");
        }
        computador.ocupar(); // Lança exceção se a máquina não estiver livre
        this.usuario = usuario;
        this.computador = computador;
        this.minutosConsumidos = 0;
        this.ativa = true;
        this.relogio = relogio;
        this.inicio = relogio.getAsLong();
        this.dataHoraInicio = LocalDateTime.now();
    }

    public Usuario getUsuario() { return usuario; }
    public Computador getComputador() { return computador; }
    public int getMinutosConsumidos() { return minutosConsumidos; }
    public boolean isAtiva() { return ativa; }
    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    /** @return Data e hora do encerramento, ou null enquanto a sessão está ativa. */
    public LocalDateTime getDataHoraFim() { return dataHoraFim; }

    /** Tempo total permitido pelo saldo atual. Uma recarga durante a sessão aumenta o limite. */
    public int getTempoMaximo() {
        return computador.calcularMinutosDisponiveis(usuario.getSaldoMinutos());
    }

    /** @return true se a sessão está ativa e o tempo contratado terminou. */
    public boolean isTempoEsgotado() {
        return ativa && relogio.getAsLong() - inicio >= getTempoMaximo() * MILIS_POR_MINUTO;
    }

    /** Minutos de uso medidos pelo relógio. Todo minuto iniciado é contado, até o tempo máximo. */
    private int calcularMinutosDecorridos() {
        long decorrido = relogio.getAsLong() - inicio;
        long minutos = (decorrido + MILIS_POR_MINUTO - 1) / MILIS_POR_MINUTO;
        return (int) Math.min(minutos, getTempoMaximo());
    }

    /**
     * Encerra a sessão calculando o consumo polimórfico baseado no tipo do Computador utilizado.
     * O tempo é medido pelo próprio sistema.
     * @throws LanHouseException se a sessão já foi encerrada.
     */
    public void encerrarSessao() throws LanHouseException {
        // Todas as validações acontecem antes de qualquer alteração de estado
        if (!this.ativa) {
            throw new LanHouseException("Erro: Esta sessao ja foi encerrada.");
        }

        int tempoBruto = calcularMinutosDecorridos();

        // Aplicação de Polimorfismo em tempo de execução baseado na subclasse de Computador
        this.minutosConsumidos = this.computador.calcularCustoMinutos(tempoBruto);
        
        // Validação para não deixar o saldo ficar negativo
        if (this.minutosConsumidos > this.usuario.getSaldoMinutos()) {
            this.minutosConsumidos = this.usuario.getSaldoMinutos();
        }
        
        this.usuario.deduzirMinutos(this.minutosConsumidos);
        this.computador.liberar();
        this.ativa = false;
        this.dataHoraFim = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("Sessao [usuario=%s, pc=%d, situacao=%s, minutos debitados=%d]",
                usuario.getLogin(), computador.getNumero(),
                ativa ? "ATIVA" : "ENCERRADA", minutosConsumidos);
    }
}
