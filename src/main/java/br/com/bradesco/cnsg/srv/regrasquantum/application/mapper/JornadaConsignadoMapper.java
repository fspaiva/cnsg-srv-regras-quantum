package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface JornadaConsignadoMapper {

    JornadaConsignadoMapper INSTANCE = Mappers.getMapper(JornadaConsignadoMapper.class);

    JornadaConsignadoTratarModel jornadaConsignadoModelToJornadaConsignadoTratarModel(
        JornadaConsignadoModel jornadaConsignadoModel);

    JornadaConsignadoModel jornadaConsignadoTratarModelToJornadaConsignadoModel(
        JornadaConsignadoTratarModel jornadaConsignadoTratarModel);

    default Map<String, Object> toWrappedMap(List<VinculoRespostaQuantumDto> vinculos) {
        List<Map<String, Object>> lista = (vinculos == null)
            ? List.of()
            : new ObjectMapper().convertValue(vinculos, new TypeReference<>() {});

        return Map.of("vinculos", lista);
    }

    default Map<String, Object> toObjectMapOrEmpty( Object source) {
        if (source == null) {
            return Map.of();
        }
        Map<String, Object> converted = new ObjectMapper().convertValue(source, new TypeReference<>() {});
        return converted != null ? converted : Map.of();
    }

    default Map<String, Object> withoutNullValues(Map<String, Object> source) {
        if (source == null || source.isEmpty()) {
            return Map.of();
        }
        Map<String, Object> cleaned = new LinkedHashMap<>();
        source.forEach((key, value) -> {
            if (value != null) {
                cleaned.put(key, value);
            }
        });
        return cleaned;
    }
}
