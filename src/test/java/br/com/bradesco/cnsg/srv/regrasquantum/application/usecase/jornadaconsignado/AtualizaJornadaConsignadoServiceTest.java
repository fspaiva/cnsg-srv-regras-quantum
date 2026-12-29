package br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.jornadaconsignado;

import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.HistoricoStatusTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.RetentativaTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AtualizaJornadaConsignadoServiceTest {

    private static final LocalDateTime DATA = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Mock private MongoRepositoryPort mongoRepositoryPort;

    private AtualizaJornadaConsignadoService service;

    @BeforeEach
    void setUp() {
        service = new AtualizaJornadaConsignadoService(mongoRepositoryPort);
    }

    @Test
    void devePersistirVinculosERegistrarHistoricoEmProcesso() {
        var id = new ObjectId();
        var historico = new ArrayList<HistoricoStatusTratarModel>();
        historico.add(new HistoricoStatusTratarModel(DATA, "INICIO_PROCESSO", null));
        var jornada = JornadaConsignadoTratarModel.builder()
            .id(id)
            .sContdRquisJornd(Map.of("codProtocolo", "PROTOCOLO"))
            .sContdTransPrincRespt(Map.of("chave", "valor"))
            .cRetorJornd("00").rRetorJornd("OK").cProtJornd("PROTOCOLO")
            .sTentvJornd(new RetentativaTratarModel(1, DATA))
            .nPriorJornd(1).iProdtTrans("CONSIGNADO").iJorndTrans("MARGEM")
            .aHistEstJornd(historico)
            .build();

        service.atualizaConsulta(jornada, List.of(vinculo()));

        var persistido = capturarPersistido();
        then(persistido.id()).isEqualTo(id);
        then(persistido.cProtJornd()).isEqualTo("PROTOCOLO");
        then(persistido.cRetorJornd()).isEqualTo("00");
        then(persistido.nPriorJornd()).isEqualTo(1);
        then(persistido.sTentvJornd().qTentvRstteJornd()).isEqualTo(1);
        then(persistido.sContdRquisJornd()).isEqualTo(Map.of("codProtocolo", "PROTOCOLO"));
        then(persistido.sContdTransPrincRespt())
            .isEqualTo(Map.of("sContdTransPrincRespt", Map.of("chave", "valor")));
        then(persistido.aHistEstJornd()).hasSize(2);
        then(persistido.aHistEstJornd().get(1).rEstJornd()).isEqualTo("EM_PROCESSO");
        then(persistido.aHistEstJornd().get(1).dEstJornd()).isNotNull();
    }

    @Test
    void deveCriarHistoricoEMapasVaziosQuandoJornadaSemDados() {
        var jornada = JornadaConsignadoTratarModel.builder()
            .id(new ObjectId())
            .cProtJornd("PROTOCOLO")
            .build();
        service.atualizaConsulta(jornada, null);

        var persistido = capturarPersistido();
        then(persistido.aHistEstJornd()).singleElement()
            .satisfies(h -> then(h.rEstJornd()).isEqualTo("EM_PROCESSO"));
        then(persistido.cProtJornd()).isEqualTo("PROTOCOLO");
        then(persistido.cRetorJornd()).isEmpty();
        then(persistido.rRetorJornd()).isEmpty();
        then(persistido.nPriorJornd()).isZero();
        then(persistido.iProdtTrans()).isEmpty();
        then(persistido.iJorndTrans()).isEmpty();
        then(persistido.sTentvJornd().qTentvRstteJornd()).isZero();
        then(persistido.sTentvJornd().dProxTentvJornd()).isNotNull();
        then(persistido.sContdResptJornd()).isEqualTo(Map.of("vinculos", List.of()));
        then(persistido.sContdTransPrincRespt()).isEqualTo(Map.of("sContdTransPrincRespt", Map.of()));
        then(persistido.sContdRquisJornd()).isEqualTo(Map.of());
    }

    @Test
    void deveRecusarAtualizacaoSemProtocoloObrigatorio() {
        thenThrownBy(() -> service.atualizaConsulta(new JornadaConsignadoTratarModel(), null))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Protocolo ausente na jornada consignado");

        verifyNoInteractions(mongoRepositoryPort);
    }

    private JornadaConsignadoModel capturarPersistido() {
        ArgumentCaptor<JornadaConsignadoModel> captor = ArgumentCaptor.forClass(JornadaConsignadoModel.class);
        verify(mongoRepositoryPort).persistirDadosConsulta(captor.capture());
        return captor.getValue();
    }

    private static VinculoRespostaQuantumDto vinculo() {
        return new VinculoRespostaQuantumDto("S", "N", "MAT001", "ORG01", "01", "TRV01", "S", 1,
            "ANALISTA", "EMPRESTIMO", "ORGAO", "NOME", new BigDecimal("10.50"));
    }
}
