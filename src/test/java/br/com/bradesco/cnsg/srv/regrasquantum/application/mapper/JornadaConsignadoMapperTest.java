package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.lib.model.RetentativaModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.BDDAssertions.then;

class JornadaConsignadoMapperTest {

    private static final LocalDateTime DATA = LocalDateTime.of(2026, 12, 1, 10, 0);

    private final JornadaConsignadoMapper mapper = JornadaConsignadoMapper.INSTANCE;

    @Test
    void deveConverterModelParaTratarModelEVoltarSemPerderDados() {
        var id = new ObjectId();
        var model = new JornadaConsignadoModel(id, Map.of("req", "1"), Map.of("resp", "2"), Map.of("princ", "3"),
            "00", "OK", "PROTOCOLO", new RetentativaModel(2, DATA), 1, "CONSIGNADO", "MARGEM",
            List.of(new HistoricoStatusModel(DATA, "INICIO_PROCESSO", null)));

        var tratar = mapper.jornadaConsignadoModelToJornadaConsignadoTratarModel(model);

        then(tratar.getId()).isEqualTo(id);
        then(tratar.getsContdRquisJornd()).isEqualTo(Map.of("req", "1"));
        then(tratar.getsTentvJornd().getqTentvRstteJornd()).isEqualTo(2);
        then(tratar.getaHistEstJornd()).singleElement()
            .satisfies(h -> then(h.getrEstJornd()).isEqualTo("INICIO_PROCESSO"));
        then(mapper.jornadaConsignadoTratarModelToJornadaConsignadoModel(tratar)).isEqualTo(model);
    }

    @Test
    void deveRetornarNuloEMapasVaziosParaEntradasNulas() {
        var semDados = new JornadaConsignadoModel(null, null, null, null, null, null, null, null, null, null, null, null);

        var tratar = mapper.jornadaConsignadoModelToJornadaConsignadoTratarModel(semDados);

        then(mapper.jornadaConsignadoModelToJornadaConsignadoTratarModel(null)).isNull();
        then(mapper.jornadaConsignadoTratarModelToJornadaConsignadoModel(null)).isNull();
        then(tratar.getsContdRquisJornd()).isEqualTo(Map.of());
        then(tratar.getsTentvJornd()).isNull();
        then(tratar.getaHistEstJornd()).isNull();
        then(mapper.jornadaConsignadoTratarModelToJornadaConsignadoModel(tratar).aHistEstJornd()).isNull();
    }

    @Test
    void deveRemoverValoresNulos() {
        var origem = new HashMap<String, Object>();
        origem.put("a", 1);
        origem.put("b", null);

        then(mapper.withoutNullValues(origem)).isEqualTo(Map.of("a", 1));
        then(mapper.withoutNullValues(null)).isEmpty();
        then(mapper.withoutNullValues(Map.of())).isEmpty();
        then(mapper.toObjectMapOrEmpty(null)).isEmpty();
    }
}
