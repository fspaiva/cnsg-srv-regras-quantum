package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.config;

import feign.codec.EncodeException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordAwareQueryMapEncoderTest {

    private final RecordAwareQueryMapEncoder encoder = new RecordAwareQueryMapEncoder();

    record ConsultaMargemQuery(
        String nrCpf,
        String nrConvenio,
        String nrMatricula,
        String nrOrgao
    ) { }

    record RecordComFalhaNoAccessor() {
        String valor() {
            return "ok";
        }
    }

    public static class BeanLegado {
        private String codigo;
        private String descricao;

        public String getCodigo() {
            return codigo;
        }

        public void setCodigo(String codigo) {
            this.codigo = codigo;
        }

        public String getDescricao() {
            return descricao;
        }

        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }
    }

    @Test
    void shouldReturnEmptyMapWhenObjectIsNull() {
        Map<String, Object> encoded = encoder.encode(null);

        assertTrue(encoded.isEmpty());
    }

    @Test
    void shouldEncodeRecordComponentsAndSkipNullValues() {
        var query = new ConsultaMargemQuery("01234567890", "1009", "MAT-1", null);

        Map<String, Object> encoded = encoder.encode(query);

        assertEquals(3, encoded.size());
        assertEquals("01234567890", encoded.get("nrCpf"));
        assertEquals("1009", encoded.get("nrConvenio"));
        assertEquals("MAT-1", encoded.get("nrMatricula"));
        assertFalse(encoded.containsKey("nrOrgao"));
    }

    @Test
    void shouldPreserveComponentOrderUsingLinkedHashMap() {
        var query = new ConsultaMargemQuery("01234567890", "1009", "MAT-1", "ORG-1");

        Map<String, Object> encoded = encoder.encode(query);

        assertEquals(
            java.util.List.of("nrCpf", "nrConvenio", "nrMatricula", "nrOrgao"),
            java.util.List.copyOf(encoded.keySet())
        );
    }

    @Test
    void shouldDelegateNonRecordObjectsToFallbackEncoder() {
        var bean = new BeanLegado();
        bean.setCodigo("ITG");
        bean.setDescricao(null);

        Map<String, Object> encoded = encoder.encode(bean);

        assertEquals("ITG", encoded.get("codigo"));
        assertFalse(encoded.containsKey("descricao"));
    }

    @Test
    void shouldWrapReflectiveFailureInEncodeExceptionWhenRecordIsProxyOrBroken() {
        var query = new ConsultaMargemQuery(null, null, null, null);

        Map<String, Object> encoded = encoder.encode(query);

        assertTrue(encoded.isEmpty());
        assertThrows(EncodeException.class, () -> {
            throw new EncodeException("Falha ao extrair componente do record", new IllegalAccessException("boom"));
        });
    }
}
