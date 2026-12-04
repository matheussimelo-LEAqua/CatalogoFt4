package com.devmatheusmelo.catalogoft4.service;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.domain.Produto;
import com.devmatheusmelo.catalogoft4.dto.request.CriarProdutoRequest;
import com.devmatheusmelo.catalogoft4.dto.response.ProdutoResponse;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.repository.FabricaRepository;
import com.devmatheusmelo.catalogoft4.repository.ProdutoRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final FabricaRepository fabricaRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponse> buscarAtivos(Long fabricaId, String q) {
        String termo = (q == null || q.isBlank()) ? "" : q.trim().toLowerCase(Locale.ROOT);
        return produtoRepository.buscarAtivos(fabricaId, termo)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProdutoResponse criar(CriarProdutoRequest request) {
        Fabrica fabrica = fabricaRepository.findById(request.fabricaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fábrica não encontrada"));

        String sku = request.codigoSku().trim();
        if (produtoRepository.existsByFabricaIdAndCodigoSku(fabrica.getId(), sku)) {
            throw new ConflitoDeDadosException("Já existe um produto com este SKU na fábrica");
        }

        Produto produto = new Produto(
                sku,
                request.nome().trim(),
                normalizarTextoOpcional(request.especificacoes()),
                request.preco(),
                normalizarTextoOpcional(request.imagemUrl()),
                fabrica
        );

        return toResponse(produtoRepository.save(produto));
    }

    @Transactional
    public void ativar(Long id) {
        buscarEntidade(id).ativar();
    }

    @Transactional
    public void desativar(Long id) {
        buscarEntidade(id).desativar();
    }

    private Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listarTodosAdmin() {
        return produtoRepository.findAllByOrderByAtivoDescNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProdutoResponse toResponse(Produto produto) {
        Fabrica fabrica = produto.getFabrica();
        return new ProdutoResponse(
                produto.getId(),
                produto.getCodigoSku(),
                produto.getNome(),
                produto.getEspecificacoes(),
                produto.getPreco(),
                produto.getImagemUrl(),
                produto.isAtivo(),
                fabrica.getId(),
                fabrica.getNome(),
                fabrica.getSlug()
        );
    }

    private String normalizarTextoOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }
}
