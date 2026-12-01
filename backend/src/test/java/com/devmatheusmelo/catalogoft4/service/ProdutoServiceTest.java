package com.devmatheusmelo.catalogoft4.service;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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
    @DisplayName("deve criar produto vinculado à fábrica")
    void deveCriarProduto() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(fabricaRepository.findById(4L)).thenReturn(Optional.of(fabrica));
        when(produtoRepository.existsByFabricaIdAndCodigoSku(4L, "SHM-HG51")).thenReturn(false);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> {
            Produto produto = invocation.getArgument(0);
            com.devmatheusmelo.catalogoft4.TestFixtures.setId(produto, 27L);
            return produto;
        });

        // ACT
        var response = service.criar(new CriarProdutoRequest(" SHM-HG51 ", "Cassete HG51", "10 velocidades",
                new BigDecimal("189.90"), null, 4L));

        // ASSERT
        assertEquals(27L, response.id());
        assertEquals("SHM-HG51", response.codigoSku());
        assertEquals("shimano", response.fabricaSlug());
    }

    @Test
    @DisplayName("deve rejeitar SKU duplicado na mesma fábrica")
    void deveRejeitarSkuDuplicado() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(fabricaRepository.findById(4L)).thenReturn(Optional.of(fabrica));
        when(produtoRepository.existsByFabricaIdAndCodigoSku(4L, "SHM-HG51")).thenReturn(true);

        // ACT e ASSERT
        assertThrows(ConflitoDeDadosException.class, () -> service.criar(new CriarProdutoRequest("SHM-HG51", "Cassete",
                null, null, null, 4L)));
    }

    @Test
    @DisplayName("deve retornar 404 quando a fábrica não existir")
    void deveRetornar404ParaFabricaInexistente() {
        // ARRANGE
        when(fabricaRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT e ASSERT
        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(new CriarProdutoRequest("SKU-1", "Pedal",
                null, null, null, 99L)));
    }

    @Test
    @DisplayName("deve buscar produtos ativos com filtros")
    void deveBuscarProdutosAtivos() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(produtoRepository.buscarAtivos(4L, "cassete")).thenReturn(
                java.util.List.of(com.devmatheusmelo.catalogoft4.TestFixtures.produto(27L, fabrica, "SHM-HG51", "Cassete", null)));

        // ACT
        var resultado = service.buscarAtivos(4L, " cassete ");

        // ASSERT
        assertEquals(1, resultado.size());
        verify(produtoRepository).buscarAtivos(4L, "cassete");
    }
}
