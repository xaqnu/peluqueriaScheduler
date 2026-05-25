package com.unax.peluqueriascheduler.domain.Citas;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
public record CitaRequest(
     @NotNull String tipoServicio,
     @NotNull @FutureOrPresent LocalDateTime timestampInicio,
     @NotNull @Positive int peluqueroId

) {

     public CitaRequest {
          timestampInicio=timestampInicio.truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
          if (peluqueroId<0) throw new IllegalArgumentException("peluqueroId no puede ser negativo");
          if (tipoServicio == null || tipoServicio.isBlank()) throw new IllegalArgumentException("tipoServicio no puede ser null o vacío");
          if (timestampInicio == null) throw new IllegalArgumentException("timestampInicio no puede ser null");
          if (timestampInicio.isBefore(LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES))) throw new IllegalArgumentException("timestampInicio debe ser en el futuro");
     }
     @JsonCreator
     public CitaRequest(
     @JsonProperty("tipoServicio") String tipoServicio,
     @JsonProperty("timestampInicio") OffsetDateTime timestampInicio,
     @JsonProperty("peluqueroId") int peluqueroId
     ) {
          this(
               tipoServicio,
               timestampInicio.atZoneSameInstant(ZoneId.of("Europe/Madrid")).toLocalDateTime(),
               peluqueroId
          );
     }
    
    
}
