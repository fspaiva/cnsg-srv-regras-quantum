package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.logging.logcloud.boundary.base;

import br.com.bradesco.enge.logcloud.api.SrvCanalLoggerFactory;
import br.com.bradesco.enge.logcloud.canal.ReturnCode;
import br.com.bradesco.enge.logcloud.canal.SrvCanalLog;
import br.com.bradesco.enge.logcloud.canal.SrvCanalLogger;

import java.util.List;

public abstract class BusinessLogBase<I, O> {

    protected final SrvCanalLogger logger;

    protected BusinessLogBase(Class<?> clazz) {
        this.logger = SrvCanalLoggerFactory.getLogger(clazz);
    }

    public void log(final String transactionCode,
                    final ReturnCode returnCode,
                    final I input,
                    final O output,
                    final List<LogMessage> messages) {
        var builder = prepareLogBuilder(transactionCode, returnCode, input, output);
        messages.forEach(m -> builder.addMensagem(m.code, m.message));
        logger.log(builder.build());
    }

    public void log(final String transactionCode,
                    final ReturnCode returnCode,
                    final I input,
                    final O output,
                    final LogMessage... messages) {
        var builder = prepareLogBuilder(transactionCode, returnCode, input, output);
        for (LogMessage m : messages) {
            builder.addMensagem(m.code, m.message);
        }
        logger.log(builder.build());
    }

    public void log(final String transactionCode,
                    final ReturnCode returnCode,
                    final I input,
                    final O output) {
        logger.log(
                prepareLogBuilder(transactionCode, returnCode, input, output)
                        .build()
        );
    }

    public void log(final String transactionCode,
                    final ReturnCode returnCode,
                    final I input,
                    final O output,
                    final LogMessage message) {
        var builder = prepareLogBuilder(transactionCode, returnCode, input, output);
        builder.addMensagem(message.code, message.message);
        logger.log(builder.build());
    }

    private SrvCanalLog.Builder prepareLogBuilder(
            final String transactionCode,
            final ReturnCode returnCode,
            final I input,
            final O output
    ) {
        return SrvCanalLog.builder(returnCode)
                .codigoTransacao(transactionCode)
                .entrada(input)
                .saida(output);
    }

    public record LogMessage(String code, String message) {
    }

}
