package com.unax.peluqueriascheduler.service;

import com.unax.peluqueriascheduler.generated.enums.UserRole;

public class UnauthorizedMethodException extends RuntimeException{
    public UnauthorizedMethodException(UserRole expectedRole, UserRole userRole){
        super("Unauthorized method got role " + userRole.name() + " but expected " + expectedRole.name());
    }

}
