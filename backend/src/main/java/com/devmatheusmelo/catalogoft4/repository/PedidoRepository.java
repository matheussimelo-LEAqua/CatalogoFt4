package com.devmatheusmelo.catalogoft4.repository;

import com.devmatheusmelo.catalogoft4.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByProtocolo(String protocolo);

    List<Pedido> findByCnpjOrderByCriadoEmDesc(String cnpj);
}
