package com.unax.peluqueriascheduler.config.interceptor;



import jakarta.servlet.http.Cookie;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.WebUtils;

import com.unax.peluqueriascheduler.Authenticacion.AutenticationService;
import com.unax.peluqueriascheduler.config.RequireRol;
import com.unax.peluqueriascheduler.generated.enums.UserRole;
import com.unax.peluqueriascheduler.service.exceptions.UnauthorizedMethodException;
import com.unax.peluqueriascheduler.service.exceptions.UserNotAuthenticatedException;

import io.jsonwebtoken.Claims;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthorizationInterceptor implements HandlerInterceptor {

    private AutenticationService autenticationService;
    public static final String USER_ID = "user_id";
    public static final String USER_ROLE = "rol";

    public AuthorizationInterceptor(AutenticationService autenticationService) {
        this.autenticationService = autenticationService;
    }

    @Override
    public boolean preHandle( @NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler){
        if (! (handler instanceof HandlerMethod)) return true;
        RequireRol anotation = ((HandlerMethod) handler)
                                .getMethodAnnotation(RequireRol.class);
        if (anotation == null) return true;
        UserRole expectedRole = anotation.value();
        Cookie cookie =WebUtils.getCookie(request, "authentication_token");
        if (cookie == null){throw new UserNotAuthenticatedException();}
        String token = cookie.getValue();
        Claims claims = autenticationService.checkJwtAndgetclaims(token);
        UserRole userRole = UserRole.valueOf(claims.get("rol", String.class));
        if (!userRole.equals(expectedRole)){throw new UnauthorizedMethodException(expectedRole, userRole);}
        request.setAttribute(USER_ID, claims.get("id", Integer.class));
        request.setAttribute(USER_ROLE, userRole);
        return true;
       
    }
}
