package com.unax.peluqueriascheduler.domain.Servicios;

import jakarta.validation.constraints.Positive;

public record TipoServiciosRequest(
    String nombre,
    @Positive Integer duracionMinutos
) {
    
}
