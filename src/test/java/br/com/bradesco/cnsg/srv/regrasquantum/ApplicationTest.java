package br.com.bradesco.cnsg.srv.regrasquantum;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class ApplicationTest {

    @Test
    void mainDelegatesToSpringApplication() {
        try (var springApplication = mockStatic(SpringApplication.class)) {
            Application.main(new String[]{"--spring.main.web-application-type=none"});
            springApplication.verify(() -> SpringApplication.run(
                Application.class, new String[]{"--spring.main.web-application-type=none"}));
        }
    }
}
