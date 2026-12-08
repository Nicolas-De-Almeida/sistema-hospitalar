package trabalhoPratico.sistemaHospitalar.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import trabalhoPratico.sistemaHospitalar.model.enums.TipoQuarto;

public record QuartoRequest(
        @NotBlank(message = "O número do quarto é obrigatório.")
        @Pattern(regexp = "\\d{1,5}", message = "O número do quarto deve ter apenas números (até 5 dígitos).")
        String numero,

        @Min(value = 0, message = "O andar não pode ser negativo.")
        @Max(value = 99, message = "O andar deve ser no máximo 99.")
        int andar,

        @Positive(message = "A capacidade do quarto deve ser maior que zero.")
        int capacidadeMaxima,

        @NotNull(message = "O tipo do quarto é obrigatório.")
        TipoQuarto tipo) {
}