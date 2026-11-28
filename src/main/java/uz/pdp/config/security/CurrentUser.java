package uz.pdp.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.pdp.entity.Profile;
import uz.pdp.repository.ProfileRepository;

/** Hozir tizimga kirgan foydalanuvchining ID sini beradi (token ichidagi telefon orqali) */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final ProfileRepository profileRepository;

    public Long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new BadCredentialsException("Tizimga qayta kiring");
        }
        return profileRepository.findByPhone(auth.getName())
                .map(Profile::getId)
                .orElseThrow(() -> new BadCredentialsException("Tizimga qayta kiring"));
    }
}
