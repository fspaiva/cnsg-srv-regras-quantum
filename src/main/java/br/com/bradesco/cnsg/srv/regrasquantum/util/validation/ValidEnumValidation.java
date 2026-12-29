package br.com.bradesco.cnsg.srv.regrasquantum.util.validation;

import br.com.bradesco.cnsg.srv.regrasquantum.util.validation.annotation.ValidEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.requireNonNull;

/**
 * Validador para a anotação {@link ValidEnum}, que verifica se um valor enum é válido
 * dentro do conjunto definido pela enumeração especificada.
 *
 * <p>Esta classe implementa a interface {@link ConstraintValidator} para fornecer
 * a lógica de validação personalizada para valores enum, garantindo que o valor
 * fornecido esteja entre os valores permitidos da enumeração.</p>
 *
 * @see ValidEnum
 * @since 1.0.0
 */
public class ValidEnumValidation implements ConstraintValidator<ValidEnum, Enum<?>> {

    private List<? extends Enum<?>> enumList;
    private String allowedValues;
    private String message;

    @Override
    public void initialize(ValidEnum annotation) {
        requireNonNull(annotation, "Anotação ValidEnum não pode ser nula");
        var enumClass = requireNonNull(annotation.enumClass(), "Anotação ValidEnum deve especificar uma enumeração válida");
        this.message = annotation.message();
        this.enumList = Arrays.asList(enumClass.getEnumConstants());
        this.allowedValues = formatValues(enumClass);
    }

    @Override
    public boolean isValid(Enum<?> value, ConstraintValidatorContext context) {
        if (!ValidEnumValidation.isValid(value, this.enumList)) {
            requireNonNull(context, "ConstraintValidatorContext não pode ser nulo");
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(message + " - expected one of: " + allowedValues)
                .addConstraintViolation();
            return false;
        }
        return true;
    }

    /**
     * Verifica se o valor enum é válido dentro da lista fornecida.
     *
     * @param value    o valor enum a ser verificado
     * @param enumList a lista de valores enum válidos
     * @return true se o valor for nulo ou estiver na lista, false caso contrário
     */
    public static boolean isValid(final Enum<?> value, final List<? extends Enum<?>> enumList) {
        return isNull(value) || enumList.contains(value);
    }

    /**
     * Formata os valores possíveis de um enum em uma string separada por vírgulas.
     *
     * @param value o valor enum cujo tipo será utilizado para obter os valores possíveis
     * @return uma string contendo os nomes dos valores do enum separados por vírgulas
     */
    public static String formatValues(final Class<? extends Enum<?>> value) {
        return Arrays.stream(value.getEnumConstants())
            .map(Enum::name)
            .collect(Collectors.joining(", "));
    }
}
