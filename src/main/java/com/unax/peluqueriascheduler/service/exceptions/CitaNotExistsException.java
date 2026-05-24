package com.unax.peluqueriascheduler.service.exceptions;

public class CitaNotExistsException extends RuntimeException{
    public CitaNotExistsException(int id){
        super("cita with id" + id +"doen't exist");
    }
}
