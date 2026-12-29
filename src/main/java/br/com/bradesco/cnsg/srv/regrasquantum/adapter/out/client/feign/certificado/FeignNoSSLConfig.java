package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.certificado;

import feign.Client;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignNoSSLConfig {

    @Bean("feignClient")
    public Client feignClient() {
        return new feign.okhttp.OkHttpClient(new OkHttpClient.Builder().build());
    }
}
