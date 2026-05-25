package com.unax.peluqueriascheduler.controllers;
import com.unax.peluqueriascheduler.Authenticacion.AutenticationService;
import com.unax.peluqueriascheduler.config.RequireRol;
import com.unax.peluqueriascheduler.dbfilters.CitasFilterRequest;
import com.unax.peluqueriascheduler.domain.TimeInterval;
import com.unax.peluqueriascheduler.domain.Citas.Cita;
import com.unax.peluqueriascheduler.domain.Huecos.Hueco;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import com.unax.peluqueriascheduler.generated.enums.UserRole;
import com.unax.peluqueriascheduler.service.CitasService;
import com.unax.peluqueriascheduler.service.HorariosService;
import com.unax.peluqueriascheduler.service.HuecosService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@RestController
@RequestMapping("/peluquero")
public class PeluqueroController {
    
    private final CitasService citasService;
    private final HuecosService huecosService; 
    private final HorariosService horariosService;
    private final AutenticationService autenticationService;

    PeluqueroController
    (
        CitasService citasService,
        HuecosService huecosService,
        HorariosService horariosService,
        AutenticationService autenticationService
    ){
        this.citasService = citasService;
        this.huecosService = huecosService;
        this.horariosService = horariosService;
        this.autenticationService =autenticationService;
    }
    
    @GetMapping("/citas/proximas/{semanas}")
    @RequireRol(UserRole.PELUQUERO)
    List<Cita> getProximasCitas(@Schema(hidden = true) Peluquero peluquero,@PathVariable @Positive @Max(10)  int semanas){
        return citasService.getproximasCitas(peluquero,semanas);
    }

    @PostMapping("/citas/miscitas/Buscarcitas")
    @RequireRol(UserRole.PELUQUERO)
    List<Cita> postBuscarCitasPorFiltro(@Schema(hidden = true) Peluquero peluquero, @Valid @RequestBody CitasFilterRequest citasFilterRequest ){
        return citasService.getCitasByFilter( peluquero,citasFilterRequest);
    }

    @PutMapping("/cita/id/{id}/cancelar")
    @RequireRol(UserRole.PELUQUERO)
    public Cita cancelarCita(@Schema(hidden = true) Peluquero peluquero, @PathVariable @Positive int id){
        return citasService.cancelarCita(peluquero,id);
    }

    @GetMapping("/cita/id/{id}")
    @RequireRol(UserRole.PELUQUERO)
    public Cita getCitaById(@Schema(hidden = true) Peluquero peluquero, @PathVariable @Positive int id) {
        return  citasService.getCitaById(peluquero,id);
    }
    @GetMapping("/huecos/mishuecos")
    @RequireRol(UserRole.PELUQUERO)
    public List<Hueco> getMisHuecos(@Schema(hidden = true) Peluquero peluquero) {
        return huecosService.getHuecosPeluquero(peluquero);
    }
    @GetMapping("/horarios/mishorarios")
    @RequireRol(UserRole.PELUQUERO)
    public Map<Integer, TimeInterval> getMisHorarios(@Schema(hidden = true) Peluquero peluquero) {
        return horariosService.getHorariosPeluquero(peluquero);
    }

    @PostMapping("/horarios/mishorarios")
    @RequireRol(UserRole.PELUQUERO)

    public

    @Schema(
    description = "Horario por día de la semana (1=lunes, 7=domingo)",
    example = "{\"1\": {\"start\": \"09:00:00\", \"end\": \"17:00:00\"}, \"3\": {\"start\": \"10:00:00\", \"end\": \"18:00:00\"}}"
    )
     Map<Integer, TimeInterval> postMisHorarios
    (
    @Schema(hidden = true) Peluquero peluquero, @Schema(
    description = "Horario por día de la semana (1=lunes, 7=domingo)",
    example = "{\"1\": {\"start\": \"09:00:00\", \"end\": \"17:00:00\"}, \"3\": {\"start\": \"10:00:00\", \"end\": \"18:00:00\"}}"
)@RequestBody Map< Integer, TimeInterval> horario) {
        return horariosService.setHorariosPeluquero(peluquero,horario);
    }
    
    @PutMapping("/changePassword")
    @RequireRol(UserRole.PELUQUERO)
    public  ResponseEntity<Void> putChangePassword(@Schema(hidden = true) Peluquero peluquero, @RequestHeader("X-password") String password) {
        autenticationService.changePassword(peluquero.email(),password);
        return ResponseEntity.ok().build();
    }
    


}
