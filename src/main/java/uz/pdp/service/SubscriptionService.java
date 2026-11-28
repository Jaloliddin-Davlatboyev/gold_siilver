package uz.pdp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.dto.UserResponse;
import uz.pdp.entity.Profile;
import uz.pdp.enums.Role;
import uz.pdp.exception.BadRequestException;
import uz.pdp.exception.NotFoundException;
import uz.pdp.repository.ProfileRepository;

import java.time.LocalDate;

/** Foydalanuvchi obunasi (srok): muddat qo'shish, sanani belgilash, bloklash */
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final ProfileRepository profileRepository;

    /**
     * Muddatga kun qo'shadi.
     * Obuna hali tugamagan bo'lsa - tugash sanasidan boshlab (to'langan kunlar yo'qolmaydi),
     * tugagan yoki hali faollashtirilmagan bo'lsa - bugundan boshlab hisoblanadi.
     */
    @Transactional
    public UserResponse extend(Long id, int days) {
        Profile p = client(id);
        LocalDate today = Profile.today();
        LocalDate base = (p.getActiveUntil() != null && !p.getActiveUntil().isBefore(today))
                ? p.getActiveUntil()
                : today;
        p.setActiveUntil(base.plusDays(days));
        return UserResponse.from(profileRepository.save(p));
    }

    /** Tugash sanasini aniq belgilaydi (masalan, xatoni to'g'rilash uchun) */
    @Transactional
    public UserResponse setActiveUntil(Long id, LocalDate date) {
        if (date.isAfter(Profile.today().plusYears(10))) {
            throw new BadRequestException("Sana juda uzoq (10 yildan oshmasin)");
        }
        Profile p = client(id);
        p.setActiveUntil(date);
        return UserResponse.from(profileRepository.save(p));
    }

    @Transactional
    public UserResponse setBlocked(Long id, boolean blocked) {
        Profile p = client(id);
        p.setBlocked(blocked);
        return UserResponse.from(profileRepository.save(p));
    }

    private Profile client(Long id) {
        Profile p = profileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Foydalanuvchi topilmadi"));
        if (p.getRole() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Adminga muddat belgilab yoki uni bloklab bo'lmaydi");
        }
        return p;
    }
}
