package com.unax.peluqueriascheduler.service.exceptions;

public class EmailAlreadyExistsException extends RuntimeException{
    public EmailAlreadyExistsException(String email){
        super("There already is a user with email "+ email);
    }
}
