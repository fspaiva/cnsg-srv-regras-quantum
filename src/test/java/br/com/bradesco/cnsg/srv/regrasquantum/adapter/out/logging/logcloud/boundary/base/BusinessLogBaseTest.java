package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.logging.logcloud.boundary.base;

import br.com.bradesco.enge.logcloud.canal.ReturnCode;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class BusinessLogBaseTest {

    static class MyLog extends BusinessLogBase<String, String> {

        MyLog() {
            super(MyLog.class);
        }

        void logSomething() {
            log("TX123", ReturnCode.SUCESSO, "inputData", "outputData");

            log("TX123", ReturnCode.SUCESSO, "inputData", "outputData",
                List.of(new LogMessage("001", "First message")));

            log("TX123", ReturnCode.SUCESSO, "inputData", "outputData",
                new LogMessage("001", "First message"),
                new LogMessage("002", "Second message"));

            log("TX123", ReturnCode.SUCESSO, "inputData", "outputData",
                new LogMessage("003", "Single message"));
        }

    }

    @Test
    @DisplayName("Should log messages correctly")
    void testShouldLogMessages() {
        MyLog myLog = new MyLog();
        Assertions.assertDoesNotThrow(myLog::logSomething);
    }

}
