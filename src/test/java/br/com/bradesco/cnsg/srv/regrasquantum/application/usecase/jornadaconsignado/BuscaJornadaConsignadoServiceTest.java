package br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.jornadaconsignado;

import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.MensagemCollectionNotFoundException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscaJornadaConsignadoServiceTest {

    @Mock private MongoRepositoryPort mongoRepositoryPort;
    @InjectMocks private BuscaJornadaConsignadoService service;

    @Test
    void deveRetornarJornadaConvertidaQuandoEncontrada() {
        var id = new ObjectId();
        when(mongoRepositoryPort.buscarPorProtocolo("PROTOCOLO")).thenReturn(new JornadaConsignadoModel(id, null, null, null,
            "00", "OK", "PROTOCOLO", null, 1, "CONSIGNADO", "MARGEM", null));

        var jornada = service.buscaJornadaConsignado("PROTOCOLO");

        then(jornada.getId()).isEqualTo(id);
        then(jornada.getcProtJornd()).isEqualTo("PROTOCOLO");
        then(jornada.getiJorndTrans()).isEqualTo("MARGEM");
    }

    @Test
    void deveLancarExcecaoQuandoJornadaNaoEncontrada() {
        when(mongoRepositoryPort.buscarPorProtocolo("INEXISTENTE")).thenReturn(null);

        thenThrownBy(() -> service.buscaJornadaConsignado("INEXISTENTE"))
            .isInstanceOf(MensagemCollectionNotFoundException.class)
            .hasMessageContaining("INEXISTENTE");
    }
}
