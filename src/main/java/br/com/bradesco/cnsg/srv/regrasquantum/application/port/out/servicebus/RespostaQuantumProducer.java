package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetJornadaRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;

public interface RespostaQuantumProducer  {

    void send(RetJornadaRespostaQuantumDto msg) throws IllegalArgumentException, InfrastructureException;

}