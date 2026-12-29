package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

import java.util.List;

public record TitularItgQuantumDto(
    String cpf,
    String nome,
    String matricula,
    String dataNascimento,
    String situacaoFuncional,
    String tipoContratacaoDesc,
    String categoria,
    String orgaoCodigo,
    String orgaoDescricao,
    OrigemItgQuantumDto origem,
    List<MargemItgQuantumDto> margens
) { }
