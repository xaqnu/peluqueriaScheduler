package com.unax.peluqueriascheduler.service.exceptions;

public class InvalidTokenException extends RuntimeException{
    public InvalidTokenException(){
        super("Invalid token");
    }
}
