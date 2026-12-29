package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ExecucaoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ReservaMargemNovoRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ReservaMargemNovoRequestDto.ConvenioCanalDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ReservaMargemNovoRequestDto.ReservaDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ReservaMargemNovoRequestDto.ServidorDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ItgQuantumException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.DadosNegocioAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.ItgQuantumPort;
import feign.FeignException;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class ItgQuantumAdapter implements ItgQuantumPort {
    private static final String CANAL_PADRAO = "0";
    private static final String CODIGO_AGENCIA_CORRESPONDENTE_PADRAO = "1";
    private static final String CODIGO_PRODUTO_PADRAO = "1";
    private static final String CODIGO_TABELA_CET_PADRAO = "0";
    private static final String TIPO_CONTA_CORRENTE = "1";
    private static final String TIPO_OUTRO_MEIO_LIBERACAO = "2";
    private final ItgQuantumFeign client;
    private final ItgErrorMapper erros;

    public ItgQuantumAdapter(ItgQuantumFeign client, ItgErrorMapper erros) {
        this.client = client;
        this.erros = erros;
    }

    @Override
    public RespostaAverbadora averbar(MensagemAverbacao request) {
        return chamarAverbadora(() -> client.averbar(toReservaMargemNovoRequest(request)));
    }

    @Override
    public ResultadoConsultaOperacoes consultarOperacoes(ConsultaOperacoes consulta) {
        try {
            return client.consultarOperacoes(consulta.codConvenio(), consulta.nrCpf(), consulta.cdMatricula(),
                consulta.codProtocolo());
        } catch (FeignException e) {
            throw new ItgQuantumException("ERR_CONSULTA_OPERACOES", "Falha ao consultar operacoes no ITG", e);
        }
    }

    @Override
    public RespostaAverbadora refinanciar(MensagemRefin request, List<BigDecimal> tecsElegiveis) {
        return chamarAverbadora(() -> client.refinanciar(new ExecucaoRefin(request, tecsElegiveis)));
    }

    private RespostaAverbadora chamarAverbadora(Supplier<JsonNode> chamada) {
        RespostaAverbadora resposta;
        try {
            resposta = new RespostaAverbadora(chamada.get());
        } catch (FeignException e) {
            throw erros.converterAverbacao(e);
        }
        if (!resposta.temCodigoRetorno()) {
            throw erros.resultadoIndeterminado("Resposta do ITG sem CodigoRetorno", null);
        }
        return resposta;
    }

    private ReservaMargemNovoRequestDto toReservaMargemNovoRequest(MensagemAverbacao request) {
        if (request == null) {
            return null;
        }
        var dados = request.dadosNegocio();
        return new ReservaMargemNovoRequestDto(
            request.codProtocolo(),
            new ConvenioCanalDto(request.codConvenio(), CANAL_PADRAO),
            new ServidorDto(
                valor(dados, DadosNegocioAverbacao::nrCpf),
                valor(dados, DadosNegocioAverbacao::cdMatricula)
            ),
            new ReservaDto(
                CODIGO_AGENCIA_CORRESPONDENTE_PADRAO,
                CODIGO_PRODUTO_PADRAO,
                CODIGO_TABELA_CET_PADRAO,
                valor(dados, DadosNegocioAverbacao::dtContrato),
                valor(dados, DadosNegocioAverbacao::dtVencPrimeiraParcela),
                valor(dados, DadosNegocioAverbacao::nrDigConta),
                valor(dados, DadosNegocioAverbacao::nrAgencia),
                valor(dados, DadosNegocioAverbacao::nrConta),
                valor(dados, DadosNegocioAverbacao::nrContrato),
                valor(dados, DadosNegocioAverbacao::qtParcelas),
                resolverTipoAgenciaOuCorrespondente(valor(dados, DadosNegocioAverbacao::meioLiberacao)),
                valor(dados, DadosNegocioAverbacao::vlPrimeiraParcela),
                valor(dados, DadosNegocioAverbacao::vlLiberado)
            )
        );
    }

    private String resolverTipoAgenciaOuCorrespondente(String meioLiberacao) {
        return meioLiberacao != null && "CONTA_CORRENTE".equalsIgnoreCase(meioLiberacao.trim())
            ? TIPO_CONTA_CORRENTE
            : TIPO_OUTRO_MEIO_LIBERACAO;
    }

    private <T> T valor(DadosNegocioAverbacao dados, Function<DadosNegocioAverbacao, T> extrator) {
        return dados == null ? null : extrator.apply(dados);
    }
}
