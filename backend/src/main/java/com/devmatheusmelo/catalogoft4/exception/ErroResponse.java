package com.devmatheusmelo.catalogoft4.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Resposta padronizada para erros da API")
public record ErroResponse(
        @Schema(description = "Status HTTP", example = "404")
        int status,

        @Schema(description = "Mensagem do erro", example = "Fábrica não encontrada")
        String mensagem,

        @Schema(description = "Instante do erro", example = "2026-01-15T14:30:00Z")
        Instant timestamp
) {
}
