package com.ferreteria.api.repository;

import com.ferreteria.api.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductoRepository
    extends JpaRepository<Producto, UUID> {

  boolean existsBySkuIgnoreCase(String sku);

  List<Producto> findByCategoriaId(UUID categoriaId);

  List<Producto> findByMarcaId(UUID marcaId);
}
