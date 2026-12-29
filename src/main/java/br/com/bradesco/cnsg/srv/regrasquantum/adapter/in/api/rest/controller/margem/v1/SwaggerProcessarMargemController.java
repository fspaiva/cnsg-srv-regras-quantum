package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.controller.margem.v1;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ConsultarMargemRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ResultadoProcessarMargemResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Processar Margem", description = "Operações para processamento de margem consignável")
@RequestMapping("/api/v1/margem")
public interface SwaggerProcessarMargemController {

    @Operation(
            summary = "Consultar margem consignável",
            description = "Consulta a margem e retorna os vínculos com código de trava e elegibilidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso", content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ResultadoProcessarMargemResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content(mediaType = "application/json"))
    })
    @GetMapping
    ResponseEntity<ResultadoProcessarMargemResponseDto> consultarMargem(@Valid ConsultarMargemRequestDto request);
}
