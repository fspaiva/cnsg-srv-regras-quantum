package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator;

import java.util.Arrays;
import java.util.Optional;

public enum HistoricoEstadoJornadaEnum {

    INICIO_PROCESSO(1, "PUB AVERBAR/MARGEM", "INICIO_PROCESSO"),
    INTEGRACAO_AVERBADORA(2, "ITG", "INTEGRACAO_AVERBADORA"),
    EM_PROCESSO(3, "REGRAS", "EM_PROCESSO"),
    FIM_PROCESSO(4, "TRATAR RESPOSTA DA AVERBADORA", "FIM_PROCESSO");

    private final int ordem;
    private final String etapa;
    private final String estado;

    HistoricoEstadoJornadaEnum(int ordem, String etapa, String estado) {
        this.ordem = ordem;
        this.etapa = etapa;
        this.estado = estado;
    }

    public int ordem() {
        return ordem;
    }

    public String etapa() {
        return etapa;
    }

    public String estado() {
        return estado;
    }

    public static Optional<HistoricoEstadoJornadaEnum> fromOrdem(int ordem) {
        return Arrays.stream(values())
            .filter(estado -> estado.ordem == ordem)
            .findFirst();
    }

    public static HistoricoEstadoJornadaEnum fromOrdemOrThrow(int ordem) {
        return fromOrdem(ordem)
            .orElseThrow(() -> new IllegalArgumentException(
                "Ordem de estado da jornada inválida: " + ordem));
    }
}
