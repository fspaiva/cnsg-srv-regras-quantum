package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SimpleErrorCodesTest {
    @Test
    void allEnumValuesShouldReturnMessage() {
        for (SimpleErrorCode error : SimpleErrorCode.values()) {
            assertThat(error.getMessage()).isNotBlank();
            assertThat(error.getCode()).isEqualTo(error.name());
        }
    }

    @Test
    void invalidParameterMessageShouldFormatCorrectly() {
        String msg = SimpleErrorCode.INVALIDPARAMETER.getMessage("ISBN");
        assertThat(msg).isEqualTo("O parâmetro 'ISBN' fornecido é inválido ou nulo.");
    }

    @Test
    void invalidParametersMessageShouldFormatCorrectly() {
        String msg = SimpleErrorCode.INVALIDPARAMETERS.getMessage("título, autor, ISBN");
        assertThat(msg).isEqualTo("Os parâmetros 'título, autor, ISBN' fornecidos são inválidos ou nulos.");
    }

    @Test
    void notFoundMessageShouldFormatCorrectly() {
        String msg = SimpleErrorCode.NOTFOUND.getMessage("Livro", 123);
        assertThat(msg).isEqualTo("O Livro solicitado com o ID 123 não foi encontrado.");
    }
}
