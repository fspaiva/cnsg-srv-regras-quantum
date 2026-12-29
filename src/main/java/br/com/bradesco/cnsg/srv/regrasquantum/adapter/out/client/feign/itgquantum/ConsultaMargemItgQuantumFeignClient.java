package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.certificado.FeignNoSSLConfig;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumResponseDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
    name = "cnsg-srv-itg-quantum-client",
    url = "${feign.client.cnsg-srv-itg-quantum.url}",
    configuration = FeignNoSSLConfig.class
)
public interface ConsultaMargemItgQuantumFeignClient {

    @GetMapping("${feign.client.cnsg-srv-itg-quantum.path}")
    ConsultaMargemItgQuantumResponseDto consultarMargem(@Valid @SpringQueryMap ConsultaMargemItgQuantumRequestDto paramas);

}
