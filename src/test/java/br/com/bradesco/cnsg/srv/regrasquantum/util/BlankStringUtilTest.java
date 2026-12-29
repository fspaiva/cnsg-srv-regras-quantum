package br.com.bradesco.cnsg.srv.regrasquantum.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.platform.commons.util.ReflectionUtils;

import java.util.function.Supplier;

import static br.com.bradesco.util.test.BDDMockitoFacade.thenMock;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.assertj.core.api.BDDAssumptions.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

class BlankStringUtilTest {
    @Nested
    class GeneralTests {
        @Test
        void shouldHavePrivateConstructor() {
            thenThrownBy(() -> ReflectionUtils.newInstance(BlankStringUtil.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Utility class");
        }
    }

    @Nested
    class IsBlankTests {
        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve retornar true para: {0}")
        void shouldReturnTrueForBlankString(String s) {
            var result = BlankStringUtil.isBlank(s);
            then(result).isTrue();
        }

        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar false para: {0}")
        void shouldReturnFalseForNonBlankString(String s) {
            var result = BlankStringUtil.isBlank(s);
            then(result).isFalse();
        }
    }

    @Nested
    class NonBlankTests {
        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve retornar false para: {0}")
        void shouldReturnFalseForBlankString(String s) {
            var result = BlankStringUtil.nonBlank(s);
            then(result).isFalse();
        }

        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar true para: {0}")
        void shouldReturnTrueForNonBlankString(String s) {
            var result = BlankStringUtil.nonBlank(s);
            then(result).isTrue();
        }
    }

    @Nested
    class RequireNonBlankTests {
        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar a string para: {0}")
        void shouldReturnStringForNonBlankString(String s) {
            var result = BlankStringUtil.requireNonBlank(s);
            then(result).isEqualTo(s);
        }

        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar a string, ignorando a mensagem de erro, para: {0}")
        void shouldReturnStringForNonBlankStringIgnoringMessage(String s) {
            String errorMessage = "String não pode ser nula ou em branco";
            var result = BlankStringUtil.requireNonBlank(s, errorMessage);
            then(result).isEqualTo(s);
        }

        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar a string, ignorando o Supplier de mensagem de erro, para: {0}")
        void shouldReturnStringForNonBlankStringIgnoringMessageSupplier(String s) {
            @SuppressWarnings("unchecked")
            Supplier<String> messageSupplier = mock(Supplier.class);
            var result = BlankStringUtil.requireNonBlank(s, messageSupplier);
            then(result).isEqualTo(s);
            thenMock(messageSupplier).should(never()).get();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve lançar IllegalArgumentException para: {0}")
        void shouldThrowExceptionForBlankString(String s) {
            thenThrownBy(() -> BlankStringUtil.requireNonBlank(s))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(null);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve lançar IllegalArgumentException, com a mensagem fornecida, para: {0}")
        void shouldThrowExceptionForBlankStringWithMessage(String s) {
            String errorMessage = "String não pode ser nula ou em branco";
            thenThrownBy(() -> BlankStringUtil.requireNonBlank(s, errorMessage))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(errorMessage);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve lançar IllegalArgumentException, com a mensagem fornecida pelo Supplier, para: {0}")
        void shouldThrowExceptionForBlankStringWithMessageSupplier(String s) {
            String errorMessage = "String não pode ser nula ou em branco";
            thenThrownBy(() -> BlankStringUtil.requireNonBlank(s, () -> errorMessage))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(errorMessage);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve lançar IllegalArgumentException, com mensagem nula por conta do Supplier nulo, para: {0}")
        void shouldThrowExceptionForBlankStringWithNullMessageSupplier(String s) {
            thenThrownBy(() -> BlankStringUtil.requireNonBlank(s, (Supplier<String>) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(null);
        }
    }

    @Nested
    class RequireNonBlankElseTests {
        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar a string para: {0}")
        void shouldReturnStringForNonBlankStringIgnoringDefaultMessage(String s) {
            var defaultStr = "default";
            given(s).isNotEqualTo(defaultStr);
            var result = BlankStringUtil.requireNonBlankElse(s, defaultStr);
            then(result).isEqualTo(s);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve retornar a string padrão para: {0}")
        void shouldReturnDefaultStringForBlankString(String s) {
            var defaultStr = "default";
            given(s).isNotEqualTo(defaultStr);
            var result = BlankStringUtil.requireNonBlankElse(s, defaultStr);
            then(result).isEqualTo(defaultStr);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve lançar IllegalArgumentException para string padrão: {0}")
        void shouldThrowExceptionWhenDefaultStringIsBlank(String defaultStr) {
            thenThrownBy(() -> BlankStringUtil.requireNonBlankElse("", defaultStr))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("defaultStr");
        }
    }

    @Nested
    class RequireNonBlankElseGetTests {
        @ParameterizedTest
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#nonBlankStringArguments")
        @DisplayName("Deve retornar a string para: {0}")
        void shouldReturnStringForNonBlankStringIgnoringDefaultSupplier(String s) {
            var defaultStr = "default";
            given(s).isNotEqualTo(defaultStr);
            var result = BlankStringUtil.requireNonBlankElseGet(s, () -> defaultStr);
            then(result).isEqualTo(s);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve retornar a string padrão para: {0}")
        void shouldReturnDefaultStringForBlankString(String s) {
            var defaultStr = "default";
            given(s).isNotEqualTo(defaultStr);
            var result = BlankStringUtil.requireNonBlankElseGet(s, () -> defaultStr);
            then(result).isEqualTo(defaultStr);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("br.com.bradesco.cnsg.srv.regrasquantum.util.BlankStringUtilTest#blankStringArguments")
        @DisplayName("Deve lançar IllegalArgumentException quando o Supplier retornar string em branco: {0}")
        void shouldThrowExceptionWhenDefaultSupplierReturnsBlankString(String s) {
            thenThrownBy(() -> BlankStringUtil.requireNonBlankElseGet("", () -> s))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("defaultStrSupplier.get()");
        }

        @Test
        @DisplayName("Deve lançar NullPointerException quando o Supplier for nulo")
        void shouldThrowExceptionWhenDefaultSupplierIsNull() {
            thenThrownBy(() -> BlankStringUtil.requireNonBlankElseGet("", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("defaultStrSupplier");
        }
    }

    static Arguments[] nonBlankStringArguments() {
        return new Arguments[]{
            Arguments.of("a"),
            Arguments.of(" abc "),
            Arguments.of(" 123 "),
            Arguments.of("\ta"),
            Arguments.of("\na"),
            Arguments.of(" a\t"),
            Arguments.of(" a\n")
        };
    }

    static Arguments[] blankStringArguments() {
        return new Arguments[]{
            Arguments.of(" "),
            Arguments.of("    "),
            Arguments.of("\t"),
            Arguments.of("\n"),
            Arguments.of("\t  "),
            Arguments.of("\n\t")
        };
    }
}
