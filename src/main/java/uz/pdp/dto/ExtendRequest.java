package uz.pdp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Obunaga necha kun qo'shish */
public record ExtendRequest(

        @NotNull(message = "Kun soni kiritilishi shart")
        @Min(value = 1, message = "Kun soni kamida 1 bo'lsin")
        @Max(value = 3650, message = "Kun soni 3650 dan oshmasin")
        Integer days
) {
}
