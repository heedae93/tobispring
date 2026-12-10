package tobispring.hellospring;

import java.io.IOException;
import java.math.BigDecimal;

// PaymentService를 "사용하는 쪽" (어떤 환율 방식을 쓸지 여기서 고른다)
public class Client {
    public static void main(String[] args) throws IOException {
        PaymentService paymentService = new WebApiExRatePaymentService();
        // PaymentService paymentService = new SimpleExRatePaymentService();

        Payment payment = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println(payment);
    }
}
