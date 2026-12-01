package com.devmatheusmelo.catalogoft4.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PedidoTest {

    @Test
    @DisplayName("deve guardar o snapshot do preço unitário preenchido")
    void deveGuardarSnapshotDePreco() {
        // ARRANGE
        Fabrica fabrica = new Fabrica("SRAM", "sram", "Transmissão");
        Produto produto = new Produto(
                "SRM-CAS-12",
                "Cassete Eagle",
                "12 velocidades",
                new BigDecimal("499.90"),
                null,
                fabrica
        );
        Pedido pedido = pedido();

        // ACT
        pedido.adicionarItem(produto, 3);

        // ASSERT
        assertEquals(new BigDecimal("499.90"), pedido.getItens().getFirst().getPrecoUnitario());
        assertEquals(3, pedido.getItens().getFirst().getQuantidade());
    }

    @Test
    @DisplayName("deve permitir item sem snapshot de preço")
    void devePermitirPrecoNulo() {
        // ARRANGE
        Fabrica fabrica = new Fabrica("Genérica", "generica", "Acessórios");
        Produto produto = new Produto("GEN-CAM-29", "Câmara de ar", "Aro 29", null, null, fabrica);
        Pedido pedido = pedido();

        // ACT
        pedido.adicionarItem(produto, 1);

        // ASSERT
        assertNull(pedido.getItens().getFirst().getPrecoUnitario());
    }

    @Test
    @DisplayName("deve rejeitar produto nulo e quantidade nula, zero ou negativa")
    void deveValidarItem() {
        // ARRANGE
        Pedido pedido = pedido();
        Fabrica fabrica = new Fabrica("Wellgo", "wellgo", "Pedais");
        Produto produto = new Produto("SKU-1", "Pedal", "Plataforma", null, null, fabrica);

        // ACT e ASSERT
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(null, 1));
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(produto, null));
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(produto, 0));
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(produto, -1));
    }

    @Test
    @DisplayName("deve expor os itens como coleção imutável")
    void deveExporItensImutaveis() {
        // ARRANGE
        Pedido pedido = pedido();
        Fabrica fabrica = new Fabrica("Wellgo", "wellgo", "Pedais");
        Produto produto = new Produto("SKU-1", "Pedal", "Plataforma", null, null, fabrica);
        pedido.adicionarItem(produto, 1);

        // ACT e ASSERT
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().clear());
        assertEquals(1, pedido.getItens().size());
    }

    private Pedido pedido() {
        return new Pedido(
                "FT4-2026-ABC123",
                "Ciclo Center",
                "04252011000110",
                "Mariana",
                "81999998888",
                null,
                LocalDateTime.of(2026, 1, 15, 14, 30)
        );
    }
}
