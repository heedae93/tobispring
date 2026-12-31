package tobispring.hellospring.strategy;

import java.util.Comparator;

// 4단계에서 쓰는 "구체 전략" 클래스: 문자열 길이가 짧은 것을 앞으로
// (WebApiExRateProvider implements ExRateProvider 와 똑같은 구조)
public class LengthComparator implements Comparator<String> {
    @Override
    public int compare(String o1, String o2) {
        return o1.length() - o2.length();
    }
}
