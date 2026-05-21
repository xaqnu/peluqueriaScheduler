package com.unax.peluqueriascheduler.config.resolver;

import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.unax.peluqueriascheduler.config.RequireRol;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.Usuario;
import com.unax.peluqueriascheduler.generated.enums.UserRole;
import com.unax.peluqueriascheduler.service.UsuarioService;
import static com.unax.peluqueriascheduler.config.interceptor.AuthorizationInterceptor.USER_ID;
import static com.unax.peluqueriascheduler.config.interceptor.AuthorizationInterceptor.USER_ROLE;

@Component
@Validated
public class UsuarioArgumentResolver implements HandlerMethodArgumentResolver {

    private final UsuarioService usuarioService;

    UsuarioArgumentResolver(UsuarioService usuarioService){
        this.usuarioService=usuarioService;
    }
    @Override
    public boolean supportsParameter( @NonNull MethodParameter parameter) {
        boolean isUsuarioType= Usuario.class.isAssignableFrom(parameter.getParameterType());
        boolean hasRequireRoleAnnotation= parameter.hasMethodAnnotation(RequireRol.class);
        return isUsuarioType && hasRequireRoleAnnotation;
    }

    @Override
    @Nullable
    public Object resolveArgument(@NonNull MethodParameter parameter, @Nullable ModelAndViewContainer mavContainer,
            @NonNull NativeWebRequest webRequest, @Nullable WebDataBinderFactory binderFactory) throws Exception {
        Integer userId = ((Integer ) webRequest.getAttribute(USER_ID, NativeWebRequest.SCOPE_REQUEST)).intValue();
        UserRole userRole = UserRole.valueOf((String) webRequest.getAttribute(USER_ROLE, NativeWebRequest.SCOPE_REQUEST));
        switch (userRole) {
            case CLIENTE:
                return usuarioService.getUsuarioById(userId).toCliente();
            case ADMIN:
                return usuarioService.getUsuarioById(userId).toAdmin();
            case PELUQUERO:
                return usuarioService.getUsuarioById(userId).toPeluquero();
            default:
                throw new IllegalArgumentException("Rol no válido");
        }
    }
    
}
