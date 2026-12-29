package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;

public interface RespostaQuantumPort {
    void enviarRetornoAverbacao(MensagemRetornoAverbacao mensagem);
}
