package com.unax.peluqueriascheduler.service.exceptions;

public class UsuarioNotExistException extends RuntimeException{
    public UsuarioNotExistException(int id){
        super("the user with id " + id + " doesn't exist");
    }
    public UsuarioNotExistException(String email){
        super("the user with id " + email + " doesn't exist");
    }
}
