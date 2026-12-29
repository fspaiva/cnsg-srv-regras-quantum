package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem;

import jakarta.validation.constraints.NotBlank;

public record ConsultarMargemRequestDto(
    @NotBlank String nrCpf,
    @NotBlank String matricula,
    @NotBlank String jornada,
    @NotBlank String produto,
    @NotBlank String funcao,
    @NotBlank String codConvenio,
    String codConveniotExt,
    String nrCnpjConvenio,
    String codProtocolo) { }
