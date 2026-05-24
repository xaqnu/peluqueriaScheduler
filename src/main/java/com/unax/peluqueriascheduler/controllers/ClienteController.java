package com.unax.peluqueriascheduler.controllers;
import com.unax.peluqueriascheduler.Authenticacion.AutenticationService;
import com.unax.peluqueriascheduler.config.RequireRol;
import com.unax.peluqueriascheduler.dbfilters.HuecoFilterRequest;
import com.unax.peluqueriascheduler.domain.Citas.Cita;
import com.unax.peluqueriascheduler.domain.Citas.CitaRequest;
import com.unax.peluqueriascheduler.domain.Huecos.Hueco;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.service.CitasService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;








@RestController
@RequestMapping("/cliente")
public class ClienteController{

    private final AutenticationService autenticationService;
    private final CitasService citasService;

    public ClienteController(CitasService citasService,AutenticationService autenticationService){
        this.citasService = citasService;
        this.autenticationService =autenticationService;
    }

    
    @GetMapping("/citas/proximas/{semanas}")
    @RequireRol
    List<Cita> getProximasCitas(@Schema(hidden = true) Cliente cliente,@PathVariable @Positive @Max(10)  int semanas){
        return citasService.getproximasCitas(cliente,semanas);
    }
    @GetMapping("/cita/id/{id}")
    @RequireRol
    public Cita getCitaById(@Schema(hidden = true) Cliente cliente, @PathVariable @Positive int id) {
        return  citasService.getCitaById(cliente,id);
    }
    @PutMapping("/cita/id/{id}/confimar")
    @RequireRol
    public Cita confirmarCita(@Schema(hidden = true) Cliente cliente, @PathVariable @Positive int id){
        return citasService.confirmarCita(cliente,id);
    }
    @PutMapping("/cita/id/{id}/cancelar")
    @RequireRol
    public Cita cancelarCita(@Schema(hidden = true) Cliente cliente, @PathVariable @Positive int id){
        return citasService.cancelarCita(cliente,id);
    }
    @PostMapping("/agendarCita/buscarOpciones")
    public List<Hueco> huecosByFilter(@Valid @RequestBody HuecoFilterRequest filter) {
        return citasService.getHuecosDisponiblesByFilter(filter);
    }
    @PostMapping("/agendarCita")
    @RequireRol
    public Cita postAgendarCita(@Valid @RequestBody CitaRequest request,@Schema(hidden = true) Cliente cliente) {
        return citasService.agendarCita(request,cliente);
    }
    
    @PutMapping("/changePassword")
    @RequireRol
    public  ResponseEntity<Void> postChangePassword(@Schema(hidden = true) Cliente cliente, @RequestHeader("X-password") String password) {
        autenticationService.changePassword(cliente.email(),password);
        return ResponseEntity.ok().build();
    }
    

    
    
    
} 