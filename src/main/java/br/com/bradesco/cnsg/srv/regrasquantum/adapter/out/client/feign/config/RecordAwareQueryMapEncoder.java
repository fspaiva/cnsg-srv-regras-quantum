package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.config;

import feign.QueryMapEncoder;
import feign.codec.EncodeException;
import feign.querymap.BeanQueryMapEncoder;

import java.lang.reflect.RecordComponent;
import java.util.LinkedHashMap;
import java.util.Map;

public class RecordAwareQueryMapEncoder implements QueryMapEncoder {

    private final QueryMapEncoder fallbackEncoder = new BeanQueryMapEncoder();

    @Override
    public Map<String, Object> encode(Object object) throws EncodeException {
        if (object == null) {
            return Map.of();
        }

        Class<?> type = object.getClass();
        if (!type.isRecord()) {
            return fallbackEncoder.encode(object);
        }

        Map<String, Object> queryMap = new LinkedHashMap<>();
        for (RecordComponent component : type.getRecordComponents()) {
            try {
                Object value = component.getAccessor().invoke(object);
                if (value != null) {
                    queryMap.put(component.getName(), value);
                }
            } catch (ReflectiveOperationException ex) {
                throw new EncodeException(
                    "Falha ao extrair componente '" + component.getName() + "' do record " + type.getName(),
                    ex
                );
            }
        }
        return queryMap;
    }
}
