package com.devmatheusmelo.catalogoft4.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CriarProdutoRequest(
        @Schema(description = "SKU do produto na fábrica", example = "SHM-CS-HG51-10")
        @NotBlank String codigoSku,
        @Schema(description = "Nome comercial da peça", example = "Cassete Shimano HG51 10 velocidades")
        @NotBlank String nome,
        @Schema(description = "Especificações técnicas", example = "11-36 dentes; compatível com 10v")
        String especificacoes,
        @Schema(description = "Preço de referência em reais", example = "189.90", nullable = true)
        @Positive BigDecimal preco,
        @Schema(description = "URL da imagem do produto", example = "https://cdn.ft4.com.br/produtos/hg51.jpg", nullable = true)
        String imagemUrl,
        @Schema(description = "Identificador da fábrica", example = "4")
        @NotNull Long fabricaId
) {
}
