package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargensConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.QuantidadeVinculosInvalidaException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Component
public class ConsultaMargemItgQuantumVinculoMapper {

    private static final int MAX_VINCULOS = 5;
    private static final String PRODUTO_EMPRESTIMO = "EMPRESTIMO";

    public List<VinculoRespostaQuantumDto> toVinculos(ConsultaMargemItgQuantumDto consulta, String codTrava, String elegivel) {
        List<VinculoRespostaQuantumDto> vinculos = retornos(consulta).stream()
            .filter(Objects::nonNull)
            .filter(retorno -> Objects.nonNull(retorno.servidor()))
            .flatMap(retorno -> margensEmprestimo(retorno)
                .map(margem -> toVinculo(retorno.servidor(), margem, codTrava, elegivel)))
            .toList();

        validarQuantidade(vinculos);
        return vinculos;
    }

    private static List<RetornoConsultaMargemItgQuantumDto> retornos(ConsultaMargemItgQuantumDto consulta) {
        return Optional.ofNullable(consulta)
            .map(ConsultaMargemItgQuantumDto::dados)
            .map(DadosConsultaMargemItgQuantumDto::retornoConsultaMargem)
            .orElseGet(List::of);
    }

    private static Stream<MargemConsultaItgQuantumDto> margensEmprestimo(RetornoConsultaMargemItgQuantumDto retorno) {
        return Optional.ofNullable(retorno.margens())
            .map(MargensConsultaItgQuantumDto::margem)
            .stream()
            .flatMap(List::stream)
            .filter(ConsultaMargemItgQuantumVinculoMapper::isMargemEmprestimo);
    }

    private static boolean isMargemEmprestimo(MargemConsultaItgQuantumDto margem) {
        return Optional.ofNullable(margem)
            .map(MargemConsultaItgQuantumDto::produto)
            .filter(PRODUTO_EMPRESTIMO::equals)
            .isPresent();
    }

    private static void validarQuantidade(List<VinculoRespostaQuantumDto> vinculos) {
        if (vinculos.size() > MAX_VINCULOS) {
            throw new QuantidadeVinculosInvalidaException("ERRO_QUANTIDADE_VINCULOS",
                "Quantidade de vínculos inválida.", vinculos.size(), MAX_VINCULOS);
        }
    }

    private static VinculoRespostaQuantumDto toVinculo(ServidorConsultaItgQuantumDto servidor,
                                                       MargemConsultaItgQuantumDto margem,
                                                       String codTrava, String elegivel) {
        return new VinculoRespostaQuantumDto(
            null,
            null,
            value(servidor.matricula()),
            value(servidor.codOrgao()),
            value(servidor.vinculo()),
            value(codTrava),
            value(elegivel),
            margem.tipoReservaMargem(),
            value(servidor.cargo()),
            value(margem.produto()),
            "",
            "",
            margem.valorMargem()
        );
    }

    private static String value(String value) {
        return Objects.requireNonNullElse(value, "");
    }
}
