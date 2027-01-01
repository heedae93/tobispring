package tobispring.hellospring;

import tobispring.hellospring.payment.Payment;
import tobispring.hellospring.payment.PaymentService;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

// PaymentService를 "사용"하기만 하는 쪽 (만들고 연결하는 일은 스프링 컨테이너가 한다)
public class Client {
    public static void main(String[] args) throws IOException, InterruptedException {
        // ObjectFactory(구성 정보)를 읽어서 오브젝트를 만들고 연결하는 스프링 컨테이너
        BeanFactory beanFactory = new AnnotationConfigApplicationContext(ObjectFactory.class);
        PaymentService paymentService = beanFactory.getBean(PaymentService.class);

        // 캐시 확인: 1, 2는 3초 안이라 저장해 둔 환율을 쓰고, 3초 기다린 뒤 3은 새로 가져온다
        Payment payment1 = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println("Payment1: " + payment1);

        Payment payment2 = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println("Payment2: " + payment2);

        TimeUnit.SECONDS.sleep(3);

        Payment payment3 = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println("Payment3: " + payment3);
    }
}
