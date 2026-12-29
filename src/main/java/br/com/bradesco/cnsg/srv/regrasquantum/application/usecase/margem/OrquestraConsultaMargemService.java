package br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.margem;

import br.com.bradesco.cnsg.lib.log.estruturado.metrics.Metrica;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetJornadaRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumRetJornadaMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumVinculoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ResultadoProcessamentoMargemMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.AtualizaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.BuscaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.margem.OrquestraConsultaMargemUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.inelegibilidade.InelegibilidadeParamPublicoPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.itgquantum.ConsultaMargemItgQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus.RespostaQuantumProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrquestraConsultaMargemService implements OrquestraConsultaMargemUseCase {

    private final Optional<RespostaQuantumProducer> respostaQuantumProducer;

    private final BuscaJornadaConsignadoUseCase buscaJornadaConsignadoUseCase;
    private final AtualizaJornadaConsignadoUseCase atualizaJornadaConsignadoUseCase;

    private final ConsultaMargemItgQuantumPort consultaMargemItgQuantumPort;
    private final InelegibilidadeParamPublicoPort inelegibilidadeParamPublicoPort;
    private final ConsultaMargemItgQuantumVinculoMapper consultaMargemItgQuantumVinculoMapper;
    private final ConsultaMargemItgQuantumRetJornadaMapper consultaMargemItgQuantumRetJornadaMapper;
    private final ResultadoProcessamentoMargemMapper resultadoProcessamentoMargemMapper;

    private static final Logger LOG = LoggerFactory.getLogger(OrquestraConsultaMargemService.class);

    private static final String COD_AVERBADORA = "QUANTUM";

    public OrquestraConsultaMargemService(Optional<RespostaQuantumProducer> respostaQuantumProducer,
                                          ConsultaMargemItgQuantumPort consultaMargemItgQuantumPort,
                                          InelegibilidadeParamPublicoPort inelegibilidadeParamPublicoPort,
                                          ConsultaMargemItgQuantumVinculoMapper consultaMargemItgQuantumVinculoMapper,
                                          ConsultaMargemItgQuantumRetJornadaMapper consultaMargemItgQuantumRetJornadaMapper,
                                          ResultadoProcessamentoMargemMapper resultadoProcessamentoMargemMapper,
                                          BuscaJornadaConsignadoUseCase buscaJornadaConsignadoUseCase,
                                          AtualizaJornadaConsignadoUseCase atualizaJornadaConsignadoUseCase) {
        this.respostaQuantumProducer = respostaQuantumProducer;
        this.consultaMargemItgQuantumPort = consultaMargemItgQuantumPort;
        this.inelegibilidadeParamPublicoPort = inelegibilidadeParamPublicoPort;
        this.consultaMargemItgQuantumVinculoMapper = consultaMargemItgQuantumVinculoMapper;
        this.consultaMargemItgQuantumRetJornadaMapper = consultaMargemItgQuantumRetJornadaMapper;
        this.resultadoProcessamentoMargemMapper = resultadoProcessamentoMargemMapper;
        this.buscaJornadaConsignadoUseCase = buscaJornadaConsignadoUseCase;
        this.atualizaJornadaConsignadoUseCase = atualizaJornadaConsignadoUseCase;
    }

    @Override
    @Metrica(value = "margem.orquestrar", jornada = "CONSIGNADO")
    public ResultadoProcessamentoMargemDto executarOrquestracao(ConsultaMargemDto consultaMargemDto) {
        LOG.info("executar-orquestracao-iniciada: codConvenio={}, cod-protocolo={}, produto={}, jornada={}, funcao={}, nrCpf={}, nrMatricula={}",
            consultaMargemDto.codConvenio(),
            consultaMargemDto.codProtocolo(),
            consultaMargemDto.produto(),
            consultaMargemDto.jornada(),
            consultaMargemDto.funcao(),
            Optional.of(consultaMargemDto.dadosNegocio()).map(DadosNegocioDto::nrCpf).orElse(null),
            Optional.of(consultaMargemDto.dadosNegocio()).map(DadosNegocioDto::nrMatricula).orElse(null));

        ConsultaMargemItgQuantumDto consultaMargemItgQuantumDto =
            consultaMargemItgQuantumPort.consultarMargem(consultaMargemDto);

        LOG.info("consulta-margem-externa-concluida: model={}, codigo-retorno={}",
            consultaMargemItgQuantumDto,
            Optional.ofNullable(consultaMargemItgQuantumDto)
                .map(ConsultaMargemItgQuantumDto::codigoRetorno)
                .orElse(null));

        InelegibilidadeParamPublicoDto inelegibilidadeParamPublicoDto =
            inelegibilidadeParamPublicoPort.validarInelegibilidade(consultaMargemItgQuantumDto, COD_AVERBADORA);

        var codTrava = Optional.ofNullable(inelegibilidadeParamPublicoDto)
            .map(InelegibilidadeParamPublicoDto::codTrava)
            .orElse(null);

        var elegivel = Optional.ofNullable(inelegibilidadeParamPublicoDto)
            .map(InelegibilidadeParamPublicoDto::elegivel)
            .orElse(null);

        LOG.info("consulta-inelegibilidade-concluida: cod-trava={}, elegivel={}", codTrava, elegivel);

        RetJornadaRespostaQuantumDto mensagemRetornoJornada =
            consultaMargemItgQuantumRetJornadaMapper.toRetJornada(consultaMargemDto.codProtocolo(), consultaMargemItgQuantumDto);

        LOG.info("consulta-margem-retorno-jornada: model={}", mensagemRetornoJornada);

        List<VinculoRespostaQuantumDto> vinculos =
            consultaMargemItgQuantumVinculoMapper.toVinculos(consultaMargemItgQuantumDto, codTrava, elegivel);

        JornadaConsignadoTratarModel jornadaConsignadoTratarModel =
            buscaJornadaConsignadoUseCase.buscaJornadaConsignado(consultaMargemDto.codProtocolo());

        atualizaJornadaConsignadoUseCase.atualizaConsulta(jornadaConsignadoTratarModel, vinculos);

        LOG.info("consulta-margem-vinculos: model={}", vinculos);

        publicarRespostaQuantum(mensagemRetornoJornada);

        LOG.info("executar-orquestracao-concluida: model={}", mensagemRetornoJornada);

        return resultadoProcessamentoMargemMapper.toResultado(vinculos);
    }

    private void publicarRespostaQuantum(RetJornadaRespostaQuantumDto mensagem) {
        if (respostaQuantumProducer.isEmpty()) {
            LOG.warn("resposta-quantum-producer-nao-configurado: cod-protocolo={}", mensagem.codProtocolo());
            return;
        }
        LOG.info("publicar-resposta-quantum-iniciada: cod-protocolo={}", mensagem.codProtocolo());
        try {
            respostaQuantumProducer.get().send(mensagem);
        } catch (InfrastructureException | IllegalArgumentException ex) {
            LOG.error("publicar-resposta-quantum-erro: cod-protocolo={}", mensagem.codProtocolo(), ex);
        }
        LOG.info("publicar-resposta-quantum-concluida: cod-protocolo={}", mensagem.codProtocolo());
    }

}
