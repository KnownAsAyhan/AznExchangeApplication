package az.edu.ada.aznexchange.rate;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExchangeService {

    private final ExchangeRateRepository repo;
    private final RatesSyncService sync;

    /**
     * Convert given amount of {currency} to AZN on the given date.
     * If the rate is not in DB, it fetches from the web once and saves it.
     */
    public BigDecimal toAzn(LocalDate date, BigDecimal amount, String currency) {
        if (date == null || amount == null || currency == null || currency.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "date, amount, currency are required");
        }

        // If already AZN, just round and return
        if ("AZN".equalsIgnoreCase(currency)) {
            return amount.setScale(2, RoundingMode.HALF_UP);
        }

        String code = currency.toUpperCase();

        // Try DB first
        ExchangeRate rate = repo.findByRateDateAndCurrency(date, code)
                .orElseGet(() -> {
                    // Not found → fetch once from web and upsert, then read again
                    boolean ok = sync.fetchOneAndUpsert(date, code);
                    return ok ? repo.findByRateDateAndCurrency(date, code).orElse(null) : null;
                });

        if (rate == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Rate not found for " + code + " on " + date
            );
        }

        // amount (foreign) × rateToAzn = AZN
        return amount.multiply(rate.getRateToAzn())
                .setScale(2, RoundingMode.HALF_UP);
    }
}
