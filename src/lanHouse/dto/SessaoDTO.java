package lanHouse.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO de uma sessão encerrada. É usado ao finalizar uma sessão e para mostrar o histórico.
 */
public record SessaoDTO(String login, int numeroPc, String tipoPc,
                        LocalDateTime inicio, LocalDateTime fim, int minutosDebitados) {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String toString() {
        return String.format("Sessao [cliente=%s, PC %d (%s), %s ate %s, minutos debitados=%d]",
                login, numeroPc, tipoPc, inicio.format(FORMATO), fim.format(FORMATO), minutosDebitados);
    }
}
