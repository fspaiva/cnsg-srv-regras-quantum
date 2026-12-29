package br.com.bradesco.cnsg.srv.regrasquantum.application.port.in;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;

public interface ProcessarQuantumUseCase {
    void averbar(MensagemAverbacao request);
    void refinanciar(MensagemRefin request);
}
