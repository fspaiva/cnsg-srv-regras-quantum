package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReservaMargemNovoRequestDto(
    @JsonProperty("codProtocolo") String codProtocolo,
    @JsonProperty("Convenio") ConvenioCanalDto convenio,
    @JsonProperty("Servidor") ServidorDto servidor,
    @JsonProperty("Reserva") ReservaDto reserva
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConvenioCanalDto(
        @JsonProperty("CodConvenio") String codConvenio,
        @JsonProperty("Canal") String canal
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ServidorDto(
        @JsonProperty("CPF") String cpf,
        @JsonProperty("Matricula") String matricula
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ReservaDto(
        @JsonProperty("CodigoAgenciaouCorrespondente") String codigoAgenciaouCorrespondente,
        @JsonProperty("CodigoProduto") String codigoProduto,
        @JsonProperty("CodigoTabelaCET") String codigoTabelaCET,
        @JsonProperty("DataContratoCGA") String dataContratoCGA,
        @JsonProperty("DataPrimeiroVencimento") String dataPrimeiroVencimento,
        @JsonProperty("DigitoConta") String digitoConta,
        @JsonProperty("NumeroAgencia") String numeroAgencia,
        @JsonProperty("NumeroConta") String numeroConta,
        @JsonProperty("NumeroContrato") String numeroContrato,
        @JsonProperty("QuantidadeParcelas") String quantidadeParcelas,
        @JsonProperty("TipoAgenciaouCorrespondente") String tipoAgenciaouCorrespondente,
        @JsonProperty("ValorParcela") String valorParcela,
        @JsonProperty("ValorSolicitado") String valorSolicitado
    ) {
    }
}
