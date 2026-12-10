# 02. PaymentService 시작: static과 this, 그리고 gradlew

> 📅 2026-12-10
> 🎯 한 줄 요약: `Payment`와 `PaymentService`를 만들었다. `main`에서 `prepare()`를 바로 부를 수 없는 이유를 파고들다가 **static에는 `this`가 없다**는 걸 이해했다. 덤으로 **gradlew의 정체**와 **돈을 `BigDecimal`로 다루는 이유**도 정리했다.

⬅️ 이전 노트: [01. 프로젝트 시작과 JDK 설정](01-프로젝트-시작과-JDK-설정.md)

---

## 1. 이번에 한 것

- 결제 정보를 담을 `Payment` 클래스를 만들었다. (아직 비어 있음)
- 결제를 준비하는 `PaymentService` 클래스와 `prepare()` 메서드를 만들었다.
- `main` 메서드에서 직접 실행해 봤다.

---

## 2. 코드 살펴보기

### 2-1. `Payment.java`

```java
public class Payment {
    private Long orderId;
    private String currency;
    private BigDecimal foreignCurrencyAmount;
    private BigDecimal exRate;
    private BigDecimal convertedAmount;
    private LocalDateTime validUntil;
}
```

- 결제 한 건의 정보를 담는다: 주문 번호, 통화, 외화 금액, 환율, 원화 환산 금액, 유효 시간.
- 금액과 환율이 전부 `BigDecimal`이다. 왜 그런지는 → **6장**.

### 2-2. `PaymentService.java`

```java
public class PaymentService {
    public Payment prepare() {
        return new Payment();
    }

    public static void main(String[] args) {
        PaymentService paymentService = new PaymentService();
        paymentService.prepare();
        System.out.println(paymentService.prepare());
    }
}
```

- `prepare()`: 결제를 준비해서 `Payment` 객체를 돌려준다. 지금은 빈 `Payment`를 새로 만들어 돌려줄 뿐이다.
- `main()`: 스프링 없이 순수 자바로 바로 실행해 보려고 넣었다.

#### 🔍 작은 발견: `prepare()`가 두 번 호출되고 있다

```java
paymentService.prepare();                          // ① 결과를 버림
System.out.println(paymentService.prepare());      // ② Payment를 또 새로 만듦
```

①의 결과는 아무도 쓰지 않고, ②에서 **새 `Payment`가 하나 더** 만들어진다. 출력이 목적이라면 한 번만 부르는 게 맞다.

```java
Payment payment = paymentService.prepare();
System.out.println(payment);
```

---

## 3. 왜 `main`에서 `prepare()`를 바로 못 부를까?

```java
public static void main(String[] args) {
    prepare();   // ❌ Non-static method 'prepare()' cannot be referenced from a static context
}
```

### 내 첫 생각: "같은 클래스 안인데 왜 안 돼?"

같은 클래스라서 되는 건 **이름 앞부분을 생략**하는 것뿐이었다. 생략해도 자바가 속으로 다시 채워 넣는다.

```java
prepare();        // 사실은 → this.prepare()
staticMethod();   // 사실은 → PaymentService.staticMethod()
```

`main` 안에서 `prepare()`를 쓰면 자바는 `this.prepare()`로 채우려 한다. 그런데 **static 메서드에는 `this`가 없다.** 그래서 에러가 난다.

👉 **"같은 클래스냐"(이름 생략 가능 여부)**와 **"객체가 있냐"(`this` 존재 여부)**는 별개의 문제다.

### 인스턴스 메서드 vs static 메서드

| | `prepare()` (인스턴스 메서드) | `main()` (static 메서드) |
|---|---|---|
| 누구의 것? | **객체 하나하나**의 것 | **클래스**의 것 |
| 호출 조건 | `new`로 **객체가 있어야** 함 | 클래스만 있으면 됨 |
| `this` | 있음 | **없음** |

자바는 프로그램을 시작할 때 **객체를 하나도 만들지 않고** `PaymentService.main()`을 바로 부른다. 그래서 `main`은 static이어야 하고, 그 안에는 `this`가 없다.

### 4가지 경우로 정리

| 어디서 → 무엇을 | 가능? | 이유 |
|---|---|---|
| 인스턴스 → 인스턴스 | ✅ | `this.xxx()`로 채워짐 |
| 인스턴스 → static | ✅ | `클래스명.xxx()`로 채워짐 |
| static → static | ✅ | `클래스명.xxx()`로 채워짐 |
| **static → 인스턴스** | ❌ | 채울 `this`가 **없음** |

### 그래서 해결은: 객체를 먼저 만든다

```java
PaymentService paymentService = new PaymentService();  // 1. 객체 생성
paymentService.prepare();                              // 2. 그 객체로 호출 ✅
```

---

## 4. `this`는 인스턴스 레벨에서만 존재한다

`this`는 **"지금 이 메서드를 실행하고 있는 객체 자신"**을 가리킨다.

```java
PaymentService a = new PaymentService();
PaymentService b = new PaymentService();

a.prepare();               // prepare 안의 this = a
b.prepare();               // prepare 안의 this = b
PaymentService.main(...);  // this = ??? → 어떤 객체로도 부르지 않았으니 없음
```

`this`는 **"누구로 불렀냐"**에 따라 정해진다. static은 객체 없이 클래스로 부르니 가리킬 대상이 없다.

| 위치 | `this` 사용 |
|---|---|
| 인스턴스 메서드 | ✅ |
| 생성자 | ✅ (지금 만들어지고 있는 객체) |
| 인스턴스 필드 초기화 식 | ✅ |
| **static 메서드** (`main` 포함) | ❌ |
| **static 블록, static 필드 초기화 식** | ❌ |

---

## 5. gradlew는 뭘까?

01 노트에서 Gradle과 JDK 관계는 이해했는데, 프로젝트에 있는 `gradlew`가 뭔지 궁금했다.

### 5-1. 정체: Gradle Wrapper

- **Gradle:** 빌드 도구 **본체**다.
- **gradlew:** 그 본체를 **대신 찾아서 실행해 주는 심부름꾼**(스크립트)이다.

👉 PC에 Gradle을 설치하지 않아도 **프로젝트가 정한 버전의 Gradle을 알아서 받아 와서 실행**해 준다.

### 5-2. gradlew가 없으면 Gradle도 없나? → 아니다

Gradle을 내 PC에 넣는 방법이 두 가지일 뿐이다.

| 방법 | Gradle 본체를 어떻게 구하나 | 실행 명령 |
|---|---|---|
| ① 직접 설치 | 내가 Gradle 사이트에서 받아 설치 | `gradle build` |
| ② Wrapper 사용 | `gradlew`가 정해진 버전을 **자동으로** 받아 옴 | `./gradlew build` |

- gradlew만 있음 → ✅ 빌드 가능 ← **지금 내 상황**
- 설치한 Gradle만 있음 → ✅ 빌드 가능
- 둘 다 없음 → ❌ 빌드 불가

### 5-3. 프로젝트에 있는 Wrapper 파일들

```
hellospring/
├── gradlew                        ← Mac/Linux용 실행 스크립트
├── gradlew.bat                    ← Windows용 실행 스크립트
└── gradle/wrapper/
    ├── gradle-wrapper.jar         ← 실제로 Gradle을 받고 실행하는 작은 프로그램
    └── gradle-wrapper.properties  ← 어떤 버전을 쓸지 적힌 설정
```

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.9.3-bin.zip
```

👉 01 노트 에러 메시지의 **"Gradle 9.9.3"은 바로 여기서 정해진 것**이었다.

### 5-4. gradlew는 설치하나? → 아니다, 프로젝트에 들어 있는 파일이다

- Spring Initializr로 프로젝트를 만들 때 **자동으로 생성**됐다.
- Git에 커밋돼 있어서 `git clone`만 해도 따라온다.
- gradlew가 없는 프로젝트라면, Gradle이 설치된 상태에서 `gradle wrapper`를 **한 번** 실행하면 만들어진다.
- 버전을 바꾸고 싶으면 `./gradlew wrapper --gradle-version 9.9.3`처럼 실행한다. 그러면 properties의 `distributionUrl`이 바뀐다.

### 5-5. gradlew는 Gradle을 어떻게 설치하나? → 지가 알아서

설치 명령은 따로 없다. **gradlew가 처음 실행되는 순간** 자동으로 받는다.
- 터미널에서 `./gradlew build`(Windows는 `gradlew.bat build`)를 실행할 때
- IntelliJ에서 프로젝트를 열거나 Gradle Reload를 할 때 (IntelliJ도 내부에서 gradlew를 쓴다)

```
gradlew 실행
 → gradle-wrapper.jar가 properties를 읽음 (9.9.3)
 → C:\Users\USER\.gradle\wrapper\dists\ 에 9.9.3이 있나?
    ├─ 없음 → 다운로드 → 압축 해제 → 실행
    └─ 있음 → 바로 실행 (두 번째부터는 다운로드 없음)
```

실제로 내 PC를 확인해 보니 이미 받아져 있었다.

```
C:\Users\USER\.gradle\wrapper\dists\
├── gradle-7.5-bin
├── gradle-8.7-bin
├── ...
└── gradle-9.9.3-bin          ← 이 프로젝트용
    └── gradle-9.9.3/         ← 압축 푼 Gradle 본체
```

- 01 노트 상황에서도 **9.9.3은 이미 자동으로 받아졌다.** 다만 그걸 돌릴 JDK(Gradle JVM)가 8이라 실행 단계에서 막힌 것이다.
- 여러 버전이 쌓여 있는 건 예전 프로젝트들이 각자 다른 버전을 요구했기 때문이다.

### 5-6. 왜 gradlew를 쓰나

- **버전 통일:** 팀원이나 CI 서버 모두 프로젝트에 적힌 버전으로 빌드한다.
- **설치 불필요:** clone 후 바로 `./gradlew build`를 하면 된다.
- ⚠️ 단, **JDK는 따로 있어야 한다.** Gradle도 자바 프로그램이니까. (→ 01 노트의 Gradle JVM 문제)

---

## 6. 돈은 왜 `BigDecimal`일까? (`Integer` vs `double` vs `BigDecimal`)

`Payment`가 하는 일은 **"소수점 있는 외화 금액 × 소수점 있는 환율"**이다.

```java
private BigDecimal foreignCurrencyAmount;  // 외화 금액 (예: 50.25 USD)
private BigDecimal exRate;                 // 환율     (예: 1384.52)
private BigDecimal convertedAmount;        // 원화 환산 금액 = 외화 금액 × 환율
```

이 계산을 기준으로 세 타입을 비교해 봤다.

### 6-1. `Integer`: 정수만 다룬다

**특징**
- 정수만 저장한다. 범위는 약 **-21억 ~ +21억**이다.
- 빠르고, 정수 범위 안에서는 오차가 없다.

**한계**
```java
Integer amount = 50.25;     // ❌ 컴파일 에러: 소수점을 못 담음
Integer exRate = 1384.52;   // ❌ 환율도 못 담음
```
- **소수점을 표현할 수 없다.** 달러에는 센트가 있고, 환율은 거의 항상 소수다.
- 억지로 정수로 바꾸면(5025센트처럼) 단위 변환을 사람이 관리해야 해서 실수하기 쉽다.
- **오버플로우:** 21억을 넘으면 에러 없이 **음수로 뒤집힌다.**
  ```java
  int max = Integer.MAX_VALUE;   // 2147483647
  max + 1;                       // -2147483648 😱 (에러도 안 남)
  ```

👉 소수가 필요한 환율 계산에는 아예 못 쓴다.

### 6-2. `double`: 소수는 되지만 오차가 생긴다

**특징**
- 소수점을 다룰 수 있고 범위도 매우 넓다.
- `+`, `*` 같은 연산자를 그대로 쓸 수 있고 빠르다.

**한계: 근본적으로 부정확하다**
```java
System.out.println(0.1 + 0.2);   // 0.30000000000000004 😱
System.out.println(1.1 * 3);     // 3.3000000000000003
0.1 + 0.2 == 0.3                 // false 😱
```
- `double`은 숫자를 **2진수**로 저장한다. 그런데 `0.1` 같은 10진수 소수는 2진수로 **딱 떨어지게 표현할 수 없다.** 1/3을 10진수로 쓰면 0.3333...이 끝나지 않는 것과 같은 원리다.
- 저장하는 순간 아주 작은 오차가 생기고, 계산할수록 쌓인다.
- 한 건에서는 사소해 보여도, **수백만 건이 쌓이거나 반올림 경계에 걸리면 1원 단위로 틀어질 수 있다.** 돈에서는 1원도 틀리면 안 된다.

👉 "대략 맞으면 되는" 과학 계산에는 좋지만, 돈에는 쓰면 안 된다.

### 6-3. `BigDecimal`: 10진수를 정확하게 다룬다 ✅

**특징**
- 숫자를 **10진수 그대로** 저장한다. `0.1`은 정말로 `0.1`이다.
- 자릿수 제한이 사실상 없다. 오버플로우 걱정이 없다.
- **반올림 방식을 내가 직접 정한다.** 금융에서는 이게 중요하다.

```java
BigDecimal a = new BigDecimal("0.1");
BigDecimal b = new BigDecimal("0.2");
a.add(b);                                    // 0.3 ✅

BigDecimal amount = new BigDecimal("50.25");
BigDecimal exRate = new BigDecimal("1384.52");
amount.multiply(exRate);                     // 69572.1300 ✅
```

**한계와 주의할 점**
1. **코드가 길다.** `+ - * /` 대신 `add()`, `subtract()`, `multiply()`, `divide()` 메서드를 써야 한다.
2. **느리다.** 객체로 계산하니 `double`보다 훨씬 느리다. 다만 결제 계산에서는 체감되지 않는 수준이다.
3. **불변(immutable)이다.** 계산 결과를 꼭 다시 받아야 한다.
   ```java
   amount.add(BigDecimal.ONE);            // ❌ amount는 그대로 (결과를 버림)
   amount = amount.add(BigDecimal.ONE);   // ✅
   ```
4. **⚠️ `double`로 만들면 오차가 그대로 들어온다.**
   ```java
   new BigDecimal(0.1);     // 0.1000000000000000055511151231257827... 😱
   new BigDecimal("0.1");   // 0.1 ✅ 문자열로 만들거나
   BigDecimal.valueOf(0.1); // 0.1 ✅ valueOf를 쓴다
   ```
5. **나눗셈은 반올림 규칙을 정해 줘야 한다.** 정하지 않았는데 결과가 끝없는 소수면 예외가 난다.
   ```java
   BigDecimal.ONE.divide(new BigDecimal("3"));                           // ❌ ArithmeticException
   BigDecimal.ONE.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);  // ✅ 0.33
   ```
6. **값을 비교할 때는 `equals`가 아니라 `compareTo`를 쓴다.** `equals`는 소수 자릿수까지 같아야 같다고 본다.
   ```java
   new BigDecimal("2.0").equals(new BigDecimal("2.00"));          // false 😱
   new BigDecimal("2.0").compareTo(new BigDecimal("2.00")) == 0;  // true ✅
   ```

👉 불편함은 있지만 **정확함이 무엇보다 중요한 돈 계산에는 사실상 표준**이다.

### 6-4. 한눈에 비교

| | `Integer` | `double` | `BigDecimal` |
|---|---|---|---|
| 소수점 | ❌ | ✅ | ✅ |
| 정확도 | 정확 (정수만) | ❌ **2진수 오차** | ✅ **10진수 그대로 정확** |
| 범위 | 약 ±21억 (넘으면 뒤집힘) | 매우 넓음 | 사실상 무제한 |
| 반올림 제어 | - | ❌ | ✅ 직접 지정 |
| 사용 편의 | `+ * /` | `+ * /` | `add()`, `multiply()` |
| 속도 | 빠름 | 빠름 | 느림 |
| 어울리는 곳 | 개수, 수량 | 과학·통계 계산 | **돈, 환율** |

### 6-5. 덤: `orderId`는 왜 `Long`일까?

주문 번호는 **소수가 필요 없는 식별자**다. 다만 주문이 쌓이면 21억을 넘을 수 있어서 `Integer`(약 21억)보다 범위가 훨씬 넓은 `Long`(약 922경)을 쓴다.

---

## 7. 스스로 묻고 답하기

**Q1. 같은 클래스 안인데 `main`에서 `prepare()`를 왜 바로 못 부르지?**
→ 생략된 `prepare()`는 사실 `this.prepare()`다. 그런데 static인 `main`에는 `this`가 없다. 같은 클래스라서 되는 건 이름 생략뿐이고, 객체가 필요한 건 그대로다.

**Q2. 그럼 `main`에서 `prepare()`를 쓰려면?**
→ `new PaymentService()`로 객체를 먼저 만들고, 그 객체로 호출한다.

**Q3. `this`는 어디서 쓸 수 있지?**
→ 객체가 있는 곳(인스턴스 메서드, 생성자, 인스턴스 필드 초기화)에서만 쓸 수 있다. static에서는 쓸 수 없다.

**Q4. 왜 `main`은 static이어야 하지?**
→ 자바가 프로그램을 시작할 때는 아직 객체가 하나도 없다. 그래서 객체 없이 클래스로 바로 부를 수 있어야 한다.

**Q5. gradlew가 없으면 Gradle도 못 쓰나?**
→ 아니다. Gradle을 직접 설치해서 `gradle` 명령으로 쓸 수 있다. gradlew는 설치 없이 정해진 버전을 쓰게 해 주는 편의 도구다.

**Q6. gradlew는 어떻게 설치하지?**
→ 설치하는 게 아니라 프로젝트에 포함된 파일이다. Initializr가 만들어 줬고, 없으면 `gradle wrapper`로 만든다.

**Q7. gradlew는 Gradle을 언제, 어디에 받지?**
→ 처음 실행될 때 `gradle-wrapper.properties`에 적힌 버전을 받아서 `~/.gradle/wrapper/dists/`에 넣어 두고, 다음부터는 재사용한다.

**Q8. `prepare()`를 두 번 부르는 코드에 무슨 문제가 있지?**
→ 첫 번째 결과는 버려지고, 출력할 때 `Payment`가 하나 더 만들어진다. 변수에 받아서 한 번만 쓰는 게 맞다.

**Q9. 금액과 환율에 왜 `Integer`를 안 쓰지?**
→ 소수점을 담을 수 없다. 원화로 환산하면 금액이 커져서 21억을 넘으면 음수로 뒤집히는 오버플로우 위험도 있다.

**Q10. 그럼 소수가 되는 `double`은 왜 안 되지?**
→ 2진수로 저장해서 `0.1` 같은 10진수 소수를 정확히 못 담는다. `0.1 + 0.2`가 `0.30000000000000004`가 된다. 돈에서는 1원도 틀리면 안 된다.

**Q11. `BigDecimal`을 쓸 때 주의할 점은?**
→ ① `new BigDecimal(0.1)` 대신 `"0.1"` 문자열이나 `valueOf`로 만든다. ② 불변이라 결과를 다시 받는다. ③ 나눗셈엔 반올림 규칙을 정해 준다. ④ 비교는 `compareTo`로 한다.

**Q12. `orderId`는 왜 `Long`이지?**
→ 소수가 필요 없는 식별자인데, 주문이 쌓이면 `Integer` 범위(약 21억)를 넘을 수 있어서다.

---

## 8. 핵심 정리

> 💡 **static에는 `this`가 없다.**
> - 같은 클래스 안에서 이름을 생략해도 인스턴스 메서드에는 결국 `this.`가 붙는다.
> - static에서 인스턴스 메서드를 쓰려면 **`new`로 객체를 먼저 만든다.**
>
> 💡 **gradlew = 프로젝트가 정한 Gradle 버전을 보장하는 실행기다.**
> - 처음 실행할 때 Gradle을 알아서 받아 온다 (`~/.gradle/wrapper/dists/`).
> - 하지만 그걸 돌릴 **JDK는 따로 필요하다.**
>
> 💡 **돈은 `BigDecimal`이다.**
> - `Integer`는 소수를 못 담고, `double`은 2진수라 오차가 생긴다.
> - `BigDecimal`은 불편하고 느리지만 10진수를 정확하게 다루고 반올림을 내가 정한다.

➡️ 다음 노트: (다음 소스 추가 후)
