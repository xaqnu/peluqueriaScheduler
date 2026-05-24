package com.unax.peluqueriascheduler.service.exceptions;

public class CitaFailedToCreateException extends RuntimeException{
    public CitaFailedToCreateException(){
        super("Couldnt create cita");
    }
}
