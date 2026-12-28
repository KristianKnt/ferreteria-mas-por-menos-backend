
package com.ferreteria.api.service;

import com.ferreteria.api.entity.Pedido;
import com.ferreteria.api.enums.EstadoPedido;
import com.ferreteria.api.enums.MetodoPago;
import com.ferreteria.api.repository.PedidoRepository;
import com.ferreteria.api.repository.ProductoRepository;
import com.ferreteria.api.entity.DetallePedido;
import com.ferreteria.api.entity.Producto;
import com.ferreteria.api.exception.ResourceNotFoundException;
import com.ferreteria.api.dto.request.PedidoRequest;
import com.ferreteria.api.dto.request.DetallePedidoRequest;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.server.ResponseStatusException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

  @Mock
  private PedidoRepository pedidoRepository;

  @Mock
  private ProductoRepository productoRepository;

  @InjectMocks
  private PedidoService pedidoService;

  private Pedido pedido;
  private UUID pedidoId;

  @BeforeEach
  void setUp() {

    pedidoId = UUID.randomUUID();

    pedido = new Pedido();
    pedido.setId(pedidoId);
    pedido.setReferencia("PED-PRUEBA-001");
    pedido.setEstado(EstadoPedido.PENDIENTE_PAGO);
  }

  @Test
  void cancelarPedidoPendienteNoDebeModificarInventario() {

    // Arrange: preparar el pedido simulado.
    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    // Act: ejecutar la cancelación.
    var respuesta = pedidoService.cancelarPedido(pedidoId);

    // Assert: comprobar el resultado.
    assertEquals(
        EstadoPedido.CANCELADO,
        respuesta.estado()
    );

    // Verificar que se consultó el pedido.
    verify(pedidoRepository)
        .buscarPorIdConBloqueo(pedidoId);

    // Verificar que no se consultó ni modificó el inventario.
    verifyNoInteractions(productoRepository);
  }

  @Test
  void cancelarPedidoPagadoDebeDevolverInventario() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    Producto producto = new Producto();
    producto.setId(productoId);
    producto.setSku("TAL-001");
    producto.setNombre("Taladro de prueba");
    producto.setStock(8);

    DetallePedido detalle = new DetallePedido();
    detalle.setProducto(producto);
    detalle.setCantidad(2);
    detalle.setPrecioUnitario(new java.math.BigDecimal("150000.00"));
    detalle.setNombreProducto("Taladro de prueba");
    detalle.setSkuProducto("TAL-001");


    pedido.setEstado(EstadoPedido.PAGO_CONFIRMADO);
    pedido.setDetalles(java.util.List.of(detalle));

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    when(productoRepository.buscarPorIdConBloqueo(productoId))
        .thenReturn(Optional.of(producto));

    // Act
    var respuesta = pedidoService.cancelarPedido(pedidoId);

    // Assert
    assertAll(
        () -> assertEquals(EstadoPedido.CANCELADO, respuesta.estado()),
        () -> assertEquals(10, producto.getStock())
    );

    verify(productoRepository).buscarPorIdConBloqueo(productoId);
  }


  @Test
  void confirmarPagoConStockInsuficienteNoDebeDescontarInventario() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    Producto producto = new Producto();
    producto.setId(productoId);
    producto.setSku("TAL-002");
    producto.setNombre("Taladro de prueba");
    producto.setStock(1);

    DetallePedido detalle = new DetallePedido();
    detalle.setProducto(producto);
    detalle.setCantidad(2);
    detalle.setPrecioUnitario(new java.math.BigDecimal("150000.00"));
    detalle.setNombreProducto("Taladro de prueba");
    detalle.setSkuProducto("TAL-002");

    pedido.setEstado(EstadoPedido.PENDIENTE_PAGO);
    pedido.setDetalles(java.util.List.of(detalle));

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    when(productoRepository.buscarPorIdConBloqueo(productoId))
        .thenReturn(Optional.of(producto));

    // Act y Assert
    ResponseStatusException excepcion = assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.confirmarPago(pedidoId)
    );

    // Verificar resultados
    assertAll(
        () -> assertEquals(409, excepcion.getStatusCode().value()),
        () -> assertEquals(1, producto.getStock()),
        () -> assertEquals(
            EstadoPedido.PENDIENTE_PAGO,
            pedido.getEstado()
        )
    );

    verify(productoRepository).buscarPorIdConBloqueo(productoId);
  }


  @Test
  void confirmarPagoDosVecesNoDebeDescontarInventarioNuevamente() {
    // Arrange
    pedido.setEstado(EstadoPedido.PAGO_CONFIRMADO);

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    // Act y Assert
    ResponseStatusException excepcion = assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.confirmarPago(pedidoId)
    );

    assertAll(
        () -> assertEquals(409, excepcion.getStatusCode().value()),
        () -> assertEquals(
            EstadoPedido.PAGO_CONFIRMADO,
            pedido.getEstado()
        )
    );

    // No debe consultar ni modificar productos
    verifyNoInteractions(productoRepository);
  }


  @Test
  void actualizarEstadoDebePermitirTransicionValida() {
    // Arrange
    pedido.setEstado(EstadoPedido.PAGO_CONFIRMADO);

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    // Act
    var respuesta = pedidoService.actualizarEstado(
        pedidoId,
        EstadoPedido.EN_PREPARACION
    );

    // Assert
    assertEquals(
        EstadoPedido.EN_PREPARACION,
        respuesta.estado()
    );

    assertEquals(
        EstadoPedido.EN_PREPARACION,
        pedido.getEstado()
    );

    verify(pedidoRepository).buscarPorIdConBloqueo(pedidoId);
    verifyNoInteractions(productoRepository);
  }


  @Test
  void actualizarEstadoDebeRechazarTransicionInvalida() {
    // Arrange
    pedido.setEstado(EstadoPedido.PENDIENTE_PAGO);

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    // Act y Assert
    ResponseStatusException excepcion = assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.actualizarEstado(
            pedidoId,
            EstadoPedido.ENVIADO
        )
    );

    assertAll(
        () -> assertEquals(409, excepcion.getStatusCode().value()),
        () -> assertEquals(
            EstadoPedido.PENDIENTE_PAGO,
            pedido.getEstado()
        )
    );

    verify(pedidoRepository).buscarPorIdConBloqueo(pedidoId);
    verifyNoInteractions(productoRepository);
  }

  @Test
  void cancelarPedidoEntregadoDebeRechazarOperacion() {
    // Arrange
    pedido.setEstado(EstadoPedido.ENTREGADO);

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    // Act y Assert
    ResponseStatusException excepcion = assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.cancelarPedido(pedidoId)
    );

    assertAll(
        () -> assertEquals(409, excepcion.getStatusCode().value()),
        () -> assertEquals(
            EstadoPedido.ENTREGADO,
            pedido.getEstado()
        )
    );

    verify(pedidoRepository).buscarPorIdConBloqueo(pedidoId);
    verifyNoInteractions(productoRepository);
  }

  @Test
  void buscarPedidoInexistenteDebeLanzarExcepcion() {
    // Arrange
    when(pedidoRepository.findById(pedidoId))
        .thenReturn(Optional.empty());

    // Act y Assert
    assertThrows(
        ResourceNotFoundException.class,
        () -> pedidoService.buscarPorId(pedidoId)
    );

    verify(pedidoRepository).findById(pedidoId);
    verifyNoInteractions(productoRepository);
  }

  @Test
  void cancelarPedidoCanceladoDebeRechazarOperacion() {
    // Arrange
    pedido.setEstado(EstadoPedido.CANCELADO);

    when(pedidoRepository.buscarPorIdConBloqueo(pedidoId))
        .thenReturn(Optional.of(pedido));

    // Act y Assert
    ResponseStatusException excepcion = assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.cancelarPedido(pedidoId)
    );

    assertAll(
        () -> assertEquals(409, excepcion.getStatusCode().value()),
        () -> assertEquals(
            EstadoPedido.CANCELADO,
            pedido.getEstado()
        )
    );

    verify(pedidoRepository).buscarPorIdConBloqueo(pedidoId);
    verifyNoInteractions(productoRepository);
  }


  @Test
  void crearPedidoDebeCalcularTotalYNoDescontarInventario() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    Producto producto = new Producto();
    producto.setId(productoId);
    producto.setSku("TAL-003");
    producto.setNombre("Taladro de prueba");
    producto.setPrecio(new BigDecimal("150000.00"));
    producto.setStock(10);

    DetallePedidoRequest detalleRequest =
        new DetallePedidoRequest(productoId, 2);

    PedidoRequest request = new PedidoRequest(
        "Cliente de prueba",
        "cliente@test.com",
        "3001234567",
        "Calle 10 # 20-30",
        "Bogotá",
        "Cundinamarca",
        List.of(detalleRequest)
    );

    when(productoRepository.findById(productoId))
        .thenReturn(Optional.of(producto));

    when(pedidoRepository.save(any(Pedido.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    var respuesta = pedidoService.crear(request);

    // Assert
    assertAll(
        () -> assertEquals(
            new BigDecimal("300000.00"),
            respuesta.total()
        ),
        () -> assertEquals(
            EstadoPedido.PENDIENTE_PAGO,
            respuesta.estado()
        ),
        () -> assertEquals(
            MetodoPago.TRANSFERENCIA,
            respuesta.metodoPago()
        ),
        () -> assertEquals(10, producto.getStock()),
        () -> assertEquals(1, respuesta.detalles().size())
    );

    verify(productoRepository).findById(productoId);
    verify(pedidoRepository).save(any(Pedido.class));
  }


  @Test
  void crearPedidoConProductoInexistenteDebeLanzarExcepcion() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    DetallePedidoRequest detalleRequest =
        new DetallePedidoRequest(productoId, 2);

    PedidoRequest request = new PedidoRequest(
        "Cliente de prueba",
        "cliente@test.com",
        "3001234567",
        "Calle 10 # 20-30",
        "Bogotá",
        "Cundinamarca",
        List.of(detalleRequest)
    );

    when(productoRepository.findById(productoId))
        .thenReturn(Optional.empty());

    // Act y Assert
    assertThrows(
        ResourceNotFoundException.class,
        () -> pedidoService.crear(request)
    );

    verify(productoRepository).findById(productoId);
    verify(pedidoRepository, never()).save(any(Pedido.class));
  }

  @Test
  void crearPedidoConStockInsuficienteDebeRechazarOperacion() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    Producto producto = new Producto();
    producto.setId(productoId);
    producto.setSku("TAL-004");
    producto.setNombre("Taladro de prueba");
    producto.setPrecio(new BigDecimal("150000.00"));
    producto.setStock(1);

    DetallePedidoRequest detalleRequest =
        new DetallePedidoRequest(productoId, 3);

    PedidoRequest request = new PedidoRequest(
        "Cliente de prueba",
        "cliente@test.com",
        "3001234567",
        "Calle 10 # 20-30",
        "Bogotá",
        "Cundinamarca",
        List.of(detalleRequest)
    );

    when(productoRepository.findById(productoId))
        .thenReturn(Optional.of(producto));

    // Act y Assert
    assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.crear(request)
    );

    assertEquals(1, producto.getStock());

    verify(productoRepository).findById(productoId);
    verify(pedidoRepository, never()).save(any(Pedido.class));
  }
  @Test
  void crearPedidoConProductosRepetidosDebeAgruparCantidades() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    Producto producto = new Producto();
    producto.setId(productoId);
    producto.setSku("TAL-005");
    producto.setNombre("Taladro de prueba");
    producto.setPrecio(new BigDecimal("100000.00"));
    producto.setStock(10);

    PedidoRequest request = new PedidoRequest(
        "Cliente de prueba",
        "cliente@test.com",
        "3001234567",
        "Calle 10 # 20-30",
        "Bogotá",
        "Cundinamarca",
        List.of(
            new DetallePedidoRequest(productoId, 2),
            new DetallePedidoRequest(productoId, 3)
        )
    );

    when(productoRepository.findById(productoId))
        .thenReturn(Optional.of(producto));

    when(pedidoRepository.save(any(Pedido.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    var respuesta = pedidoService.crear(request);

    // Assert
    assertAll(
        () -> assertEquals(
            new BigDecimal("500000.00"),
            respuesta.total()
        ),
        () -> assertEquals(1, respuesta.detalles().size()),
        () -> assertEquals(5, respuesta.detalles().get(0).cantidad()),
        () -> assertEquals(10, producto.getStock())
    );

    verify(productoRepository).findById(productoId);
    verify(pedidoRepository).save(any(Pedido.class));
  }

  @Test
  void crearPedidoDebeUsarPrecioDelProductoYNoDelCliente() {
    // Arrange
    UUID productoId = UUID.randomUUID();

    Producto producto = new Producto();
    producto.setId(productoId);
    producto.setSku("TAL-006");
    producto.setNombre("Taladro de prueba");
    producto.setPrecio(new BigDecimal("150000.00"));
    producto.setStock(10);

    PedidoRequest request = new PedidoRequest(
        "Cliente de prueba",
        "cliente@test.com",
        "3001234567",
        "Calle 10 # 20-30",
        "Bogotá",
        "Cundinamarca",
        List.of(new DetallePedidoRequest(productoId, 2))
    );

    when(productoRepository.findById(productoId))
        .thenReturn(Optional.of(producto));

    when(pedidoRepository.save(any(Pedido.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    var respuesta = pedidoService.crear(request);

    // Assert
    assertAll(
        () -> assertEquals(
            new BigDecimal("150000.00"),
            respuesta.detalles().get(0).precioUnitario()
        ),
        () -> assertEquals(
            new BigDecimal("300000.00"),
            respuesta.total()
        )
    );
  }

  @Test
  void crearPedidoSinDetallesDebeRechazarOperacion() {
    // Arrange
    PedidoRequest request = new PedidoRequest(
        "Cliente de prueba",
        "cliente@test.com",
        "3001234567",
        "Calle 10 # 20-30",
        "Bogotá",
        "Cundinamarca",
        List.of()
    );

    // Act y Assert
    ResponseStatusException excepcion = assertThrows(
        ResponseStatusException.class,
        () -> pedidoService.crear(request)
    );

    assertEquals(400, excepcion.getStatusCode().value());

    verifyNoInteractions(productoRepository);
    verify(pedidoRepository, never()).save(any(Pedido.class));
  }

}
