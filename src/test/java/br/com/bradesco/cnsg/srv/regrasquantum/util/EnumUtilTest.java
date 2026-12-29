package br.com.bradesco.cnsg.srv.regrasquantum.util;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.util.ReflectionUtils;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

class EnumUtilTest {

    @Nested
    class GeneralTests {
        @Test
        void shouldHavePrivateConstructor() {
            thenThrownBy(() -> ReflectionUtils.newInstance(EnumUtil.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Utility class");
        }
    }

    @Nested
    class FilterByPrefixTests {
        @Test
        void shouldFilterEnumValuesByPrefixSuccessfully() {
            // Given
            var enumClass = TestEnum.class;
            var prefix = "TEST01";

            // When
            var result = EnumUtil.filterByPrefix(enumClass, prefix);

            // Then
            then(result)
                .hasSize(3)
                .containsExactly(
                    TestEnum.TEST01_ENUM01,
                    TestEnum.TEST01_ENUM02,
                    TestEnum.TEST01_ENUM03);
        }

        @Test
        void shouldReturnEmptyListWhenNoEnumValuesMatchPrefix() {
            // Given
            var enumClass = TestEnum.class;
            var prefix = "NON_EXISTENT_PREFIX";

            // When
            var result = EnumUtil.filterByPrefix(enumClass, prefix);

            // Then
            then(result)
                .isEmpty();
        }

        @Test
        void shouldReturnAllEnumValuesWhenPrefixIsEmpty() {
            // Given
            var enumClass = TestEnum.class;
            var prefix = "";

            // When
            var result = EnumUtil.filterByPrefix(enumClass, prefix);

            // Then
            then(result)
                .hasSize(4)
                .containsExactly(
                    TestEnum.TEST01_ENUM01,
                    TestEnum.TEST01_ENUM02,
                    TestEnum.TEST01_ENUM03,
                    TestEnum.TEST02_ENUM01);
        }

        @Test
        void shouldThrowsExceptionWhenEnumClassIsNull() {
            // Given
            var prefix = "TEST01";

            // When / Then
            thenThrownBy(() -> EnumUtil.filterByPrefix(null, prefix))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        void shouldThrowsExceptionWhenPrefixIsNull() {
            // Given
            var enumClass = TestEnum.class;

            // When / Then
            thenThrownBy(() -> EnumUtil.filterByPrefix(enumClass, null))
                .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    class FilterBySuffixTests {
        @Test
        void shouldFilterEnumValuesBySuffixSuccessfully() {
            // Given
            var enumClass = TestEnum.class;
            var suffix = "ENUM01";

            // When
            var result = EnumUtil.filterBySuffix(enumClass, suffix);

            // Then
            then(result)
                .hasSize(2)
                .containsExactly(
                    TestEnum.TEST01_ENUM01,
                    TestEnum.TEST02_ENUM01);
        }

        @Test
        void shouldReturnEmptyListWhenNoEnumValuesMatchSuffix() {
            // Given
            var enumClass = TestEnum.class;
            var suffix = "NON_EXISTENT_SUFFIX";

            // When
            var result = EnumUtil.filterBySuffix(enumClass, suffix);

            // Then
            then(result)
                .isEmpty();
        }

        @Test
        void shouldReturnAllEnumValuesWhenSuffixIsEmpty() {
            // Given
            var enumClass = TestEnum.class;
            var suffix = "";

            // When
            var result = EnumUtil.filterBySuffix(enumClass, suffix);

            // Then
            then(result)
                .hasSize(4)
                .containsExactly(
                    TestEnum.TEST01_ENUM01,
                    TestEnum.TEST01_ENUM02,
                    TestEnum.TEST01_ENUM03,
                    TestEnum.TEST02_ENUM01);
        }

        @Test
        void shouldThrowsExceptionWhenEnumClassIsNull() {
            // Given
            var suffix = "ENUM01";

            // When / Then
            thenThrownBy(() -> EnumUtil.filterBySuffix(null, suffix))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        void shouldThrowsExceptionWhenSuffixIsNull() {
            // Given
            var enumClass = TestEnum.class;

            // When / Then
            thenThrownBy(() -> EnumUtil.filterBySuffix(enumClass, null))
                .isInstanceOf(NullPointerException.class);
        }
    }


    enum TestEnum {
        TEST01_ENUM01,
        TEST01_ENUM02,
        TEST01_ENUM03,
        TEST02_ENUM01
    }
}
