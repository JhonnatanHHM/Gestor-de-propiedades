package com.propiedades.Gestor_propiedades.service;


import com.propiedades.Gestor_propiedades.entity.StorageEntity;
import com.propiedades.Gestor_propiedades.repository.StorageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;

import java.util.UUID;

@Service
public class StorageService {

    private final StorageDetailsService storageDetailsService;
    private final StorageRepository storageRepository;

    @Autowired
    public StorageService(StorageDetailsService storageDetailsService, StorageRepository storageRepository) {
        this.storageDetailsService = storageDetailsService;
        this.storageRepository = storageRepository;
    }


    public StorageEntity uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("Archivo de imagen vacío o nulo");
        }

        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        String key = "imagenes/" + fileName;

        storageDetailsService.uploadImage(file, key);

        StorageEntity imagen = new StorageEntity();
        imagen.setNamePicture(file.getOriginalFilename());
        imagen.setUrl(key);
        return storageRepository.save(imagen);
    }

    public StorageEntity updateImage(Long id, MultipartFile file) throws IOException {
        StorageEntity imagen = storageRepository.findById(id)
                .orElseThrow(() -> new IOException("Imagen no encontrada"));

        storageDetailsService.deleteImage(imagen.getUrl());

        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        String newKey = "imagenes/" + fileName;

        storageDetailsService.uploadImage(file, newKey);

        imagen.setUrl(newKey);
        imagen.setNamePicture(file.getOriginalFilename());
        return storageRepository.save(imagen);
    }

    public void deleteImage(Long id) throws IOException {
        StorageEntity imagen = storageRepository.findById(id)
                .orElseThrow(() -> new IOException("Imagen no encontrada"));
        storageDetailsService.deleteImage(imagen.getUrl());
        storageRepository.delete(imagen);
    }

    public String getPresignedUrl(Long id) throws Exception {
        StorageEntity imagen = storageRepository.findById(id)
                .orElseThrow(() -> new Exception("Imagen no encontrada"));
        return storageDetailsService.generatePresignedUrl(imagen.getUrl(), Duration.ofMinutes(5));
    }
}
