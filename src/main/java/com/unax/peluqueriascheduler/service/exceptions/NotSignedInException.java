package com.unax.peluqueriascheduler.service.exceptions;

public class NotSignedInException extends RuntimeException{
    public NotSignedInException(String email){
        super(email + " is not signed in");
    }
}
