package tobispring.hellospring.ioc;

// 제어의 역전(IoC) 맛보기: "내가 쓸 오브젝트를 누가 만들고 고르나?" + "누가 누구를 부르나?"
// (참고용으로 한 파일에 모았다. 실제 코드에서는 클래스마다 파일을 나눈다)
public class IocExample {

    // ── 공통: 커피 머신 (= ExRateProvider 역할) ─────────────────────────
    interface CoffeeMachine {
        String brew();
    }

    static class EspressoMachine implements CoffeeMachine {
        public String brew() { return "에스프레소"; }
    }

    static class DripMachine implements CoffeeMachine {
        public String brew() { return "드립 커피"; }
    }

    // ── 1. 제어권이 나에게 있다 (5장의 PaymentService와 같은 모양) ──────────
    //    쓸 머신을 내가 직접 고르고, 내가 직접 만든다
    static class SelfControlCafe {
        private final CoffeeMachine machine;

        SelfControlCafe() {
            this.machine = new EspressoMachine();   // ← 내가 고르고 내가 만든다 (바꾸려면 이 클래스를 고쳐야 함)
        }

        String order() { return "주문하신 " + machine.brew() + " 나왔습니다"; }
    }

    // ── 2. 제어권이 바깥에 있다 = 제어의 역전 (6~7장의 PaymentService와 같은 모양) ──
    //    쓸 머신을 고르지도, 만들지도 않는다. 받아서 쓰기만 한다
    static class IocCafe {
        private final CoffeeMachine machine;

        IocCafe(CoffeeMachine machine) {             // ← 바깥에서 넣어 준다 (의존관계 주입)
            this.machine = machine;
        }

        String order() { return "주문하신 " + machine.brew() + " 나왔습니다"; }
    }

    //    고르고 만드는 제어권을 가진 쪽 (= ObjectFactory 역할, 나중엔 스프링)
    static class CafeFactory {
        IocCafe cafe() { return new IocCafe(coffeeMachine()); }
        CoffeeMachine coffeeMachine() { return new DripMachine(); }   // 여기만 바꾸면 카페는 그대로
    }

    // ── 3. 누가 누구를 부르나: 라이브러리 vs 프레임워크 ──────────────────────
    //    프레임워크: 흐름(언제 무엇을 부를지)을 프레임워크가 쥐고, 내 코드를 "불러 준다"
    interface Job {
        void run();
    }

    static class MiniFramework {
        static void execute(Job myJob) {
            System.out.println("   [프레임워크] 준비");
            myJob.run();                                 // ← 프레임워크가 내 코드를 부른다
            System.out.println("   [프레임워크] 정리");
        }
    }

    public static void main(String[] args) {
        System.out.println("1. 제어권이 나에게: " + new SelfControlCafe().order());

        CafeFactory factory = new CafeFactory();
        System.out.println("2. 제어의 역전(팩토리가 골라 넣음): " + factory.cafe().order());
        System.out.println("   같은 IocCafe에 다른 머신 넣기: " + new IocCafe(new EspressoMachine()).order());

        System.out.println("3-1. 라이브러리: 내 코드가 부른다");
        String joined = String.join(", ", "아메리카노", "라떼");   // ← 내가 원할 때 내가 부른다
        System.out.println("   " + joined);

        System.out.println("3-2. 프레임워크: 프레임워크가 내 코드를 부른다");
        MiniFramework.execute(() -> System.out.println("   [내 코드] 커피 내리기"));
    }
}
