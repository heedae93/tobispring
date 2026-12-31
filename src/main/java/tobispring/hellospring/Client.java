package tobispring.hellospring;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.IOException;
import java.math.BigDecimal;

// PaymentService를 "사용"하기만 하는 쪽 (만들고 연결하는 일은 스프링 컨테이너가 한다)
public class Client {
    public static void main(String[] args) throws IOException {
        // ObjectFactory(구성 정보)를 읽어서 오브젝트를 만들고 연결하는 스프링 컨테이너
        BeanFactory beanFactory = new AnnotationConfigApplicationContext(ObjectFactory.class);
        PaymentService paymentService = beanFactory.getBean(PaymentService.class);

        Payment payment = paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7));
        System.out.println(payment);
    }
}
