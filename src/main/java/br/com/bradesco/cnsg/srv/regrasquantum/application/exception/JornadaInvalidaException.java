package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

import java.io.Serial;

public class JornadaInvalidaException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final String CODIGO = "ERR_JORNADA_INVALIDA";

    public JornadaInvalidaException(String mensagem) {
        super(CODIGO, mensagem);
    }
}
