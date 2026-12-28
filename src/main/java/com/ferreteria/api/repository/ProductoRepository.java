
package com.ferreteria.api.repository;

import com.ferreteria.api.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoRepository
    extends JpaRepository<Producto, UUID> {

  boolean existsBySkuIgnoreCase(String sku);

  List<Producto> findByCategoriaId(UUID categoriaId);

  List<Producto> findByMarcaId(UUID marcaId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT p FROM Producto p WHERE p.id = :id")
  Optional<Producto> buscarPorIdConBloqueo(@Param("id") UUID id);
}
