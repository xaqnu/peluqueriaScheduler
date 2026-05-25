package com.unax.peluqueriascheduler.repositories;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import static com.unax.peluqueriascheduler.generated.Tables.USUARIOS;
import org.jooq.Record;

import com.unax.peluqueriascheduler.domain.Usuarios.Admin;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import com.unax.peluqueriascheduler.domain.Usuarios.Usuario;
import com.unax.peluqueriascheduler.domain.Usuarios.UsuarioRequest;
import com.unax.peluqueriascheduler.generated.enums.UserRole;
import com.unax.peluqueriascheduler.generated.tables.records.UsuariosRecord;
import com.unax.peluqueriascheduler.service.exceptions.DeletingUsuarioFailedException;
import com.unax.peluqueriascheduler.service.exceptions.FailedToCreateUsuario;
import com.unax.peluqueriascheduler.service.exceptions.UsuarioNotExistException;

@Repository
public class UsuariosRepository {
    private final DSLContext dsl;

    private Usuario buildUsuario(Record record) {
    UserRole rol = record.get(USUARIOS.ROL);
    int id = record.get(USUARIOS.ID);
    String nombre = record.get(USUARIOS.NOMBRE);
    String email = record.get(USUARIOS.EMAIL);
    String telefono = record.get(USUARIOS.TELEFONO);

    return switch (rol) {
        case CLIENTE-> new Cliente(id, nombre, email, telefono);
        case PELUQUERO -> new Peluquero(id, nombre, email, telefono);
        case ADMIN -> new Admin(id, nombre, email, telefono);
        default -> throw new IllegalStateException("Rol desconocido: " + rol);
    };
}   
    public UsuariosRepository(DSLContext dsl) {
        this.dsl = dsl;
    }
    @Transactional(readOnly=true)
    public Usuario getUsuarioById(int id) {
        return buildUsuario(dsl.selectFrom(USUARIOS)
                  .where(USUARIOS.ID.eq(id))
                  .fetchOptional()
                  .orElseThrow(()->new UsuarioNotExistException(id)));
    }
    @Transactional(readOnly=true)
    public Usuario getUsuarioByEmail(String email){
        return buildUsuario(dsl.selectFrom(USUARIOS)
                  .where(USUARIOS.EMAIL.eq(email))
                  .fetchOptional()
                  .orElseThrow(()->new UsuarioNotExistException(email)));

    }
    public UserRole getUserRoleById(int id){
        return dsl.select(USUARIOS.ROL)
                  .from(USUARIOS)
                  .where(USUARIOS.ID.eq(id))
                  .fetchOptionalInto(UserRole.class)
                  .orElseThrow(()->new UsuarioNotExistException(id));
 
    }
    @Transactional
    public Usuario createUsuario(UsuarioRequest usuarioRequest, UserRole rol ){
        UsuariosRecord usuarioRecord=dsl.newRecord(USUARIOS,usuarioRequest);
        return buildUsuario(dsl.insertInto(USUARIOS)
                  .set(usuarioRecord)
                  .set(USUARIOS.ROL , rol)
                  .returning()
                  .fetchOptional()
                  .orElseThrow(()-> new FailedToCreateUsuario(usuarioRequest.email())));
        

    }
    @Transactional
    public Usuario deleteUsuario(Usuario usuario){
        return buildUsuario(dsl.delete(USUARIOS)
           .where(USUARIOS.ID.eq(usuario.id()))
           .returning()
           .fetchOptional()
           .orElseThrow(()->new DeletingUsuarioFailedException(usuario.id())));
    }                                                                                                                                                                                              
    @Transactional
    public Usuario updateCita(Usuario usuario){
        UsuariosRecord record = dsl.newRecord(USUARIOS, usuario);
        record.changed(USUARIOS.ID, false);
        
        return buildUsuario(dsl.update(USUARIOS)
                  .set(record)
                  .where(USUARIOS.ID.eq(usuario.id()))
                  .returning()
                  .fetchOptional()
                  .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada: " + usuario.id())));
    }
    public boolean existsUsuarioWithemail(String email) {
        return dsl.selectFrom(USUARIOS)
                  .where(USUARIOS.EMAIL.eq(email))
                  .fetchOptional()
                  .isPresent();
    }






}
