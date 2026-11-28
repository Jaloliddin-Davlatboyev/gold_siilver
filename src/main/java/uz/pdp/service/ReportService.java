package uz.pdp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.config.security.CurrentUser;
import uz.pdp.dto.MonthSummary;
import uz.pdp.dto.MonthlyReportResponse;
import uz.pdp.dto.ProbaStat;
import uz.pdp.entity.Sale;
import uz.pdp.exception.BadRequestException;
import uz.pdp.repository.DebtPaymentRepository;
import uz.pdp.repository.DebtorRepository;
import uz.pdp.repository.SaleRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SaleRepository saleRepository;
    private final DebtPaymentRepository paymentRepository;
    private final DebtorRepository debtorRepository;
    private final CurrentUser currentUser;

    /** To'liq oylik hisobot */
    @Transactional(readOnly = true)
    public MonthlyReportResponse monthly(int year, int month) {
        Long ownerId = currentUser.id();
        YearMonth ym = toYearMonth(year, month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<Sale> sales = saleRepository.findByOwnerIdAndSaleDateBetween(ownerId, from, to);

        BigDecimal turnover = sum(sales, Sale::getTotalPrice);
        BigDecimal paidOnSales = sum(sales, Sale::getPaidAmount);
        BigDecimal debtPayments = paymentRepository.sumBetween(ownerId, from, to);

        // oldingi oy bilan solishtirish
        YearMonth prev = ym.minusMonths(1);
        BigDecimal prevTurnover = sum(
                saleRepository.findByOwnerIdAndSaleDateBetween(ownerId, prev.atDay(1), prev.atEndOfMonth()),
                Sale::getTotalPrice);

        BigDecimal changePercent = null;
        if (prevTurnover.signum() > 0) {
            changePercent = turnover.subtract(prevTurnover)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(prevTurnover, 1, RoundingMode.HALF_UP);
        }

        Map<Integer, List<Sale>> grouped = sales.stream()
                .collect(Collectors.groupingBy(Sale::getProba, TreeMap::new, Collectors.toList()));
        List<ProbaStat> byProba = new ArrayList<>();
        grouped.forEach((proba, list) -> byProba.add(new ProbaStat(
                proba, list.size(), sum(list, Sale::getGram), sum(list, Sale::getTotalPrice))));

        return new MonthlyReportResponse(
                year,
                month,
                sales.size(),
                sum(sales, Sale::getGram),
                turnover,
                paidOnSales,
                debtPayments,
                paidOnSales.add(debtPayments),
                turnover.subtract(paidOnSales),
                profit(sales),
                debtorRepository.totalDebt(ownerId),
                prevTurnover,
                changePercent,
                byProba
        );
    }

    /** Oylik aylanma bo'limi: tanlangan yilning 12 oyi (oylarni solishtirish uchun) */
    @Transactional(readOnly = true)
    public List<MonthSummary> months(int year) {
        if (year < 2000 || year > 2999) {
            throw new BadRequestException("Yil noto'g'ri: " + year);
        }
        List<Sale> all = saleRepository.findByOwnerIdAndSaleDateBetween(
                currentUser.id(), LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        Map<Integer, List<Sale>> byMonth = all.stream()
                .collect(Collectors.groupingBy(s -> s.getSaleDate().getMonthValue()));

        List<MonthSummary> result = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            List<Sale> list = byMonth.getOrDefault(m, List.of());
            result.add(new MonthSummary(m, list.size(), sum(list, Sale::getGram),
                    sum(list, Sale::getTotalPrice), profit(list)));
        }
        return result;
    }

    private BigDecimal profit(List<Sale> sales) {
        return sales.stream()
                .map(s -> s.getTotalPrice().subtract(s.getCostPerGram().multiply(s.getGram())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sum(List<Sale> sales, java.util.function.Function<Sale, BigDecimal> f) {
        return sales.stream().map(f).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private YearMonth toYearMonth(int year, int month) {
        if (year < 2000 || year > 2999 || month < 1 || month > 12) {
            throw new BadRequestException("Yil yoki oy noto'g'ri");
        }
        return YearMonth.of(year, month);
    }
}
