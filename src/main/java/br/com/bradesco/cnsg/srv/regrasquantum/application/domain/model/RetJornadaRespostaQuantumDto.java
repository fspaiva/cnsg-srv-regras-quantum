package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

/**
 * Resposta da jornada Quantum publicada na fila de resposta de margem
 * ({@code sb-cnsg-eav-resp-marg-quantum}).
 * O {@code retJornada} reproduz a estrutura da consulta de margem do Quantum.
 */
public record RetJornadaRespostaQuantumDto(
    String codProtocolo,
    ConsultaMargemItgQuantumDto retJornada
) {
}