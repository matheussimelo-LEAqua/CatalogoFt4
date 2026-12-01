package com.devmatheusmelo.catalogoft4.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoRequest(
        @Schema(description = "Identificador do produto", example = "27")
        @NotNull
        Long produtoId,

        @Schema(description = "Quantidade solicitada", example = "12")
        @NotNull
        @Positive
        Integer quantidade
) {
}
