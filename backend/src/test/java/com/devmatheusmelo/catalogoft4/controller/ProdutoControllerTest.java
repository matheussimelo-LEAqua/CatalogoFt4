package com.devmatheusmelo.catalogoft4.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devmatheusmelo.catalogoft4.dto.request.CriarProdutoRequest;
import com.devmatheusmelo.catalogoft4.dto.response.ProdutoResponse;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.GlobalExceptionHandler;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.service.ProdutoService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(ProdutoController.class)
@Import(GlobalExceptionHandler.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProdutoService produtoService;

    @Test
    @DisplayName("deve buscar produtos com filtros")
    void deveBuscarProdutos() throws Exception {
        // ARRANGE
        when(produtoService.buscarAtivos(4L, "cassete")).thenReturn(List.of(produtoResponse()));

        // ACT e ASSERT
        mockMvc.perform(get("/api/produtos").param("fabricaId", "4").param("q", "cassete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigoSku").value("SHM-HG51"));
    }

    @Test
    @DisplayName("deve criar produto com status 201 e Location")
    void deveCriarProduto() throws Exception {
        // ARRANGE
        CriarProdutoRequest request = new CriarProdutoRequest("SHM-HG51", "Cassete HG51", "10 velocidades",
                new BigDecimal("189.90"), null, 4L);
        when(produtoService.criar(any())).thenReturn(produtoResponse());

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/admin/produtos/27"))
                .andExpect(jsonPath("$.fabricaNome").value("Shimano"));
    }

    @Test
    @DisplayName("deve rejeitar produto inválido sem chamar service")
    void deveRejeitarProdutoInvalido() throws Exception {
        // ARRANGE
        CriarProdutoRequest request = new CriarProdutoRequest("", "", null, BigDecimal.ZERO, null, null);

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        verify(produtoService, never()).criar(any());
    }

    @Test
    @DisplayName("deve mapear fábrica ausente para 404")
    void deveMapearFabricaAusente() throws Exception {
        // ARRANGE
        when(produtoService.criar(any())).thenThrow(new RecursoNaoEncontradoException("Fábrica não encontrada"));
        CriarProdutoRequest request = new CriarProdutoRequest("SHM-HG51", "Cassete HG51", null, null, null, 99L);

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("deve mapear SKU duplicado para 409")
    void deveMapearSkuDuplicado() throws Exception {
        // ARRANGE
        when(produtoService.criar(any())).thenThrow(new ConflitoDeDadosException("SKU duplicado"));
        CriarProdutoRequest request = new CriarProdutoRequest("SHM-HG51", "Cassete HG51", null, null, null, 4L);

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("deve ativar produto com status 204")
    void deveAtivarProduto() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/produtos/27/ativar"))
                .andExpect(status().isNoContent());
        verify(produtoService).ativar(27L);
    }

    private ProdutoResponse produtoResponse() {
        return new ProdutoResponse(27L, "SHM-HG51", "Cassete HG51", "10 velocidades", new BigDecimal("189.90"), null,
                true, 4L, "Shimano", "shimano");
    }
}
