package com.unax.peluqueriascheduler.service.exceptions;

public class userNotAuthenticatedException extends RuntimeException{
    public userNotAuthenticatedException(){
        super("User is not authenticated");
    }

}
