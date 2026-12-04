package com.devmatheusmelo.catalogoft4.service;

import static com.devmatheusmelo.catalogoft4.TestFixtures.fabrica;
import static com.devmatheusmelo.catalogoft4.TestFixtures.setId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
        when(fabricaRepository.findByAtivaTrueOrderByNomeAsc())
                .thenReturn(List.of(fabrica(1L, "Absolute", "absolute")));

        // ACT
        var resultado = service.listarAtivas();

        // ASSERT
        assertEquals("Absolute", resultado.getFirst().nome());
    }

    @Test
    @DisplayName("deve buscar fábrica ativa normalizando slug")
    void deveBuscarAtivaPorSlugNormalizado() {
        // ARRANGE
        when(fabricaRepository.findBySlugAndAtivaTrue("shimano"))
                .thenReturn(Optional.of(fabrica(4L, "Shimano", "shimano")));

        // ACT
        var resultado = service.buscarAtivaPorSlug("  SHIMANO  ");

        // ASSERT
        assertEquals("Shimano", resultado.nome());
        verify(fabricaRepository).findBySlugAndAtivaTrue("shimano");
    }

    @Test
    @DisplayName("deve lançar 404 ao buscar fábrica inexistente ou inativa por slug")
    void deveLancar404AoBuscarPorSlugInexistente() {
        // ARRANGE
        when(fabricaRepository.findBySlugAndAtivaTrue("inexistente"))
                .thenReturn(Optional.empty());

        // ACT e ASSERT
        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.buscarAtivaPorSlug("inexistente")
        );
    }

    @Test
    @DisplayName("deve normalizar slug e texto opcional ao criar fábrica")
    void deveCriarComSlugNormalizado() {
        // ARRANGE
        when(fabricaRepository.existsBySlug("shimano")).thenReturn(false);
        when(fabricaRepository.save(any(Fabrica.class))).thenAnswer(invocation -> {
            Fabrica fabrica = invocation.getArgument(0);
            setId(fabrica, 4L);
            return fabrica;
        });

        CriarFabricaRequest request = new CriarFabricaRequest("  Shimano  ", "  SHIMANO  ", "   ");

        // ACT
        var response = service.criar(request);

        // ASSERT
        assertEquals("Shimano", response.nome());
        assertEquals("shimano", response.slug());
        assertNull(response.categoriaResumo());
        verify(fabricaRepository).existsBySlug("shimano");
    }

    @Test
    @DisplayName("deve rejeitar slug sem caracteres válidos")
    void deveRejeitarSlugInvalido() {
        // ARRANGE
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "!!!", "Transmissão");

        // ACT e ASSERT
        assertThrows(IllegalArgumentException.class, () -> service.criar(request));
    }

    @Test
    @DisplayName("deve rejeitar slug duplicado")
    void deveRejeitarSlugDuplicado() {
        // ARRANGE
        when(fabricaRepository.existsBySlug("shimano")).thenReturn(true);
        CriarFabricaRequest request = new CriarFabricaRequest("Shimano", "shimano", "Transmissão");

        // ACT e ASSERT
        assertThrows(ConflitoDeDadosException.class, () -> service.criar(request));
    }

    @Test
    @DisplayName("deve ativar e desativar fábrica existente")
    void deveAtivarEDesativarFabrica() {
        // ARRANGE
        Fabrica fabrica = fabrica(4L, "Shimano", "shimano");
        when(fabricaRepository.findById(4L)).thenReturn(Optional.of(fabrica));

        // ACT e ASSERT
        service.desativar(4L);
        assertFalse(fabrica.isAtiva());
        service.ativar(4L);
        assertTrue(fabrica.isAtiva());
    }

    @Test
    @DisplayName("deve listar todas as fábricas para área administrativa incluindo inativas")
    void deveListarTodasAdmin() {
        // ARRANGE
        Fabrica ativa = fabrica(1L, "Absolute", "absolute");
        Fabrica inativa = fabrica(2L, "Shimano", "shimano");
        inativa.desativar();
        when(fabricaRepository.findAllByOrderByAtivaDescNomeAsc()).thenReturn(List.of(ativa, inativa));

        // ACT
        var resultado = service.listarTodasAdmin();

        // ASSERT
        assertEquals(2, resultado.size());
        assertTrue(resultado.get(0).ativa());
        assertFalse(resultado.get(1).ativa());
    }

    @Test
    @DisplayName("deve lançar 404 ao ativar ou desativar fábrica inexistente")
    void deveLancar404ParaFabricaInexistente() {
        // ARRANGE
        when(fabricaRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT e ASSERT
        assertThrows(RecursoNaoEncontradoException.class, () -> service.ativar(99L));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.desativar(99L));
    }
}
