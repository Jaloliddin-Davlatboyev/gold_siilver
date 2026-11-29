package uz.pdp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.config.security.CurrentUser;
import uz.pdp.dto.SaleListResponse;
import uz.pdp.dto.SaleRequest;
import uz.pdp.dto.SaleResponse;
import uz.pdp.entity.Debtor;
import uz.pdp.entity.Sale;
import uz.pdp.exception.BadRequestException;
import uz.pdp.exception.NotFoundException;
import uz.pdp.repository.DebtorRepository;
import uz.pdp.repository.SaleRepository;
import uz.pdp.util.PhoneUtil;
import uz.pdp.util.Rules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(2999, 12, 31);

    private final SaleRepository saleRepository;
    private final DebtorRepository debtorRepository;
    private final CurrentUser currentUser;

    @Transactional
    public SaleResponse create(SaleRequest req) {
        Long ownerId = currentUser.id();
        String name = req.customerName().trim();
        String phone = PhoneUtil.normalize(req.customerPhone());
        LocalDate saleDate = req.saleDate() == null ? LocalDate.now() : Rules.checkDate(req.saleDate());

        BigDecimal total = calcTotal(req);
        BigDecimal paid = calcPaid(req, total);

        Sale sale = saleRepository.save(Sale.builder()
                .ownerId(ownerId)
                .customerName(name)
                .customerPhone(phone)
                .saleDate(saleDate)
                .proba(req.proba())
                .gram(req.gram())
                .pricePerGram(req.pricePerGram())
                .costPerGram(req.costPerGram())
                .totalPrice(total)
                .paidAmount(paid)
                .build());

        BigDecimal debt = total.subtract(paid);
        if (debt.signum() > 0) {
            addDebt(ownerId, name, phone, debt, saleDate);
        }

        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse update(Long id, SaleRequest req) {
        Long ownerId = currentUser.id();
        Sale sale = findSale(id, ownerId);

        String name = req.customerName().trim();
        String phone = PhoneUtil.normalize(req.customerPhone());
        LocalDate saleDate = req.saleDate() == null ? sale.getSaleDate() : Rules.checkDate(req.saleDate());
        BigDecimal total = calcTotal(req);
        BigDecimal paid = calcPaid(req, total);

        removeDebt(ownerId, sale.getCustomerPhone(), sale.getTotalPrice().subtract(sale.getPaidAmount()));

        sale.setCustomerName(name);
        sale.setCustomerPhone(phone);
        sale.setSaleDate(saleDate);
        sale.setProba(req.proba());
        sale.setGram(req.gram());
        sale.setPricePerGram(req.pricePerGram());
        sale.setCostPerGram(req.costPerGram());
        sale.setTotalPrice(total);
        sale.setPaidAmount(paid);
        saleRepository.save(sale);

        BigDecimal debt = total.subtract(paid);
        if (debt.signum() > 0) {
            addDebt(ownerId, name, phone, debt, saleDate);
        }
        return SaleResponse.from(sale);
    }

    @Transactional
    public void delete(Long id) {
        Long ownerId = currentUser.id();
        Sale sale = findSale(id, ownerId);
        removeDebt(ownerId, sale.getCustomerPhone(), sale.getTotalPrice().subtract(sale.getPaidAmount()));
        saleRepository.delete(sale);
    }

    @Transactional(readOnly = true)
    public SaleListResponse getAll(LocalDate from, LocalDate to, String q) {
        List<Sale> sales = saleRepository.search(
                currentUser.id(),
                from == null ? MIN_DATE : from,
                to == null ? MAX_DATE : to,
                q == null ? "" : q.trim()
        );

        List<SaleResponse> items = sales.stream().map(SaleResponse::from).toList();

        BigDecimal totalGram = sales.stream().map(Sale::getGram).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPrice = sales.stream().map(Sale::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPaid = sales.stream().map(Sale::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SaleListResponse(items, totalGram, totalPrice, totalPaid, totalPrice.subtract(totalPaid));
    }

    /** Umumiy summa: gramm x 1 gramm narxi. Kamida 10 000 so'm bo'lishi shart */
    private BigDecimal calcTotal(SaleRequest req) {
        BigDecimal total = req.gram().multiply(req.pricePerGram()).setScale(2, RoundingMode.HALF_UP);
        Rules.checkAmount(total, "Sotilgan summa");
        return total;
    }

    private BigDecimal calcPaid(SaleRequest req, BigDecimal total) {
        BigDecimal paid = req.paidAmount() == null ? total : req.paidAmount().setScale(2, RoundingMode.HALF_UP);
        if (paid.compareTo(total) > 0) {
            throw new BadRequestException("To'langan summa umumiy summadan (" + total + ") oshib ketdi");
        }
        return paid;
    }

    /** Har bir nasiya qarz alohida yozuv sifatida yaratiladi (eski qarzga qo'shilmaydi) */
    private void addDebt(Long ownerId, String name, String phone, BigDecimal debt, LocalDate date) {
        debtorRepository.save(Debtor.builder()
                .ownerId(ownerId)
                .fullName(name)
                .phone(phone)
                .debtAmount(debt)
                .createdDate(date == null ? LocalDate.now() : date)
                .build());
    }

    /**
     * Sotuvdan qolgan qarzni shu telefon raqam bo'yicha oxirgi qarz yozuvidan ayiradi.
     */
    private void removeDebt(Long ownerId, String phone, BigDecimal debt) {
        if (debt.signum() <= 0 || phone == null || phone.isBlank()) {
            return;
        }
        debtorRepository.findFirstByOwnerIdAndPhoneOrderByIdDesc(ownerId, phone.trim()).ifPresent(debtor -> {
            BigDecimal left = debtor.getDebtAmount().subtract(debt);
            if (left.signum() < 0) {
                throw new BadRequestException("Bu sotuvning qarzi (" + debt + ") qarzdorning hozirgi qarzidan ("
                        + debtor.getDebtAmount() + ") katta, ya'ni qarz qisman to'langan. "
                        + "Avval qarzdorlar bo'limida qarzni qo'lda to'g'rilang.");
            }
            debtor.setDebtAmount(left);
            debtorRepository.save(debtor);
        });
    }

    private Sale findSale(Long id, Long ownerId) {
        return saleRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new NotFoundException("Sotuv topilmadi: " + id));
    }
}