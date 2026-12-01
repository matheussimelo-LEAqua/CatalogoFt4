package com.devmatheusmelo.catalogoft4.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record ItemPedidoResponse(
        @Schema(description = "Identificador do produto", example = "27")
        Long produtoId,

        @Schema(description = "SKU do produto", example = "SHM-CS-HG51-10")
        String codigoSku,

        @Schema(description = "Nome do produto", example = "Cassete Shimano HG51 10 velocidades")
        String produtoNome,

        @Schema(description = "Quantidade solicitada", example = "12")
        Integer quantidade,

        @Schema(description = "Preço unitário no momento do pedido", example = "189.90", nullable = true)
        BigDecimal precoUnitario
) {
}
