package com.devmatheusmelo.catalogoft4.controller;

import com.devmatheusmelo.catalogoft4.config.OpenApiConfig;
import com.devmatheusmelo.catalogoft4.dto.response.AdminSessaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Autenticação Admin", description = "Validação de sessão e permissões do administrador")
public class AdminAuthController {

    @Operation(summary = "Consultar sessão autenticada", description = "Valida as credenciais enviadas via HTTP Basic e retorna o username e as roles do administrador logado.")
    @ApiResponses({
               @ApiResponse(responseCode = "200", description = "Sessão administrativa validada com sucesso"),
               @ApiResponse(responseCode = "401", description = "Credenciais administrativas ausentes ou inválidas"),
               @ApiResponse(responseCode = "403", description = "Usuário autenticado sem permissão de administrador")
    })
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @GetMapping("/me")
    public ResponseEntity<AdminSessaoResponse> authentication(Authentication authentication){
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        AdminSessaoResponse adminSessaoResponse = new AdminSessaoResponse(authentication.getName(), roles);
        return ResponseEntity.ok(adminSessaoResponse);
    }

}
