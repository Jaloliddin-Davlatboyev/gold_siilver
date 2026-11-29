package uz.pdp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.config.security.CurrentUser;
import uz.pdp.dto.*;
import uz.pdp.entity.DebtPayment;
import uz.pdp.entity.Debtor;
import uz.pdp.exception.BadRequestException;
import uz.pdp.exception.NotFoundException;
import uz.pdp.repository.DebtPaymentRepository;
import uz.pdp.repository.DebtorRepository;
import uz.pdp.util.PhoneUtil;
import uz.pdp.util.Rules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DebtorService {

    private final DebtorRepository debtorRepository;
    private final DebtPaymentRepository paymentRepository;
    private final CurrentUser currentUser;

    /** includePaid=false bo'lsa faqat qarzi bor odamlar chiqadi */
    @Transactional(readOnly = true)
    public DebtorListResponse getAll(String q, boolean includePaid) {
        List<Debtor> list = debtorRepository.search(currentUser.id(), q == null ? "" : q.trim(), includePaid);
        BigDecimal total = list.stream().map(Debtor::getDebtAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DebtorListResponse(list.stream().map(DebtorResponse::from).toList(), list.size(), total);
    }

    @Transactional(readOnly = true)
    public DebtorResponse getOne(Long id) {
        return DebtorResponse.from(find(id, currentUser.id()));
    }

    /** Shu telefon raqamli oxirgi qarz yozuvini qaytaradi (qo'shishdan oldin ogohlantirish uchun) */
    @Transactional(readOnly = true)
    public DebtorResponse findByPhone(String phone) {
        String normalized;
        try {
            normalized = PhoneUtil.normalize(phone);
        } catch (BadRequestException e) {
            return null;
        }
        Long ownerId = currentUser.id();
        // eski yozuvlar 998 bilan (12 ta raqam) saqlangan bo'lishi mumkin
        Optional<Debtor> found = debtorRepository.findFirstByOwnerIdAndPhoneOrderByIdDesc(ownerId, normalized);
        if (found.isEmpty()) {
            found = debtorRepository.findFirstByOwnerIdAndPhoneOrderByIdDesc(ownerId, "998" + normalized);
        }
        return found.map(DebtorResponse::from).orElse(null);
    }

    @Transactional
    public DebtorResponse create(DebtorRequest req) {
        Long ownerId = currentUser.id();
        String phone = PhoneUtil.normalize(req.phone());
        BigDecimal amount = req.debtAmount().setScale(2, RoundingMode.HALF_UP);
        Rules.checkAmount(amount, "Qarz summasi");
        LocalDate createdDate = req.createdDate() == null ? LocalDate.now() : Rules.checkDate(req.createdDate());

        Debtor debtor = debtorRepository.save(Debtor.builder()
                .ownerId(ownerId)
                .fullName(req.fullName().trim())
                .phone(phone)
                .debtAmount(amount)
                .note(req.note())
                .createdDate(createdDate)
                .build());
        return DebtorResponse.from(debtor);
    }

    @Transactional
    public DebtorResponse update(Long id, DebtorRequest req) {
        Long ownerId = currentUser.id();
        Debtor debtor = find(id, ownerId);
        String phone = PhoneUtil.normalize(req.phone());
        BigDecimal newAmount = req.debtAmount().setScale(2, RoundingMode.HALF_UP);
        Rules.checkMax(newAmount, "Qarz summasi");

        boolean duplicatePhone = debtorRepository.findByOwnerIdAndPhone(ownerId, phone)
                .stream()
                .anyMatch(other -> !other.getId().equals(id));
        if (duplicatePhone) {
            throw new BadRequestException("Bu telefon raqam boshqa qarzdorga tegishli: " + phone);
        }

        debtor.setFullName(req.fullName().trim());
        debtor.setPhone(phone);
        debtor.setDebtAmount(newAmount);
        debtor.setNote(req.note());
        if (req.createdDate() != null) {
            debtor.setCreatedDate(Rules.checkDate(req.createdDate()));
        }
        return DebtorResponse.from(debtorRepository.save(debtor));
    }

    @Transactional
    public DebtorResponse pay(Long id, PaymentRequest req) {
        Long ownerId = currentUser.id();
        Debtor debtor = find(id, ownerId);
        BigDecimal amount = req.amount().setScale(2, RoundingMode.HALF_UP);

        if (amount.compareTo(debtor.getDebtAmount()) > 0) {
            throw new BadRequestException("To'lov qolgan qarzdan (" + debtor.getDebtAmount() + ") oshib ketdi");
        }

        paymentRepository.save(DebtPayment.builder()
                .ownerId(ownerId)
                .debtorId(debtor.getId())
                .debtorName(debtor.getFullName())
                .debtorPhone(debtor.getPhone())
                .amount(amount)
                .paymentDate(req.paymentDate() == null ? LocalDate.now() : Rules.checkDate(req.paymentDate()))
                .note(req.note())
                .build());

        debtor.setDebtAmount(debtor.getDebtAmount().subtract(amount));
        return DebtorResponse.from(debtorRepository.save(debtor));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> payments(Long id) {
        Long ownerId = currentUser.id();
        find(id, ownerId);
        return paymentRepository.findByDebtorIdAndOwnerIdOrderByPaymentDateDescIdDesc(id, ownerId)
                .stream().map(PaymentResponse::from).toList();
    }

    @Transactional
    public void delete(Long id) {
        Debtor debtor = find(id, currentUser.id());
        if (debtor.getDebtAmount().signum() > 0) {
            throw new BadRequestException(
                    "Qarzi qolgan qarzdorni o'chirib bo'lmaydi. Qolgan qarz: " + debtor.getDebtAmount());
        }
        debtorRepository.delete(debtor);
    }

    private Debtor find(Long id, Long ownerId) {
        return debtorRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new NotFoundException("Qarzdor topilmadi: " + id));
    }
}