package com.devmatheusmelo.catalogoft4.service.formatacao;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static com.devmatheusmelo.catalogoft4.TestFixtures.produto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.domain.Pedido;
import com.devmatheusmelo.catalogoft4.dto.response.GrupoFabricaPedidoResponse;
import com.devmatheusmelo.catalogoft4.dto.response.ItemPedidoResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormatadorPedidoTest {

    private final FormatadorPedido formatador = new FormatadorPedido();

    @Test
    @DisplayName("deve agrupar múltiplos itens misturados da mesma fábrica por id em ordem alfabética")
    void deveAgruparItensPorFabrica() {
        // ARRANGE
        Fabrica zefal1 = fabrica(1L, "Zefal", "zefal");
        Fabrica zefal2MesmoId = fabrica(1L, "Zefal", "zefal");
        Fabrica absolute1 = fabrica(2L, "Absolute", "absolute");
        Fabrica absolute2MesmoId = fabrica(2L, "Absolute", "absolute");

        Pedido pedido = pedido(null);
        pedido.adicionarItem(produto(10L, zefal1, "ZEF-GARRAFA", "Garrafa 750ml", null), 2);
        pedido.adicionarItem(produto(20L, absolute1, "ABS-GUIDAO", "Guidão MTB", new BigDecimal("79.90")), 1);
        pedido.adicionarItem(produto(11L, zefal2MesmoId, "ZEF-BOMBA", "Bomba portátil", new BigDecimal("49.90")), 3);
        pedido.adicionarItem(produto(21L, absolute2MesmoId, "ABS-SELIM", "Selim gel", null), 4);

        // ACT
        List<GrupoFabricaPedidoResponse> grupos = formatador.agruparPorFabrica(pedido);

        // ASSERT
        assertEquals(
                List.of("Absolute", "Zefal"),
                grupos.stream().map(GrupoFabricaPedidoResponse::fabricaNome).toList()
        );
        assertEquals(
                List.of("ABS-GUIDAO", "ABS-SELIM"),
                grupos.get(0).itens().stream().map(ItemPedidoResponse::codigoSku).toList()
        );
        assertEquals(
                List.of("ZEF-GARRAFA", "ZEF-BOMBA"),
                grupos.get(1).itens().stream().map(ItemPedidoResponse::codigoSku).toList()
        );
    }

    @Test
    @DisplayName("deve agrupar itens usando fallback de instância quando a fábrica não possui id")
    void deveAgruparComFallbackQuandoFabricaSemId() {
        // ARRANGE
        Fabrica fabricaSemId = new Fabrica("Shimano", "shimano", "Transmissão");
        Pedido pedido = pedido(null);
        pedido.adicionarItem(produto(10L, fabricaSemId, "SHM-CS-HG51", "Cassete HG51", null), 2);
        pedido.adicionarItem(produto(11L, fabricaSemId, "SHM-CN-HG54", "Corrente HG54", null), 5);

        // ACT
        List<GrupoFabricaPedidoResponse> grupos = formatador.agruparPorFabrica(pedido);

        // ASSERT
        assertEquals(1, grupos.size());
        assertEquals("Shimano", grupos.getFirst().fabricaNome());
        assertEquals(2, grupos.getFirst().itens().size());
    }

    @Test
    @DisplayName("deve formatar mensagem com preço e observação")
    void deveFormatarMensagemCompleta() {
        // ARRANGE
        Fabrica fabrica = fabrica(1L, "Shimano", "shimano");
        Pedido pedido = pedido("Enviar na próxima visita");
        pedido.adicionarItem(
                produto(10L, fabrica, "SHM-CS-HG51", "Cassete HG51", new BigDecimal("189.90")),
                12
        );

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
        Pedido pedido = pedido(null);
        pedido.adicionarItem(produto(10L, fabrica, "KEN-ARO29", "Pneu aro 29", null), 2);

        // ACT
        String mensagem = formatador.formatarMensagem(pedido);

        // ASSERT
        assertFalse(mensagem.contains("Observações:"));
        assertFalse(mensagem.contains("Unit.:"));
    }

    private Pedido pedido(String observacoes) {
        return new Pedido(
                "FT4-2026-ABC123",
                "Ciclo Center",
                "04252011000110",
                "Mariana",
                "81999998888",
                observacoes,
                LocalDateTime.of(2026, 1, 15, 14, 30)
        );
    }
}
