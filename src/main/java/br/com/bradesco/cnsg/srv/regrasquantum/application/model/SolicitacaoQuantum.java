package br.com.bradesco.cnsg.srv.regrasquantum.application.model;

public interface SolicitacaoQuantum {
    String codConvenio();
    String produto();
    String jornada();
    String codProtocolo();
    DadosContrato dadosNegocio();
}
