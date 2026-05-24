package com.unax.peluqueriascheduler.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.unax.peluqueriascheduler.config.interceptor.AuthorizationInterceptor;
import com.unax.peluqueriascheduler.config.resolver.UsuarioArgumentResolver;

import org.springframework.web.method.support.HandlerMethodArgumentResolver;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Inyectamos el componente del resolutor que Spring ya ha creado y rellenado con su servicio
    private final UsuarioArgumentResolver clienteArgumentResolver;
    private final AuthorizationInterceptor authorizationInterceptor;

    public WebConfig(UsuarioArgumentResolver clienteArgumentResolver, AuthorizationInterceptor authorizationInterceptor) {
        this.clienteArgumentResolver = clienteArgumentResolver;
        this.authorizationInterceptor = authorizationInterceptor;
    }

    @Override
    public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> resolvers) { 
        resolvers.add(0,clienteArgumentResolver);
    }
    @SuppressWarnings("null")
    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry){
        registry.addInterceptor(authorizationInterceptor).addPathPatterns("/**");
    }
}
