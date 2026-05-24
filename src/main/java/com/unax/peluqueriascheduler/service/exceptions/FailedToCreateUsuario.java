package com.unax.peluqueriascheduler.service.exceptions;

public class FailedToCreateUsuario extends RuntimeException {
    public FailedToCreateUsuario(String email ){
        super("failed to create user: " + email);
    }
}
