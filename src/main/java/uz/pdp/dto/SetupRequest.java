package uz.pdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Birinchi adminni yaratish (faqat baza bo'sh bo'lganda) */
public record SetupRequest(

        @NotBlank(message = "Ism bo'sh bo'lmasin")
        String fullName,

        @NotBlank(message = "Telefon raqam bo'sh bo'lmasin")
        String phone,

        @NotBlank(message = "Parol bo'sh bo'lmasin")
        @Size(min = 6, message = "Parol kamida 6 ta belgi bo'lsin")
        String password
) {
}
