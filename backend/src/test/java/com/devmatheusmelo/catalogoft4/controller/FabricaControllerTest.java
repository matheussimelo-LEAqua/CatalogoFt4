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
import com.devmatheusmelo.catalogoft4.dto.request.CriarFabricaRequest;
import com.devmatheusmelo.catalogoft4.dto.response.FabricaResponse;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.GlobalExceptionHandler;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.service.FabricaService;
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

@WebMvcTest(FabricaController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class FabricaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FabricaService fabricaService;

    @Value("${app.security.admin.username}")
    private String adminUsername;

    @Value("${app.security.admin.password}")
    private String adminPassword;

    @Test
    @DisplayName("deve listar fábricas ativas com status 200 sem autenticação")
    void deveListarFabricas() throws Exception {
        // ARRANGE
        FabricaResponse response = new FabricaResponse(4L, "Shimano", "shimano", "Transmissão", true);
        when(fabricaService.listarAtivas()).thenReturn(List.of(response));

        // ACT e ASSERT
        mockMvc.perform(get("/api/fabricas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Shimano"));
    }

    @Test
    @DisplayName("deve buscar fábrica ativa por slug com status 200 sem autenticação")
    void deveBuscarFabricaPorSlug() throws Exception {
        // ARRANGE
        FabricaResponse response = new FabricaResponse(4L, "Shimano", "shimano", "Transmissão", true);
        when(fabricaService.buscarAtivaPorSlug("shimano")).thenReturn(response);

        // ACT e ASSERT
        mockMvc.perform(get("/api/fabricas/shimano"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.slug").value("shimano"));
    }

    @Test
    @DisplayName("deve retornar 401 ao tentar criar fábrica sem credenciais")
    void deveRetornar401AoCriarFabricaSemCredenciais() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
        verify(fabricaService, never()).criar(any());
    }

    @Test
    @DisplayName("deve retornar 401 ao tentar criar fábrica com credenciais inválidas")
    void deveRetornar401ComCredenciaisInvalidas() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .with(httpBasic(adminUsername, "senha-invalida"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Credenciais ausentes ou inválidas"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(fabricaService, never()).criar(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao tentar criar fábrica sem ROLE_ADMIN")
    void deveRetornar403AoCriarFabricaSemRoleAdmin() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
        verify(fabricaService, never()).criar(any());
    }

    @Test
    @DisplayName("deve criar fábrica com status 201 e Location usando HTTP Basic válido")
    void deveCriarFabrica() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");
        FabricaResponse response = new FabricaResponse(4L, "Shimano", "shimano", "Transmissão", true);
        when(fabricaService.criar(any(CriarFabricaRequest.class))).thenReturn(response);

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .with(httpBasic(adminUsername, adminPassword))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/admin/fabricas/4"))
                .andExpect(jsonPath("$.slug").value("shimano"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve rejeitar fábrica inválida com ErroResponse sem chamar service")
    void deveRejeitarFabricaInvalida() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("", "", "x".repeat(256));

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(fabricaService, never()).criar(any());
    }

    @Test
    @DisplayName("deve mapear fábrica inexistente para 404 com ErroResponse")
    void deveMapearNaoEncontrada() throws Exception {
        // ARRANGE
        when(fabricaService.buscarAtivaPorSlug("inexistente"))
                .thenThrow(new RecursoNaoEncontradoException("Fábrica não encontrada"));

        // ACT e ASSERT
        mockMvc.perform(get("/api/fabricas/inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Fábrica não encontrada"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear slug duplicado para 409 com ErroResponse")
    void deveMapearConflito() throws Exception {
        // ARRANGE
        when(fabricaService.criar(any())).thenThrow(new ConflitoDeDadosException("Slug duplicado"));
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("Slug duplicado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve retornar 401 ao tentar ativar fábrica sem credenciais")
    void deveRetornar401AoAtivarFabricaSemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/4/ativar"))
                .andExpect(status().isUnauthorized());
        verify(fabricaService, never()).ativar(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve ativar fábrica com status 204")
    void deveAtivarFabrica() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/4/ativar"))
                .andExpect(status().isNoContent());
        verify(fabricaService).ativar(4L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear 404 ao ativar fábrica inexistente")
    void deveMapear404AoAtivarFabricaInexistente() throws Exception {
        // ARRANGE
        doThrow(new RecursoNaoEncontradoException("Fábrica não encontrada"))
                .when(fabricaService)
                .ativar(99L);

        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/99/ativar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Fábrica não encontrada"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve desativar fábrica com status 204")
    void deveDesativarFabrica() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/4/desativar"))
                .andExpect(status().isNoContent());
        verify(fabricaService).desativar(4L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve mapear 404 ao desativar fábrica inexistente")
    void deveMapear404AoDesativarFabricaInexistente() throws Exception {
        // ARRANGE
        doThrow(new RecursoNaoEncontradoException("Fábrica não encontrada"))
                .when(fabricaService)
                .desativar(99L);

        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/99/desativar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Fábrica não encontrada"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("deve retornar 400 com ErroResponse para id com tipo inválido")
    void deveRejeitarIdComTipoInvalido() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/abc/ativar"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Parâmetro inválido: id"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(fabricaService, never()).ativar(any());
    }

    @Test
    @DisplayName("deve retornar 401 ao listar todas as fábricas admin sem credenciais")
    void deveRetornar401AoListarTodasFabricasAdminSemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/fabricas"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Credenciais ausentes ou inválidas"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(fabricaService, never()).listarTodasAdmin();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao listar todas as fábricas admin sem ROLE_ADMIN")
    void deveRetornar403AoListarTodasFabricasAdminSemRoleAdmin() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/fabricas"))
                .andExpect(status().isForbidden());
        verify(fabricaService, never()).listarTodasAdmin();
    }

    @Test
    @DisplayName("deve listar fábricas ativas e inativas com status 200 usando HTTP Basic válido")
    void deveListarTodasFabricasAdmin() throws Exception {
        // ARRANGE
        FabricaResponse ativa = new FabricaResponse(4L, "Shimano", "shimano", "Transmissão", true);
        FabricaResponse inativa = new FabricaResponse(5L, "Absolute", "absolute", "Quadros", false);
        when(fabricaService.listarTodasAdmin()).thenReturn(List.of(ativa, inativa));

        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/fabricas")
                        .with(httpBasic(adminUsername, adminPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Shimano"))
                .andExpect(jsonPath("$[0].ativa").value(true))
                .andExpect(jsonPath("$[1].nome").value("Absolute"))
                .andExpect(jsonPath("$[1].ativa").value(false));
    }
}
