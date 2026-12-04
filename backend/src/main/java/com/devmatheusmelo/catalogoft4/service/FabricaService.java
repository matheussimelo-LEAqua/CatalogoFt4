package com.devmatheusmelo.catalogoft4.service;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.dto.request.CriarFabricaRequest;
import com.devmatheusmelo.catalogoft4.dto.response.FabricaResponse;
import com.devmatheusmelo.catalogoft4.exception.ConflitoDeDadosException;
import com.devmatheusmelo.catalogoft4.exception.RecursoNaoEncontradoException;
import com.devmatheusmelo.catalogoft4.repository.FabricaRepository;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FabricaService {

    private final FabricaRepository fabricaRepository;

    @Transactional(readOnly = true)
    public List<FabricaResponse> listarAtivas() {
        return fabricaRepository.findByAtivaTrueOrderByNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FabricaResponse buscarAtivaPorSlug(String slug) {
        String slugNormalizado = slug == null ? "" : slug.trim().toLowerCase(Locale.ROOT);
        return fabricaRepository.findBySlugAndAtivaTrue(slugNormalizado)
                .map(this::toResponse)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fábrica não encontrada"));
    }

    @Transactional
    public FabricaResponse criar(CriarFabricaRequest request) {
        String slug = normalizarSlug(request.slug());
        if (fabricaRepository.existsBySlug(slug)) {
            throw new ConflitoDeDadosException("Já existe uma fábrica com o slug informado");
        }

        Fabrica fabrica = new Fabrica(
                request.nome().trim(),
                slug,
                normalizarTextoOpcional(request.categoriaResumo())
        );

        return toResponse(fabricaRepository.save(fabrica));
    }

    @Transactional
    public void ativar(Long id) {
        buscarEntidade(id).ativar();
    }

    @Transactional
    public void desativar(Long id) {
        buscarEntidade(id).desativar();
    }

    private Fabrica buscarEntidade(Long id) {
        return fabricaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fábrica não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<FabricaResponse> listarTodasAdmin() {
        return fabricaRepository.findAllByOrderByAtivaDescNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FabricaResponse toResponse(Fabrica fabrica) {
        return new FabricaResponse(
                fabrica.getId(),
                fabrica.getNome(),
                fabrica.getSlug(),
                fabrica.getCategoriaResumo(),
                fabrica.isAtiva()
        );
    }

    private String normalizarSlug(String valor) {
        String slug = Normalizer.normalize(valor.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (slug.isBlank()) {
            throw new IllegalArgumentException("Slug deve conter caracteres válidos");
        }
        return slug;
    }

    private String normalizarTextoOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }


}
