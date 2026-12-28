package com.ferreteria.api.controller;

import com.ferreteria.api.dto.request.PedidoRequest;
import com.ferreteria.api.dto.response.PedidoResponse;
import com.ferreteria.api.service.PedidoService;
import com.ferreteria.api.dto.request.ActualizarEstadoPedidoRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

  private final PedidoService pedidoService;

  public PedidoController(PedidoService pedidoService) {
    this.pedidoService = pedidoService;
  }

  // Crear un pedido
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PedidoResponse crear(
      @Valid @RequestBody PedidoRequest request) {

    return pedidoService.crear(request);
  }

  // Listar todos los pedidos
  @GetMapping
  public List<PedidoResponse> listar() {

    return pedidoService.listar();
  }

  // Consultar un pedido por su ID
  @GetMapping("/{id}")
  public PedidoResponse buscarPorId(@PathVariable UUID id) {

    return pedidoService.buscarPorId(id);
  }


  @PatchMapping("/{id}/confirmar-pago")
  public PedidoResponse confirmarPago(@PathVariable UUID id) {
    return pedidoService.confirmarPago(id);
  }

  @PatchMapping("/{id}/estado")
  public PedidoResponse actualizarEstado(
      @PathVariable UUID id,
      @Valid @RequestBody ActualizarEstadoPedidoRequest request) {

    return pedidoService.actualizarEstado(
        id,
        request.estado()
    );
  }


  @PatchMapping("/{id}/cancelar")
  public PedidoResponse cancelarPedido(@PathVariable UUID id) {
    return pedidoService.cancelarPedido(id);
  }



}
