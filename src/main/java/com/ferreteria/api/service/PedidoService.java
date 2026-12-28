
package com.ferreteria.api.service;


import com.ferreteria.api.dto.request.DetallePedidoRequest;
import com.ferreteria.api.dto.request.PedidoRequest;
import com.ferreteria.api.dto.response.DetallePedidoResponse;
import com.ferreteria.api.dto.response.PedidoResponse;
import com.ferreteria.api.entity.DetallePedido;
import com.ferreteria.api.entity.Pedido;
import com.ferreteria.api.entity.Producto;
import com.ferreteria.api.enums.EstadoPedido;
import com.ferreteria.api.enums.MetodoPago;
import com.ferreteria.api.exception.ResourceNotFoundException;
import com.ferreteria.api.repository.PedidoRepository;
import com.ferreteria.api.repository.ProductoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PedidoService {

  private final PedidoRepository pedidoRepository;
  private final ProductoRepository productoRepository;

  public PedidoService(
      PedidoRepository pedidoRepository,
      ProductoRepository productoRepository) {
    this.pedidoRepository = pedidoRepository;
    this.productoRepository = productoRepository;
  }

  @Transactional
  public PedidoResponse crear(PedidoRequest request) {

    if (request.detalles() == null || request.detalles().isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "El pedido debe contener al menos un producto."
      );
    }


    // 1. Agrupar productos repetidos y sumar sus cantidades.
    Map<UUID, Integer> cantidadesPorProducto = new LinkedHashMap<>();

    for (DetallePedidoRequest detalle : request.detalles()) {
      cantidadesPorProducto.merge(
          detalle.productoId(),
          detalle.cantidad(),
          Integer::sum
      );
    }

    // 2. Crear el pedido.
    Pedido pedido = new Pedido();

    pedido.setReferencia(generarReferencia());
    pedido.setClienteNombre(request.clienteNombre().trim());
    pedido.setClienteEmail(request.clienteEmail().trim());
    pedido.setClienteTelefono(request.clienteTelefono().trim());
    pedido.setDireccionEnvio(request.direccionEnvio().trim());
    pedido.setCiudad(request.ciudad().trim());
    pedido.setDepartamento(request.departamento().trim());

    pedido.setEstado(EstadoPedido.PENDIENTE_PAGO);
    pedido.setMetodoPago(MetodoPago.TRANSFERENCIA);
    pedido.setFechaCreacion(
        OffsetDateTime.now(ZoneId.of("America/Bogota"))
    );

    BigDecimal total = BigDecimal.ZERO;

    // 3. Consultar productos y construir sus detalles.
    for (Map.Entry<UUID, Integer> entrada
        : cantidadesPorProducto.entrySet()) {

      UUID productoId = entrada.getKey();
      Integer cantidad = entrada.getValue();

      Producto producto = productoRepository.findById(productoId)
          .orElseThrow(() -> new ResourceNotFoundException(
              "No existe el producto con ID: " + productoId
          ));

      // 4. Comprobar disponibilidad sin descontar inventario.
      if (producto.getStock() < cantidad) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Stock insuficiente para el producto: "
                + producto.getNombre()
        );
      }

      // 5. Calcular el subtotal con el precio de la base de datos.
      BigDecimal subtotal = producto.getPrecio()
          .multiply(BigDecimal.valueOf(cantidad));

      total = total.add(subtotal);

      // 6. Crear el detalle y guardar los datos históricos.
      DetallePedido detalle = new DetallePedido();

      detalle.setPedido(pedido);
      detalle.setProducto(producto);
      detalle.setCantidad(cantidad);
      detalle.setPrecioUnitario(producto.getPrecio());
      detalle.setNombreProducto(producto.getNombre());
      detalle.setSkuProducto(producto.getSku());

      pedido.getDetalles().add(detalle);
    }

    // 7. Asignar el total calculado por el backend.
    pedido.setTotal(total);

    // 8. Guardar pedido y detalles en una sola operación.
    Pedido pedidoGuardado = pedidoRepository.save(pedido);

    return convertirResponse(pedidoGuardado);
  }

  @Transactional(readOnly = true)
  public List<PedidoResponse> listar() {

    return pedidoRepository.findAll()
        .stream()
        .map(this::convertirResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public PedidoResponse buscarPorId(UUID id) {

    Pedido pedido = pedidoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "No existe un pedido con ID: " + id
        ));

    return convertirResponse(pedido);
  }

  @Transactional
  public PedidoResponse confirmarPago(UUID pedidoId) {

    // 1. Buscar y bloquear el pedido.
    Pedido pedido = pedidoRepository.buscarPorIdConBloqueo(pedidoId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "No existe un pedido con ID: " + pedidoId
        ));

    // 2. Verificar que el pedido esté pendiente de pago.
    if (pedido.getEstado() != EstadoPedido.PENDIENTE_PAGO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "El pedido no se encuentra pendiente de pago."
      );
    }

    // 3. Agrupar las cantidades por producto.
    Map<UUID, Integer> cantidadesPorProducto = new LinkedHashMap<>();

    for (DetallePedido detalle : pedido.getDetalles()) {
      UUID productoId = detalle.getProducto().getId();

      cantidadesPorProducto.merge(
          productoId,
          detalle.getCantidad(),
          Integer::sum
      );
    }

    // 4. Bloquear los productos en orden de UUID.
    // Esto reduce el riesgo de bloqueos cruzados entre pedidos.
    Map<UUID, Producto> productosBloqueados = new LinkedHashMap<>();

    List<UUID> productosOrdenados = cantidadesPorProducto.keySet()
        .stream()
        .sorted()
        .toList();

    for (UUID productoId : productosOrdenados) {

      Producto producto = productoRepository
          .buscarPorIdConBloqueo(productoId)
          .orElseThrow(() -> new ResourceNotFoundException(
              "No existe el producto con ID: " + productoId
          ));

      productosBloqueados.put(productoId, producto);
    }

    // 5. Validar el stock de TODOS los productos.
    // Todavía no descontamos ninguna unidad.
    for (Map.Entry<UUID, Integer> entrada
        : cantidadesPorProducto.entrySet()) {

      Producto producto = productosBloqueados.get(entrada.getKey());
      Integer cantidadSolicitada = entrada.getValue();

      if (producto.getStock() < cantidadSolicitada) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Stock insuficiente para el producto: "
                + producto.getNombre()
        );
      }
    }

    // 6. Descontar el inventario después de validar todos los productos.
    for (Map.Entry<UUID, Integer> entrada
        : cantidadesPorProducto.entrySet()) {

      Producto producto = productosBloqueados.get(entrada.getKey());

      producto.setStock(
          producto.getStock() - entrada.getValue()
      );
    }

    // 7. Actualizar el estado y la fecha de pago.
    pedido.setEstado(EstadoPedido.PAGO_CONFIRMADO);
    pedido.setFechaPago(
        OffsetDateTime.now(ZoneId.of("America/Bogota"))
    );

    // 8. Devolver el pedido actualizado.
    return convertirResponse(pedido);
  }


  @Transactional
  public PedidoResponse actualizarEstado(
      UUID pedidoId,
      EstadoPedido nuevoEstado) {

    // 1. Buscar y bloquear el pedido.
    Pedido pedido = pedidoRepository.buscarPorIdConBloqueo(pedidoId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "No existe un pedido con ID: " + pedidoId
        ));

    // 2. Validar la transición permitida.
    EstadoPedido estadoActual = pedido.getEstado();

    boolean transicionPermitida =
        (estadoActual == EstadoPedido.PAGO_CONFIRMADO
            && nuevoEstado == EstadoPedido.EN_PREPARACION)
            ||
            (estadoActual == EstadoPedido.EN_PREPARACION
                && nuevoEstado == EstadoPedido.ENVIADO)
            ||
            (estadoActual == EstadoPedido.ENVIADO
                && nuevoEstado == EstadoPedido.ENTREGADO);

    if (!transicionPermitida) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "No se permite cambiar el pedido de "
              + estadoActual + " a " + nuevoEstado
      );
    }

    // 3. Actualizar el estado.
    pedido.setEstado(nuevoEstado);

    // 4. Devolver el pedido actualizado.
    return convertirResponse(pedido);
  }


  @Transactional
  public PedidoResponse cancelarPedido(UUID pedidoId) {

    // 1. Buscar y bloquear el pedido.
    Pedido pedido = pedidoRepository.buscarPorIdConBloqueo(pedidoId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "No existe un pedido con ID: " + pedidoId
        ));

    // 2. Consultar el estado actual.
    EstadoPedido estadoActual = pedido.getEstado();

    // 3. Validar si el pedido puede cancelarse.
    if (estadoActual != EstadoPedido.PENDIENTE_PAGO
        && estadoActual != EstadoPedido.PAGO_CONFIRMADO
        && estadoActual != EstadoPedido.EN_PREPARACION) {

      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "No se puede cancelar un pedido en estado: "
              + estadoActual
      );
    }

    // 4. Si el pedido ya fue pagado, devolver el inventario.
    if (estadoActual == EstadoPedido.PAGO_CONFIRMADO
        || estadoActual == EstadoPedido.EN_PREPARACION) {

      // Agrupar cantidades por producto.
      Map<UUID, Integer> cantidadesPorProducto = new LinkedHashMap<>();

      for (DetallePedido detalle : pedido.getDetalles()) {

        UUID productoId = detalle.getProducto().getId();

        cantidadesPorProducto.merge(
            productoId,
            detalle.getCantidad(),
            Integer::sum
        );
      }

      // Bloquear los productos en orden de UUID.
      Map<UUID, Producto> productosBloqueados = new LinkedHashMap<>();

      List<UUID> productosOrdenados = cantidadesPorProducto.keySet()
          .stream()
          .sorted()
          .toList();

      for (UUID productoId : productosOrdenados) {

        Producto producto = productoRepository
            .buscarPorIdConBloqueo(productoId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "No existe el producto con ID: " + productoId
            ));

        productosBloqueados.put(productoId, producto);
      }

      // Devolver las unidades al inventario.
      for (Map.Entry<UUID, Integer> entrada
          : cantidadesPorProducto.entrySet()) {

        Producto producto = productosBloqueados.get(entrada.getKey());

        producto.setStock(
            producto.getStock() + entrada.getValue()
        );
      }
    }

    // 5. Marcar el pedido como cancelado.
    pedido.setEstado(EstadoPedido.CANCELADO);

    // 6. Devolver el pedido actualizado.
    return convertirResponse(pedido);
  }



  private String generarReferencia() {

    String fecha = OffsetDateTime.now(
        ZoneId.of("America/Bogota")
    ).format(DateTimeFormatter.ofPattern("yyyyMMdd"));

    String identificador = UUID.randomUUID()
        .toString()
        .substring(0, 8)
        .toUpperCase();

    return "PED-" + fecha + "-" + identificador;
  }

  private PedidoResponse convertirResponse(Pedido pedido) {

    List<DetallePedidoResponse> detallesResponse =
        pedido.getDetalles().stream()
            .map(detalle -> new DetallePedidoResponse(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getNombreProducto(),
                detalle.getSkuProducto(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getPrecioUnitario().multiply(
                    BigDecimal.valueOf(detalle.getCantidad())
                )
            ))
            .toList();

    return new PedidoResponse(
        pedido.getId(),
        pedido.getReferencia(),
        pedido.getClienteNombre(),
        pedido.getClienteEmail(),
        pedido.getClienteTelefono(),
        pedido.getDireccionEnvio(),
        pedido.getCiudad(),
        pedido.getDepartamento(),
        pedido.getTotal(),
        pedido.getEstado(),
        pedido.getMetodoPago(),
        pedido.getFechaCreacion(),
        pedido.getFechaPago(),
        detallesResponse
    );
  }
}
