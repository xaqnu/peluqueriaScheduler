package com.unax.peluqueriascheduler.dbfilters;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import com.unax.peluqueriascheduler.domain.TimeInterval;
import com.unax.peluqueriascheduler.domain.Citas.EstadoCita;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CitasFilterRequest (
    @PositiveOrZero Integer id,
    String  tipoServicio,
    @Pattern(regexp = "CONFIRMADA|PENDIENTE|CANCELADA")
    String estado,
    @Pattern(regexp = "CONFIRMADA|PENDIENTE|CANCELADA")
    String noestado,
    @Positive @Max(31) Integer dia,
    @Positive @Max(52)Integer semana,
    @Positive @Max(12)Integer mes,
    @Positive Integer anio,
    @Positive @Max(7)Integer diaSemana,
    @Schema(
    description = "Rangos horarios por día de la semana (1=lunes, 7=domingo). Permite filtrar citas que caigan dentro de cualquiera de los intervalos especificados.",
    example = "{\"1\": [{\"start\": \"09:00:00\", \"end\": \"11:00:00\"}, {\"start\": \"16:00:00\", \"end\": \"18:00:00\"}], \"3\": [{\"start\": \"10:00:00\", \"end\": \"12:00:00\"}]}"
    )   
    Map<Integer,List<TimeInterval>> rangosHorarios,
    OffsetDateTime desde,
    OffsetDateTime hasta
)  {

    
    public CitasFilter toFilter() {
        return CitasFilter.builder()
                          .id(id)
                          .tipoServicio(tipoServicio)
                          .estado(estado != null ? EstadoCita.valueOf(estado) : null)
                          .noestado(noestado != null ? EstadoCita.valueOf(noestado) : null)
                          .dia(dia)
                          .semana(semana)
                          .mes(mes)
                          .anio(anio)
                          .diaSemana(diaSemana)
                          .rangosHorarios(rangosHorarios)
                          .desde(desde != null ? desde.atZoneSameInstant(ZoneId.of("Europe/Madrid")).toLocalDateTime() : null)
                          .hasta(hasta != null ? hasta.atZoneSameInstant(ZoneId.of("Europe/Madrid")).toLocalDateTime() : null)
                          .build();
    }
    
}
