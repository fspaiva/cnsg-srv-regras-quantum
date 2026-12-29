package br.com.bradesco.cnsg.srv.regrasquantum.util;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ConversionException;
import br.com.bradesco.cnsg.lib.log.estruturado.log.JsonLogBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.DateTimeFeature;

import java.util.Map;

import static br.com.bradesco.cnsg.srv.regrasquantum.util.constant.LogEventConstants.*;

@Component
public class ConverterUtils {
    
	private static final Logger LOGGER = LoggerFactory.getLogger(ConverterUtils.class);
	protected final ObjectMapper objMapper;
	protected final ObjectMapper objMapperSemTimestamp;

    public ConverterUtils(ObjectMapper objectMapper) {
        this.objMapper = objectMapper;
        this.objMapperSemTimestamp = objectMapper.rebuild()
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }

    public <T> T toObject(String json, Class<T> targetClass) {
        try {
            T objectMapped = objMapper.readValue(json, targetClass);
            JsonLogBuilder.logBuilder(LOGGER)
                    .evento(EVENTO_CONVERTER_UTILS)
                    .acao("to-object-conversao-sucesso")
                    .campo("json-convertido", json)
                    .campo("resultado-object", objectMapped)
                    .campo(CAMPO_STATUS_EXECUCAO, STATUS_SUCESSO)
                    .debug();
            return objectMapped;
        } catch (JacksonException je) {
            JsonLogBuilder.logBuilder(LOGGER)
                    .evento(EVENTO_CONVERTER_UTILS)
                    .acao("to-object-erro-conversao")
                    .campo(CAMPO_MENSAGEM, "erro-ao-converter-json-para-object")
                    .campo("json-convertido", json)
                    .campo(CAMPO_STATUS, STATUS_ERRO)
                    .excecao(je)
                    .error(je);
        	throw new ConversionException("erro ao converter json para objeto. messageError '" + je.getMessage() + "'", je);
        }
    }

    public <T> String toJson(T obj) {
        try {
			String json = objMapper.writeValueAsString(obj);
			JsonLogBuilder.logBuilder(LOGGER)
			    .evento(EVENTO_CONVERTER_UTILS)
			    .acao("to-json-conversao-sucesso")
			    .campo("obj-convertido", obj)
			    .campo("resultado-json", json)
			    .campo(CAMPO_STATUS_EXECUCAO, STATUS_SUCESSO)
			    .debug();
			return json;
        } catch (JacksonException je) {
        	JsonLogBuilder.logBuilder(LOGGER)
        	    .evento(EVENTO_CONVERTER_UTILS)
        	    .acao("to-json-erro-conversao")
        	    .campo(CAMPO_MENSAGEM, "erro-ao-converter-objeto-para-json")
        	    .campo("obj-convertido", obj)
        	    .campo(CAMPO_STATUS, STATUS_ERRO)
        	    .excecao(je)
        	    .error(je);
        	return "";
        }
    }

    @SuppressWarnings("unchecked")
    public <T> Map<String, Object> toMap(T obj) {
        try {
            Map<String, Object> map = objMapper.convertValue(obj, Map.class);
            JsonLogBuilder.logBuilder(LOGGER)
                .evento(EVENTO_CONVERTER_UTILS)
                .acao("to-map-conversao-sucesso")
                .campo("obj-convertido", obj.getClass().getSimpleName())
                .campo(CAMPO_STATUS_EXECUCAO, STATUS_SUCESSO)
                .debug();
            return map;
        } catch (IllegalArgumentException e) {
            JsonLogBuilder.logBuilder(LOGGER)
                .evento(EVENTO_CONVERTER_UTILS)
                .acao("to-map-erro-conversao")
                .campo(CAMPO_MENSAGEM, "erro-ao-converter-objeto-para-map")
                .campo(CAMPO_STATUS, STATUS_ERRO)
                .excecao(e)
                .error(e);
            throw new ConversionException("erro ao converter objeto para map", e);
        }
    }

    public <T> String toJsonWithTimeStamp(T obj) {
        try {
            String json = objMapperSemTimestamp.writeValueAsString(obj);
            JsonLogBuilder.logBuilder(LOGGER)
                .evento(EVENTO_CONVERTER_UTILS)
                .acao("to-json-with-timestamp-conversao-sucesso")
                .campo("obj-convertido", obj)
                .campo("resultado-json", json)
                .campo(CAMPO_STATUS_EXECUCAO, STATUS_SUCESSO)
                .debug();
            return json;
        } catch (JacksonException je) {
            JsonLogBuilder.logBuilder(LOGGER)
                .evento(EVENTO_CONVERTER_UTILS)
                .acao("to-json-with-timestamp-erro-conversao")
                .campo(CAMPO_MENSAGEM, "erro-ao-converter-objeto-para-json")
                .campo("obj-convertido", obj)
                .campo(CAMPO_STATUS, STATUS_ERRO)
                .excecao(je)
                .error(je);
            return "";
        }
    }
}
