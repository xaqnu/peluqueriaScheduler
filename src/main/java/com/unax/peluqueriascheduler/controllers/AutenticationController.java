package com.unax.peluqueriascheduler.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unax.peluqueriascheduler.Authenticacion.AutenticationService;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.UsuarioRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;



@RestController
@RequestMapping("/authentication")
public class AutenticationController {
    private final AutenticationService autenticationService;

    public AutenticationController(AutenticationService autenticationService){
        this.autenticationService=autenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<Void> postLogin( @RequestHeader("X-Email") @Email String email,@RequestHeader("X-Password") String password) {
        ResponseCookie cookie = autenticationService.login(email, password);
        return ResponseEntity.ok()
                             .header(HttpHeaders.SET_COOKIE, cookie.toString())
                             .build();
    }

    @PostMapping("/singIn")
    public String postSignIn(@Valid @RequestBody UsuarioRequest usuarioRequest, @RequestHeader String password) {
        return autenticationService.signIn(usuarioRequest, password);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> postlogout() {
        ResponseCookie cookie = autenticationService.logout();
        return ResponseEntity.ok()
                             .header(HttpHeaders.SET_COOKIE, cookie.toString())
                             .build();
    }

    
    
    
}
