package com.unax.peluqueriascheduler.service.exceptions;

public class UserNotAuthenticatedException extends RuntimeException{
    public UserNotAuthenticatedException(){
        super("User is not authenticated");
    }

}
