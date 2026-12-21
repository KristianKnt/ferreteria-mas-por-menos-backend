package com.ferreteria.api.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record DetallePedidoResponse(

    UUID id,
    UUID productoId,
    String nombreProducto,
    String skuProducto,
    Integer cantidad,
    BigDecimal precioUnitario,
    BigDecimal subtotal

) {
}
