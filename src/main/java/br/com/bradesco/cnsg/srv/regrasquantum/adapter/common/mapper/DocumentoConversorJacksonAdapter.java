package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.DocumentoConversorPort;
import java.util.Map;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class DocumentoConversorJacksonAdapter implements DocumentoConversorPort {
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() { };
    private final ObjectMapper objectMapper;

    public DocumentoConversorJacksonAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Map<String, Object> paraMapa(Object valor) {
        return objectMapper.readValue(objectMapper.writeValueAsString(valor), MAP_TYPE);
    }
}
