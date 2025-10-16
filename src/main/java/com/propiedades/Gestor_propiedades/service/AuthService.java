package com.propiedades.Gestor_propiedades.service;

import com.propiedades.Gestor_propiedades.entity.dto.JwtResponseDto;
import com.propiedades.Gestor_propiedades.entity.dto.LoginDto;

import com.propiedades.Gestor_propiedades.infraestructur.exceptions.JwtAuthenticationException;
import com.propiedades.Gestor_propiedades.infraestructur.security.JwtGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private JwtGenerator jwtGenerator;

    private AuthenticationManager authenticationManager;

    @Autowired
    public AuthService(JwtGenerator jwtGenerator, AuthenticationManager authenticationManager) {
        this.jwtGenerator = jwtGenerator;
        this.authenticationManager = authenticationManager;
    }

    public JwtResponseDto login(LoginDto loginDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getEmail(),
                            loginDto.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtGenerator.generateToken(authentication);
            return new JwtResponseDto(token);
        } catch (AuthenticationException e) {
            throw new JwtAuthenticationException("Credenciales inválidas");
        }
    }
}
