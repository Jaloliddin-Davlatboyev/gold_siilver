package uz.pdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Birinchi adminni yaratish (faqat baza bo'sh bo'lganda va to'g'ri SETUP_KEY bilan) */
public record SetupRequest(

        @NotBlank(message = "Ism bo'sh bo'lmasin")
        @Size(max = 100, message = "Ism 100 ta belgidan oshmasin")
        String fullName,

        @NotBlank(message = "Telefon raqam bo'sh bo'lmasin")
        @Size(max = 30, message = "Telefon raqam noto'g'ri")
        String phone,

        @NotBlank(message = "Parol bo'sh bo'lmasin")
        @Size(min = 10, max = 100, message = "Admin paroli kamida 10 ta belgi bo'lsin")
        String password,

        @NotBlank(message = "Sozlash kaliti (SETUP_KEY) kiritilishi shart")
        @Size(max = 200, message = "Sozlash kaliti noto'g'ri")
        String setupKey
) {
}
