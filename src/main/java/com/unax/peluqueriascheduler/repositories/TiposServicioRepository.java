package com.unax.peluqueriascheduler.repositories;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.unax.peluqueriascheduler.domain.Servicios.TipoServiciosRequest;

import com.unax.peluqueriascheduler.service.exceptions.TipoServicioNotFoundException;

import static com.unax.peluqueriascheduler.generated.Tables.TIPOS_SERVICIO;

import java.util.List;
@Repository
public class TiposServicioRepository {
    private final DSLContext dsl;
    
    public TiposServicioRepository(DSLContext dsl) {
        this.dsl = dsl;
    }
    @Transactional(readOnly = true)
    public int getDuracion(String tipoServicio) {
        return dsl.selectFrom(TIPOS_SERVICIO)
              .where(TIPOS_SERVICIO.NOMBRE.eq(tipoServicio))
              .fetchOptional(TIPOS_SERVICIO.DURACION_MINUTOS)
              .orElseThrow(() -> new TipoServicioNotFoundException(tipoServicio));

    }
    @Transactional(readOnly = true)
    public List<TipoServiciosRequest> getTiposServicio(){
        return dsl.selectFrom(TIPOS_SERVICIO).fetchInto(TipoServiciosRequest.class);
    };
    @Transactional
    public TipoServiciosRequest upsertTipoServicio(TipoServiciosRequest tipoServicio) {
        return dsl.insertInto(TIPOS_SERVICIO)
                .set(TIPOS_SERVICIO.NOMBRE, tipoServicio.nombre())
                .set(TIPOS_SERVICIO.DURACION_MINUTOS, tipoServicio.duracionMinutos())
                .onConflict(TIPOS_SERVICIO.NOMBRE)
                .doUpdate()
                .set(TIPOS_SERVICIO.DURACION_MINUTOS, tipoServicio.duracionMinutos())
                .returning()
                .fetchOne()
                .into(TipoServiciosRequest.class);
    }
}
