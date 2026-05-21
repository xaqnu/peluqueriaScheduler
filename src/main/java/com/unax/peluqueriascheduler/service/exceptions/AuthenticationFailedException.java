package com.unax.peluqueriascheduler.service.exceptions;

public class AuthenticationFailedException extends RuntimeException{
    public AuthenticationFailedException(String email){
        super("Failed to authenticate user: " + email);
    }
}
