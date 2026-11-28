package uz.pdp.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Obuna tugash sanasini aniq belgilash */
public record ActiveUntilRequest(

        @NotNull(message = "Sana kiritilishi shart")
        LocalDate date
) {
}
