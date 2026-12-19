package com.ferreteria.api.dto.response;

import java.util.UUID;

public record MarcaResponse(
    UUID id,
    String nombre
) {}
