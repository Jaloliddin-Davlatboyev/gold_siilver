package uz.pdp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import uz.pdp.enums.Role;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "profile")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Profile {

    public static final ZoneId ZONE = ZoneId.of("Asia/Tashkent");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    @NotBlank(message = "Ismingiz bo'sh bo'lmasligi kerak")
    private String fullname;

    @Column(name = "phone", unique = true, nullable = false)
    @NotBlank(message = "Telefon raqam bo'sh bo'lmasin")
    private String phone;

    @Column(name = "password", nullable = false)
    @NotBlank(message = "Parol bo'sh bo'lmasin")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Column(name = "active_until")
    private LocalDate activeUntil;

    @Builder.Default
    @Column(name = "blocked", nullable = false, columnDefinition = "boolean default false")
    private boolean blocked = false;

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    public String denyReason() {
        if (role == Role.ROLE_ADMIN) return null;
        if (blocked) return "Akkauntingiz bloklangan. Admin bilan bog'laning";
        if (activeUntil == null) return "Akkauntingiz hali faollashtirilmagan. Admin bilan bog'laning";
        if (today().isAfter(activeUntil)) return "Obuna muddati tugagan. To'lov qilish uchun admin bilan bog'laning";
        return null;
    }

    public Long daysLeft() {
        if (role == Role.ROLE_ADMIN || activeUntil == null) return null;
        return ChronoUnit.DAYS.between(today(), activeUntil);
    }

    public String status() {
        if (role == Role.ROLE_ADMIN) return "ADMIN";
        if (blocked) return "BLOCKED";
        if (activeUntil == null) return "INACTIVE";
        if (today().isAfter(activeUntil)) return "EXPIRED";
        return "ACTIVE";
    }
}
