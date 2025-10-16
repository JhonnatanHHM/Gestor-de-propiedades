package com.propiedades.Gestor_propiedades.service;

import com.propiedades.Gestor_propiedades.entity.PropietariosEntity;
import com.propiedades.Gestor_propiedades.repository.PropietariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service("userDetailService")
@Transactional(readOnly = true)
public class AuthenticatedService implements UserDetailsService {

    private PropietariosRepository propietariosRepository;

    @Autowired
    public AuthenticatedService(PropietariosRepository propietariosRepository) {
        this.propietariosRepository = propietariosRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // Obtener el propietario desde la base de datos
        PropietariosEntity property = propietariosRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Propietario no encontrado!"));

        // Crear la lista de GrantedAuthority
        List<GrantedAuthority> authorities = new ArrayList<>();

        // Añadir el nombre como una autoridad
        authorities.add(new SimpleGrantedAuthority("Nombre" + " " + property.getNombre()));

        // Añadir el telefono como una autoridad
        authorities.add(new SimpleGrantedAuthority("Telefono" + " " + property.getTelefono()));

        // Retornar el objeto User con email, contraseña y autoridades
        return new User(property.getEmail(), property.getPassword(), authorities);
    }
}
