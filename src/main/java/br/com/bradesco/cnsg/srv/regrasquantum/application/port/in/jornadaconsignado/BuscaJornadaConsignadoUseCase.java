package br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;

public interface BuscaJornadaConsignadoUseCase {
    JornadaConsignadoTratarModel buscaJornadaConsignado(String codProtocolo);
}
