# 01. 프로젝트 시작과 JDK 설정 — "Gradle JVM"과 "toolchain"은 다르다

> 📅 2026-12-09
> 🎯 한 줄 요약: Spring Boot 프로젝트를 만들고 GitHub에 올렸다. 그런데 빌드하자마자 JDK 버전 에러가 났고, 그 원인을 파고들다가 **JDK가 두 군데에서 따로 쓰인다**는 걸 알게 됐다.

---

## 1. 이번에 한 것

- Spring Initializr로 `hellospring` 프로젝트를 만들었다.
- GitHub 저장소 `heedae93/tobispring`의 `main` 브랜치에 첫 커밋을 push했다.
- IntelliJ에서 열었더니 이런 에러가 났다.

```
JDK 1.8.0_504이(가) Gradle 9.9.3와(과) 호환되지 않습니다. JAVA_HOME 환경 변수를 수정하세요.
```

---

## 2. 코드 살펴보기

### 2-1. `build.gradle`: 프로젝트의 설계도

```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '4.2.0'
    id 'io.spring.dependency-management' version '1.1.7'
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)   // ← 내 코드는 Java 17로 컴파일한다
    }
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

- `org.springframework.boot` 플러그인: 스프링 부트 앱으로 빌드하고 실행할 수 있게 해 준다.
- `io.spring.dependency-management`: 의존성에 버전을 안 적어도 되는 이유가 이거다. 스프링 부트가 서로 잘 맞는 버전 조합을 대신 관리해 준다.
- `toolchain 17`: **내 코드를 컴파일하고 실행할 JDK**를 정한다.

### 2-2. `HellospringApplication.java`: 앱의 시작점

```java
@SpringBootApplication
public class HellospringApplication {
    public static void main(String[] args) {
        SpringApplication.run(HellospringApplication.class, args);
    }
}
```

- 평범한 `main` 메서드에서 `SpringApplication.run()`을 부르면 스프링이 시작된다.
- `@SpringBootApplication`이 "여기가 스프링 부트 앱의 기준점"이라고 알려 준다. (이 애너테이션이 내부에서 무슨 일을 하는지는 앞으로 공부할 핵심 주제다.)

### 2-3. `HellospringApplicationTests.java`: 기본 테스트

```java
@SpringBootTest
class HellospringApplicationTests {
    @Test
    void contextLoads() { }
}
```

- 메서드 안이 비어 있는데 무엇을 테스트할까? → **스프링이 에러 없이 뜨는지** 확인한다. `@SpringBootTest`가 스프링을 통째로 띄워 보고, 실패하면 테스트도 실패한다.

---

## 3. 왜 에러가 났나: JDK는 두 군데에서 쓰인다

내 첫 반응은 "`build.gradle`에 17이라고 써 있는데 왜 1.8 얘기가 나오지?"였다.

답은 **JDK가 쓰이는 자리가 두 개**라는 것이었다.

| | ① Gradle을 **실행**하는 JDK | ② 내 코드를 **컴파일**하는 JDK |
|---|---|---|
| 이름 | **Gradle JVM** | **toolchain** |
| 정하는 곳 | IntelliJ 설정 (비어 있으면 시스템 `JAVA_HOME`) | `build.gradle` |
| 내 상태 | ❌ 1.8 (시스템 JAVA_HOME) | ✅ 17 |

### 순서로 보면 명확하다

```
1. Gradle JVM(1.8)으로 Gradle 9.9.3 실행 시도
   → "Gradle 9는 JDK 17 이상 필요!" ❌ 여기서 멈춤
2. (못 감) build.gradle 읽기
3. (못 감) toolchain 17로 내 코드 컴파일
```

- `build.gradle`은 **Gradle이 읽는 파일**이다. Gradle이 먼저 떠야 읽을 수 있다.
- 그런데 Gradle도 자바 프로그램이라 실행하려면 JDK가 필요하다. 이 JDK는 `build.gradle`을 읽기 **전에** 정해져야 하니, 파일 안의 설정으로는 정할 수 없다.
- 🍳 비유: 요리책(`build.gradle`)에 "17번 화구를 써라"라고 적혀 있어도, 요리사(Gradle)가 부엌에 못 들어오면 책을 펼쳐 볼 수도 없다.

### 그럼 IntelliJ는 왜 17이 아니라 8로 Gradle을 돌렸나?

IntelliJ 안에도 JDK 설정이 **두 개 따로** 있었다.

- **Project SDK (17):** 에디터가 코드를 분석하고 자동완성하는 데 쓴다.
- **Gradle JVM (비어 있었음):** Gradle을 실행할 때 쓴다. 비어 있으면 → **시스템 `JAVA_HOME`**을 쓴다.

내 PC의 시스템 `JAVA_HOME`은 `C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot`, 즉 **JDK 8**이었다. 그래서 Gradle이 8로 실행됐다.

### 두 JDK의 버전이 같아야 할까?

아니다. Gradle JVM은 21, toolchain은 17이어도 된다. 조건은 **Gradle JVM이 Gradle 버전이 요구하는 최소 버전(Gradle 9는 17) 이상**이기만 하면 된다.

---

## 4. 왜 "Gradle JDK"가 아니라 "Gradle JVM"일까?

```
JDK (개발 도구 세트: javac 등)
 └─ JRE (실행 환경)
     └─ JVM (자바 프로그램을 실제로 돌리는 엔진)
```

- 이 설정은 "**Gradle이라는 프로그램을 어느 JVM 위에서 돌릴까**"를 정한다. Gradle을 실행하면 **Gradle Daemon**이라는 Java 프로세스(JVM)가 하나 뜨는데, 그걸 가리키는 이름이다.
- 실제로 고르는 대상은 JDK(`corretto-17.0.15` 등)다. JDK 안에 JVM이 들어 있으니까.
- 👉 **Gradle JVM ≈ Gradle 실행용 JDK**라고 이해하면 충분하다.

---

## 5. 해결: Gradle JVM 설정하는 곳

### IntelliJ에서 (추천: 이 프로젝트에만 적용된다)

1. `Ctrl + Alt + S` → **Settings** 열기
2. **Build, Execution, Deployment** → **Build Tools** → **Gradle**
3. 오른쪽 아래 **Gradle JVM** 드롭다운 → `Project SDK (17)` 또는 `corretto-17.0.15` 선택 → **OK**
4. 오른쪽 사이드바 **Gradle** 탭 → 🔄 **Reload All Gradle Projects**

> 함께 확인할 곳: **File → Project Structure (`Ctrl + Alt + Shift + S`) → Project → SDK**가 17인지 본다.

### 터미널에서 `gradlew`를 쓸 때

- 터미널에서는 IntelliJ 설정이 적용되지 않고 **시스템 `JAVA_HOME`**을 쓴다.
- 터미널에서도 빌드하려면 Windows 환경변수 `JAVA_HOME`을 17 경로(`C:\Users\USER\.jdks\corretto-17.0.15`)로 바꾸면 된다.
- ⚠️ 다만 JDK 8이 필요한 다른 프로젝트가 있다면 그쪽에 영향이 간다.

---

## 6. 스스로 묻고 답하기

**Q1. `build.gradle`에 17이라고 썼는데 왜 JDK 1.8 에러가 났지?**
→ `build.gradle`의 toolchain은 "내 코드용" JDK다. 에러는 그보다 앞 단계인 "Gradle 실행용" JDK(Gradle JVM)가 1.8이라서 났다. Gradle이 먼저 떠야 `build.gradle`을 읽을 수 있다.

**Q2. IntelliJ Project SDK가 17인데 왜 Gradle은 8로 돌았지?**
→ Project SDK와 Gradle JVM은 별개의 설정이다. Gradle JVM이 비어 있으면 시스템 `JAVA_HOME`(8)을 쓴다.

**Q3. Gradle JVM과 toolchain 버전은 같아야 하나?**
→ 아니다. Gradle JVM은 Gradle이 요구하는 최소 버전(Gradle 9 → 17) 이상이면 되고, toolchain은 내 코드에 맞게 따로 정한다.

**Q4. 왜 "JVM"이라고 부르지?**
→ Gradle을 돌리는 Java 프로세스(Gradle Daemon)를 가리키는 이름이라서다. 실제로 고르는 건 JDK다.

**Q5. `contextLoads()`는 비어 있는데 뭘 테스트하지?**
→ `@SpringBootTest`가 스프링을 통째로 띄워 본다. 에러 없이 뜨면 통과한다.

---

## 7. 핵심 정리

> 💡 **JDK는 두 자리에서 쓰인다.**
> - **Gradle JVM:** Gradle 실행용. IntelliJ 설정에서 정하고, 비어 있으면 `JAVA_HOME`을 쓴다.
> - **toolchain:** 내 코드 컴파일용. `build.gradle`에서 정한다.
>
> 버전 에러가 나면 **두 곳을 다** 확인한다.

➡️ 다음 노트: 첫 스프링 코드 작성
