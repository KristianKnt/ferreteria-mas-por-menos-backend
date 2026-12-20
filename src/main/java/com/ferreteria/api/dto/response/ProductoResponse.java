package com.ferreteria.api.dto.response;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record ProductoResponse(

    UUID id,
    String sku,
    String nombre,
    String descripcion,
    BigDecimal precio,
    Integer stock,
    String imagenUrl,
    Map<String, Object> especificaciones,

    UUID categoriaId,
    String categoriaNombre,

    UUID marcaId,
    String marcaNombre

) {}
