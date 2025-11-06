package az.edu.ada.aznexchange.rate;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "exchange_rates",
        uniqueConstraints = @UniqueConstraint(columnNames = {"rate_date", "currency"}))
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;

    @Column(length = 3, nullable = false)
    private String currency;

    @Column(name = "rate_to_azn", precision = 19, scale = 6, nullable = false)
    private BigDecimal rateToAzn;
}
