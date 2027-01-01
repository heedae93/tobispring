package tobispring.hellospring;

import tobispring.hellospring.exrate.WebApiExRateProvider;
import tobispring.hellospring.payment.ExRateProvider;
import tobispring.hellospring.payment.PaymentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

// 스프링 컨테이너는 싱글톤 레지스트리다: 같은 빈을 여러 번 달라고 해도 같은 오브젝트를 준다
class SingletonTest {

    @Test
    void 컨테이너에서_꺼낸_빈은_같은_오브젝트다() {
        BeanFactory beanFactory = new AnnotationConfigApplicationContext(ObjectFactory.class);

        PaymentService paymentService1 = beanFactory.getBean(PaymentService.class);
        PaymentService paymentService2 = beanFactory.getBean(PaymentService.class);

        assertThat(paymentService1).isSameAs(paymentService2);
        assertThat(beanFactory.getBean("exRateProvider", ExRateProvider.class)).isSameAs(beanFactory.getBean("exRateProvider", ExRateProvider.class));
    }

    @Test
    void 직접_new_하면_매번_다른_오브젝트다() {
        PaymentService paymentService1 = new PaymentService(new WebApiExRateProvider());
        PaymentService paymentService2 = new PaymentService(new WebApiExRateProvider());

        assertThat(paymentService1).isNotSameAs(paymentService2);
    }

    @Test
    void 컨테이너가_다르면_빈도_다른_오브젝트다() {
        BeanFactory beanFactory1 = new AnnotationConfigApplicationContext(ObjectFactory.class);
        BeanFactory beanFactory2 = new AnnotationConfigApplicationContext(ObjectFactory.class);

        assertThat(beanFactory1.getBean(PaymentService.class)).isNotSameAs(beanFactory2.getBean(PaymentService.class));
    }
}
