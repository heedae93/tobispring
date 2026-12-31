package tobispring.hellospring;

// 오브젝트를 만들고, 서로 어떤 오브젝트를 사용할지 관계를 맺어 주는 일만 전담한다
public class ObjectFactory {
    public PaymentService paymentService() {
        return new PaymentService(exRateProvider());
    }

    public ExRateProvider exRateProvider() {
        return new WebApiExRateProvider();
        // return new SimpleExRateProvider();
    }
}
