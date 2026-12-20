package com.ferreteria.api.repository;

import com.ferreteria.api.entity.Marca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MarcaRepository
    extends JpaRepository<Marca, UUID> {

  boolean existsByNombreIgnoreCase(String nombre);
}
