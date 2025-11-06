package az.edu.ada.aznexchange.rate.dto;

import lombok.Data;
import java.util.Map;

@Data
public class RateResponse {
    private String base;
    private String date;
    private Map<String, Double> rates;
}
