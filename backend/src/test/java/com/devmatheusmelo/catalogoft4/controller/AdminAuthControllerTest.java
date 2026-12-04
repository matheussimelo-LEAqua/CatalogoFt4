package com.devmatheusmelo.catalogoft4.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devmatheusmelo.catalogoft4.config.SecurityConfig;
import com.devmatheusmelo.catalogoft4.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminAuthController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class AdminAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Value("${app.security.admin.username}")
    private String adminUsername;

    @Value("${app.security.admin.password}")
    private String adminPassword;

    @Test
    @DisplayName("deve retornar 401 com ErroResponse e sem WWW-Authenticate ao consultar sessão sem credenciais")
    void deveRetornar401SemCredenciais() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Credenciais ausentes ou inválidas"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("deve retornar 401 com ErroResponse e sem WWW-Authenticate ao consultar sessão com credenciais inválidas")
    void deveRetornar401ComCredenciaisInvalidas() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/me")
                        .with(httpBasic(adminUsername, "senha-invalida")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Credenciais ausentes ou inválidas"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("deve retornar 403 ao consultar sessão admin sem ROLE_ADMIN")
    void deveRetornar403SemRoleAdmin() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("deve retornar 200 com username e roles para administrador autenticado via HTTP Basic")
    void deveRetornar200ParaAdminAutenticado() throws Exception {
        // ACT e ASSERT
        mockMvc.perform(get("/api/admin/me")
                        .with(httpBasic(adminUsername, adminPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(adminUsername))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")));
    }
}
