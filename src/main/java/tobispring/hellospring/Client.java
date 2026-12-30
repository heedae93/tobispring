package tobispring.hellospring;

import java.io.IOException;
import java.math.BigDecimal;

// PaymentService를 "사용하는 쪽"
public class Client {
    public static void main(String[] args) throws IOException {
        PaymentService paymentService = new PaymentService();

        Payment payment = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println(payment);
    }
}
