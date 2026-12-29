package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BaseException;

public class ItgQuantumException extends BaseException {
    private static final long serialVersionUID = 1L;

    public ItgQuantumException(String codigo, String mensagem, Throwable causa) {
        super(codigo, mensagem, causa);
    }
}
