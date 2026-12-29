package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

import java.io.Serial;
import java.util.Objects;

/**
 * Exceção especializada para indicar que a resposta Quantum não possui a quantidade de vínculos
 * permitida (entre 1 e o máximo configurado).
 *
 * @see BusinessException
 */
public class QuantidadeVinculosInvalidaException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int quantidade;

    public QuantidadeVinculosInvalidaException(String errorCode, String errorMessage, int quantidade, int maximo) {
        super(errorCode, "A resposta deve conter entre 1 e %d vínculos. Quantidade encontrada: %d. %s"
            .formatted(maximo, quantidade, Objects.toString(errorMessage, "")).trim());
        this.quantidade = quantidade;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
