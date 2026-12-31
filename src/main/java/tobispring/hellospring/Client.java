package tobispring.hellospring;

import java.io.IOException;
import java.math.BigDecimal;

// PaymentService를 "사용"하기만 하는 쪽 (만들고 연결하는 일은 ObjectFactory가 한다)
public class Client {
    public static void main(String[] args) throws IOException {
        ObjectFactory objectFactory = new ObjectFactory();
        PaymentService paymentService = objectFactory.paymentService();

        Payment payment = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println(payment);
    }
}
