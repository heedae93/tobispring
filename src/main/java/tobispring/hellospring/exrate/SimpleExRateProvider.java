package tobispring.hellospring.exrate;

import tobispring.hellospring.payment.ExRateProvider;

import java.math.BigDecimal;

// 정해진 환율을 돌려주는 ExRateProvider 구현 (네트워크 없이 동작)
public class SimpleExRateProvider implements ExRateProvider {
    @Override
    public BigDecimal getExRate(String currency) {
        if (currency.equals("USD")) return BigDecimal.valueOf(1000);

        throw new IllegalArgumentException("지원되지 않는 통화입니다");
    }
}
