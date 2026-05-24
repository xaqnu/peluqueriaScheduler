package com.unax.peluqueriascheduler.dbfilters;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import com.unax.peluqueriascheduler.domain.TimeInterval;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;


public record HuecoFilterRequest(

    @Positive Integer peluqueroId,
    @Future OffsetDateTime desde,
    @Future OffsetDateTime hasta,
    String tipoServicio,
    @Positive @Max(31) Integer dia,
    @Positive @Max(53) Integer semana,
    @Positive @Max(12)Integer mes,
    @Positive Integer anio,
    @Positive @Max(7)Integer diaSemana,
    @Schema(
    description = "Rangos horarios por día de la semana (1=lunes, 7=domingo). Permite filtrar citas que caigan dentro de cualquiera de los intervalos especificados.",
    example = "{\"1\": [{\"start\": \"09:00:00\", \"end\": \"11:00:00\"}, {\"start\": \"16:00:00\", \"end\": \"18:00:00\"}], \"3\": [{\"start\": \"10:00:00\", \"end\": \"12:00:00\"}]}"
   )   
    Map<Integer,List<TimeInterval>> rangosHorarios
)  {

    
    public HuecoFilter toFilter(int duracionMinutos) {
        return HuecoFilter.builder()
            .peluqueroId(peluqueroId)
            .desde(desde.atZoneSameInstant(ZoneId.of("Europe/Madrid")).toLocalDateTime())
            .hasta(hasta.atZoneSameInstant(ZoneId.of("Europe/Madrid")).toLocalDateTime())
            .duracionMinutos(duracionMinutos)
            .dia(dia)
            .semana(semana)
            .mes(mes)
            .anio(anio)
            .diaSemana(diaSemana)
            .rangosHorarios(rangosHorarios)
            .build();
    }
}
