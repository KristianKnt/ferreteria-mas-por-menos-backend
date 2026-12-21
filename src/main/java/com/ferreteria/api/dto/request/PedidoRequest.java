package com.ferreteria.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PedidoRequest(

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    String clienteNombre,

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    @Size(max = 150, message = "El correo no puede superar 150 caracteres")
    String clienteEmail,

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 30, message = "El teléfono no puede superar 30 caracteres")
    String clienteTelefono,

    @NotBlank(message = "La dirección de entrega es obligatoria")
    @Size(max = 250, message = "La dirección no puede superar 250 caracteres")
    String direccionEnvio,

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 100, message = "La ciudad no puede superar 100 caracteres")
    String ciudad,

    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 100, message = "El departamento no puede superar 100 caracteres")
    String departamento,

    @NotEmpty(message = "El pedido debe contener al menos un producto")
    List<@Valid DetallePedidoRequest> detalles

) {
}
