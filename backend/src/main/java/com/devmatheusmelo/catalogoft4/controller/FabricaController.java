package com.devmatheusmelo.catalogoft4.controller;

import com.devmatheusmelo.catalogoft4.config.OpenApiConfig;
import com.devmatheusmelo.catalogoft4.dto.request.CriarFabricaRequest;
import com.devmatheusmelo.catalogoft4.dto.response.FabricaResponse;
import com.devmatheusmelo.catalogoft4.service.FabricaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Fábricas", description = "Catálogo de fábricas representadas")
public class FabricaController {

    private final FabricaService fabricaService;

    // === ÁREA PÚBLICA ===

    @GetMapping("/fabricas")
    @Operation(summary = "Lista fábricas ativas")
    @ApiResponse(responseCode = "200", description = "Fábricas ativas")
    public ResponseEntity<List<FabricaResponse>> listar() {
        return ResponseEntity.ok(fabricaService.listarAtivas());
    }

    @GetMapping("/fabricas/{slug}")
    @Operation(summary = "Consulta fábrica ativa por slug")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fábrica encontrada"),
            @ApiResponse(responseCode = "404", description = "Fábrica não encontrada")
    })
    public ResponseEntity<FabricaResponse> buscar(@PathVariable String slug) {
        return ResponseEntity.ok(fabricaService.buscarAtivaPorSlug(slug));
    }

    // === ÁREA ADM ===

    @PostMapping("/admin/fabricas")
    @Operation(summary = "Cadastra uma fábrica")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Fábrica criada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Slug já cadastrado")
    })
    public ResponseEntity<FabricaResponse> criar(@Valid @RequestBody CriarFabricaRequest request) {
        FabricaResponse response = fabricaService.criar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @PatchMapping("/admin/fabricas/{id}/ativar")
    @Operation(summary = "Ativa uma fábrica")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Fábrica ativada"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Fábrica não encontrada")
    })
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        fabricaService.ativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/fabricas/{id}/desativar")
    @Operation(summary = "Desativa uma fábrica")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Fábrica desativada"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Fábrica não encontrada")
    })
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        fabricaService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Listar todas as fábricas (Admin)",
            description = "Retorna todas as fábricas cadastradas, incluindo ativas e inativas, ordenadas por status e nome."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista completa de fábricas retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Credenciais administrativas ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    })
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @GetMapping("/admin/fabricas")
    public ResponseEntity<List<FabricaResponse>> listarTodasAdmin() {
        return ResponseEntity.ok(fabricaService.listarTodasAdmin());
    }
}
