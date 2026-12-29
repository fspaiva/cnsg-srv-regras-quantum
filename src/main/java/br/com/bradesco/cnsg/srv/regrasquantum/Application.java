package br.com.bradesco.cnsg.srv.regrasquantum;

import br.com.bradesco.enge.logcloud.spring.EnableLogCloud;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

import java.util.Arrays;

import static org.apache.commons.lang3.StringUtils.defaultIfBlank;


@SpringBootApplication
@EnableLogCloud
public class Application implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(Application.class);

    @Autowired
    private Environment environment;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        String activeProfile = Arrays.toString(environment.getActiveProfiles());
        String profiles = defaultIfBlank(activeProfile.replace("[]", ""), "[DEFAULT]");
        LOG.info("application-iniciada: active-profiles={}", profiles);
    }
}
