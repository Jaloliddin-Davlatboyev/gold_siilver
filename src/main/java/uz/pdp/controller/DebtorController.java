package uz.pdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.dto.*;
import uz.pdp.service.DebtorService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debtors")
@RequiredArgsConstructor
public class DebtorController {

    private final DebtorService debtorService;

    @GetMapping
    public ResponseEntity<DebtorListResponse> getAll(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean includePaid) {
        return ResponseEntity.ok(debtorService.getAll(q, includePaid));
    }

    /** Shu telefon raqamli qarzdor bormi? Yo'q bo'lsa 204 (bo'sh javob) */
    @GetMapping("/by-phone")
    public ResponseEntity<DebtorResponse> byPhone(@RequestParam String phone) {
        DebtorResponse found = debtorService.findByPhone(phone);
        return found == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(found);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DebtorResponse> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(debtorService.getOne(id));
    }

    @PostMapping
    public ResponseEntity<DebtorResponse> create(@Valid @RequestBody DebtorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(debtorService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DebtorResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody DebtorRequest request) {
        return ResponseEntity.ok(debtorService.update(id, request));
    }

    @PostMapping("/{id}/payments")
    public ResponseEntity<DebtorResponse> pay(@PathVariable Long id,
                                              @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(debtorService.pay(id, request));
    }

    @GetMapping("/{id}/payments")
    public ResponseEntity<List<PaymentResponse>> payments(@PathVariable Long id) {
        return ResponseEntity.ok(debtorService.payments(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        debtorService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Qarzdor o'chirildi"));
    }
}
