package com.devmatheusmelo.catalogoft4.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProdutoTest {

    @Test
    @DisplayName("deve iniciar ativo e alternar o estado do produto")
    void deveAlternarEstadoDoProduto() {
        // ARRANGE
        Fabrica fabrica = new Fabrica("Absolute", "absolute", "Quadros");
        Produto produto = new Produto(
                "ABS-001",
                "Quadro MTB",
                "Alumínio 6061",
                new BigDecimal("899.90"),
                null,
                fabrica
        );

        // ACT e ASSERT
        assertTrue(produto.isAtivo());
        produto.desativar();
        assertFalse(produto.isAtivo());
        produto.ativar();
        assertTrue(produto.isAtivo());
    }
}
