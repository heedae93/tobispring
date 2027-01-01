package tobispring.hellospring.payment;

import java.io.IOException;
import java.math.BigDecimal;

// 환율을 제공하는 쪽이 지켜야 할 약속 (어떻게 가져오는지는 구현 클래스가 정한다)
// 이 인터페이스는 "사용하는 쪽"(PaymentService)이 필요로 하는 기능을 정한 것이라 payment 패키지에 둔다
// 구현 클래스들(exrate 패키지)이 이 인터페이스에 의존한다 → 의존 방향: exrate → payment
public interface ExRateProvider {
    BigDecimal getExRate(String currency) throws IOException;
}
