package com.devmatheusmelo.catalogoft4.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record ProdutoResponse(
        @Schema(description = "Identificador do produto", example = "27")
        Long id,

        @Schema(description = "SKU", example = "SHM-CS-HG51-10")
        String codigoSku,

        @Schema(description = "Nome do produto", example = "Cassete Shimano HG51 10 velocidades")
        String nome,

        @Schema(description = "Especificações técnicas", example = "11-36 dentes; compatível com 10v")
        String especificacoes,

        @Schema(description = "Preço de referência", example = "189.90", nullable = true)
        BigDecimal preco,

        @Schema(description = "Imagem do produto", example = "https://cdn.ft4.com.br/produtos/hg51.jpg", nullable = true)
        String imagemUrl,

        @Schema(description = "Indica se está ativo", example = "true")
        boolean ativo,

        @Schema(description = "Identificador da fábrica", example = "4")
        Long fabricaId,

        @Schema(description = "Nome da fábrica", example = "Shimano")
        String fabricaNome,

        @Schema(description = "Slug da fábrica", example = "shimano")
        String fabricaSlug
) {
}
