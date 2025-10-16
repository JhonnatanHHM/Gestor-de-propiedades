package com.propiedades.Gestor_propiedades.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.propiedades.Gestor_propiedades.structure.PointDeserializer;
import com.propiedades.Gestor_propiedades.structure.PointSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import org.locationtech.jts.geom.Point;

import java.util.List;
import java.util.Set;


@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "propiedades")
@Schema(description = "Entidad que representa una propiedad registrada en el sistema")
public class PropiedadesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_propiedad", nullable = false)
    @Schema(description = "Identificador único de la propiedad", example = "1")
    private Long idPropiedad;

    @Column(nullable = false)
    @Schema(description = "Código de referencia de la propiedad", example = "PROP-2025-XYZ")
    private String codigo;

    @Column(length = 100, nullable = false)
    @Schema(description = "Ciudad donde se ubica la propiedad", example = "Bogotá")
    private String ciudad;

    @Schema(description = "Cantidad de habitaciones", example = "3")
    private int habitaciones;

    @Schema(description = "Cantidad de baños", example = "2")
    private int banios;

    @ManyToOne
    @JoinColumn(name = "id_propietario", nullable = false)
    @Schema(description = "Propietario asociado a la propiedad (solo se usa el idPropietario)")
    private PropietariosEntity propietario;

    @JsonSerialize(using = PointSerializer.class)
    @JsonDeserialize(using = PointDeserializer.class)
    @Column(nullable = false, columnDefinition = "geometry(Point, 4326)")
    @Schema(description = "Ubicación geográfica de la propiedad (Point con SRID 4326)")
    private Point ubicacion;

    @Transient
    @JsonIgnore
    @Schema(description = "Latitud de la propiedad (usado para entrada/salida JSON)", example = "4.710989")
    private Double latitude;

    @Transient
    @JsonIgnore
    @Schema(description = "Longitud de la propiedad (usado para entrada/salida JSON)", example = "-74.072090")
    private Double longitude;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name ="propiedad_storage",
            joinColumns=@JoinColumn(name="id_propiedad"),
            inverseJoinColumns=@JoinColumn(name="id_storage"))
    private List<StorageEntity> imagenes;

    // Constructor

    public PropiedadesEntity(List<StorageEntity> imagenes, Long idPropiedad, String codigo, String ciudad, int habitaciones, int banios, PropietariosEntity propietario, Point ubicacion, Double latitude, Double longitude) {
        this.idPropiedad = idPropiedad;
        this.codigo = codigo;
        this.ciudad = ciudad;
        this.habitaciones = habitaciones;
        this.banios = banios;
        this.propietario = propietario;
        this.ubicacion = ubicacion;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imagenes = imagenes;
    }

    public PropiedadesEntity() {
    }

    // Getter & Setter


    public Long getIdPropiedad() {
        return idPropiedad;
    }

    public void setIdPropiedad(Long idPropiedad) {
        this.idPropiedad = idPropiedad;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getBanios() {
        return banios;
    }

    public void setBanios(int banios) {
        this.banios = banios;
    }

    public PropietariosEntity getPropietario() {
        return propietario;
    }

    public void setPropietario(PropietariosEntity propietario) {
        this.propietario = propietario;
    }

    public Point getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(Point ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public List<StorageEntity> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<StorageEntity> imagenes) {
        this.imagenes = imagenes;
    }
}
