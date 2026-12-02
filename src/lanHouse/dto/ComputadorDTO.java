package lanHouse.dto;

import java.util.List;

/**
 * DTO de um computador, usado para mostrar o status das estações.
 */
public record ComputadorDTO(int numero, String tipo, String status, List<String> hardware) {

    @Override
    public String toString() {
        return String.format("PC N%d (%s) [%s] Hardware: [%s]",
                numero, tipo, status, String.join("] [", hardware));
    }
}
