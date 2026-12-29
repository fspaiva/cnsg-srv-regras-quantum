package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.validator;

import jakarta.validation.Validation;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DtoValidatorTest {

    private final DtoValidator validator = new DtoValidator(
        Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void acceptsValidDto() {
        validator.validate(new SampleDto("valid"));
    }

    @Test
    void reportsAllConstraintViolations() {
        assertThatThrownBy(() -> validator.validate(new SampleDto(" ")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageStartingWith("Erros de validação: [value]:");
    }

    private record SampleDto(@NotBlank String value) {}
}
