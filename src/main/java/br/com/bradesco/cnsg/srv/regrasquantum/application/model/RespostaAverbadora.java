package br.com.bradesco.cnsg.srv.regrasquantum.application.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.MissingNode;
import tools.jackson.databind.node.NullNode;
import tools.jackson.databind.node.ObjectNode;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record RespostaAverbadora(@JsonValue JsonNode payload) {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SUFIXO_RESPONSE = "Response";
    private static final String SUFIXO_RESULT = "Result";
    private static final String CHAVE_CODIGO = "CodigoRetorno";
    private static final String CHAVE_SUCESSO = "IsSuccess";
    private static final String CHAVE_MENSAGEM = "Mensagem";
    private static final String CHAVE_NRO_TEC = "NroTEC";
    private static final String CHAVE_SERVIDOR = "Servidor";

    public static RespostaAverbadora de(Resultado resultado) {
        return de(Envelope.RESERVAR_MARGEM, resultado);
    }

    public static RespostaAverbadora de(Envelope envelope, Resultado resultado) {
        if (resultado == null) {
            return new RespostaAverbadora(NullNode.instance);
        }
        ObjectNode root = MAPPER.createObjectNode();
        ObjectNode response = root.putObject(envelope.response());
        response.set(envelope.result(), MAPPER.valueToTree(resultado));
        return new RespostaAverbadora(root);
    }

    public static RespostaAverbadora erro(String codigo, String mensagem) {
        return erro(Envelope.RESERVAR_MARGEM, codigo, mensagem);
    }

    public static RespostaAverbadora erro(Envelope envelope, String codigo, String mensagem) {
        return de(envelope, new Resultado(codigo, Boolean.FALSE, mensagem, null, null));
    }

    public Resultado resultado() {
        JsonNode resultadoNode = resultadoNode();
        if (resultadoNode.isMissingNode() || resultadoNode.isNull() || !resultadoNode.isObject()) {
            return null;
        }
        return new Resultado(
            texto(resultadoNode, CHAVE_CODIGO),
            bool(resultadoNode, CHAVE_SUCESSO),
            texto(resultadoNode, CHAVE_MENSAGEM),
            decimal(resultadoNode, CHAVE_NRO_TEC),
            servidor(resultadoNode.get(CHAVE_SERVIDOR))
        );
    }

    public boolean temCodigoRetorno() {
        Resultado resultado = resultado();
        return resultado != null && resultado.codigoRetorno() != null && !resultado.codigoRetorno().isBlank();
    }

    private JsonNode resultadoNode() {
        if (payload == null || payload.isNull()) {
            return MissingNode.getInstance();
        }
        JsonNode nested = filhoComSufixo(filhoComSufixo(payload, SUFIXO_RESPONSE), SUFIXO_RESULT);
        return nested.isMissingNode() || nested.isNull() ? payload : nested;
    }

    private static JsonNode filhoComSufixo(JsonNode node, String sufixo) {
        if (node == null || !node.isObject()) {
            return MissingNode.getInstance();
        }
        return node.propertyNames().stream()
            .filter(nome -> nome.endsWith(sufixo))
            .findFirst()
            .map(node::get)
            .orElse(MissingNode.getInstance());
    }

    private static String texto(JsonNode node, String campo) {
        JsonNode valor = node == null ? null : node.get(campo);
        return valor == null || valor.isNull() ? null : valor.asText();
    }

    private static Boolean bool(JsonNode node, String campo) {
        JsonNode valor = node == null ? null : node.get(campo);
        return valor == null || valor.isNull() ? null : valor.asBoolean();
    }

    private static BigDecimal decimal(JsonNode node, String campo) {
        JsonNode valor = node == null ? null : node.get(campo);
        if (valor == null || valor.isNull()) {
            return null;
        }
        if (valor.isNumber()) {
            return valor.decimalValue();
        }
        try {
            return new BigDecimal(valor.asText());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Servidor servidor(JsonNode node) {
        if (node == null || node.isNull() || !node.isObject()) {
            return null;
        }
        return new Servidor(
            texto(node, "CPF"),
            texto(node, "Cargo"),
            node.path("CodAutarquia").isNumber() ? node.path("CodAutarquia").asLong() : null,
            texto(node, "CodCargo"),
            texto(node, "CodOrgao"),
            texto(node, "DataAdmissao"),
            texto(node, "DataFimContrato"),
            texto(node, "Matricula"),
            texto(node, "MatriculaInstituidor"),
            texto(node, "TipoContratacao"),
            texto(node, "TipoContratacaoDesc"),
            texto(node, "Vinculo")
        );
    }

    public enum Envelope {
        RESERVAR_MARGEM("ReservarMargemResponse", "ReservarMargemResult"),
        REFINANCIAMENTO("RefinanciamentoResponse", "RefinanciamentoResult");

        private final String response;
        private final String result;

        Envelope(String response, String result) {
            this.response = response;
            this.result = result;
        }

        public String response() {
            return response;
        }

        public String result() {
            return result;
        }
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Resultado(
        @JsonProperty("CodigoRetorno") String codigoRetorno,
        @JsonProperty("IsSuccess") Boolean sucesso,
        @JsonProperty("Mensagem") String mensagem,
        @JsonProperty("NroTEC") BigDecimal nroTec,
        @JsonProperty("Servidor") Servidor servidor
    ) {
        public String nroTecTexto() {
            return nroTec == null ? "" : nroTec.toPlainString();
        }
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Servidor(
        @JsonProperty("CPF") String cpf,
        @JsonProperty("Cargo") String cargo,
        @JsonProperty("CodAutarquia") Long codAutarquia,
        @JsonProperty("CodCargo") String codCargo,
        @JsonProperty("CodOrgao") String codOrgao,
        @JsonProperty("DataAdmissao") String dataAdmissao,
        @JsonProperty("DataFimContrato") String dataFimContrato,
        @JsonProperty("Matricula") String matricula,
        @JsonProperty("MatriculaInstituidor") String matriculaInstituidor,
        @JsonProperty("TipoContratacao") String tipoContratacao,
        @JsonProperty("TipoContratacaoDesc") String tipoContratacaoDesc,
        @JsonProperty("Vinculo") String vinculo
    ) {
    }
}
