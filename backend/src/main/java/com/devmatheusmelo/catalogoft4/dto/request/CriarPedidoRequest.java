package com.devmatheusmelo.catalogoft4.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.hibernate.validator.constraints.br.CNPJ;

public record CriarPedidoRequest(
        @Schema(description = "Razão social ou nome da loja", example = "Ciclo Center Comércio de Bicicletas Ltda.")
        @NotBlank
        @Size(max = 150)
        String nomeLoja,

        @Schema(description = "CNPJ da loja", example = "04.252.011/0001-10")
        @NotBlank
        @CNPJ
        String cnpj,

        @Schema(description = "Nome do comprador", example = "Mariana Alves")
        @NotBlank
        @Size(max = 120)
        String nomeComprador,

        @Schema(description = "WhatsApp para contato comercial", example = "81999998888")
        @NotBlank
        @Size(max = 20)
        String whatsapp,

        @Schema(description = "Observações do lojista", example = "Separar itens para retirada na próxima visita")
        @Size(max = 500)
        String observacoes,

        @Schema(description = "Itens do pré-pedido", example = "[{\"produtoId\":27,\"quantidade\":12}]")
        @NotEmpty
        List<@NotNull @Valid ItemPedidoRequest> itens
) {
}
