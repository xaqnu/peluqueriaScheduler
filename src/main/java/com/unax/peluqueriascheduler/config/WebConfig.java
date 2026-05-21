package com.unax.peluqueriascheduler.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.unax.peluqueriascheduler.config.resolver.UsuarioArgumentResolver;

import org.springframework.web.method.support.HandlerMethodArgumentResolver;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Inyectamos el componente del resolutor que Spring ya ha creado y rellenado con su servicio
    private final UsuarioArgumentResolver clienteArgumentResolver;

    public WebConfig(UsuarioArgumentResolver clienteArgumentResolver) {
        this.clienteArgumentResolver = clienteArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> resolvers) {
        // Registramos la instancia exacta que controla Spring
        resolvers.add(0,clienteArgumentResolver);
    }
}
