package com.ferreteria.api.repository;

import com.ferreteria.api.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoriaRepository
    extends JpaRepository<Categoria, UUID> {

  boolean existsByNombreIgnoreCase(String nombre);
}
