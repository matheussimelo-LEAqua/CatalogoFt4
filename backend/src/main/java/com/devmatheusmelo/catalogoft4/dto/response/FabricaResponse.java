package com.devmatheusmelo.catalogoft4.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record FabricaResponse(
        @Schema(description = "Identificador da fábrica", example = "4")
        Long id,

        @Schema(description = "Nome da fábrica", example = "Shimano")
        String nome,

        @Schema(description = "Slug público", example = "shimano")
        String slug,

        @Schema(description = "Resumo da categoria", example = "Transmissão e componentes")
        String categoriaResumo,

        @Schema(description = "Indica se está disponível no catálogo", example = "true")
        boolean ativa
) {
}
