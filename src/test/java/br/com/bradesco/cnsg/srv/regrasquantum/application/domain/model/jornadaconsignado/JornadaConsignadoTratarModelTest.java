package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;

class JornadaConsignadoTratarModelTest {

    private static final LocalDateTime DATA = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final ObjectId ID = new ObjectId();

    @Test
    void deveCompararJornadasPorTodosOsCampos() {
        var jornada = jornada("PROTOCOLO");

        assertEqualsContract(jornada, jornada("PROTOCOLO"), jornada("OUTRO"));
        then(jornada.toString()).contains("cProtJornd=PROTOCOLO", "nPriorJornd=1");
    }

    @Test
    void devePermitirAlteracaoPorSettersEAdicionarHistorico() {
        var jornada = new JornadaConsignadoTratarModel();
        var retentativa = new RetentativaTratarModel(1, DATA);
        jornada.setId(ID);
        jornada.setsContdRquisJornd("req");
        jornada.setsContdResptJornd("resp");
        jornada.setsContdTransPrincRespt("princ");
        jornada.setcRetorJornd("00");
        jornada.setrRetorJornd("OK");
        jornada.setcProtJornd("PROTOCOLO");
        jornada.setsTentvJornd(retentativa);
        jornada.setnPriorJornd(1);
        jornada.setiProdtTrans("CONSIGNADO");
        jornada.setiJorndTrans("MARGEM");
        jornada.setaHistEstJornd(null);

        jornada.addHistoricoStatus(new HistoricoStatusTratarModel(DATA, "INICIO_PROCESSO", null));
        jornada.addHistoricoStatus(new HistoricoStatusTratarModel(DATA, "EM_PROCESSO", null));

        then(jornada.getId()).isEqualTo(ID);
        then(jornada.getsContdRquisJornd()).isEqualTo("req");
        then(jornada.getsContdResptJornd()).isEqualTo("resp");
        then(jornada.getsContdTransPrincRespt()).isEqualTo("princ");
        then(jornada.getcRetorJornd()).isEqualTo("00");
        then(jornada.getrRetorJornd()).isEqualTo("OK");
        then(jornada.getcProtJornd()).isEqualTo("PROTOCOLO");
        then(jornada.getsTentvJornd()).isSameAs(retentativa);
        then(jornada.getnPriorJornd()).isEqualTo(1);
        then(jornada.getiProdtTrans()).isEqualTo("CONSIGNADO");
        then(jornada.getiJorndTrans()).isEqualTo("MARGEM");
        then(jornada.getaHistEstJornd()).extracting(HistoricoStatusTratarModel::getrEstJornd)
            .containsExactly("INICIO_PROCESSO", "EM_PROCESSO");
    }

    @Test
    void deveCompararHistoricoStatus() {
        var historico = new HistoricoStatusTratarModel(DATA, "EM_PROCESSO", "erro");
        var alterado = new HistoricoStatusTratarModel();
        alterado.setdEstJornd(DATA);
        alterado.setrEstJornd("EM_PROCESSO");
        alterado.setrErroJornd("outro");

        assertEqualsContract(historico, new HistoricoStatusTratarModel(DATA, "EM_PROCESSO", "erro"), alterado);
        then(alterado.getdEstJornd()).isEqualTo(DATA);
        then(alterado.getrErroJornd()).isEqualTo("outro");
        then(historico.toString()).contains("rEstJornd=EM_PROCESSO", "rErroJornd=erro");
    }

    @Test
    void deveCompararRetentativa() {
        var retentativa = new RetentativaTratarModel(1, DATA);
        var alterada = new RetentativaTratarModel();
        alterada.setqTentvRstteJornd(2);
        alterada.setdProxTentvJornd(DATA);

        assertEqualsContract(retentativa, new RetentativaTratarModel(1, DATA), alterada);
        then(alterada.getqTentvRstteJornd()).isEqualTo(2);
        then(alterada.getdProxTentvJornd()).isEqualTo(DATA);
        then(retentativa.toString()).contains("qTentvRstteJornd=1");
    }

    @SuppressWarnings({"EqualsWithItself", "ConstantValue"})
    private static void assertEqualsContract(Object objeto, Object igual, Object diferente) {
        then(objeto.equals(objeto)).isTrue();
        then(objeto.equals(igual)).isTrue();
        then(objeto.hashCode()).isEqualTo(igual.hashCode());
        then(objeto.equals(diferente)).isFalse();
        then(objeto.equals(null)).isFalse();
        then(objeto.equals("texto")).isFalse();
    }

    private static JornadaConsignadoTratarModel jornada(String protocolo) {
        return JornadaConsignadoTratarModel.builder()
            .id(ID)
            .sContdRquisJornd("req")
            .sContdResptJornd("resp")
            .sContdTransPrincRespt("princ")
            .cRetorJornd("00")
            .rRetorJornd("OK")
            .cProtJornd(protocolo)
            .sTentvJornd(new RetentativaTratarModel(1, DATA))
            .nPriorJornd(1)
            .iProdtTrans("CONSIGNADO")
            .iJorndTrans("MARGEM")
            .aHistEstJornd(List.of(new HistoricoStatusTratarModel(DATA, "INICIO_PROCESSO", null)))
            .build();
    }
}
