package com.devmatheusmelo.catalogoft4.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarFabricaRequest(
        @Schema(description = "Nome comercial da fábrica", example = "Shimano")
        @NotBlank
        @Size(max = 120)
        String nome,

        @Schema(description = "Slug público único", example = "shimano")
        @NotBlank
        @Size(max = 120)
        String slug,

        @Schema(description = "Resumo da linha representada", example = "Transmissão e componentes para bicicletas")
        @Size(max = 255)
        String categoriaResumo
) {
}
