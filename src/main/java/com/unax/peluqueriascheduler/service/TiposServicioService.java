package com.unax.peluqueriascheduler.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unax.peluqueriascheduler.domain.Servicios.TipoServiciosRequest;
import com.unax.peluqueriascheduler.repositories.TiposServicioRepository;


@Service
public class TiposServicioService {

    private final TiposServicioRepository tiposServicioRepository;

    public TiposServicioService(TiposServicioRepository tiposServicioRepository) {
        this.tiposServicioRepository = tiposServicioRepository;
    }

    @Transactional(readOnly = true)
    public List<TipoServiciosRequest> getTiposServicio() {
        return tiposServicioRepository.getTiposServicio();
    }

    @Transactional
    public TipoServiciosRequest setTipoServicio(TipoServiciosRequest tipoServicio) {
        return tiposServicioRepository.upsertTipoServicio(tipoServicio);
    }
}
