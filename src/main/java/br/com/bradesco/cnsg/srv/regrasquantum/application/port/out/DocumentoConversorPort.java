package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out;

import java.util.Map;

public interface DocumentoConversorPort {
    Map<String, Object> paraMapa(Object valor);
}
