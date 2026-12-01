package com.devmatheusmelo.catalogoft4.service.formatacao;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static com.devmatheusmelo.catalogoft4.TestFixtures.produto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devmatheusmelo.catalogoft4.domain.Pedido;
import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormatadorPedidoTest {

    private final FormatadorPedido formatador = new FormatadorPedido();

    @Test
    @DisplayName("deve agrupar itens misturados em ordem alfabética de fábrica")
    void deveAgruparItensPorFabrica() {
        // ARRANGE
        var zefal = fabrica(1L, "Zefal", "zefal");
        var absolute = fabrica(2L, "Absolute", "absolute");
        var produtoZefal = produto(10L, zefal, "ZEF-GARRAFA", "Garrafa 750ml", null);
        var produtoAbsolute = produto(20L, absolute, "ABS-GUIDAO", "Guidão MTB", new BigDecimal("79.90"));
        Pedido pedido = pedido();
        pedido.adicionarItem(produtoZefal, 2);
        pedido.adicionarItem(produtoAbsolute, 1);

        // ACT
        var grupos = formatador.agruparPorFabrica(pedido);

        // ASSERT
        assertEquals(List.of("Absolute", "Zefal"), grupos.stream().map(g -> g.fabricaNome()).toList());
        assertEquals("ABS-GUIDAO", grupos.getFirst().itens().getFirst().codigoSku());
    }

    @Test
    @DisplayName("deve formatar mensagem com preço e observação")
    void deveFormatarMensagemCompleta() {
        // ARRANGE
        var fabrica = fabrica(1L, "Shimano", "shimano");
        Pedido pedido = pedido();
        pedido.adicionarItem(produto(10L, fabrica, "SHM-CS-HG51", "Cassete HG51", new BigDecimal("189.90")), 12);
        pedido = new Pedido("FT4-2026-ABC123", "Ciclo Center", "04252011000110", "Mariana", "81999998888",
                "Enviar na próxima visita", LocalDateTime.of(2026, 1, 15, 14, 30));
        pedido.adicionarItem(produto(10L, fabrica, "SHM-CS-HG51", "Cassete HG51", new BigDecimal("189.90")), 12);

        // ACT
        String mensagem = formatador.formatarMensagem(pedido);

        // ASSERT
        assertTrue(mensagem.contains("FT4-2026-ABC123"));
        assertTrue(mensagem.contains("CNPJ: 04.252.011/0001-10"));
        assertTrue(mensagem.contains("Observações: Enviar na próxima visita"));
        assertTrue(mensagem.contains("[SHM-CS-HG51] Cassete HG51 — Qtd: 12"));
        assertTrue(mensagem.contains("R$"));
    }

    @Test
    @DisplayName("deve omitir preço e observação quando não existirem")
    void deveFormatarMensagemSemOpcionais() {
        // ARRANGE
        Fabrica fabrica = fabrica(1L, "Kenda", "kenda");
        Pedido pedido = pedido();
        pedido.adicionarItem(produto(10L, fabrica, "KEN-ARO29", "Pneu aro 29", null), 2);

        // ACT
        String mensagem = formatador.formatarMensagem(pedido);

        // ASSERT
        assertFalse(mensagem.contains("Observações:"));
        assertFalse(mensagem.contains("Unit.:"));
    }

    private Pedido pedido() {
        return new Pedido("FT4-2026-ABC123", "Ciclo Center", "04252011000110", "Mariana", "81999998888", null,
                LocalDateTime.of(2026, 1, 15, 14, 30));
    }
}
