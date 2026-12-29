package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

class HistoricoEstadoJornadaEnumTest {

    @ParameterizedTest
    @EnumSource(HistoricoEstadoJornadaEnum.class)
    void deveLocalizarEstadoPelaOrdem(HistoricoEstadoJornadaEnum estado) {
        then(HistoricoEstadoJornadaEnum.fromOrdem(estado.ordem())).contains(estado);
        then(HistoricoEstadoJornadaEnum.fromOrdemOrThrow(estado.ordem())).isEqualTo(estado);
        then(estado.estado()).isEqualTo(estado.name());
        then(estado.etapa()).isNotBlank();
    }

    @Test
    void deveRejeitarOrdemInexistente() {
        then(HistoricoEstadoJornadaEnum.fromOrdem(99)).isEmpty();
        thenThrownBy(() -> HistoricoEstadoJornadaEnum.fromOrdemOrThrow(99))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("99");
    }
}
