package com.ferreteria.api.dto.response;

import com.ferreteria.api.enums.EstadoPedido;
import com.ferreteria.api.enums.MetodoPago;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PedidoResponse(

    UUID id,
    String referencia,
    String clienteNombre,
    String clienteEmail,
    String clienteTelefono,
    String direccionEnvio,
    String ciudad,
    String departamento,
    BigDecimal total,
    EstadoPedido estado,
    MetodoPago metodoPago,
    OffsetDateTime fechaCreacion,
    OffsetDateTime fechaPago,
    List<DetallePedidoResponse> detalles

) {
}
