package com.propiedades.Gestor_propiedades.entity;

import jakarta.persistence.*;

import java.util.Set;


@Entity
@Table(name = "storage")
public class StorageEntity {

    //Atributos

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_storage", nullable = false)
    private Long idStorage;

    @Column(name = "name_picture", nullable = false)
    private String namePicture;

    @Column(nullable = false)
    private String url;

    // Constructor

    public StorageEntity(Long idStorage, String namePicture, String url) {
        this.idStorage = idStorage;
        this.namePicture = namePicture;
        this.url = url;
    }

    public StorageEntity() {
    }

    // Metodos - Getter & Setter


    public Long getIdStorage() {
        return idStorage;
    }

    public void setIdStorage(Long idStorage) {
        this.idStorage = idStorage;
    }

    public String getNamePicture() {
        return namePicture;
    }

    public void setNamePicture(String namePicture) {
        this.namePicture = namePicture;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
