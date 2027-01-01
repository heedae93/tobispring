package tobispring.hellospring.exrate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.Map;

// Frankfurter 응답 예: {"amount":1.0,"base":"USD","date":"2026-12-09","rates":{"KRW":1319.41}}
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExRateData(String base, Map<String, BigDecimal> rates) {
}
