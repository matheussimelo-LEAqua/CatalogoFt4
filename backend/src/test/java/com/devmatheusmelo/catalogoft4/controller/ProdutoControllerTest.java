package com.devmatheusmelo.catalogoft4.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devmatheusmelo.catalogoft4.config.SecurityConfig;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(ProdutoController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProdutoService produtoService;

    @Value("${app.security.admin.username}")
    private String adminUsername;

    @Value("${app.security.admin.password}")
    private String adminPassword;

    @Test
    @DisplayName("deve buscar produtos com filtros sem autenticação")
    void deveBuscarProdutos() throws Exception {
        // ARRANGE
        when(produtoService.buscarAtivos(4L, "cassete")).thenReturn(List.of(produtoResponse()));

        // ACT e ASSERT
        mockMvc.perform(get("/api/produtos")
                        .param("fabricaId", "4")
                        .param("q", "cassete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigoSku").value("SHM-HG51"));
    }

    @Test
    @DisplayName("deve retornar 401 ao tentar criar produto sem credenciais")
    void deveRetornar401AoCriarProdutoSemCredenciais() throws Exception {
        // ARRANGE
        CriarProdutoRequest request = new CriarProdutoRequest(
                "SHM-HG51",
                "Cassete HG51",
                "10 velocidades",
                new BigDecimal("189.90"),
                null,
                4L
        );

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
        verify(produtoService, never()).criar(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao tentar criar produto sem ROLE_ADMIN")
    void deveRetornar403AoCriarProdutoSemRoleAdmin() throws Exception {
        // ARRANGE
        CriarProdutoRequest request = new CriarProdutoRequest(
                "SHM-HG51",
                "Cassete HG51",
                "10 velocidades",
                new BigDecimal("189.90"),
                null,
                4L
        );

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
        verify(produtoService, never()).criar(any());
    }

    @Test
    @DisplayName("deve criar produto com status 201 e Location usando HTTP Basic válido")
    void deveCriarProduto() throws Exception {
        // ARRANGE
        CriarProdutoRequest request = new CriarProdutoRequest(
                "SHM-HG51",
                "Cassete HG51",
                "10 velocidades",
                new BigDecimal("189.90"),
                null,
                4L
        );
        when(produtoService.criar(any())).thenReturn(produtoResponse());

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .with(httpBasic(adminUsername, adminPassword))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/admin/produtos/27"))
                .andExpect(jsonPath("$.fabricaNome").value("Shimano"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve rejeitar produto inválido com ErroResponse sem chamar service")
    void deveRejeitarProdutoInvalido() throws Exception {
        // ARRANGE
        CriarProdutoRequest request = new CriarProdutoRequest(
                "",
                "",
                null,
                new BigDecimal("10.999"),
                null,
                0L
        );

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(produtoService, never()).criar(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear fábrica ausente para 404 com ErroResponse")
    void deveMapearFabricaAusente() throws Exception {
        // ARRANGE
        when(produtoService.criar(any()))
                .thenThrow(new RecursoNaoEncontradoException("Fábrica não encontrada"));
        CriarProdutoRequest request = new CriarProdutoRequest(
                "SHM-HG51",
                "Cassete HG51",
                null,
                null,
                null,
                99L
        );

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Fábrica não encontrada"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear SKU duplicado para 409 com ErroResponse")
    void deveMapearSkuDuplicado() throws Exception {
        // ARRANGE
        when(produtoService.criar(any())).thenThrow(new ConflitoDeDadosException("SKU duplicado"));
        CriarProdutoRequest request = new CriarProdutoRequest(
                "SHM-HG51",
                "Cassete HG51",
                null,
                null,
                null,
                4L
        );

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/produtos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("SKU duplicado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve retornar 401 ao tentar desativar produto sem credenciais")
    void deveRetornar401AoDesativarProdutoSemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/produtos/27/desativar"))
                .andExpect(status().isUnauthorized());
        verify(produtoService, never()).desativar(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve ativar produto com status 204")
    void deveAtivarProduto() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/produtos/27/ativar"))
                .andExpect(status().isNoContent());
        verify(produtoService).ativar(27L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear 404 ao ativar produto inexistente")
    void deveMapear404AoAtivarProdutoInexistente() throws Exception {
        // ARRANGE
        doThrow(new RecursoNaoEncontradoException("Produto não encontrado"))
                .when(produtoService)
                .ativar(99L);

        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/produtos/99/ativar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Produto não encontrado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve desativar produto com status 204")
    void deveDesativarProduto() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/produtos/27/desativar"))
                .andExpect(status().isNoContent());
        verify(produtoService).desativar(27L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear 404 ao desativar produto inexistente")
    void deveMapear404AoDesativarProdutoInexistente() throws Exception {
        // ARRANGE
        doThrow(new RecursoNaoEncontradoException("Produto não encontrado"))
                .when(produtoService)
                .desativar(99L);

        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/produtos/99/desativar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Produto não encontrado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve retornar 401 ao listar todos os produtos admin sem credenciais")
    void deveRetornar401AoListarTodosProdutosAdminSemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/produtos"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Credenciais ausentes ou inválidas"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(produtoService, never()).listarTodosAdmin();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao listar todos os produtos admin sem ROLE_ADMIN")
    void deveRetornar403AoListarTodosProdutosAdminSemRoleAdmin() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/produtos"))
                .andExpect(status().isForbidden());
        verify(produtoService, never()).listarTodosAdmin();
    }

    @Test
    @DisplayName("deve listar produtos ativos e inativos com status 200 usando HTTP Basic válido")
    void deveListarTodosProdutosAdmin() throws Exception {
        // ARRANGE
        ProdutoResponse ativo = produtoResponse();
        ProdutoResponse inativo = new ProdutoResponse(
                28L,
                "SHM-RD-M6100",
                "Câmbio Deore M6100",
                "12 velocidades",
                new BigDecimal("349.90"),
                null,
                false,
                4L,
                "Shimano",
                "shimano"
        );
        when(produtoService.listarTodosAdmin()).thenReturn(List.of(ativo, inativo));

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/produtos")
                        .with(httpBasic(adminUsername, adminPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigoSku").value("SHM-HG51"))
                .andExpect(jsonPath("$[0].ativo").value(true))
                .andExpect(jsonPath("$[1].codigoSku").value("SHM-RD-M6100"))
                .andExpect(jsonPath("$[1].ativo").value(false));
    }

    private ProdutoResponse produtoResponse() {
        return new ProdutoResponse(
                27L,
                "SHM-HG51",
                "Cassete HG51",
                "10 velocidades",
                new BigDecimal("189.90"),
                null,
                true,
                4L,
                "Shimano",
                "shimano"
        );
    }
}
