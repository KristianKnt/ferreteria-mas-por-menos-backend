package com.ferreteria.api.service;

import com.ferreteria.api.dto.request.CategoriaRequest;
import com.ferreteria.api.dto.response.CategoriaResponse;
import com.ferreteria.api.entity.Categoria;
import com.ferreteria.api.exception.ResourceAlreadyExistsException;
import com.ferreteria.api.repository.CategoriaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

  private final CategoriaRepository categoriaRepository;

  public CategoriaService(CategoriaRepository categoriaRepository) {
    this.categoriaRepository = categoriaRepository;
  }

  @Transactional
  public CategoriaResponse crear(CategoriaRequest request) {

    String nombre = request.nombre().trim();

    if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
      throw new ResourceAlreadyExistsException(
          "La categoría ya existe: " + nombre
      );
    }

    Categoria categoria = new Categoria();
    categoria.setNombre(nombre);

    Categoria guardada = categoriaRepository.save(categoria);

    return new CategoriaResponse(
        guardada.getId(),
        guardada.getNombre()
    );
  }

  @Transactional(readOnly = true)
  public List<CategoriaResponse> listar() {

    return categoriaRepository.findAll()
        .stream()
        .map(categoria -> new CategoriaResponse(
            categoria.getId(),
            categoria.getNombre()
        ))
        .toList();
  }
}
