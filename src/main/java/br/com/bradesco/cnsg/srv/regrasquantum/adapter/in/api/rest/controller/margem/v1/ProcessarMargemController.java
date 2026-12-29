package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.controller.margem.v1;

import br.com.bradesco.cnsg.lib.log.estruturado.log.EventoLogger;
import br.com.bradesco.cnsg.lib.log.estruturado.metrics.Metrica;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ConsultarMargemRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ResultadoProcessarMargemResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem.ConsultarMargemMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem.ResultadoProcessarMargemResponseMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.margem.OrquestraConsultaMargemUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.util.LogConstants;
import jakarta.validation.Valid;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/margem")
@Validated
public class ProcessarMargemController implements SwaggerProcessarMargemController {

    private final ConsultarMargemMapper consultarMargemMapper;
    private final ResultadoProcessarMargemResponseMapper resultadoMapper;
    private final OrquestraConsultaMargemUseCase orquestraConsultaMargemUseCase;

    private static final EventoLogger LOG =
        EventoLogger.of(LoggerFactory.getLogger(ProcessarMargemController.class), "processar-margem-controller");

    public ProcessarMargemController(ConsultarMargemMapper consultarMargemMapper,
                                     ResultadoProcessarMargemResponseMapper resultadoMapper,
                                     OrquestraConsultaMargemUseCase orquestraConsultaMargemUseCase) {
        this.consultarMargemMapper = consultarMargemMapper;
        this.resultadoMapper = resultadoMapper;
        this.orquestraConsultaMargemUseCase = orquestraConsultaMargemUseCase;
    }

    @Override
    @Metrica(value = "margem.processar", jornada = "MARGEM-QUANTUM")
    public ResponseEntity<ResultadoProcessarMargemResponseDto> consultarMargem(@Valid ConsultarMargemRequestDto request) {
        LOG.infoRastreado("consultar-margem-request", "entrada", "processar-margem-controller",
            LogConstants.REQUEST, request);

        ConsultaMargemDto consultaMargemDto = consultarMargemMapper.toDomain(request);

        LOG.infoRastreado("consultar-margem-model", "entrada", "orquestrar-margem-usecase",
            LogConstants.MODEL, consultaMargemDto);

        ResultadoProcessamentoMargemDto resultado = orquestraConsultaMargemUseCase.executarOrquestracao(consultaMargemDto);

        ResultadoProcessarMargemResponseDto response =
            resultadoMapper.toResponse(resultado, String.valueOf(HttpStatus.OK.value()));

        LOG.infoRastreado("processar-margem-concluido", "conclusao", "processar-margem-controller",
            LogConstants.RESPONSE, response, LogConstants.HTTP_STATUS, HttpStatus.OK.value());

        return ResponseEntity.ok(response);
    }
}
