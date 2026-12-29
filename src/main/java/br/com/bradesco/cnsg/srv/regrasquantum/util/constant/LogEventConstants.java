package br.com.bradesco.cnsg.srv.regrasquantum.util.constant;

public final class LogEventConstants {

    private LogEventConstants() {}

    // ── Eventos
    public static final String EVENTO_JORNADA_CONSIGNADO = "jornada-consignado";
    public static final String EVENTO_CONSUMER_SOLICITACAO_AVERBACAO = "consumer-solicitacao-averbacao";
    public static final String EVENTO_EXCEPTION_HANDLER = "exception-handler";
    public static final String EVENTO_HEALTH_CHECK = "health-check";
    public static final String ACAO_INICIADA = "fluxo-iniciado";

    // Utils
    public static final String EVENTO_CONVERTER_UTILS = "converter-utils";
    public static final String EVENTO_CANAL_LOG_UTILS = "canal-log-utils";;

    // ── Status
    public static final String STATUS_SUCESSO = "sucesso";
    public static final String STATUS_INICIANDO = "iniciando";
    public static final String STATUS_ERRO = "erro";

    // ── Campos
    public static final String CAMPO_STATUS_EXECUCAO = "status-execucao";
    public static final String CAMPO_STATUS = "status";
    public static final String CAMPO_MENSAGEM = "mensagem";
    public static final String CAMPO_MESSAGE_ID = "message-id";
    public static final String CAMPO_MESSAGE_BODY = "message-body";
    public static final String CAMPO_SEQUENCE_NUMBER = "sequence-number";
    public static final String CAMPO_FILA = "fila";

    // ── Filas
    public static final String FILA_SOLICITACAO_AVERBACAO_IN = "fila-solicitacao-averbacao-in";
    public static final String FILA_RESPOSTA_AVERBACAO_OUT = "fila-resposta-averbacao-out";

}
