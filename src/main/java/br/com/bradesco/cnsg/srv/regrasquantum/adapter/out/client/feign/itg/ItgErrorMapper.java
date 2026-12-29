package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ItgQuantumException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonAlias;
import feign.FeignException;
import feign.codec.DecodeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class ItgErrorMapper {
    public static final String ERR_ITG_RESULTADO_INDETERMINADO = "ERR_ITG_RESULTADO_INDETERMINADO";
    private static final String AVISO_RESULTADO_INDETERMINADO = "; a averbacao pode ter sido efetuada na Quantum";
    private static final Logger LOGGER = LoggerFactory.getLogger(ItgErrorMapper.class);
    private final ObjectMapper mapper;

    public ItgErrorMapper(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public ItgQuantumException converterAverbacao(FeignException falha) {
        if (falha.status() < 0) {
            return resultadoIndeterminado("Sem resposta do ITG", falha);
        }
        if (falha instanceof DecodeException) {
            return resultadoIndeterminado("Resposta do ITG ilegivel", falha);
        }
        return converter(falha.status(), falha.contentUTF8(), falha);
    }

    public ItgQuantumException resultadoIndeterminado(String motivo, Throwable causa) {
        return new ItgQuantumException(ERR_ITG_RESULTADO_INDETERMINADO, motivo + AVISO_RESULTADO_INDETERMINADO,
            causa);
    }

    public ItgQuantumException converter(int status, String body, Throwable causa) {
        ErroItg erro = lerErro(body);
        String codigo = status == 400 ? "ERR_VALIDACAO" : "ERR_CONSULTA_ITG";
        String mensagem = status < 0 ? "Sem resposta do ITG; resultado da execucao desconhecido"
            : "ITG retornou HTTP " + status;
        if (erro != null) {
            if (status == 422 && preenchido(erro.errorCode())) {
                codigo = erro.errorCode();
            }
            if (preenchido(erro.errorMessage())) {
                mensagem = erro.errorMessage();
            } else if (preenchido(erro.detail())) {
                mensagem = erro.detail();
            } else if (preenchido(erro.title())) {
                mensagem = erro.title();
            }
        }
        return new ItgQuantumException(codigo, mensagem, causa);
    }

    private ErroItg lerErro(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            return mapper.readValue(body, ErroItg.class);
        } catch (JacksonException e) {
            LOGGER.warn("Resposta de erro do ITG fora do contrato JSON", e);
            return null;
        }
    }

    private boolean preenchido(String valor) {
        return valor != null && !valor.isBlank();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ErroItg(@JsonAlias("code") String errorCode, String errorMessage, String detail, String title) {
    }
}
