package com.unax.peluqueriascheduler.repositories;

import static com.unax.peluqueriascheduler.generated.Tables.HORARIOS_LABORALES;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.jooq.DSLContext;
import org.jooq.Record3;
import org.jooq.Result;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.unax.peluqueriascheduler.domain.TimeInterval;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;

@Repository
public class HorariosRepository {
    private final DSLContext dsl;

    public HorariosRepository(DSLContext dsl) {
        this.dsl = dsl;
    }
    private Map< Integer, TimeInterval> toMap(Result<Record3<Integer, LocalTime, LocalTime>> record){
        return record.stream().collect(
                    Collectors.toMap
                    (
                        r ->r.get(HORARIOS_LABORALES.DIA_SEMANA), 
                        r-> new TimeInterval(
                                            r.get(HORARIOS_LABORALES.HORA_INICIO),
                                            r.get(HORARIOS_LABORALES.HORA_FIN)
                                                )
                                            
                    ));
    }
    @Transactional(readOnly = true)
    public Map< Integer, TimeInterval> getHorariosPeluquero(Peluquero peluquero) {
        return toMap(dsl.select(HORARIOS_LABORALES.DIA_SEMANA,HORARIOS_LABORALES.HORA_INICIO,HORARIOS_LABORALES.HORA_FIN)
                  .from(HORARIOS_LABORALES)
                  .where(HORARIOS_LABORALES.PELUQUERO_ID.eq(peluquero.id()))
                  .fetch());
                  
    }

    @Transactional
    public Map< Integer, TimeInterval> setHorariosPeluquero(Peluquero peluquero,Map< Integer, TimeInterval> horario) {
        dsl.batch(horario.entrySet()
               .stream()
               .map(
                        e->dsl.insertInto(HORARIOS_LABORALES)
                              .set(HORARIOS_LABORALES.PELUQUERO_ID, peluquero.id())
                              .set(HORARIOS_LABORALES.DIA_SEMANA, e.getKey())
                              .set(HORARIOS_LABORALES.HORA_INICIO, e.getValue().start())
                              .set(HORARIOS_LABORALES.HORA_FIN, e.getValue().end())
                              .onConflict(HORARIOS_LABORALES.PELUQUERO_ID, HORARIOS_LABORALES.DIA_SEMANA)
                              .doUpdate()
                              .set(HORARIOS_LABORALES.HORA_INICIO, e.getValue().start())
                              .set(HORARIOS_LABORALES.HORA_FIN, e.getValue().end())
                              
                ).toList()).execute();
        return getHorariosPeluquero(peluquero);
                  
    }

}
