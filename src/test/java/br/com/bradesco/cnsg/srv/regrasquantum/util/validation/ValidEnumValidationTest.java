package br.com.bradesco.cnsg.srv.regrasquantum.util.validation;

import br.com.bradesco.cnsg.srv.regrasquantum.util.validation.annotation.ValidEnum;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintValidatorContext.ConstraintViolationBuilder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static br.com.bradesco.util.test.BDDMockitoFacade.givenMock;
import static br.com.bradesco.util.test.BDDMockitoFacade.thenMock;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.atLeastOnce;

@ExtendWith(MockitoExtension.class)
class ValidEnumValidationTest {

    @Mock
    ConstraintValidatorContext context;
    @Mock
    ConstraintViolationBuilder builder;
    @Mock
    ValidEnum annotation;

    @Nested
    class IsValidTests {
        @SuppressWarnings({"rawtypes", "unchecked"})
        @Test
        void shouldReturnTrueForValidEnumValue() {
            // Given
            givenMock(annotation.enumClass()).willReturn((Class) FooEnum.class);
            givenMock(annotation.message()).willReturn(ValidEnum.DEFAULT_MESSAGE);

            var validator = new ValidEnumValidation();
            validator.initialize(annotation);

            // When
            var result = validator.isValid(FooEnum.FOO_01, context);

            // Then
            then(result).isTrue();
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        @Test
        void shouldReturnFalseForInvalidEnumValue() {
            // Given
            givenMock(annotation.enumClass()).willReturn((Class) BarEnum.class);
            givenMock(annotation.message()).willReturn(ValidEnum.DEFAULT_MESSAGE);

            var enumToTest = FooEnum.FOO_01;

            givenMock(context.buildConstraintViolationWithTemplate(anyString())).willReturn(builder);
            givenMock(builder.addConstraintViolation()).willReturn(context);

            var validator = new ValidEnumValidation();
            validator.initialize(annotation);

            // When
            var result = validator.isValid(enumToTest, context);

            // Then
            then(result).isFalse();
            thenMock(context)
                .should(atLeastOnce())
                .buildConstraintViolationWithTemplate(anyString());
            thenMock(context)
                .should(atLeastOnce())
                .disableDefaultConstraintViolation();
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        @Test
        void shouldReturnTrueForNullValue() {
            // Given
            givenMock(annotation.enumClass()).willReturn((Class) FooEnum.class);
            givenMock(annotation.message()).willReturn(ValidEnum.DEFAULT_MESSAGE);

            var validator = new ValidEnumValidation();
            validator.initialize(annotation);

            // When
            var result = validator.isValid(null, context);

            // Then
            then(result).isTrue();
        }

        @Test
        void shouldThrowExceptionWhenInitializedWithNullAnnotation() {
            // Given
            var validator = new ValidEnumValidation();

            // When / Then
            thenThrownBy(() -> validator.initialize(null))
                .isInstanceOf(NullPointerException.class);
        }
    }

    enum FooEnum {
        FOO_01,
        FOO_02,
        FOO_03
    }

    enum BarEnum {
        BAR_01,
        BAR_02
    }
}
