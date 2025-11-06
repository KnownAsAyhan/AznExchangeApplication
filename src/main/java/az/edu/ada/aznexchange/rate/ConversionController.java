package az.edu.ada.aznexchange.rate;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ConversionController {

    private final ExchangeService service;
    private final RatesSyncService ratesSyncService;

    @GetMapping("/api/convert")
    public Map<String, Object> convert(
            @RequestParam LocalDate date,
            @RequestParam BigDecimal amount,
            @RequestParam String currency
    ) {
        BigDecimal azn = service.toAzn(date, amount, currency);
        return Map.of(
                "date", date,
                "currency", currency.toUpperCase(),
                "amount", amount,
                "convertedTo", "AZN",
                "azn", azn
        );
    }

    @GetMapping("/api/sync")
    public Map<String, Object> sync(@RequestParam LocalDate date) {
        ratesSyncService.fetchAndUpsert(date);
        return Map.of("status", "ok", "syncedDate", date);
    }

    @GetMapping("/api/ping")
    public Map<String, String> ping() {
        return Map.of("status", "ok");
    }
}
