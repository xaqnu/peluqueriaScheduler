package com.unax.peluqueriascheduler.config.exceptionHandleling;


import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.unax.peluqueriascheduler.config.AppErrorsConfig;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final AppErrorsConfig errorConfig;

    public GlobalExceptionHandler(AppErrorsConfig errorConfig){
        this.errorConfig=errorConfig;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Optional<String> field = Optional.ofNullable(ex.getBindingResult().getFieldError()).map(r ->r.getField());
        String message = "El campo '" + field.orElseGet(()->"desconocido") + "' tiene un error de validación";
        ErrorResponse error = new ErrorResponse(ex, request.getRequestURI(), message, errorConfig);
        error.writeToLog();
        return ResponseEntity.status(error.getStatus()).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(ex, request.getRequestURI(), errorConfig);
        error.writeToLog();
        return ResponseEntity.status(error.getStatus()).body(error);
    }
    
        
    
}
