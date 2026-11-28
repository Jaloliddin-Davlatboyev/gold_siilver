package uz.pdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(

        @NotBlank(message = "Eski parolni kiriting")
        String oldPassword,

        @NotBlank(message = "Yangi parolni kiriting")
        @Size(min = 6, message = "Yangi parol kamida 6 ta belgi bo'lsin")
        String newPassword
) {
}
