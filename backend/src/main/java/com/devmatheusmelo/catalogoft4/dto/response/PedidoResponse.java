package com.devmatheusmelo.catalogoft4.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        @Schema(description = "Identificador interno", example = "81")
        Long id,

        @Schema(description = "Protocolo público do pedido", example = "FT4-2026-A3F91C")
        String protocolo,

        @Schema(description = "Nome da loja", example = "Ciclo Center Comércio de Bicicletas Ltda.")
        String nomeLoja,

        @Schema(description = "CNPJ normalizado", example = "04252011000110")
        String cnpj,

        @Schema(description = "Nome do comprador", example = "Mariana Alves")
        String nomeComprador,

        @Schema(description = "WhatsApp de contato", example = "81999998888")
        String whatsapp,

        @Schema(description = "Observações", example = "Separar itens para retirada na próxima visita")
        String observacoes,

        @Schema(description = "Data e hora de criação", example = "2026-01-15T14:30:00")
        LocalDateTime criadoEm,

        @Schema(description = "Itens agrupados por fábrica")
        List<GrupoFabricaPedidoResponse> gruposPorFabrica,

        @Schema(description = "Mensagem pronta para envio por WhatsApp", example = "Pré-pedido FT4-2026-A3F91C")
        String mensagemWhatsapp
) {
}
