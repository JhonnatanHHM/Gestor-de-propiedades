package com.propiedades.Gestor_propiedades.service;

import com.propiedades.Gestor_propiedades.entity.PropietariosEntity;
import com.propiedades.Gestor_propiedades.repository.PropietariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PropietariosService {

    // Atributos

    private PropietariosRepository propietariosRepository;
    private PasswordEncoder passwordEncoder;

    // Constructor

    @Autowired
    public PropietariosService(PropietariosRepository propietariosRepository, PasswordEncoder passwordEncoder) {
        this.propietariosRepository = propietariosRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Metodos

    // CREATE

    public String crearPropietario (PropietariosEntity propietario) {

        PropietariosEntity nuevoPropietario = new PropietariosEntity();
        nuevoPropietario.setNombre(propietario.getNombre());
        nuevoPropietario.setEmail(propietario.getEmail());
        nuevoPropietario.setPassword(passwordEncoder.encode(propietario.getPassword()));
        nuevoPropietario.setTelefono(propietario.getTelefono());

        propietariosRepository.save(nuevoPropietario);

        return "Se creo satisfactoriamente el propietario: " + propietario.getNombre();
    }

    // READ

    public Optional<PropietariosEntity> llamarPropietarioPorId ( Long idPropietario) {

            return propietariosRepository.findById(idPropietario);
    }


    public List<PropietariosEntity> llamarTodosPropietarios () {

        return propietariosRepository.findAll();
    }

    // UPDATE

    public String actualizarPropietario (PropietariosEntity propietario) {

        PropietariosEntity editarPropietario = new PropietariosEntity();
        editarPropietario.setIdPropietario(propietario.getIdPropietario());
        editarPropietario.setNombre(propietario.getNombre());
        editarPropietario.setEmail(propietario.getEmail());
        editarPropietario.setPassword(passwordEncoder.encode(propietario.getPassword()));
        editarPropietario.setTelefono(propietario.getTelefono());

        propietariosRepository.save(editarPropietario);

        return "Se edito satisfactoriamente el propietario: " + propietario.getNombre();
    }

    // DELETE

    public void eliminarPropietarioPorId ( Long idPropietario) {

        propietariosRepository.deleteById(idPropietario);
    }

}
