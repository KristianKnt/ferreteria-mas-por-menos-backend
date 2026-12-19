
package com.ferreteria.api.service;

import com.ferreteria.api.dto.request.MarcaRequest;
import com.ferreteria.api.dto.response.MarcaResponse;
import com.ferreteria.api.entity.Marca;
import com.ferreteria.api.exception.ResourceAlreadyExistsException;
import com.ferreteria.api.repository.MarcaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MarcaService {

  private final MarcaRepository marcaRepository;

  public MarcaService(MarcaRepository marcaRepository) {
    this.marcaRepository = marcaRepository;
  }

  @Transactional
  public MarcaResponse crear(MarcaRequest request) {

    String nombre = request.nombre().trim();

    if (marcaRepository.existsByNombreIgnoreCase(nombre)) {
      throw new ResourceAlreadyExistsException(
          "La marca ya existe: " + nombre
      );
    }

    Marca marca = new Marca();
    marca.setNombre(nombre);

    Marca guardada = marcaRepository.save(marca);

    return new MarcaResponse(
        guardada.getId(),
        guardada.getNombre()
    );
  }

  @Transactional(readOnly = true)
  public List<MarcaResponse> listar() {

    return marcaRepository.findAll()
        .stream()
        .map(marca -> new MarcaResponse(
            marca.getId(),
            marca.getNombre()
        ))
        .toList();
  }
}
