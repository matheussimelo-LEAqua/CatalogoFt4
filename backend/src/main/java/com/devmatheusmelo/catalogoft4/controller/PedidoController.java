package com.devmatheusmelo.catalogoft4.controller;

import com.devmatheusmelo.catalogoft4.config.OpenApiConfig;
import com.devmatheusmelo.catalogoft4.dto.request.CriarPedidoRequest;
import com.devmatheusmelo.catalogoft4.dto.response.PedidoResponse;
import com.devmatheusmelo.catalogoft4.service.PedidoService;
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
@Tag(name = "Pedidos", description = "Pré-pedidos B2B agrupados por fábrica")
public class PedidoController {

    private final PedidoService pedidoService;

    // === ÁREA PÚBLICA ===

    @PostMapping("/pedidos")
    @Operation(summary = "Envia um pré-pedido")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pré-pedido criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado"),
            @ApiResponse(responseCode = "409", description = "Produto ou fábrica inativo")
    })
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody CriarPedidoRequest request) {
        PedidoResponse response = pedidoService.criar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/admin/pedidos/{protocolo}")
                .buildAndExpand(response.protocolo())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    // === ÁREA ADM ===

    @GetMapping("/admin/pedidos/{protocolo}")
    @Operation(summary = "Consulta pré-pedido por protocolo")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado")
    })
    public ResponseEntity<PedidoResponse> buscar(@PathVariable String protocolo) {
        return ResponseEntity.ok(pedidoService.buscarPorProtocolo(protocolo));
    }

    @GetMapping("/admin/pedidos")
    @Operation(summary = "Lista histórico de pedidos por CNPJ")
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH_SCHEME)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Histórico encontrado"),
            @ApiResponse(responseCode = "400", description = "CNPJ inválido ou ausente"),
            @ApiResponse(responseCode = "401", description = "Credenciais ausentes ou inválidas"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<List<PedidoResponse>> listarPorCnpj(@RequestParam String cnpj) {
        return ResponseEntity.ok(pedidoService.listarPorCnpj(cnpj));
    }
}
