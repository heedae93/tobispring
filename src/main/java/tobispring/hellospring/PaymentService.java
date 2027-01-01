package tobispring.hellospring;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component   // 컴포넌트 스캔 대상: 스프링이 찾아서 빈으로 등록한다
public class PaymentService {
    private final ExRateProvider exRateProvider;   // 타입은 인터페이스

    // 어떤 ExRateProvider를 쓸지는 밖에서 정해서 넣어 준다
    // 생성자가 하나뿐이면 스프링이 파라미터 타입(ExRateProvider)에 맞는 빈을 찾아 넣어 준다
    public PaymentService(ExRateProvider exRateProvider) {
        this.exRateProvider = exRateProvider;
    }

    public Payment prepare(Long orderId, String currency, BigDecimal foreignCurrencyAmount) throws IOException {
        // 환율 가져오기 (인터페이스의 약속만 보고 호출한다)
        BigDecimal exRate = exRateProvider.getExRate(currency);

        // 금액 계산
        BigDecimal convertedAmount = foreignCurrencyAmount.multiply(exRate);
        // 유효 시간 계산
        LocalDateTime validUntil = LocalDateTime.now().plusMinutes(30);

        return new Payment(orderId, currency, foreignCurrencyAmount, exRate, convertedAmount, validUntil);
    }
}


