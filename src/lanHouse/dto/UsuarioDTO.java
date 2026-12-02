package lanHouse.dto;

/**
 * DTO (Data Transfer Object) do cliente, feito com Java Record.
 * Leva para a tela só o que ela precisa mostrar: a senha fica de fora.
 */
public record UsuarioDTO(String login, int saldoMinutos) {

    @Override
    public String toString() {
        return String.format("Cliente [login=%s, saldo=%d min]", login, saldoMinutos);
    }
}
