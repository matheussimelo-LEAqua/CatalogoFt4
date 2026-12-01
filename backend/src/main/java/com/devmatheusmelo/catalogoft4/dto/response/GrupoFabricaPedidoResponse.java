package com.devmatheusmelo.catalogoft4.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record GrupoFabricaPedidoResponse(
        @Schema(description = "Identificador da fábrica", example = "4")
        Long fabricaId,

        @Schema(description = "Nome da fábrica", example = "Shimano")
        String fabricaNome,

        @Schema(description = "Itens desta fábrica")
        List<ItemPedidoResponse> itens
) {
}
