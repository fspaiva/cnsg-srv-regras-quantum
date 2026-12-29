package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.InelegibilidadeParamPublicoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InvalidInputException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.inelegibilidade.InelegibilidadeParamPublicoPort;
import br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Component
@Validated
public class InelegibilidadeParamPublicoAdapter implements InelegibilidadeParamPublicoPort {

    private final InelegibilidadeParamPublicoMapper mapper;
    private final InelegibilidadeParamPublicoFeignClient feignClient;

    private static final Logger LOG = LoggerFactory.getLogger(InelegibilidadeParamPublicoAdapter.class);

    public InelegibilidadeParamPublicoAdapter(InelegibilidadeParamPublicoMapper mapper,
                                              InelegibilidadeParamPublicoFeignClient feignClient) {
        this.mapper = mapper;
        this.feignClient = feignClient;
    }

    @Override
    public InelegibilidadeParamPublicoDto validarInelegibilidade(ConsultaMargemItgQuantumDto consultaMargemItgQuantumDto,
                                                                   String averbadora) {
        InelegibilidadeParamPublicoDto resultado =
            consultar(consultaMargemItgQuantumDto.codigoRetorno(), averbadora);

        List<RetornoConsultaMargemItgQuantumDto> retornos = Optional.ofNullable(consultaMargemItgQuantumDto.dados())
            .map(dados -> dados.retornoConsultaMargem())
            .orElseGet(List::of);

        for (RetornoConsultaMargemItgQuantumDto retorno : retornos) {
            if (resultado != null && "T".equals(resultado.codTrava())) {
                break;
            }

            String tipoContratacao = Optional.ofNullable(retorno)
                .map(RetornoConsultaMargemItgQuantumDto::servidor)
                .map(ServidorConsultaItgQuantumDto::tipoContratacaoDesc)
                .orElse(null);

            if (BlankStringUtil.isBlank(tipoContratacao)) {
                LOG.error("validar-inelegibilidade-tipo-contratacao-ausente: codigo-retorno={}, averbadora={}, mensagem=tipo-contratacao-desc-obrigatorio",
                    consultaMargemItgQuantumDto.codigoRetorno(), averbadora);
                throw new InvalidInputException(InelegibilidadeParamPublicoAdapter.class.getSimpleName(),
                    "validarInelegibilidade", "TipoContratacaoDesc é obrigatório para consultar inelegibilidade.");
            }

            resultado = consultar(tipoContratacao, averbadora);
        }

        return resultado;
    }

    private InelegibilidadeParamPublicoDto consultar(String codigoElegibilidade, String averbadora) {
        InelegibilidadeParamPublicoRequestDto inelegibilidadeParamPublicoRequestDTO =
            new InelegibilidadeParamPublicoRequestDto(codigoElegibilidade, averbadora, null, null);

        InelegibilidadeParamPublicoResponseDto inelegibilidadeParamPublicoResponseDTO =
            feignClient.validarInelegibilidade(inelegibilidadeParamPublicoRequestDTO);

        return mapper.toDomain(inelegibilidadeParamPublicoResponseDTO);
    }
}
