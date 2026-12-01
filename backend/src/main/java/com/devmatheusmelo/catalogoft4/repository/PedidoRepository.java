package com.devmatheusmelo.catalogoft4.repository;

import com.devmatheusmelo.catalogoft4.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"itens", "itens.produto", "itens.produto.fabrica"})
    Optional<Pedido> findByProtocolo(String protocolo);

    boolean existsByProtocolo(String protocolo);

    @EntityGraph(attributePaths = {"itens", "itens.produto", "itens.produto.fabrica"})
    @Override
    Optional<Pedido> findById(Long id);

    @EntityGraph(attributePaths = {"itens", "itens.produto", "itens.produto.fabrica"})
    @Override
    List<Pedido> findAll();

    @EntityGraph(attributePaths = {"itens", "itens.produto", "itens.produto.fabrica"})
    List<Pedido> findByCnpjOrderByCriadoEmDesc(String cnpj);
}
