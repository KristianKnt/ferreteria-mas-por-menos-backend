
package com.ferreteria.api.repository;

import com.ferreteria.api.entity.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PedidoRepository extends JpaRepository<Pedido, UUID> {

  Optional<Pedido> findByReferencia(String referencia);

  boolean existsByReferencia(String referencia);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT p FROM Pedido p WHERE p.id = :id")
  Optional<Pedido> buscarPorIdConBloqueo(@Param("id") UUID id);
}
