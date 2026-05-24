package com.unax.peluqueriascheduler.service.exceptions;

public class TipoServicioNotFoundException extends RuntimeException  {
    public TipoServicioNotFoundException(String tipoServicio){
        super("No existe el tipo de servicio " + tipoServicio);
    }
}
