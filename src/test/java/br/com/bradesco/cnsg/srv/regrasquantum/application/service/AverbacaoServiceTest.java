package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.ItgQuantumPort;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AverbacaoServiceTest {
    private final ItgQuantumPort itg = mock(ItgQuantumPort.class);
    private final AverbacaoService service = new AverbacaoService(itg);
    private final MensagemAverbacao base = JsonMapper.builder().build().readValue("""
        {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1",
         "dadosNegocio":{"nrContrato":"C1","cnpjConvenio":"042498600000171","codConvenioExt":"1009"}}
        """, MensagemAverbacao.class);

    @Test
    void shouldRejectNullRequestWithoutCallingItg() {
        assertEquals("E0001", assertThrows(BusinessException.class, () -> service.averbar(null)).getErrorCode());
        verifyNoInteractions(itg);
    }

    @Test
    void shouldRejectMissingBusinessDataWithoutCallingItg() {
        var request = new MensagemAverbacao("1009", "PUBLICO", "NOVO", "P1", null);
        assertThrows(BusinessException.class, () -> service.averbar(request));
        verifyNoInteractions(itg);
    }

    @Test
    void shouldForwardRequestUnchangedAndPreserveItgResult() {
        var request = JsonMapper.builder().build().readValue("""
            {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1",
             "dadosNegocio":{"nrContrato":"C1","vlLiberado":500.50,"qtParcelas":12,
             "cnpjConvenio":"042498600000171","codConvenioExt":"1009"}}
            """, MensagemAverbacao.class);
        var expected = RespostaAverbadora.de(
            new RespostaAverbadora.Resultado("SU00002", true, "OK", new BigDecimal("998877"), null));
        when(itg.averbar(request)).thenReturn(expected);

        assertSame(expected, service.averbar(request));
        assertEquals("500.50", request.dadosNegocio().vlLiberado());
        assertEquals("12", request.dadosNegocio().qtParcelas());
        assertEquals("042498600000171", request.dadosNegocio().cnpjConvenio());
        assertEquals("1009", request.dadosNegocio().codConvenioExt());
        verify(itg).averbar(same(request));
    }

    @Test
    void shouldSendConvenioFromRequestWithoutExternalLookup() {
        service.averbar(base);

        verify(itg).averbar(same(base));
        assertEquals("1009", base.codConvenio());
    }
}