package com.propiedades.Gestor_propiedades.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "propietarios")
public class PropietariosEntity {

    // Atributos

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_propietario", nullable = false)
    private Long idPropietario;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length =250 )
    private  String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 15)
    private String telefono;

    // Constructor

    public PropietariosEntity(Long idPropietario, String nombre, String email, String password, String telefono) {
        this.idPropietario = idPropietario;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.telefono = telefono;
    }

    public PropietariosEntity() {
    }

    // Metodos - Getter & Setter


    public Long getIdPropietario() {
        return idPropietario;
    }

    public void setIdPropietario(Long idPropietario) {
        this.idPropietario = idPropietario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
