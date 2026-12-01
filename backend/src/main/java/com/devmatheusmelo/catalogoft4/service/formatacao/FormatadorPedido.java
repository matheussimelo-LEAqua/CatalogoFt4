package com.devmatheusmelo.catalogoft4.service.formatacao;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.domain.ItemPedido;
import com.devmatheusmelo.catalogoft4.domain.Pedido;
import com.devmatheusmelo.catalogoft4.dto.response.GrupoFabricaPedidoResponse;
import com.devmatheusmelo.catalogoft4.dto.response.ItemPedidoResponse;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FormatadorPedido {

    public List<GrupoFabricaPedidoResponse> agruparPorFabrica(Pedido pedido) {
        Map<Fabrica, List<ItemPedido>> agrupados = pedido.getItens().stream()
                .collect(java.util.stream.Collectors.groupingBy(item -> item.getProduto().getFabrica(), LinkedHashMap::new, java.util.stream.Collectors.toList()));
        return agrupados.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Fabrica::getNome, String.CASE_INSENSITIVE_ORDER)))
                .map(entry -> new GrupoFabricaPedidoResponse(entry.getKey().getId(), entry.getKey().getNome(),
                        entry.getValue().stream().map(this::toItemResponse).toList()))
                .toList();
    }

    public String formatarMensagem(Pedido pedido) {
        StringBuilder mensagem = new StringBuilder();
        mensagem.append("*Pré-pedido FT4 — ").append(pedido.getProtocolo()).append("*\n")
                .append("Loja: ").append(pedido.getNomeLoja()).append("\n")
                .append("CNPJ: ").append(formatarCnpj(pedido.getCnpj())).append("\n")
                .append("Comprador: ").append(pedido.getNomeComprador()).append("\n")
                .append("WhatsApp: ").append(pedido.getWhatsapp()).append("\n");
        if (pedido.getObservacoes() != null && !pedido.getObservacoes().isBlank()) {
            mensagem.append("Observações: ").append(pedido.getObservacoes()).append("\n");
        }
        for (GrupoFabricaPedidoResponse grupo : agruparPorFabrica(pedido)) {
            mensagem.append("\n*").append(grupo.fabricaNome()).append("*\n");
            for (ItemPedidoResponse item : grupo.itens()) {
                mensagem.append("[").append(item.codigoSku()).append("] ").append(item.produtoNome())
                        .append(" — Qtd: ").append(item.quantidade());
                if (item.precoUnitario() != null) {
                    mensagem.append(" — Unit.: ").append(formatarMoeda(item.precoUnitario()));
                }
                mensagem.append("\n");
            }
        }
        return mensagem.toString().trim();
    }

    private ItemPedidoResponse toItemResponse(ItemPedido item) {
        return new ItemPedidoResponse(item.getProduto().getId(), item.getProduto().getCodigoSku(), item.getProduto().getNome(),
                item.getQuantidade(), item.getPrecoUnitario());
    }

    private String formatarCnpj(String cnpj) {
        if (cnpj == null || cnpj.length() != 14) return cnpj;
        return "%s.%s.%s/%s-%s".formatted(cnpj.substring(0, 2), cnpj.substring(2, 5), cnpj.substring(5, 8),
                cnpj.substring(8, 12), cnpj.substring(12));
    }

    private String formatarMoeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.of("pt", "BR")).format(valor);
    }
}
