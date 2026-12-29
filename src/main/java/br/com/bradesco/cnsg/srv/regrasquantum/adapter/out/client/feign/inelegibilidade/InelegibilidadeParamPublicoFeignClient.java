package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.certificado.FeignNoSSLConfig;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoResponseDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
    name = "cnsg-srv-orq-param-publico-client",
    url = "${feign.client.cnsg-srv-orq-param-publico.url}",
    configuration = FeignNoSSLConfig.class
)
public interface InelegibilidadeParamPublicoFeignClient {

    @GetMapping("${feign.client.cnsg-srv-orq-param-publico.path}")
    InelegibilidadeParamPublicoResponseDto validarInelegibilidade(@Valid @SpringQueryMap InelegibilidadeParamPublicoRequestDto paramas);

}
