package com.devmatheusmelo.catalogoft4.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devmatheusmelo.catalogoft4.config.SecurityConfig;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(PedidoController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PedidoService pedidoService;

    @Value("${app.security.admin.username}")
    private String adminUsername;

    @Value("${app.security.admin.password}")
    private String adminPassword;

    @Test
    @DisplayName("deve criar pedido com status 201 e Location administrativa sem autenticação")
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
    @DisplayName("deve rejeitar CNPJ inválido com ErroResponse sem chamar service")
    void deveRejeitarCnpjInvalido() throws Exception {
        // ARRANGE
        CriarPedidoRequest request = new CriarPedidoRequest(
                "Ciclo Center",
                "123",
                "Mariana",
                "81999998888",
                null,
                List.of(new ItemPedidoRequest(27L, 1))
        );

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(pedidoService, never()).criar(any());
    }

    @Test
    @DisplayName("deve rejeitar lista de itens contendo elemento nulo com 400 e ErroResponse")
    void deveRejeitarItemNuloNaLista() throws Exception {
        // ARRANGE
        String jsonComItemNulo = """
                {
                  "nomeLoja": "Ciclo Center",
                  "cnpj": "04.252.011/0001-10",
                  "nomeComprador": "Mariana",
                  "whatsapp": "81999998888",
                  "itens": [null]
                }
                """;

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(jsonComItemNulo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(pedidoService, never()).criar(any());
    }

    @Test
    @DisplayName("deve rejeitar JSON malformado com 400 e ErroResponse")
    void deveRejeitarJsonMalformado() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content("{invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição inválido ou malformado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(pedidoService, never()).criar(any());
    }

    @Test
    @DisplayName("deve mapear produto inexistente para 404 com ErroResponse")
    void deveMapearProdutoInexistente() throws Exception {
        // ARRANGE
        when(pedidoService.criar(any()))
                .thenThrow(new RecursoNaoEncontradoException("Produto não encontrado"));

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Produto não encontrado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve mapear produto inativo para 409 com ErroResponse")
    void deveMapearProdutoInativo() throws Exception {
        // ARRANGE
        when(pedidoService.criar(any())).thenThrow(new ConflitoDeDadosException("Produto inativo"));

        // ACT e ASSERT
        mockMvc.perform(post("/api/pedidos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("Produto inativo"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve retornar 401 ao consultar pedido por protocolo sem credenciais")
    void deveRetornar401AoConsultarPedidoSemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos/FT4-2026-ABC123"))
                .andExpect(status().isUnauthorized());
        verify(pedidoService, never()).buscarPorProtocolo(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao consultar pedido por protocolo sem ROLE_ADMIN")
    void deveRetornar403AoConsultarPedidoSemRoleAdmin() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos/FT4-2026-ABC123"))
                .andExpect(status().isForbidden());
        verify(pedidoService, never()).buscarPorProtocolo(any());
    }

    @Test
    @DisplayName("deve consultar pedido por protocolo com status 200 usando HTTP Basic válido")
    void deveConsultarPedido() throws Exception {
        // ARRANGE
        when(pedidoService.buscarPorProtocolo("FT4-2026-ABC123")).thenReturn(pedidoResponse());

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos/FT4-2026-ABC123")
                        .with(httpBasic(adminUsername, adminPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cnpj").value("04252011000110"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear protocolo inexistente para 404 com ErroResponse")
    void deveMapearProtocoloInexistente() throws Exception {
        // ARRANGE
        when(pedidoService.buscarPorProtocolo("FT4-2026-000000"))
                .thenThrow(new RecursoNaoEncontradoException("Pedido não encontrado"));

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos/FT4-2026-000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Pedido não encontrado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve retornar 401 ao listar histórico por CNPJ sem credenciais")
    void deveRetornar401AoListarHistoricoSemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos").param("cnpj", "04.252.011/0001-10"))
                .andExpect(status().isUnauthorized());
        verify(pedidoService, never()).listarPorCnpj(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao listar histórico por CNPJ sem ROLE_ADMIN")
    void deveRetornar403AoListarHistoricoSemRoleAdmin() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos").param("cnpj", "04.252.011/0001-10"))
                .andExpect(status().isForbidden());
        verify(pedidoService, never()).listarPorCnpj(any());
    }

    @Test
    @DisplayName("deve listar histórico por CNPJ com status 200 usando HTTP Basic válido")
    void deveListarHistorico() throws Exception {
        // ARRANGE
        when(pedidoService.listarPorCnpj("04.252.011/0001-10")).thenReturn(List.of(pedidoResponse()));

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos")
                        .with(httpBasic(adminUsername, adminPassword))
                        .param("cnpj", "04.252.011/0001-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].protocolo").value("FT4-2026-ABC123"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear CNPJ inválido na consulta de histórico para 400 com ErroResponse")
    void deveRejeitarHistoricoComCnpjInvalido() throws Exception {
        // ARRANGE
        when(pedidoService.listarPorCnpj("123"))
                .thenThrow(new IllegalArgumentException("CNPJ deve conter 14 dígitos numéricos"));

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos").param("cnpj", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("CNPJ deve conter 14 dígitos numéricos"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve rejeitar consulta de histórico sem CNPJ com 400 e ErroResponse")
    void deveRejeitarHistoricoSemCnpj() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/pedidos"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Parâmetro obrigatório ausente: cnpj"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(pedidoService, never()).listarPorCnpj(any());
    }

    private CriarPedidoRequest requestValido() {
        return new CriarPedidoRequest(
                "Ciclo Center",
                "04.252.011/0001-10",
                "Mariana",
                "81999998888",
                null,
                List.of(new ItemPedidoRequest(27L, 2))
        );
    }

    private PedidoResponse pedidoResponse() {
        return new PedidoResponse(
                81L,
                "FT4-2026-ABC123",
                "Ciclo Center",
                "04252011000110",
                "Mariana",
                "81999998888",
                null,
                LocalDateTime.of(2026, 1, 15, 14, 30),
                List.of(),
                "Pré-pedido FT4-2026-ABC123"
        );
    }
}
