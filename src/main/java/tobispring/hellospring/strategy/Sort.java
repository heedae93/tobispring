package tobispring.hellospring.strategy;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// 전략 패턴 맛보기: Collections.sort()(컨텍스트)는 그대로 두고, 비교 방법(전략)만 바꿔 넣는다
public class Sort {
    public static void main(String[] args) {
        // 1단계: 전략 없이 기본 정렬 (String의 기본 순서 = 알파벳순)
        List<String> names = Arrays.asList("spring", "z", "java", "xy");
        Collections.sort(names);
        System.out.println("1. 기본(알파벳순): " + names);

        // 2단계: 익명 클래스로 전략 오브젝트를 만들어 넣기
        //        → 전략이 Comparator 인터페이스를 구현한 "오브젝트"라는 게 가장 잘 보인다
        names = Arrays.asList("spring", "z", "java", "xy");
        Collections.sort(names, new Comparator<String>() {
            @Override
            public int compare(String o1, String o2) {
                return o1.length() - o2.length();
            }
        });
        System.out.println("2. 익명 클래스(길이순): " + names);

        // 3단계: 2단계와 같은 전략을 람다로 짧게
        //        (Comparator는 메서드가 하나뿐인 인터페이스라 람다로 쓸 수 있다)
        names = Arrays.asList("spring", "z", "java", "xy");
        Collections.sort(names, (o1, o2) -> o1.length() - o2.length());
        System.out.println("3. 람다(길이순): " + names);

        // 4단계: 전략을 별도 클래스로 만들어 넣기
        //        → new PaymentService(new WebApiExRateProvider()) 와 같은 모양
        names = Arrays.asList("spring", "z", "java", "xy");
        Collections.sort(names, new LengthComparator());
        System.out.println("4. 전략 클래스(길이순): " + names);

        // 보너스: 전략만 바꾸면 결과가 바뀐다 (sort 코드는 그대로)
        names = Arrays.asList("spring", "z", "java", "xy");
        Collections.sort(names, Comparator.reverseOrder());
        System.out.println("+. 역순 전략: " + names);
    }
}
