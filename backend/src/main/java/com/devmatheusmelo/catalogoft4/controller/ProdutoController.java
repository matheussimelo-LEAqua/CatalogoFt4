package com.devmatheusmelo.catalogoft4.controller;

import com.devmatheusmelo.catalogoft4.config.OpenApiConfig;
import com.devmatheusmelo.catalogoft4.dto.request.CriarProdutoRequest;
import com.devmatheusmelo.catalogoft4.dto.response.ProdutoResponse;
import com.devmatheusmelo.catalogoft4.service.ProdutoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Produtos", description = "Catálogo de peças para lojistas")
public class ProdutoController {

    private final ProdutoService produtoService;

    // === ÁREA PÚBLICA ===

    @GetMapping("/produtos")
    @Operation(summary = "Pesquisa produtos ativos")
    @ApiResponse(responseCode = "200", description = "Produtos encontrados")
    public ResponseEntity<List<ProdutoResponse>> listar(
            @RequestParam(required = false) Long fabricaId,
            @RequestParam(required = false) String q
    ) {
        return ResponseEntity.ok(produtoService.buscarAtivos(fabricaId, q));
    }

    // === ÁREA ADM ===

    @PostMapping("/admin/produtos")
    @Operation(summary = "Cadastra um produto")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Fábrica não encontrada"),
            @ApiResponse(responseCode = "409", description = "SKU já cadastrado na fábrica")
    })
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody CriarProdutoRequest request) {
        ProdutoResponse response = produtoService.criar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @PatchMapping("/admin/produtos/{id}/ativar")
    @Operation(summary = "Ativa um produto")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produto ativado"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        produtoService.ativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/produtos/{id}/desativar")
    @Operation(summary = "Desativa um produto")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produto desativado"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        produtoService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Listar todos os produtos (Admin)",
            description = "Retorna todos os produtos cadastrados, incluindo ativos e inativos, ordenados por status e nome."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista completa de produtos retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Credenciais administrativas ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    })
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @GetMapping("/admin/produtos")
    public ResponseEntity<List<ProdutoResponse>> listarTodosAdmin() {
        return ResponseEntity.ok(produtoService.listarTodosAdmin());
    }
}
