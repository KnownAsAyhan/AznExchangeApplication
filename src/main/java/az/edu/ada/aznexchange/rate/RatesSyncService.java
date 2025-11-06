package az.edu.ada.aznexchange.rate;

import az.edu.ada.aznexchange.rate.dto.RateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RatesSyncService {
    private final RestTemplate restTemplate;
    private final ExchangeRateRepository repo;

    private static final List<String> CURRENCIES = List.of("USD", "EUR", "TRY");

    public void fetchAndUpsert(LocalDate date) {
        for (String cur : CURRENCIES) {
            fetchOneAndUpsert(date, cur);
        }
        // ensure AZN=1 exists
        repo.findByRateDateAndCurrency(date, "AZN")
                .orElseGet(() -> repo.save(
                        ExchangeRate.builder()
                                .rateDate(date).currency("AZN")
                                .rateToAzn(BigDecimal.ONE).build()
                ));
    }

     public boolean fetchOneAndUpsert(LocalDate date, String currency) {
        try {
            String url = String.format("https://api.exchangerate.host/%s?base=%s&symbols=AZN",
                    date, currency);
            RateResponse resp = restTemplate.getForObject(url, RateResponse.class);
            if (resp == null || resp.getRates() == null || !resp.getRates().containsKey("AZN")) return false;

            BigDecimal rate = BigDecimal.valueOf(resp.getRates().get("AZN"));
            ExchangeRate entity = repo.findByRateDateAndCurrency(date, currency.toUpperCase())
                    .orElse(ExchangeRate.builder().rateDate(date).currency(currency.toUpperCase()).build());
            entity.setRateToAzn(rate);
            repo.save(entity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Runs every day at 11:30 (server local time) */
    @Scheduled(cron = "0 30 11 * * *")
    public void dailyJob() {
        fetchAndUpsert(LocalDate.now());
    }
}
