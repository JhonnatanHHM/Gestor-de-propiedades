package com.propiedades.Gestor_propiedades.infraestructur.exceptions;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

public class JwtAuthenticationException extends AuthenticationCredentialsNotFoundException {

    public JwtAuthenticationException(String message){
        super(message);
    }
}

//Exception para cuando hayan errores de credenciales