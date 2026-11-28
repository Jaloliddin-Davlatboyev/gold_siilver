package uz.pdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.pdp.dto.ActiveUntilRequest;
import uz.pdp.dto.CreateUserRequest;
import uz.pdp.dto.ExtendRequest;
import uz.pdp.dto.UserResponse;
import uz.pdp.service.AuthService;
import uz.pdp.service.SubscriptionService;

import java.util.List;
import java.util.Map;

/** Faqat ROLE_ADMIN (siz) uchun: foydalanuvchilar, ularning obuna muddati va bloklash */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AuthService authService;
    private final SubscriptionService subscriptionService;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> users() {
        return ResponseEntity.ok(authService.listUsers());
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, String>> createUser(@Valid @RequestBody CreateUserRequest request) {
        authService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Foydalanuvchi yaratildi: " + request.phone().trim()));
    }

    /** Muddatga kun qo'shish (to'lov qilganda) */
    @PostMapping("/users/{id}/extend")
    public ResponseEntity<UserResponse> extend(@PathVariable Long id, @Valid @RequestBody ExtendRequest request) {
        return ResponseEntity.ok(subscriptionService.extend(id, request.days()));
    }

    /** Tugash sanasini aniq belgilash */
    @PutMapping("/users/{id}/active-until")
    public ResponseEntity<UserResponse> setActiveUntil(@PathVariable Long id,
                                                       @Valid @RequestBody ActiveUntilRequest request) {
        return ResponseEntity.ok(subscriptionService.setActiveUntil(id, request.date()));
    }

    @PostMapping("/users/{id}/block")
    public ResponseEntity<UserResponse> block(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.setBlocked(id, true));
    }

    @PostMapping("/users/{id}/unblock")
    public ResponseEntity<UserResponse> unblock(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.setBlocked(id, false));
    }
}
