package uz.pdp.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import uz.pdp.entity.Profile;
import uz.pdp.repository.ProfileRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final ProfileRepository profileRepository;

    /** Bizda "username" o'rnida telefon raqam ishlatiladi */
    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        Profile profile = profileRepository.findByPhone(phone)
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi: " + phone));

        return new User(
                profile.getPhone(),
                profile.getPassword(),
                List.of(new SimpleGrantedAuthority(profile.getRole().name()))
        );
    }
}
