package com.unax.peluqueriascheduler.service;

import static org.jooq.impl.DSL.type;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unax.peluqueriascheduler.domain.TimeInterval;
import com.unax.peluqueriascheduler.domain.Usuarios.Admin;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import com.unax.peluqueriascheduler.domain.Usuarios.Usuario;
import com.unax.peluqueriascheduler.repositories.HorariosRepository;
import com.unax.peluqueriascheduler.service.exceptions.UnauthorizedUserAccessException;

@Service
public class HorariosService {

    private final HorariosRepository horariosRepository;
    private final UsuarioService usuarioService;

    public HorariosService(HorariosRepository horariosRepository, UsuarioService usuarioService){
        this.horariosRepository = horariosRepository;
        this.usuarioService = usuarioService;
    }
    @Transactional(readOnly = true)
    public Map< Integer, TimeInterval>  getHorariosPeluquero(Peluquero peluquero) {
        return horariosRepository.getHorariosPeluquero(peluquero);
    }
    @Transactional(readOnly = true)
    public Map< Integer, TimeInterval>  getHorariosPeluquero(Admin admin,int peluquero_id) {
        Usuario usuario = usuarioService.getUsuarioById(peluquero_id);
        if (!(usuario instanceof Peluquero peluquero)){throw new UnauthorizedUserAccessException(admin.id(),peluquero_id); }
        return horariosRepository.getHorariosPeluquero(peluquero);
    }
    @Transactional
    public Map< Integer, TimeInterval>  setHorariosPeluquero(Peluquero peluquero, Map< Integer, TimeInterval> horario) {
        return horariosRepository.setHorariosPeluquero(peluquero,horario);
    }   
}