package com.propiedades.Gestor_propiedades.repository;

import com.propiedades.Gestor_propiedades.entity.PropietariosEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PropietariosRepository extends JpaRepository<PropietariosEntity, Long> {

    Optional<PropietariosEntity> findByEmail(String email);
}
