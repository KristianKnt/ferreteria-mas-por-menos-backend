package com.ferreteria.api.dto.request;

import com.ferreteria.api.enums.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoPedidoRequest(

    @NotNull(message = "El estado es obligatorio")
    EstadoPedido estado

) {
}