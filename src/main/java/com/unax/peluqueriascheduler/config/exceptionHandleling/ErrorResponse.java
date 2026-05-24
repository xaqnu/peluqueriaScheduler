package com.unax.peluqueriascheduler.config.exceptionHandleling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.unax.peluqueriascheduler.config.AppErrorsConfig;
import com.unax.peluqueriascheduler.config.AppErrorsConfig.ErrorMapping;

import java.time.LocalDateTime;

public class ErrorResponse {
    private static final Logger logger = LoggerFactory.getLogger(ErrorResponse.class);

    private final LocalDateTime timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final String code;
    private final String path;
    private final Exception ex;

    public ErrorResponse(Exception ex, String path,String message, AppErrorsConfig config) {
        String errorType = ex.getClass().getSimpleName();
        ErrorMapping mapping = config.getMappings().getOrDefault(errorType, new AppErrorsConfig.ErrorMapping("SCH-999", 500));

        this.timestamp = LocalDateTime.now();
        this.status = mapping.status();
        this.error = errorType; 
        this.message = message;
        this.code = mapping.code();
        this.path = path;
        this.ex=ex;
    }
    public ErrorResponse(Exception ex, String path, AppErrorsConfig config){
        this(ex,path,ex.getMessage(),config);
    }

    public void writeToLog() {
        String logMessage = String.format("Código: %s | Status: %d | Path: %s | Msg: %s", code, status, path, message);
        if (status >= 500) {
            logger.error("INTERNO: {}", logMessage,ex);
        } else {
            logger.warn( "CLIENTE:{}", logMessage);
        }
    }

   
    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getCode() { return code; }
    public String getPath() { return path; }
}