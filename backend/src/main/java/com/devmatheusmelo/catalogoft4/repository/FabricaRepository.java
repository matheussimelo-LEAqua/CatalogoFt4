package com.devmatheusmelo.catalogoft4.repository;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FabricaRepository extends JpaRepository<Fabrica, Long> {

    List<Fabrica> findByAtivaTrueOrderByNomeAsc();

    Optional<Fabrica> findBySlugAndAtivaTrue(String slug);

    boolean existsBySlug(String slug);

    List<Fabrica> findAllByOrderByAtivaDescNomeAsc();
}
