package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ExecucaoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ReservaMargemNovoRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import tools.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "itgQuantum", url = "${feign.client.cnsg-srv-itg-quantum.url}",
    configuration = ItgFeignConfiguration.class)
public interface ItgQuantumFeign {
    @PostMapping(value = "/api/v1/averbar", consumes = "application/json", produces = "application/json")
    JsonNode averbar(@RequestBody ReservaMargemNovoRequestDto request);

    @GetMapping(value = "/api/v1/operacoes", produces = "application/json")
    ResultadoConsultaOperacoes consultarOperacoes(@RequestParam("codConvenio") String codConvenio,
        @RequestParam("nrCpf") String nrCpf, @RequestParam("cdMatricula") String cdMatricula,
        @RequestParam(value = "codProtocolo", required = false) String codProtocolo);

    @PostMapping(value = "/api/v1/refin/averbar", consumes = "application/json", produces = "application/json")
    JsonNode refinanciar(@RequestBody ExecucaoRefin request);
}
