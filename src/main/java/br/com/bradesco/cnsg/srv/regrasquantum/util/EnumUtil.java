package br.com.bradesco.cnsg.srv.regrasquantum.util;

import java.util.Arrays;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Classe utilitária para operações com enums.
 *
 * @author Chapter ENG.SW Java | CORE Backend
 * @since 1.0.0
 */
public final class EnumUtil {

    private EnumUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Filtra os valores de um enum com base em um prefixo fornecido.
     *
     * @param enumClass o tipo do enum a ser filtrado
     * @param prefix    o prefixo para filtrar os nomes dos enums
     * @param <T>       o tipo do enum
     * @return uma lista dos valores do enum cujos nomes começam com o prefixo fornecido
     */
    public static <T extends Enum<T>> List<T> filterByPrefix(Class<T> enumClass, String prefix) {
        requireNonNull(enumClass, "enumClass must not be null");
        requireNonNull(prefix, "prefix must not be null");

        return Arrays.stream(enumClass.getEnumConstants())
            .filter(element -> element.name().startsWith(prefix))
            .toList();
    }

    /**
     * Filtra os valores de um enum com base em um sufixo fornecido.
     *
     * @param enumClass o tipo do enum a ser filtrado
     * @param suffix    o sufixo para filtrar os nomes dos enums
     * @param <T>       o tipo do enum
     * @return uma lista dos valores do enum cujos nomes terminam com o sufixo fornecido
     */
    public static <T extends Enum<T>> List<T> filterBySuffix(Class<T> enumClass, String suffix) {
        requireNonNull(enumClass, "enumClass must not be null");
        requireNonNull(suffix, "suffix must not be null");

        return Arrays.stream(enumClass.getEnumConstants())
            .filter(element -> element.name().endsWith(suffix))
            .toList();
    }
}
