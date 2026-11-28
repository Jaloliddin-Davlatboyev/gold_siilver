package uz.pdp.dto;

import uz.pdp.entity.Profile;

import java.time.LocalDate;

/** Admin uchun foydalanuvchilar ro'yxati (parol hech qachon qaytarilmaydi) */
public record UserResponse(
        Long id,
        String fullName,
        String phone,
        String role,
        LocalDate activeUntil,
        Long daysLeft,
        boolean blocked,
        String status
) {
    public static UserResponse from(Profile p) {
        return new UserResponse(
                p.getId(),
                p.getFullname(),
                p.getPhone(),
                p.getRole().name(),
                p.getActiveUntil(),
                p.daysLeft(),
                p.isBlocked(),
                p.status()
        );
    }
}
