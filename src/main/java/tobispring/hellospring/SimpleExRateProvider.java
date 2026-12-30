package tobispring.hellospring;

import java.math.BigDecimal;

// 정해진 환율을 돌려주는 클래스 (네트워크 없이 동작)
public class SimpleExRateProvider {
    public BigDecimal getExRate(String currency) {
        if (currency.equals("USD")) return BigDecimal.valueOf(1000);

        throw new IllegalArgumentException("지원되지 않는 통화입니다");
    }
}
