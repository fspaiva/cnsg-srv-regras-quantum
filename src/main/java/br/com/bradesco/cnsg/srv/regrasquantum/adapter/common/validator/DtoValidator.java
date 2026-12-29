package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.validator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DtoValidator {

    private final Validator validator;

    public DtoValidator(Validator validator) {
        this.validator = validator;
    }

    public <T> void validate(T dto) {
        Set<ConstraintViolation<T>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            String mensagens = violations.stream()
                .map(v -> "[" + v.getPropertyPath() + "]: " + v.getMessage())
                .collect(Collectors.joining("; "));
            throw new IllegalArgumentException("Erros de validação: " + mensagens);
        }
    }
}
