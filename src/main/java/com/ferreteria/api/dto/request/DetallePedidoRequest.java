package com.ferreteria.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record DetallePedidoRequest(

    @NotNull(message = "Debe seleccionar un producto")
    UUID productoId,

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor que cero")
    Integer cantidad

) {
}
