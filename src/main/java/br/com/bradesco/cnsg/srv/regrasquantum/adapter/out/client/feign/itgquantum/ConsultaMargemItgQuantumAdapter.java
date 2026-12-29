package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.ConsultaMargemItgQuantumMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.itgquantum.ConsultaMargemItgQuantumPort;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
public class ConsultaMargemItgQuantumAdapter implements ConsultaMargemItgQuantumPort {

    private final ConsultaMargemItgQuantumMapper mapper;
    private final ConsultaMargemItgQuantumFeignClient feignClient;

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultaMargemItgQuantumAdapter.class);

    public ConsultaMargemItgQuantumAdapter(ConsultaMargemItgQuantumMapper mapper,
                                           ConsultaMargemItgQuantumFeignClient feignClient) {
        this.mapper = mapper;
        this.feignClient = feignClient;
    }

    @Override
    public ConsultaMargemItgQuantumDto consultarMargem(ConsultaMargemDto consultaMargemQueryDto) {
        ConsultaMargemItgQuantumRequestDto consultaMargemItgQuantumRequestDto =
            mapper.toRequetDto(consultaMargemQueryDto);

        LOGGER.info(
            "Consultando margem ITG Quantum - nrCpf={}, nrConvenio={}, nrMatricula={}, nrOrgao={}, protocolo={}",
            consultaMargemItgQuantumRequestDto.nrCpf(),
            consultaMargemItgQuantumRequestDto.nrConvenio(),
            consultaMargemItgQuantumRequestDto.nrMatricula(),
            consultaMargemItgQuantumRequestDto.nrOrgao(),
            consultaMargemItgQuantumRequestDto.protocolo()
            );

        ConsultaMargemItgQuantumResponseDto consultaMargemItgQuantumResponseDto = null;

        try {
            consultaMargemItgQuantumResponseDto =
                feignClient.consultarMargem(consultaMargemItgQuantumRequestDto);
        } catch (FeignException ex) {
            var req = ex.request();
            String metodo = req != null ? req.httpMethod().name() : "DESCONHECIDO";
            String url = req != null ? req.url() : "DESCONHECIDA";

            LOGGER.error(
                "Erro na chamada ao cnsg-srv-itg-quantum - status={}, metodo={}, url={}, protocolo={}, payload={}, respostaErro={}",
                ex.status(),
                metodo,
                url,
                consultaMargemItgQuantumRequestDto.protocolo(),
                consultaMargemItgQuantumRequestDto,
                ex.contentUTF8(),
                ex
            );
            throw ex;
        } catch (Exception ex) {
            LOGGER.error(
                "Erro inesperado na chamada ao cnsg-srv-itg-quantum - protocolo={}, payload={}",
                consultaMargemItgQuantumRequestDto.protocolo(), consultaMargemItgQuantumRequestDto, ex
            );
            throw ex;
        }
        return mapper.toDto(consultaMargemItgQuantumResponseDto);
    }
}
