package az.edu.ada.aznexchange.rate;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {
    Optional<ExchangeRate> findByRateDateAndCurrency(LocalDate rateDate, String currency);
}
