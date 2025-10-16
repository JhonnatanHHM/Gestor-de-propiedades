package com.propiedades.Gestor_propiedades.repository;

import com.propiedades.Gestor_propiedades.entity.StorageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorageRepository extends JpaRepository<StorageEntity, Long> {
}
