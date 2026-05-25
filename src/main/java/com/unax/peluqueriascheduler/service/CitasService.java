package com.unax.peluqueriascheduler.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unax.peluqueriascheduler.dbfilters.CitasFilter;
import com.unax.peluqueriascheduler.dbfilters.CitasFilterRequest;
import com.unax.peluqueriascheduler.dbfilters.HuecoFilter;
import com.unax.peluqueriascheduler.dbfilters.HuecoFilterRequest;
import com.unax.peluqueriascheduler.domain.Citas.Cita;
import com.unax.peluqueriascheduler.domain.Citas.CitaRequest;

import com.unax.peluqueriascheduler.domain.Huecos.Hueco;
import com.unax.peluqueriascheduler.domain.Usuarios.Admin;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import com.unax.peluqueriascheduler.repositories.CitasRepository;
import com.unax.peluqueriascheduler.repositories.HuecosRepository;
import com.unax.peluqueriascheduler.repositories.TiposServicioRepository;
import com.unax.peluqueriascheduler.repositories.UsuariosRepository;
import com.unax.peluqueriascheduler.service.exceptions.CitaCanceladaNoPuedeConfirmarseException;
import com.unax.peluqueriascheduler.service.exceptions.HuecoNoDisponibleError;
import com.unax.peluqueriascheduler.service.exceptions.UnauthorizedCitaAccessException;




@Service
public class CitasService {

    private final CitasRepository citasRepository; 
    private final HuecosRepository huecosRepository;
    private final TiposServicioRepository tiposServicioRepository;
    private final UsuariosRepository usuariosRepository;

    CitasService(
        CitasRepository citasRepository,
        HuecosRepository huecosRepository,
        TiposServicioRepository tiposServicioRepository,
        UsuariosRepository usuariosRepository
    ){

        this.citasRepository= citasRepository;
        this.huecosRepository=huecosRepository;
        this.tiposServicioRepository = tiposServicioRepository;
        this.usuariosRepository =usuariosRepository;
    }

    @Transactional(readOnly = true)
    public List<Cita> getproximasCitas(Admin admin, int semanas) {
        CitasFilter filter = CitasFilter.builder()
                                        .desde(LocalDateTime.now())
                                        .hasta(LocalDateTime.now().plusWeeks(semanas))
                                        .build();
        return citasRepository.getCitasByFilter(filter);
    }
    @Transactional(readOnly = true)
    public List<Cita> getproximasCitas(Cliente cliente, int semanas) {
        CitasFilter filter = CitasFilter.builder()
                                        .cliente(cliente)
                                        .desde(LocalDateTime.now())
                                        .hasta(LocalDateTime.now().plusWeeks(semanas))
                                        .build();
        return citasRepository.getCitasByFilter(filter);
    }
    @Transactional(readOnly = true)
    public List<Cita> getproximasCitas(Peluquero peluquero, int semanas) {
        CitasFilter filter = CitasFilter.builder()
                                        .peluquero(peluquero)
                                        .desde(LocalDateTime.now())
                                        .hasta(LocalDateTime.now().plusWeeks(semanas))
                                        .build();
        return citasRepository.getCitasByFilter(filter);
    }

    @Transactional(readOnly = true)
    public Cita getCitaById(Cliente cliente,int id) {
        CitasFilter filter = CitasFilter.builder()
                                        .cliente(cliente)
                                        .id(id)
                                        .build();
        List<Cita> citas =citasRepository.getCitasByFilter(filter);
        if (citas.isEmpty()) {throw new UnauthorizedCitaAccessException(id,cliente.id());}                                
        return citas.get(0);
    }
    
    @Transactional(readOnly = true)
    public Cita getCitaById(Peluquero peluquero, int id) {
        CitasFilter filter = CitasFilter.builder()
                                        .peluquero(peluquero)
                                        .id(id)
                                        .build();
        List<Cita> citas =citasRepository.getCitasByFilter(filter);
        if (citas.isEmpty()) {throw new UnauthorizedCitaAccessException(id,peluquero.id());}                                
        return citas.get(0);
    }
    public Cita getCitaById(Admin admin, int id) {
        return citasRepository.getCitaById(id);
    }
    @Transactional
    public Cita cancelarCita(Admin admin, int id) {
        Cita cita =getCitaById(admin, id);
        return citasRepository.cancelarCita(cita);
    }
    @Transactional
    public Cita cancelarCita(Peluquero peluquero, int id) {
        Cita cita =getCitaById(peluquero, id);
        return citasRepository.cancelarCita(cita);
    }

    @Transactional
    public Cita cancelarCita(Cliente cliente, int id) {
        Cita cita =getCitaById(cliente, id);
        return citasRepository.cancelarCita(cita);
    }

    @Transactional(readOnly = true)
    public List<Hueco> getHuecosDisponiblesByFilter(HuecoFilterRequest filterRequest) {
        Integer duracionMinutos = null;
        if (filterRequest.tipoServicio()!=null){
            duracionMinutos = tiposServicioRepository.getDuracion(filterRequest.tipoServicio());
        }
        return huecosRepository.getHuecosByFilter(filterRequest.toFilter(duracionMinutos));
    }

    @Transactional
    public Cita confirmarCita(Cliente cliente, int id) {
        Cita cita =getCitaById(cliente, id);
        switch ( cita.estado()){
            case CONFIRMADA : return cita;
            case PENDIENTE : return citasRepository.confirmarCita(cita);
            case CANCELADA : throw new CitaCanceladaNoPuedeConfirmarseException(cita);
        }
        return cita;
    }


    @Transactional
	public Cita agendarCita(CitaRequest request, Cliente cliente) {
        int peluquero_id = request.peluqueroId();
        int duracion = tiposServicioRepository.getDuracion(request.tipoServicio());
        HuecoFilter filter = HuecoFilter.builder()
                                        .peluqueroId(peluquero_id)
                                        .desde(request.timestampInicio())
                                        .hasta(request.timestampInicio().plusMinutes(duracion))
                                        .build();
        List<Hueco> huecos = huecosRepository.getHuecosByFilter(filter);
        if (huecos.isEmpty()) {throw new HuecoNoDisponibleError(request,peluquero_id);}
        Peluquero peluquero =  usuariosRepository.getUsuarioById(peluquero_id).toPeluquero();
        return citasRepository.createCita(request, cliente, peluquero);
	}

    @Transactional(readOnly = true)
    public List<Cita> getCitasByFilter(Peluquero peluquero, CitasFilterRequest filter) {
        return citasRepository.getCitasByFilter(filter.toFilter().withPeluquero(peluquero));
    }
















}
