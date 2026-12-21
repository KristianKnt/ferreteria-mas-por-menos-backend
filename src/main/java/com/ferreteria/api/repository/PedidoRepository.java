package com.ferreteria.api.repository;

import com.ferreteria.api.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PedidoRepository extends JpaRepository<Pedido, UUID> {

  Optional<Pedido> findByReferencia(String referencia);

  boolean existsByReferencia(String referencia);
}