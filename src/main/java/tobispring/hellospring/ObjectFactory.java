package tobispring.hellospring;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 스프링 컨테이너가 읽는 "구성 정보": 어떤 오브젝트(빈)를 만들고 어떻게 연결할지 적혀 있다
@Configuration
public class ObjectFactory {
    @Bean
    public PaymentService paymentService() {
        return new PaymentService(exRateProvider());
    }

    @Bean
    public ExRateProvider exRateProvider() {
        return new WebApiExRateProvider();
        // return new SimpleExRateProvider();
    }
}
