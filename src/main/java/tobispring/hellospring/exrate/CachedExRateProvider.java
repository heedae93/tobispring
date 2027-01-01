package tobispring.hellospring.exrate;

import tobispring.hellospring.payment.ExRateProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// 데코레이터: ExRateProvider를 구현하면서, 안에 다른 ExRateProvider(target)를 품고 있다
// 환율을 직접 가져오지 않고 target에게 맡긴 뒤, 결과를 일정 시간 동안 저장해 두는 "캐시" 기능만 덧붙인다
public class CachedExRateProvider implements ExRateProvider {
    private final ExRateProvider target;   // 실제로 환율을 가져오는 쪽 (무엇인지는 모른다: 인터페이스)

    private BigDecimal cachedExRate;       // 저장해 둔 환율
    private LocalDateTime cacheExpiryTime; // 저장한 환율이 유효한 시각

    public CachedExRateProvider(ExRateProvider target) {
        this.target = target;
    }

    @Override
    public BigDecimal getExRate(String currency) throws IOException {
        // 저장한 값이 없거나 유효 시간이 지났으면 target에게 새로 가져온다
        if (cachedExRate == null || cacheExpiryTime.isBefore(LocalDateTime.now())) {
            cachedExRate = this.target.getExRate(currency);
            cacheExpiryTime = LocalDateTime.now().plusSeconds(3);

            System.out.println("Cache Updated");
        }

        return cachedExRate;
    }
}
