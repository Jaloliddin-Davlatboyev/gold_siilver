package uz.pdp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Yangi do'kon egasi (foydalanuvchi) ochish uchun */
public record CreateUserRequest(

        @NotBlank(message = "Ism bo'sh bo'lmasin")
        String fullName,

        @NotBlank(message = "Telefon raqam bo'sh bo'lmasin")
        String phone,

        @NotBlank(message = "Parol bo'sh bo'lmasin")
        @Size(min = 6, message = "Parol kamida 6 ta belgi bo'lsin")
        String password,

        /** Necha kunlik obuna bilan ochilsin. Bo'sh yoki 0 bo'lsa akkaunt faollashtirilmagan holda yaratiladi. */
        @Min(value = 0, message = "Kun soni manfiy bo'lmasin")
        @Max(value = 3650, message = "Kun soni 3650 dan oshmasin")
        Integer days
) {
}
