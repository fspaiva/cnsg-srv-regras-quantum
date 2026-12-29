package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

public class MongoPersistenceException extends BusinessException {

    public MongoPersistenceException(String errorCode, String errorMessage, Throwable cause) {
        super(errorCode, errorMessage, cause);
    }
}
