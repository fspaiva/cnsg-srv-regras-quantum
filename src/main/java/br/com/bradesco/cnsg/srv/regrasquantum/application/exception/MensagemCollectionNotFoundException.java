package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

public class MensagemCollectionNotFoundException extends BusinessException {
    public MensagemCollectionNotFoundException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }
}
