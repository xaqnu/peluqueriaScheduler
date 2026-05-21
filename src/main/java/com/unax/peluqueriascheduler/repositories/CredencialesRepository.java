package com.unax.peluqueriascheduler.repositories;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.validation.annotation.Validated;

import com.unax.peluqueriascheduler.service.exceptions.NotSignedInException;

import jakarta.validation.constraints.Email;
import static com.unax.peluqueriascheduler.generated.Tables.CREDENCIALES;

@Validated
@Repository
public class CredencialesRepository {

    private final DSLContext dsl;

    public CredencialesRepository(DSLContext dsl){
        this.dsl=dsl;
    }
    public String gethash(@Email String email) {
        return dsl.select(CREDENCIALES.PASS_HASH)
                  .from(CREDENCIALES)
                  .where(CREDENCIALES.EMAIL.eq(email))
                  .fetchOptionalInto(String.class)
                  .orElseThrow(()->new NotSignedInException(email));
    }

    public void sethash(@Email String email,String hash){
        dsl.insertInto(CREDENCIALES)
           .set(CREDENCIALES.EMAIL,email)
           .set(CREDENCIALES.PASS_HASH,hash)
           .execute();

    }

}
