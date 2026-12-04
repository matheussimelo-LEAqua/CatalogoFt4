package com.devmatheusmelo.catalogoft4.service;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static com.devmatheusmelo.catalogoft4.TestFixtures.produto;
import static com.devmatheusmelo.catalogoft4.TestFixtures.setId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.domain.Produto;
import com.devmatheusmelo.catalogoft4.dto.request.CriarProdutoRequest;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.repository.FabricaRepository;
import com.devmatheusmelo.catalogoft4.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private FabricaRepository fabricaRepository;

    @InjectMocks
    private ProdutoService service;

    @Test
    @DisplayName("deve criar produto vinculado à fábrica normalizando textos")
    void deveCriarProduto() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(fabricaRepository.findById(4L)).thenReturn(Optional.of(fabrica));
        when(produtoRepository.existsByFabricaIdAndCodigoSku(4L, "SHM-HG51")).thenReturn(false);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto produto = invocation.getArgument(0);
            setId(produto, 27L);
            return produto;
        });

        CriarProdutoRequest request = new CriarProdutoRequest(
                " SHM-HG51 ",
                " Cassete HG51 ",
                "   ",
                new BigDecimal("189.90"),
                "   ",
                4L
        );

        // ACT
        var response = service.criar(request);

        // ASSERT
        assertEquals(27L, response.id());
        assertEquals("SHM-HG51", response.codigoSku());
        assertEquals("Cassete HG51", response.nome());
        assertNull(response.especificacoes());
        assertNull(response.imagemUrl());
        assertEquals("shimano", response.fabricaSlug());
    }

    @Test
    @DisplayName("deve rejeitar SKU duplicado na mesma fábrica")
    void deveRejeitarSkuDuplicado() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(fabricaRepository.findById(4L)).thenReturn(Optional.of(fabrica));
        when(produtoRepository.existsByFabricaIdAndCodigoSku(4L, "SHM-HG51")).thenReturn(true);

        CriarProdutoRequest request = new CriarProdutoRequest(
                "SHM-HG51",
                "Cassete",
                null,
                null,
                null,
                4L
        );

        // ACT e ASSERT
        assertThrows(ConflitoDeDadosException.class, () -> service.criar(request));
    }

    @Test
    @DisplayName("deve retornar 404 quando a fábrica não existir")
    void deveRetornar404ParaFabricaInexistente() {
        // ARRANGE
        when(fabricaRepository.findById(99L)).thenReturn(Optional.empty());
        CriarProdutoRequest request = new CriarProdutoRequest(
                "SKU-1",
                "Pedal",
                null,
                null,
                null,
                99L
        );

        // ACT e ASSERT
        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(request));
    }

    @Test
    @DisplayName("deve buscar produtos ativos normalizando termo de busca")
    void deveBuscarProdutosAtivos() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(produtoRepository.buscarAtivos(4L, "cassete"))
                .thenReturn(List.of(produto(27L, fabrica, "SHM-HG51", "Cassete", null)));

        // ACT
        var resultado = service.buscarAtivos(4L, "  CaSsEtE ");

        // ASSERT
        assertEquals(1, resultado.size());
        verify(produtoRepository).buscarAtivos(4L, "cassete");
    }

    @Test
    @DisplayName("deve converter termo nulo ou em branco para string vazia ao buscar produtos ativos")
    void deveNormalizarTermoNuloOuEmBranco() {
        // ARRANGE
        when(produtoRepository.buscarAtivos(null, "")).thenReturn(List.of());

        // ACT
        service.buscarAtivos(null, null);
        service.buscarAtivos(null, "   ");

        // ASSERT
        verify(produtoRepository, times(2)).buscarAtivos(null, "");
    }

    @Test
    @DisplayName("deve ativar e desativar produto existente")
    void deveAtivarEDesativarProduto() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        Produto item = produto(27L, fabrica, "SHM-HG51", "Cassete", null);
        when(produtoRepository.findById(27L)).thenReturn(Optional.of(item));

        // ACT e ASSERT
        service.desativar(27L);
        assertFalse(item.isAtivo());
        service.ativar(27L);
        assertTrue(item.isAtivo());
    }

    @Test
    @DisplayName("deve listar todos os produtos para área administrativa incluindo inativos")
    void deveListarTodosAdmin() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        Produto ativo = produto(27L, fabrica, "SHM-HG51", "Cassete HG51", null);
        Produto inativo = produto(28L, fabrica, "SHM-M6100", "Câmbio Deore", null);
        inativo.desativar();
        when(produtoRepository.findAllByOrderByAtivoDescNomeAsc()).thenReturn(List.of(ativo, inativo));

        // ACT
        var resultado = service.listarTodosAdmin();

        // ASSERT
        assertEquals(2, resultado.size());
        assertTrue(resultado.get(0).ativo());
        assertFalse(resultado.get(1).ativo());
    }

    @Test
    @DisplayName("deve lançar 404 ao ativar ou desativar produto inexistente")
    void deveLancar404ParaProdutoInexistente() {
        // ARRANGE
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT e ASSERT
        assertThrows(RecursoNaoEncontradoException.class, () -> service.ativar(99L));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.desativar(99L));
    }
}
