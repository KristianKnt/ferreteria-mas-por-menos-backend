package com.ferreteria.api.controller;

import com.ferreteria.api.dto.request.CategoriaRequest;
import com.ferreteria.api.dto.response.CategoriaResponse;
import com.ferreteria.api.service.CategoriaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

  private final CategoriaService categoriaService;

  public CategoriaController(CategoriaService categoriaService) {
    this.categoriaService = categoriaService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CategoriaResponse crear(
      @Valid @RequestBody CategoriaRequest request) {

    return categoriaService.crear(request);
  }

  @GetMapping
  public List<CategoriaResponse> listar() {
    return categoriaService.listar();
  }
}
