package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.DadosQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.MargemQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.MargensQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.MensagemQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.RetJornadaQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.RetornoConsultaMargemQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.ServidorQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargensConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetJornadaRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MensagemQuantumMapper {
    MensagemQuantumPayload toPayload(RetJornadaRespostaQuantumDto mensagem);
    RetJornadaQuantumPayload toPayload(ConsultaMargemItgQuantumDto consulta);
    DadosQuantumPayload toPayload(DadosConsultaMargemItgQuantumDto dados);
    RetornoConsultaMargemQuantumPayload toPayload(RetornoConsultaMargemItgQuantumDto retorno);
    MargensQuantumPayload toPayload(MargensConsultaItgQuantumDto margens);
    MargemQuantumPayload toPayload(MargemConsultaItgQuantumDto margem);
    ServidorQuantumPayload toPayload(ServidorConsultaItgQuantumDto servidor);
}
