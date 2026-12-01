package com.devmatheusmelo.catalogoft4.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FabricaTest {

    @Test
    @DisplayName("deve iniciar ativa e alternar o estado da fábrica")
    void deveAlternarEstadoDaFabrica() {
        // ARRANGE
        Fabrica fabrica = new Fabrica("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        assertTrue(fabrica.isAtiva());
        fabrica.desativar();
        assertFalse(fabrica.isAtiva());
        fabrica.ativar();
        assertTrue(fabrica.isAtiva());
    }
}
