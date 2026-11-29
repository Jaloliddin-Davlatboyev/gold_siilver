package uz.pdp.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;


public record ActiveUntilRequest(

        @NotNull(message = "Sana kiritilishi shart")
        LocalDate date
) {
}
