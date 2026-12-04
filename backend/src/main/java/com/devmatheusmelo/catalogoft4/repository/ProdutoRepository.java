package com.devmatheusmelo.catalogoft4.repository;

import com.devmatheusmelo.catalogoft4.domain.Produto;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsByFabricaIdAndCodigoSku(Long fabricaId, String codigoSku);

    @Query("""
            SELECT p
            FROM Produto p
            JOIN FETCH p.fabrica f
            WHERE p.id IN :ids
            """)
    List<Produto> findAllByIdWithFabrica(@Param("ids") List<Long> ids);

    @Query("""
            SELECT p
            FROM Produto p
            JOIN FETCH p.fabrica f
            WHERE p.ativo = true
              AND f.ativa = true
              AND (:fabricaId IS NULL OR f.id = :fabricaId)
              AND (
                    :q = ''
                    OR LOWER(p.nome) LIKE CONCAT('%', :q, '%')
                    OR LOWER(p.codigoSku) LIKE CONCAT('%', :q, '%')
                    OR LOWER(COALESCE(p.especificacoes, '')) LIKE CONCAT('%', :q, '%')
              )
            ORDER BY p.nome ASC
            """)
    List<Produto> buscarAtivos(
            @Param("fabricaId") Long fabricaId,
            @Param("q") String q
    );

    @EntityGraph(attributePaths = "fabrica")
    List<Produto> findAllByOrderByAtivoDescNomeAsc();
}
