package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.certificado;

import com.sun.net.httpserver.HttpServer;
import feign.Client;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class FeignNoSSLConfigTest {

    @Test
    void deveUsarOkHttpParaExecutarRequisicaoFeign() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/teste", exchange -> {
            byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        try {
            new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FeignAutoConfiguration.class))
                .withUserConfiguration(FeignNoSSLConfig.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(Client.class);
                    Client client = context.getBean(Client.class);
                    assertThat(client).isInstanceOf(feign.okhttp.OkHttpClient.class);
                    Request request = Request.create(Request.HttpMethod.GET,
                        "http://127.0.0.1:" + server.getAddress().getPort() + "/teste",
                        Map.of(), null, StandardCharsets.UTF_8);
                    assertThatCode(() -> {
                        try (Response response = client.execute(request, new Request.Options())) {
                            assertThat(response.status()).isEqualTo(200);
                            assertThat(new String(response.body().asInputStream().readAllBytes(),
                                StandardCharsets.UTF_8)).isEqualTo("ok");
                        }
                    }).doesNotThrowAnyException();
                });
        } finally {
            server.stop(0);
        }
    }
}
