package uz.pdp.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Telefon raqam bo'sh bo'lmasin") String phone,
        @NotBlank(message = "Parol bo'sh bo'lmasin") String password
) {
}
