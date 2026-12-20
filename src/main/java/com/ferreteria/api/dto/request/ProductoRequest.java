package com.ferreteria.api.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record ProductoRequest(

    @NotBlank(message = "El SKU es obligatorio")
    @Size(max = 50, message = "El SKU no puede superar 50 caracteres")
    String sku,

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    String nombre,

    String descripcion,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    @Digits(integer = 10, fraction = 2,
        message = "El precio admite máximo 2 decimales")
    BigDecimal precio,

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    Integer stock,

    @Size(max = 500, message = "La URL de imagen es demasiado larga")
    String imagenUrl,

    Map<String, Object> especificaciones,

    @NotNull(message = "Debe seleccionar una categoría")
    UUID categoriaId,

    @NotNull(message = "Debe seleccionar una marca")
    UUID marcaId

) {}
