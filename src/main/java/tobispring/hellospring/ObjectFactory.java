package tobispring.hellospring;

import tobispring.hellospring.exrate.CachedExRateProvider;
import tobispring.hellospring.exrate.WebApiExRateProvider;
import tobispring.hellospring.payment.ExRateProvider;
import tobispring.hellospring.payment.PaymentService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 스프링 컨테이너가 읽는 "구성 정보"
// 데코레이터는 "누가 누구를 감싸는지" 연결 순서가 중요해서, 컴포넌트 스캔 대신 @Bean으로 직접 적는다
//   PaymentService → CachedExRateProvider → WebApiExRateProvider
@Configuration
public class ObjectFactory {
    @Bean
    public PaymentService paymentService() {
        return new PaymentService(cachedExRateProvider());
    }

    @Bean
    public ExRateProvider cachedExRateProvider() {
        return new CachedExRateProvider(exRateProvider());
    }

    @Bean
    public ExRateProvider exRateProvider() {
        return new WebApiExRateProvider();
    }
}
