package tobispring.hellospring.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tobispring.hellospring.exrate.WebApiExRateProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Client를 실행해 눈으로 확인하던 것을, 코드가 스스로 확인하게 만든 자동 테스트
class PaymentServiceTest {

    @Test
    @DisplayName("prepare 메서드가 요구사항 3가지를 잘 충족했는지 검증")
    void prepare() throws IOException {
        // 준비 (given): 테스트할 오브젝트를 만든다
        PaymentService paymentService = new PaymentService(new WebApiExRateProvider());

        // 실행 (when): 테스트할 메서드를 호출한다
        Payment payment = paymentService.prepare(1L, "USD", BigDecimal.TEN);

        // 검증 (then): 결과가 기대와 같은지 코드로 확인한다
        // ① 환율정보를 가져온다
        assertThat(payment.getExRate()).isNotNull();

        // ② 원화 환산 금액 = 외화 금액 × 환율
        assertThat(payment.getConvertedAmount())
                .isEqualByComparingTo(payment.getExRate().multiply(payment.getForeignCurrencyAmount()));

        // ③ 원화 환산 금액의 유효 시간은 지금부터 30분 이내
        assertThat(payment.getValidUntil()).isAfter(LocalDateTime.now());
        assertThat(payment.getValidUntil()).isBefore(LocalDateTime.now().plusMinutes(30));
    }
}
