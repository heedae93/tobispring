package tobispring.hellospring;

public class PaymentService {
    public Payment prepare () {
        return new Payment();
    }

    public static void main(String[] args) {
        PaymentService paymentService = new PaymentService();
        paymentService.prepare();
        System.out.println(paymentService.prepare());
    }
}
