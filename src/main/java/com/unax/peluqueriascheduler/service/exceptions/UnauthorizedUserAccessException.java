package com.unax.peluqueriascheduler.service.exceptions;

public class UnauthorizedUserAccessException extends RuntimeException {
    public UnauthorizedUserAccessException(int admin_id,int peluquero_id) {
        super("Admin " + admin_id + " no tiene acceso al usuario peluquero_id porque no es peluquero");
    }
}
