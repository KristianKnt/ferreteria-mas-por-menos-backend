package com.ferreteria.api.controller;

import com.ferreteria.api.dto.request.MarcaRequest;
import com.ferreteria.api.dto.response.MarcaResponse;
import com.ferreteria.api.service.MarcaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marcas")
public class MarcaController {

  private final MarcaService marcaService;

  public MarcaController(MarcaService marcaService) {
    this.marcaService = marcaService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MarcaResponse crear(
      @Valid @RequestBody MarcaRequest request) {

    return marcaService.crear(request);
  }

  @GetMapping
  public List<MarcaResponse> listar() {
    return marcaService.listar();
  }
}
