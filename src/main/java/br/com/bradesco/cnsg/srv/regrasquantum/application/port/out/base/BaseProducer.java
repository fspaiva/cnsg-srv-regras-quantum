package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.base;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;

public interface BaseProducer<T> {

    void send(T msg) throws IllegalArgumentException, InfrastructureException;

}
