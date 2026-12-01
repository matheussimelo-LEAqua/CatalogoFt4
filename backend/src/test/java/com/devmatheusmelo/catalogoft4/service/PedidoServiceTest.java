package com.devmatheusmelo.catalogoft4.service;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static com.devmatheusmelo.catalogoft4.TestFixtures.produto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.domain.Pedido;
import com.devmatheusmelo.catalogoft4.domain.Produto;
import com.devmatheusmelo.catalogoft4.dto.request.CriarPedidoRequest;
import com.devmatheusmelo.catalogoft4.dto.request.ItemPedidoRequest;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.repository.PedidoRepository;
import com.devmatheusmelo.catalogoft4.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private PedidoService service;

    @Test
    @DisplayName("deve somar produtos repetidos, normalizar CNPJ e limpar observações em branco")
    void deveConsolidarItensENormalizarCnpj() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        Produto produto = produto(27L, fabrica, "SHM-HG51", "Cassete HG51", new BigDecimal("189.90"));
        when(produtoRepository.findAllByIdWithFabrica(List.of(27L))).thenReturn(List.of(produto));
        when(pedidoRepository.existsByProtocolo(any())).thenReturn(false);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CriarPedidoRequest request = new CriarPedidoRequest(
                "Ciclo Center",
                "04.252.011/0001-10",
                "Mariana",
                "81999998888",
                "   ",
                List.of(new ItemPedidoRequest(27L, 2), new ItemPedidoRequest(27L, 3))
        );

        // ACT
        var response = service.criar(request);

        // ASSERT
        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoRepository).save(captor.capture());
        assertEquals("04252011000110", captor.getValue().getCnpj());
        assertNull(captor.getValue().getObservacoes());
        assertEquals(1, captor.getValue().getItens().size());
        assertEquals(5, captor.getValue().getItens().getFirst().getQuantidade());
        assertEquals("04252011000110", response.cnpj());
    }

    @Test
    @DisplayName("deve tentar gerar novo protocolo quando houver colisão")
    void deveRetentarProtocoloEmCasoDeColisao() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        Produto produto = produto(27L, fabrica, "SHM-HG51", "Cassete HG51", null);
        when(produtoRepository.findAllByIdWithFabrica(List.of(27L))).thenReturn(List.of(produto));
        when(pedidoRepository.existsByProtocolo(any())).thenReturn(true, false);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CriarPedidoRequest request = pedidoRequest(List.of(new ItemPedidoRequest(27L, 1)));

        // ACT
        var response = service.criar(request);

        // ASSERT
        verify(pedidoRepository, times(2)).existsByProtocolo(any());
        assertEquals("04252011000110", response.cnpj());
    }

    @Test
    @DisplayName("deve lançar erro ao esgotar limite de tentativas para protocolo único")
    void deveLancarErroQuandoEsgotarTentativasDeProtocolo() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        Produto produto = produto(27L, fabrica, "SHM-HG51", "Cassete HG51", null);
        when(produtoRepository.findAllByIdWithFabrica(List.of(27L))).thenReturn(List.of(produto));
        when(pedidoRepository.existsByProtocolo(any())).thenReturn(true);

        CriarPedidoRequest request = pedidoRequest(List.of(new ItemPedidoRequest(27L, 1)));

        // ACT e ASSERT
        assertThrows(IllegalStateException.class, () -> service.criar(request));
        verify(pedidoRepository, times(10)).existsByProtocolo(any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve lançar 404 quando algum produto não existir")
    void deveLancar404ParaProdutoInexistente() {
        // ARRANGE
        when(produtoRepository.findAllByIdWithFabrica(List.of(999L))).thenReturn(List.of());
        CriarPedidoRequest request = pedidoRequest(List.of(new ItemPedidoRequest(999L, 1)));

        // ACT e ASSERT
        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(request));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve lançar conflito para produto inativo")
    void deveLancarConflitoParaProdutoInativo() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        Produto produto = produto(27L, fabrica, "SHM-HG51", "Cassete HG51", null);
        produto.desativar();
        when(produtoRepository.findAllByIdWithFabrica(List.of(27L))).thenReturn(List.of(produto));

        CriarPedidoRequest request = pedidoRequest(List.of(new ItemPedidoRequest(27L, 1)));

        // ACT e ASSERT
        assertThrows(ConflitoDeDadosException.class, () -> service.criar(request));
    }

    @Test
    @DisplayName("deve lançar conflito para fábrica inativa")
    void deveLancarConflitoParaFabricaInativa() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        fabrica.desativar();
        Produto produto = produto(27L, fabrica, "SHM-HG51", "Cassete HG51", null);
        when(produtoRepository.findAllByIdWithFabrica(List.of(27L))).thenReturn(List.of(produto));

        CriarPedidoRequest request = pedidoRequest(List.of(new ItemPedidoRequest(27L, 1)));

        // ACT e ASSERT
        assertThrows(ConflitoDeDadosException.class, () -> service.criar(request));
    }

    @Test
    @DisplayName("deve consultar pedido por protocolo")
    void deveBuscarPorProtocolo() {
        // ARRANGE
        Pedido pedido = new Pedido(
                "FT4-2026-ABC123",
                "Ciclo Center",
                "04252011000110",
                "Mariana",
                "81999998888",
                null,
                LocalDateTime.of(2026, 1, 15, 14, 30)
        );
        when(pedidoRepository.findByProtocolo("FT4-2026-ABC123")).thenReturn(Optional.of(pedido));

        // ACT
        var response = service.buscarPorProtocolo("FT4-2026-ABC123");

        // ASSERT
        assertEquals("FT4-2026-ABC123", response.protocolo());
    }

    @Test
    @DisplayName("deve lançar 404 ao consultar protocolo inexistente")
    void deveLancar404ParaProtocoloInexistente() {
        // ARRANGE
        when(pedidoRepository.findByProtocolo("FT4-2026-000000")).thenReturn(Optional.empty());

        // ACT e ASSERT
        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.buscarPorProtocolo("FT4-2026-000000")
        );
    }

    @Test
    @DisplayName("deve normalizar CNPJ ao consultar histórico")
    void deveListarHistoricoPorCnpj() {
        // ARRANGE
        when(pedidoRepository.findByCnpjOrderByCriadoEmDesc("04252011000110")).thenReturn(List.of());

        // ACT
        var response = service.listarPorCnpj("04.252.011/0001-10");

        // ASSERT
        assertEquals(0, response.size());
        verify(pedidoRepository).findByCnpjOrderByCriadoEmDesc("04252011000110");
    }

    @Test
    @DisplayName("deve rejeitar CNPJ nulo, curto ou longo no histórico")
    void deveRejeitarCnpjInvalido() {
        // ACT e ASSERT
        assertThrows(IllegalArgumentException.class, () -> service.listarPorCnpj(null));
        assertThrows(IllegalArgumentException.class, () -> service.listarPorCnpj("123"));
        assertThrows(IllegalArgumentException.class, () -> service.listarPorCnpj("0425201100011099"));
        verify(pedidoRepository, never()).findByCnpjOrderByCriadoEmDesc(any());
    }

    private CriarPedidoRequest pedidoRequest(List<ItemPedidoRequest> itens) {
        return new CriarPedidoRequest(
                "Ciclo Center",
                "04.252.011/0001-10",
                "Mariana",
                "81999998888",
                null,
                itens
        );
    }
}
