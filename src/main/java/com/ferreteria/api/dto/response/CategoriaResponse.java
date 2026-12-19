package com.ferreteria.api.dto.response;

import java.util.UUID;

public record CategoriaResponse(
    UUID id,
    String nombre
) {}
