package com.unax.peluqueriascheduler.domain.Usuarios;



import jakarta.validation.constraints.Email;

public record UsuarioRequest(
    String nombre,
    @Email
    String email,
    String telefono
) {

}
