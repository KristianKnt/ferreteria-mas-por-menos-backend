package com.ferreteria.api.controller;

import com.ferreteria.api.dto.request.ProductoRequest;
import com.ferreteria.api.dto.response.ProductoResponse;
import com.ferreteria.api.service.ProductoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

  private final ProductoService productoService;

  // Inyección de dependencias
  public ProductoController(ProductoService productoService) {
    this.productoService = productoService;
  }

  // Registrar producto
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ProductoResponse crear(
      @Valid @RequestBody ProductoRequest request) {

    return productoService.crear(request);
  }

  // Listar productos y filtrar por categoría o marca
  @GetMapping
  public List<ProductoResponse> listar(
      @RequestParam(required = false) UUID categoriaId,
      @RequestParam(required = false) UUID marcaId) {

    if (categoriaId != null && marcaId != null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Por ahora utiliza un solo filtro: categoría o marca"
      );
    }

    if (categoriaId != null) {
      return productoService.listarPorCategoria(categoriaId);
    }

    if (marcaId != null) {
      return productoService.listarPorMarca(marcaId);
    }

    return productoService.listar();
  }

  // Consultar producto por ID
  @GetMapping("/{id}")
  public ProductoResponse buscarPorId(@PathVariable UUID id) {

    return productoService.buscarPorId(id);
  }
}
