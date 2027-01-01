package tobispring.hellospring.singleton;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import tobispring.hellospring.payment.ExRateProvider;
import tobispring.hellospring.ObjectFactory;
import tobispring.hellospring.payment.PaymentService;
import tobispring.hellospring.exrate.WebApiExRateProvider;

// 싱글톤 패턴 vs 싱글톤 레지스트리(스프링 컨테이너) 비교
// (참고용으로 한 파일에 모았다. 실제 코드에서는 클래스마다 파일을 나눈다)
public class SingletonExample {

    // ── 1. 자바의 싱글톤 패턴으로 만든 PaymentService ──────────────────────
    static class ClassicSingletonPaymentService {
        // ① 클래스가 자기 오브젝트를 static 필드에 하나만 만들어 둔다
        private static final ClassicSingletonPaymentService INSTANCE = new ClassicSingletonPaymentService();

        private final ExRateProvider exRateProvider;

        // ② 생성자가 private: 밖에서 new 할 수 없다
        //    → 밖에서 ExRateProvider를 넣어 줄 방법이 없다. 안에서 구현체를 직접 정해야 한다 (5장 이전으로 돌아감)
        //    → private 생성자라 상속도 안 된다 (하위 클래스가 부모 생성자를 부를 수 없다)
        private ClassicSingletonPaymentService() {
            this.exRateProvider = new WebApiExRateProvider();
        }

        // ③ static 메서드로 꺼낸다: 쓰는 쪽이 이 클래스 이름에 직접 의존한다
        static ClassicSingletonPaymentService getInstance() {
            return INSTANCE;
        }
    }

    public static void main(String[] args) {
        // 1. 싱글톤 패턴: 클래스가 스스로 하나만 만든다
        System.out.println("1. 싱글톤 패턴  getInstance() == getInstance() : "
                + (ClassicSingletonPaymentService.getInstance() == ClassicSingletonPaymentService.getInstance()));

        // 2. 평범한 클래스를 직접 new: 부를 때마다 새 오브젝트
        System.out.println("2. 직접 new     new == new                     : "
                + (new PaymentService(new WebApiExRateProvider()) == new PaymentService(new WebApiExRateProvider())));

        // 3. 싱글톤 레지스트리(스프링 컨테이너): 평범한 클래스인데 컨테이너가 하나만 만들어 관리한다
        BeanFactory beanFactory = new AnnotationConfigApplicationContext(ObjectFactory.class);
        System.out.println("3. 스프링 컨테이너 getBean() == getBean()       : "
                + (beanFactory.getBean(PaymentService.class) == beanFactory.getBean(PaymentService.class)));
    }
}
