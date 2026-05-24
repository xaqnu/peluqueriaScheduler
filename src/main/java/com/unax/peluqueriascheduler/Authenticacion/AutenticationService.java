package com.unax.peluqueriascheduler.Authenticacion;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.Usuario;
import com.unax.peluqueriascheduler.domain.Usuarios.UsuarioRequest;
import com.unax.peluqueriascheduler.generated.enums.UserRole;
import com.unax.peluqueriascheduler.repositories.UsuariosRepository;
import com.unax.peluqueriascheduler.service.exceptions.AuthenticationFailedException;
import com.unax.peluqueriascheduler.service.exceptions.EmailAlreadyExistsException;
import com.unax.peluqueriascheduler.service.exceptions.InvalidTokenException;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Claims;

import com.unax.peluqueriascheduler.repositories.CredencialesRepository;

import jakarta.validation.constraints.Email;;
@Validated
@Service
public class AutenticationService {
    private final UsuariosRepository usuarioRepository;
    private final CredencialesRepository credencialesRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private  SecretKey key;
    private boolean isSecure;

    public AutenticationService
    (
        UsuariosRepository usuarioRepository,
        CredencialesRepository credencialesRepository,
        @Value("${app.jwt.secret}") String key,
        @Value("${app.conexion.security}") boolean isSecure
    )
    {
        this.usuarioRepository = usuarioRepository;
        this.credencialesRepository =credencialesRepository;
        this.key = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
        this.isSecure = isSecure;
    }
    
    public ResponseCookie login(@Email String email, String password){
        boolean autenticated = encoder.matches(password, credencialesRepository.gethash(email));
        if (!autenticated){throw new AuthenticationFailedException(email);}
        Usuario usuario = usuarioRepository.getUsuarioByEmail(email);
        String rol = usuarioRepository.getUserRoleById(usuario.id()).name();
        String jwt = Jwts.builder()
                   .claim("id",usuario.id())
                   .claim("rol", rol)
                   .signWith(key)
                   .compact();
        return ResponseCookie.from("authentication_token", jwt)
                             .httpOnly(true)
                             .secure(isSecure)
                             .path("/")
                             .sameSite("Lax")
                             .build();
    }
    @Transactional
    public String signIn(UsuarioRequest request, String password){
       return  generarUsuario(UserRole.CLIENTE, request, password);
    }
    public ResponseCookie logout(){
        return ResponseCookie.from("authentication_token", null)
                             .httpOnly(true)
                             .secure(isSecure)
                             .maxAge(0)
                             .path("/")
                             .sameSite("Lax")
                             .build();
    }
    public Claims checkJwtAndgetclaims(String jwt){
        try{
            return Jwts.parser()
                       .verifyWith(key)
                       .build()
                       .parseSignedClaims(jwt)
                       .getPayload();
        }catch (Exception e){
            throw new InvalidTokenException();
        }   
    }

	public void changePassword(String email, String password) {
        String hash = encoder.encode(password);
        credencialesRepository.sethash(email, hash);
	}
    @Transactional
    public String generarUsuario(UserRole role, UsuarioRequest request, String password) {
        String email = request.email();
        if (usuarioRepository.existsUsuarioWithemail(email)){
            throw new EmailAlreadyExistsException(email);
        }
        boolean mostrar =false;
        if (password == null){password = generarPasswordTemporal();  mostrar=true;}
        String hash = encoder.encode(password);
        if (!mostrar) {password = "***";}
        usuarioRepository.createUsuario(request,role);
        credencialesRepository.createhash(email, hash);

        return password;
    }
    private String generarPasswordTemporal() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        SecureRandom random = new SecureRandom();
        return random.ints(16, 0, chars.length())
                     .mapToObj(i -> String.valueOf(chars.charAt(i)))
                     .collect(Collectors.joining());
    }
}
