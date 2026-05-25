package com.unax.peluqueriascheduler.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unax.peluqueriascheduler.Authenticacion.AutenticationService;
import com.unax.peluqueriascheduler.config.RequireRol;
import com.unax.peluqueriascheduler.domain.TimeInterval;
import com.unax.peluqueriascheduler.domain.Citas.Cita;
import com.unax.peluqueriascheduler.domain.Servicios.TipoServiciosRequest;
import com.unax.peluqueriascheduler.domain.Usuarios.Admin;
import com.unax.peluqueriascheduler.domain.Usuarios.UsuarioRequest;
import com.unax.peluqueriascheduler.generated.enums.UserRole;
import com.unax.peluqueriascheduler.service.CitasService;
import com.unax.peluqueriascheduler.service.HorariosService;
import com.unax.peluqueriascheduler.service.TiposServicioService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@RestController
@RequestMapping("/admin")
public class AdminController {
    private final CitasService citasService;
    private final TiposServicioService tiposServicioService;
    private final HorariosService horariosService;
    private final AutenticationService autenticationService;

    AdminController
    (
        CitasService citasService,
        TiposServicioService tiposServicioService,
        HorariosService horariosService,
        AutenticationService autenticationService
    ){
        this.citasService = citasService;
        this.tiposServicioService = tiposServicioService;
        this.horariosService = horariosService;
        this.autenticationService =autenticationService;
    }

    @GetMapping("/cita/id/{id}")
    @RequireRol(UserRole.ADMIN)
    public Cita getCitaById(@Schema(hidden = true) Admin admin, @PathVariable @Positive int id) {
        return  citasService.getCitaById(admin,id);
    }
    @GetMapping("/citas/proximas/{semanas}")
    @RequireRol(UserRole.ADMIN)
    List<Cita> getProximasCitas(@Schema(hidden = true) Admin admin,@PathVariable @Positive @Max(10)  int semanas){
        return citasService.getproximasCitas(admin,semanas);
    }
    @PutMapping("/cita/id/{id}/cancelar")
    @RequireRol(UserRole.ADMIN)
    public Cita cancelarCita(@Schema(hidden = true) Admin admin, @PathVariable @Positive int id){
        return citasService.cancelarCita(admin,id);
    }

    @PostMapping("/crear/peluquero")
    @RequireRol(UserRole.ADMIN)
    public String postCrearPeluquero(@Valid @RequestBody UsuarioRequest usuarioRequest) {
        return autenticationService.generarUsuario(UserRole.PELUQUERO,usuarioRequest,null);
        
    }
    @PostMapping("/crear/admin")
    @RequireRol(UserRole.ADMIN)
    public String postCrearAdmin(@Valid @RequestBody UsuarioRequest usuarioRequest) {
        return autenticationService.generarUsuario(UserRole.ADMIN,usuarioRequest,null);
    }
    @GetMapping("/horarios/peluquero/{peluquero_id}")
    @RequireRol(UserRole.ADMIN)
    public Map<Integer, TimeInterval> getHorarios(@Schema(hidden = true) Admin admin, @PathVariable @Positive int peluquero_id  ) {
        return horariosService.getHorariosPeluquero(admin, peluquero_id);
    }
    @PostMapping("/tiposervicio")
    @RequireRol(UserRole.ADMIN)
    public  TipoServiciosRequest postMethodName(@RequestBody TipoServiciosRequest tipoServicio) {
        return tiposServicioService.setTipoServicio(tipoServicio);
    }
    @PutMapping("/changePassword")
    @RequireRol(UserRole.ADMIN)
    public  ResponseEntity<Void> putChangePassword(@Schema(hidden = true) Admin admin, @RequestHeader("X-password") String password) {
        autenticationService.changePassword(admin.email(),password);
        return ResponseEntity.ok().build();
    }
    



}
