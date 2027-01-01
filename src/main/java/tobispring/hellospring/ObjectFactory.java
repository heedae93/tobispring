package tobispring.hellospring;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

// 스프링 컨테이너가 읽는 "구성 정보"
// @Bean 메서드 대신 @ComponentScan: 이 클래스의 패키지(tobispring.hellospring)와 하위 패키지에서
// @Component가 붙은 클래스를 찾아 빈으로 등록한다
@Configuration
@ComponentScan
public class ObjectFactory {
}
