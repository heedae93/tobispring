package tobispring.hellospring;

import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

// 외부 Web API에서 환율을 가져오는 ExRateProvider 구현
@Component   // 컴포넌트 스캔 대상: ExRateProvider 타입의 빈이 된다
public class WebApiExRateProvider implements ExRateProvider {
    @Override
    public BigDecimal getExRate(String currency) throws IOException {
        // [1번: 강의 원본 API] open.er-api.com — 현재 네트워크에서 연결이 막혀 있어 주석 처리
        // URL url = URI.create("https://open.er-api.com/v6/latest/" + currency).toURL();
        // 응답 예: {"result":"success","base_code":"USD","rates":{"KRW":1471.12,...}}
        // → ExRateData를 record ExRateData(String result, Map<String, BigDecimal> rates)로 바꾸고 아래 검사 사용
        // if (!"success".equals(data.result())) {
        //     throw new IllegalStateException("환율 정보를 가져오지 못했습니다: " + response);
        // }

        // [2번: 대체 API] Frankfurter
        URL url = URI.create("https://api.frankfurter.dev/v1/latest?from=" + currency + "&to=KRW").toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IllegalStateException("환율 정보를 가져오지 못했습니다. HTTP " + connection.getResponseCode() + " (통화: " + currency + ")");
        }

        String response;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            response = br.lines().collect(Collectors.joining());
        }

        ObjectMapper mapper = new ObjectMapper();
        ExRateData data = mapper.readValue(response, ExRateData.class);
        BigDecimal exRate = data.rates().get("KRW");
        if (exRate == null) {
            throw new IllegalStateException("응답에 KRW 환율이 없습니다: " + response);
        }
        return exRate;
    }
}
