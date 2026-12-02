package lanHouse.dto;

/**
 * DTO devolvido ao iniciar uma sessão: informa o saldo e quanto tempo o cliente pode usar o PC.
 * No PC gamer o tempo de uso é menor que o saldo (consome 1,5x).
 */
public record SessaoAbertaDTO(int numeroPc, String tipoPc, int saldoMinutos, int tempoMaximoMinutos) {
}
