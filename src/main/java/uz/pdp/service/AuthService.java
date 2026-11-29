package uz.pdp.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.config.security.CurrentUser;
import uz.pdp.config.security.JwtService;
import uz.pdp.dto.AuthResponse;
import uz.pdp.dto.ChangePasswordRequest;
import uz.pdp.dto.CreateUserRequest;
import uz.pdp.dto.LoginRequest;
import uz.pdp.dto.SetupRequest;
import uz.pdp.dto.UserResponse;
import uz.pdp.entity.Profile;
import uz.pdp.enums.Role;
import uz.pdp.exception.BadRequestException;
import uz.pdp.repository.ProfileRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUser currentUser;
    private final LoginAttemptService loginAttempts;
    private final SetupGuard setupGuard;

    @PersistenceContext
    private EntityManager em;

    public AuthResponse login(LoginRequest request) {
        String phone = request.phone().trim();

        loginAttempts.checkNotLocked(phone);

        Profile profile = profileRepository.findByPhone(phone).orElse(null);
        if (profile == null || !passwordEncoder.matches(request.password(), profile.getPassword())) {
            int left = loginAttempts.recordFailure(phone);
            throw new BadCredentialsException(
                    "Telefon raqam yoki parol noto'g'ri. Qolgan urinish: " + left);
        }
        loginAttempts.recordSuccess(phone);

        String denyReason = profile.denyReason();
        if (denyReason != null) {
            throw new BadCredentialsException(denyReason);
        }

        String token = jwtService.generateToken(profile.getPhone());
        return new AuthResponse(token, profile.getFullname(), profile.getRole().name());
    }


    @Transactional(readOnly = true)
    public UserResponse me() {
        return profileRepository.findById(currentUser.id())
                .map(UserResponse::from)
                .orElseThrow(() -> new BadCredentialsException("Tizimga qayta kiring"));
    }

    public List<UserResponse> listUsers() {
        return profileRepository.findAll(Sort.by("id")).stream()
                .map(UserResponse::from)
                .toList();
    }

    public void createUser(CreateUserRequest req) {
        String phone = req.phone().trim();
        if (profileRepository.findByPhone(phone).isPresent()) {
            throw new BadRequestException("Bu telefon raqamli foydalanuvchi allaqachon bor: " + phone);
        }
        LocalDate activeUntil = (req.days() != null && req.days() > 0)
                ? Profile.today().plusDays(req.days())
                : null;
        profileRepository.save(Profile.builder()
                .fullname(req.fullName().trim())
                .phone(phone)
                .password(passwordEncoder.encode(req.password()))
                .role(Role.ROLE_USER)
                .activeUntil(activeUntil)
                .build());
    }

    public boolean needsSetup() {
        return profileRepository.count() == 0;
    }

    public boolean setupEnabled() {
        return setupGuard.isEnabled();
    }

    /**
     * Birinchi admin: faqat baza bo'sh bo'lganda va to'g'ri SETUP_KEY bilan.
     * Ikki so'rov bir vaqtda kelsa ham faqat bittasi o'tadi (bazadagi advisory lock).
     */
    @Transactional
    public void createFirstAdmin(SetupRequest req) {
        if (profileRepository.count() > 0) {
            throw new BadRequestException("Tizim allaqachon sozlangan");
        }

        setupGuard.verify(req.setupKey());

        // Parallel so'rovlar navbatga turadi; tranzaksiya tugaganda qulf o'zi ochiladi
        em.createNativeQuery("select pg_advisory_xact_lock(727001)").getSingleResult();
        if (profileRepository.count() > 0) {
            throw new BadRequestException("Tizim allaqachon sozlangan");
        }

        profileRepository.save(Profile.builder()
                .fullname(req.fullName().trim())
                .phone(req.phone().trim())
                .password(passwordEncoder.encode(req.password()))
                .role(Role.ROLE_ADMIN)
                .build());
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        Profile profile = profileRepository.findById(currentUser.id())
                .orElseThrow(() -> new BadCredentialsException("Tizimga qayta kiring"));
        if (!passwordEncoder.matches(req.oldPassword(), profile.getPassword())) {
            throw new BadRequestException("Eski parol noto'g'ri");
        }
        if (req.oldPassword().equals(req.newPassword())) {
            throw new BadRequestException("Yangi parol eskisidan farq qilsin");
        }
        profile.setPassword(passwordEncoder.encode(req.newPassword()));
        profileRepository.save(profile);
    }
}
