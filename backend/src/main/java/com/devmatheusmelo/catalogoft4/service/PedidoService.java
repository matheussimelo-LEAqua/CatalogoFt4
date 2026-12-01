package com.devmatheusmelo.catalogoft4.service;

import com.devmatheusmelo.catalogoft4.domain.Pedido;
import com.devmatheusmelo.catalogoft4.domain.Produto;
import com.devmatheusmelo.catalogoft4.dto.request.CriarPedidoRequest;
import com.devmatheusmelo.catalogoft4.dto.request.ItemPedidoRequest;
import com.devmatheusmelo.catalogoft4.dto.response.PedidoResponse;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.repository.PedidoRepository;
import com.devmatheusmelo.catalogoft4.repository.ProdutoRepository;
import com.devmatheusmelo.catalogoft4.service.formatacao.FormatadorPedido;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final String ALFABETO_PROTOCOLO = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int MAX_TENTATIVAS_PROTOCOLO = 10;

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final FormatadorPedido formatadorPedido = new FormatadorPedido();
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public PedidoResponse criar(CriarPedidoRequest request) {
        Map<Long, Integer> quantidades = request.itens()
                .stream()
                .collect(Collectors.toMap(
                        ItemPedidoRequest::produtoId,
                        ItemPedidoRequest::quantidade,
                        Integer::sum,
                        LinkedHashMap::new
                ));

        List<Produto> produtos = produtoRepository.findAllByIdWithFabrica(
                quantidades.keySet().stream().toList()
        );
        Map<Long, Produto> porId = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, produto -> produto));

        for (Long produtoId : quantidades.keySet()) {
            if (!porId.containsKey(produtoId)) {
                throw new RecursoNaoEncontradoException("Produto não encontrado: " + produtoId);
            }
        }

        for (Produto produto : produtos) {
            if (!produto.isAtivo() || !produto.getFabrica().isAtiva()) {
                throw new ConflitoDeDadosException(
                        "Produto ou fábrica inativo para o produto: " + produto.getId()
                );
            }
        }

        Pedido pedido = new Pedido(
                gerarProtocolo(),
                request.nomeLoja().trim(),
                normalizarCnpj(request.cnpj()),
                request.nomeComprador().trim(),
                request.whatsapp().trim(),
                normalizarTextoOpcional(request.observacoes()),
                LocalDateTime.now()
        );

        quantidades.forEach((produtoId, quantidade) ->
                pedido.adicionarItem(porId.get(produtoId), quantidade)
        );

        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorProtocolo(String protocolo) {
        Pedido pedido = pedidoRepository.findByProtocolo(protocolo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
        return toResponse(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorCnpj(String cnpj) {
        String normalizado = normalizarCnpj(cnpj);
        return pedidoRepository.findByCnpjOrderByCriadoEmDesc(normalizado)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getProtocolo(),
                pedido.getNomeLoja(),
                pedido.getCnpj(),
                pedido.getNomeComprador(),
                pedido.getWhatsapp(),
                pedido.getObservacoes(),
                pedido.getCriadoEm(),
                formatadorPedido.agruparPorFabrica(pedido),
                formatadorPedido.formatarMensagem(pedido)
        );
    }

    private String gerarProtocolo() {
        for (int tentativa = 0; tentativa < MAX_TENTATIVAS_PROTOCOLO; tentativa++) {
            StringBuilder sufixo = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                int indice = random.nextInt(ALFABETO_PROTOCOLO.length());
                sufixo.append(ALFABETO_PROTOCOLO.charAt(indice));
            }
            String protocolo = "FT4-" + LocalDate.now().getYear() + "-" + sufixo;
            if (!pedidoRepository.existsByProtocolo(protocolo)) {
                return protocolo;
            }
        }
        throw new IllegalStateException(
                "Não foi possível gerar um protocolo único após " + MAX_TENTATIVAS_PROTOCOLO + " tentativas"
        );
    }

    private String normalizarTextoOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }

    private String normalizarCnpj(String cnpj) {
        if (cnpj == null) {
            throw new IllegalArgumentException("CNPJ é obrigatório e deve conter 14 dígitos");
        }
        String normalizado = cnpj.replaceAll("\\D", "");
        if (normalizado.length() != 14) {
            throw new IllegalArgumentException("CNPJ deve conter 14 dígitos numéricos");
        }
        return normalizado;
    }
}
