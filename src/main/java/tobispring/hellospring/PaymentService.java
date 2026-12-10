package tobispring.hellospring;

import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

public class PaymentService {
    public Payment prepare(Long orderId, String currency, BigDecimal foreignCurrencyAmount) throws IOException {
        // 환율 가져오기
        BigDecimal exRate = getExRate(currency);

        // 금액 계산
        BigDecimal convertedAmount = foreignCurrencyAmount.multiply(exRate);
        // 유효 시간 계산
        LocalDateTime validUntil = LocalDateTime.now().plusMinutes(30);

        return new Payment(orderId, currency, foreignCurrencyAmount, exRate, convertedAmount, validUntil);
    }

    private BigDecimal getExRate(String currency) throws IOException {
        // [1번: 강의 원본 API] open.er-api.com — 현재 네트워크에서 연결이 막혀 있어 주석 처리
        // URL url = URI.create("https://open.er-api.com/v6/latest/" + currency).toURL();
        // 응답 예: {"result":"success","base_code":"USD","rates":{"KRW":1471.12,...}}
        // → ExRateData를 record ExRateData(String result, Map<String, BigDecimal> rates)로 바꾸고 아래 검사 사용
        // if (!"success".equals(data.result())) {
        //     throw new IllegalStateException("환율 정보를 가져오지 못했습니다: " + response);
        // }

        // [2번: 대체 API] Frankfurter
        URL url =URI.create("https://api.frankfurter.dev/v1/latest?from=" + currency + "&to=KRW").toURL();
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

    public static void main(String[] args) throws IOException {
        PaymentService paymentService = new PaymentService();

        System.out.println(paymentService.prepare(100L, "USD", BigDecimal.valueOf(50.7)));
    }
}
