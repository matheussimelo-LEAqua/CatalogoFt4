package com.devmatheusmelo.catalogoft4.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CriarFabricaRequest(
        @Schema(description = "Nome comercial da fábrica", example = "Shimano")
        @NotBlank String nome,
        @Schema(description = "Slug público único", example = "shimano")
        @NotBlank String slug,
        @Schema(description = "Resumo da linha representada", example = "Transmissão e componentes para bicicletas")
        String categoriaResumo
) {
}
