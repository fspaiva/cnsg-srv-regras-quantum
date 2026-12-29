package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

import java.math.BigDecimal;

public record MargemConsultaItgQuantumDto(
    String produto,
    Integer codigoProduto,
    Integer grupoProduto,
    Integer tipoReservaMargem,
    BigDecimal valorMargem,
    BigDecimal valorMargemBruta
) {}
