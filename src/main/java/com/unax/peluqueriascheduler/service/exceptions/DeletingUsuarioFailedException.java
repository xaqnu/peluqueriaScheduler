package com.unax.peluqueriascheduler.service.exceptions;

public class DeletingUsuarioFailedException extends RuntimeException{
    public DeletingUsuarioFailedException(int id){
        super("deleting failed for user " + id);
    }
}
