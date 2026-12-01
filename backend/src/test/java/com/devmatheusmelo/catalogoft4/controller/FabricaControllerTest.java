package com.devmatheusmelo.catalogoft4.controller;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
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
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(FabricaController.class)
@Import(GlobalExceptionHandler.class)
class FabricaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FabricaService fabricaService;

    @Test
    @DisplayName("deve listar fábricas ativas com status 200")
    void deveListarFabricas() throws Exception {
        // ARRANGE
        when(fabricaService.listarAtivas()).thenReturn(List.of(new FabricaResponse(4L, "Shimano", "shimano", "Transmissão", true)));

        // ACT e ASSERT
        mockMvc.perform(get("/api/fabricas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Shimano"));
    }

    @Test
    @DisplayName("deve criar fábrica com status 201 e Location")
    void deveCriarFabrica() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");
        when(fabricaService.criar(any(CriarFabricaRequest.class)))
                .thenReturn(new FabricaResponse(4L, "Shimano", "shimano", "Transmissão", true));

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/admin/fabricas/4"))
                .andExpect(jsonPath("$.slug").value("shimano"));
    }

    @Test
    @DisplayName("deve rejeitar fábrica inválida sem chamar service")
    void deveRejeitarFabricaInvalida() throws Exception {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("", "", "Transmissão");

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        verify(fabricaService, never()).criar(any());
    }

    @Test
    @DisplayName("deve mapear fábrica inexistente para 404")
    void deveMapearNaoEncontrada() throws Exception {
        // ARRANGE
        when(fabricaService.buscarAtivaPorSlug("inexistente"))
                .thenThrow(new RecursoNaoEncontradoException("Fábrica não encontrada"));

        // ACT e ASSERT
        mockMvc.perform(get("/api/fabricas/inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("deve mapear slug duplicado para 409")
    void deveMapearConflito() throws Exception {
        // ARRANGE
        when(fabricaService.criar(any())).thenThrow(new ConflitoDeDadosException("Slug duplicado"));
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        mockMvc.perform(post("/api/admin/fabricas")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("deve desativar fábrica com status 204")
    void deveDesativarFabrica() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(patch("/api/admin/fabricas/4/desativar"))
                .andExpect(status().isNoContent());
        verify(fabricaService).desativar(4L);
    }
}
