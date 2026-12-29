package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.ItgQuantumPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AverbacaoService {
    private static final Logger LOG = LoggerFactory.getLogger(AverbacaoService.class);
    private final ItgQuantumPort itg;

    public AverbacaoService(ItgQuantumPort itg) {
        this.itg = itg;
    }

    public RespostaAverbadora averbar(MensagemAverbacao request) {
        LOG.info("averbacao-validacao-iniciada: cod-protocolo={}, codConvenio={}",
            request == null ? null : request.codProtocolo(),
            request == null ? null : request.codConvenio());
        if (request == null || request.dadosNegocio() == null) {
            throw new BusinessException("E0001", "Dados de negocio da averbacao nao informados");
        }
        return itg.averbar(request);
    }
}