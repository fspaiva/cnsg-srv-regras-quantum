package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg;

import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ItgFeignConfiguration {
    @Bean
    public Retryer itgRetryer() {
        return Retryer.NEVER_RETRY;
    }

    @Bean
    public ErrorDecoder itgErrorDecoder() {
        return new ErrorDecoder.Default();
    }
}
