package com.unax.peluqueriascheduler.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unax.peluqueriascheduler.domain.Huecos.Hueco;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import com.unax.peluqueriascheduler.repositories.HuecosRepository;

@Service
public class HuecosService {
    private final HuecosRepository huecosRepository;

    public HuecosService(HuecosRepository huecosRepository){
        this.huecosRepository = huecosRepository;
    }
    @Transactional(readOnly = true)
    public List<Hueco> getHuecosPeluquero(Peluquero peluquero) {
        return huecosRepository.getHuecosByPeluquero(peluquero);
    }

}
