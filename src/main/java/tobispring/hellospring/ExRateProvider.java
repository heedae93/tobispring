package tobispring.hellospring;

import java.io.IOException;
import java.math.BigDecimal;

// 환율을 제공하는 쪽이 지켜야 할 약속 (어떻게 가져오는지는 구현 클래스가 정한다)
public interface ExRateProvider {
    BigDecimal getExRate(String currency) throws IOException;
}
