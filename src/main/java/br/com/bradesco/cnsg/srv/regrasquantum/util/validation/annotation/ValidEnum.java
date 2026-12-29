package br.com.bradesco.cnsg.srv.regrasquantum.util.validation.annotation;

import br.com.bradesco.cnsg.srv.regrasquantum.util.validation.ValidEnumValidation;
import jakarta.validation.Constraint;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidEnumValidation.class)
@Documented
public @interface ValidEnum {

    String DEFAULT_MESSAGE = "Valor inválido %s! Valores aceitos: %s";

    String message() default DEFAULT_MESSAGE;

    Class<? extends Enum<?>> enumClass();
}
