package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.controller.margem.v1;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem.ConsultarMargemMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem.ResultadoProcessarMargemResponseMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargensConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumRetJornadaMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumVinculoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ResultadoProcessamentoMargemMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.AtualizaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.BuscaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.margem.OrquestraConsultaMargemUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.inelegibilidade.InelegibilidadeParamPublicoPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.itgquantum.ConsultaMargemItgQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus.RespostaQuantumProducer;
import br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.margem.OrquestraConsultaMargemService;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProcessarMargemControllerTest {

    private static final String PROTOCOLO = "2026112600012345";

    private final ConsultarMargemMapper consultarMargemMapper = Mappers.getMapper(ConsultarMargemMapper.class);
    private final ResultadoProcessarMargemResponseMapper resultadoMapper = Mappers.getMapper(ResultadoProcessarMargemResponseMapper.class);

    @Test
    void deveResponderOkComVinculosQuandoConsultaBemSucedida() throws Exception {
        var vinculos = List.of(vinculoExemplo("MAT001", "EMPRESTIMO", new BigDecimal("1500.50")));
        var useCase = mock(OrquestraConsultaMargemUseCase.class);
        when(useCase.executarOrquestracao(any(ConsultaMargemDto.class)))
            .thenReturn(new ResultadoProcessamentoMargemDto(vinculos));

        JsonNode json = responseJson(doGet(useCase).andExpect(status().isOk()));

        then(json.get("statusCode").asString()).isEqualTo("200");
        then(json.get("vinculos")).hasSize(1);
        then(json.get("vinculos").get(0).get("cdMatricula").asString()).isEqualTo("MAT001");
        then(json.get("vinculos").get(0).get("descricaoTipoMargem").asString()).isEqualTo("EMPRESTIMO");
        then(json.get("vinculos").get(0).get("vlMargemDisp").asDouble()).isEqualTo(1500.50);
    }

    @Test
    void deveResponderOkComVinculosVaziosQuandoNaoHouverMargem() throws Exception {
        var useCase = mock(OrquestraConsultaMargemUseCase.class);
        when(useCase.executarOrquestracao(any(ConsultaMargemDto.class)))
            .thenReturn(new ResultadoProcessamentoMargemDto(List.of()));

        JsonNode json = responseJson(doGet(useCase).andExpect(status().isOk()));

        then(json.get("statusCode").asString()).isEqualTo("200");
        then(json.get("vinculos")).isEmpty();
    }

    @Test
    void deveResponderBadRequestQuandoParametrosObrigatoriosAusentes() throws Exception {
        var useCase = mock(OrquestraConsultaMargemUseCase.class);

        doGetRaw(useCase, "?nrCpf=&matricula=&jornada=&produto=&funcao=&codConvenio=")
            .andExpect(status().isBadRequest());

        verifyNoInteractions(useCase);
    }

    @Test
    void deveExecutarFluxoCompletoComServicoReal() throws Exception {
        var quantumPort = mock(ConsultaMargemItgQuantumPort.class);
        var inelegibilidadePort = mock(InelegibilidadeParamPublicoPort.class);
        var producer = mock(RespostaQuantumProducer.class);
        var resposta = respostaQuantum();
        when(quantumPort.consultarMargem(any(ConsultaMargemDto.class))).thenReturn(resposta);
        when(inelegibilidadePort.validarInelegibilidade(resposta, "QUANTUM"))
            .thenReturn(new InelegibilidadeParamPublicoDto("TRV01", "S"));
        var service = new OrquestraConsultaMargemService(Optional.of(producer), quantumPort, inelegibilidadePort,
            new ConsultaMargemItgQuantumVinculoMapper(),
            Mappers.getMapper(ConsultaMargemItgQuantumRetJornadaMapper.class),
            new ResultadoProcessamentoMargemMapper() {},
            mock(BuscaJornadaConsignadoUseCase.class), mock(AtualizaJornadaConsignadoUseCase.class));

        JsonNode json = responseJson(doGet(service).andExpect(status().isOk()));

        then(json.get("statusCode").asString()).isEqualTo("200");
        then(json.get("vinculos")).hasSize(1);
        then(json.get("vinculos").get(0).get("cdMatricula").asString()).isEqualTo("MAT001");
        verify(producer).send(any());
    }

    @Test
    void deveResponderOkComMultiplosVinculos() throws Exception {
        var vinculos = List.of(
            vinculoExemplo("MAT001", "EMPRESTIMO", new BigDecimal("12.19")),
            vinculoExemplo("MAT002", "EMPRESTIMO", new BigDecimal("100"))
        );
        var useCase = mock(OrquestraConsultaMargemUseCase.class);
        when(useCase.executarOrquestracao(any(ConsultaMargemDto.class)))
            .thenReturn(new ResultadoProcessamentoMargemDto(vinculos));

        JsonNode json = responseJson(doGet(useCase).andExpect(status().isOk()));

        then(json.get("vinculos")).hasSize(2);
        then(json.get("vinculos").get(0).get("cdMatricula").asString()).isEqualTo("MAT001");
        then(json.get("vinculos").get(1).get("cdMatricula").asString()).isEqualTo("MAT002");
    }

    private static VinculoRespostaQuantumDto vinculoExemplo(String matricula, String produto, BigDecimal margem) {
        return new VinculoRespostaQuantumDto("S", "S", matricula, "1", "1", "", "S",
            1, "EFETIVO", produto, "", "", margem);
    }

    private static ConsultaMargemItgQuantumDto respostaQuantum() {
        var servidor = new ServidorConsultaItgQuantumDto(new BigDecimal("12345678901"), "ANALISTA", 7, "ORG01",
            "2010-03-01", "MAT001", "INST01", "01", "EFETIVO", "ATIVO");
        var margens = new MargensConsultaItgQuantumDto(List.of(
            new MargemConsultaItgQuantumDto("EMPRESTIMO", 10, 2, 1, new BigDecimal("1500.50"), new BigDecimal("1800.00"))));
        return new ConsultaMargemItgQuantumDto("Consulta realizada com sucesso", "SU00001",
            new DadosConsultaMargemItgQuantumDto(List.of(new RetornoConsultaMargemItgQuantumDto(margens, servidor))));
    }

    private ResultActions doGet(OrquestraConsultaMargemUseCase useCase) throws Exception {
        return doGetRaw(useCase,
            "?nrCpf=12345678901&matricula=MAT001&jornada=MARGEM&produto=CONSIGNADO&funcao=CONSULTAR&codConvenio=111741&codProtocolo=" + PROTOCOLO);
    }

    private ResultActions doGetRaw(OrquestraConsultaMargemUseCase useCase, String queryString) throws Exception {
        MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new ProcessarMargemController(consultarMargemMapper, resultadoMapper, useCase))
            .build();
        return mvc.perform(get("/api/v1/margem" + queryString));
    }

    private static JsonNode responseJson(ResultActions result) throws Exception {
        return new JsonMapper().readTree(result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
