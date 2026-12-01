package com.devmatheusmelo.catalogoft4.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devmatheusmelo.catalogoft4.dto.request.CriarPedidoRequest;
import com.devmatheusmelo.catalogoft4.dto.request.ItemPedidoRequest;
import com.devmatheusmelo.catalogoft4.dto.response.PedidoResponse;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.GlobalExceptionHandler;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.service.PedidoService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(PedidoController.class)
@Import(GlobalExceptionHandler.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    @DisplayName("deve criar pedido com status 201 e Location administrativa")
    void deveCriarPedido() throws Exception {
        // ARRANGE
        when(pedidoService.criar(any())).thenReturn(pedidoResponse());

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/admin/pedidos/FT4-2026-ABC123"))
                .andExpect(jsonPath("$.protocolo").value("FT4-2026-ABC123"));
    }

    @Test
    @DisplayName("deve rejeitar CNPJ inválido sem chamar service")
    void deveRejeitarCnpjInvalido() throws Exception {
        // ARRANGE
        CriarPedidoRequest request = new CriarPedidoRequest("Ciclo Center", "123", "Mariana", "81999998888", null,
                List.of(new ItemPedidoRequest(27L, 1)));

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        verify(pedidoService, never()).criar(any());
    }

    @Test
    @DisplayName("deve mapear produto inexistente para 404")
    void deveMapearProdutoInexistente() throws Exception {
        // ARRANGE
        when(pedidoService.criar(any())).thenThrow(new RecursoNaoEncontradoException("Produto não encontrado"));

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("deve mapear produto inativo para 409")
    void deveMapearProdutoInativo() throws Exception {
        // ARRANGE
        when(pedidoService.criar(any())).thenThrow(new ConflitoDeDadosException("Produto inativo"));

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("deve consultar pedido por protocolo")
    void deveConsultarPedido() throws Exception {
        // ARRANGE
        when(pedidoService.buscarPorProtocolo("FT4-2026-ABC123")).thenReturn(pedidoResponse());

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos/FT4-2026-ABC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cnpj").value("04252011000110"));
    }

    @Test
    @DisplayName("deve listar histórico por CNPJ")
    void deveListarHistorico() throws Exception {
        // ARRANGE
        when(pedidoService.listarPorCnpj("04.252.011/0001-10")).thenReturn(List.of(pedidoResponse()));

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos").param("cnpj", "04.252.011/0001-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].protocolo").value("FT4-2026-ABC123"));
    }

    @Test
    @DisplayName("deve rejeitar consulta de histórico sem CNPJ")
    void deveRejeitarHistoricoSemCnpj() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos"))
                .andExpect(status().isBadRequest());
        verify(pedidoService, never()).listarPorCnpj(any());
    }

    private CriarPedidoRequest requestValido() {
        return new CriarPedidoRequest("Ciclo Center", "04.252.011/0001-10", "Mariana", "81999998888", null,
                List.of(new ItemPedidoRequest(27L, 2)));
    }

    private PedidoResponse pedidoResponse() {
        return new PedidoResponse(81L, "FT4-2026-ABC123", "Ciclo Center", "04252011000110", "Mariana", "81999998888",
                null, LocalDateTime.of(2026, 1, 15, 14, 30), List.of(), "Pré-pedido FT4-2026-ABC123");
    }
}
