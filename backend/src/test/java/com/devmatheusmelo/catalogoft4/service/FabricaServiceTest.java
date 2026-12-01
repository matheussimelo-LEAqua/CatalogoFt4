package com.devmatheusmelo.catalogoft4.service;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.dto.request.CriarFabricaRequest;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.repository.FabricaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FabricaServiceTest {

    @Mock
    private FabricaRepository fabricaRepository;

    @InjectMocks
    private FabricaService service;

    @Test
    @DisplayName("deve listar fábricas ativas")
    void deveListarAtivas() {
        // ARRANGE
        when(fabricaRepository.findByAtivaTrueOrderByNomeAsc()).thenReturn(List.of(fabrica(1L, "Absolute", "absolute")));

        // ACT
        var resultado = service.listarAtivas();

        // ASSERT
        assertEquals("Absolute", resultado.getFirst().nome());
    }

    @Test
    @DisplayName("deve normalizar slug ao criar fábrica")
    void deveCriarComSlugNormalizado() {
        // ARRANGE
        when(fabricaRepository.existsBySlug("shimano" )).thenReturn(false);
        when(fabricaRepository.save(any(Fabrica.class))).thenAnswer(invocation -> {
            Fabrica fabrica = invocation.getArgument(0);
            com.devmatheusmelo.catalogoft4.TestFixtures.setId(fabrica, 4L);
            return fabrica;
        });

        // ACT
        var response = service.criar(new CriarFabricaRequest("Shimano", "  SHIMANO  ", "Transmissão"));

        // ASSERT
        assertEquals("shimano", response.slug());
        verify(fabricaRepository).existsBySlug("shimano");
    }

    @Test
    @DisplayName("deve rejeitar slug duplicado")
    void deveRejeitarSlugDuplicado() {
        // ARRANGE
        when(fabricaRepository.existsBySlug("shimano")).thenReturn(true);

        // ACT e ASSERT
        assertThrows(ConflitoDeDadosException.class,
                () -> service.criar(new CriarFabricaRequest("Shimano", "shimano", "Transmissão")));
    }

    @Test
    @DisplayName("deve lançar 404 ao alterar fábrica inexistente")
    void deveLancar404ParaFabricaInexistente() {
        // ARRANGE
        when(fabricaRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT e ASSERT
        assertThrows(RecursoNaoEncontradoException.class, () -> service.ativar(99L));
    }
}
