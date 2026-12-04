package com.devmatheusmelo.catalogoft4.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record AdminSessaoResponse (

    @Schema(description = "nome do usuário Admin", example = "Admin123")
    String username,

    @Schema(description = "Perfis de acesso do administrador", example = "[\"ROLE_ADMIN\"]")
    List<String> roles
    ){}
