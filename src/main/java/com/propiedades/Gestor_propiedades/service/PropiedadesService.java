package com.propiedades.Gestor_propiedades.service;

import com.propiedades.Gestor_propiedades.entity.PropiedadesEntity;
import com.propiedades.Gestor_propiedades.entity.PropietariosEntity;
import com.propiedades.Gestor_propiedades.entity.StorageEntity;
import com.propiedades.Gestor_propiedades.entity.dto.PropiedadesDto;
import com.propiedades.Gestor_propiedades.infraestructur.exceptions.ConflictException;
import com.propiedades.Gestor_propiedades.infraestructur.exceptions.NotFoundException;
import com.propiedades.Gestor_propiedades.repository.PropiedadesRepository;
import com.propiedades.Gestor_propiedades.repository.PropietariosRepository;
import jakarta.transaction.Transactional;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class PropiedadesService {

    //Atributos

    private PropietariosRepository propietariosRepository;

    private PropiedadesRepository propiedadesRepository;
    //Location
    private final GeometryFactory geometryFactory;

    private StorageService storageService;

    // Constructor

    @Autowired
    public PropiedadesService(StorageService storageService, GeometryFactory geometryFactory, PropietariosRepository propietariosRepository, PropiedadesRepository propiedadesRepository) {
        this.geometryFactory = geometryFactory;
        this.propiedadesRepository = propiedadesRepository;
        this.propietariosRepository = propietariosRepository;
        this.storageService = storageService;
    }

    // Metodos

    // CRUD
    // CREATE

    public String guardarPropiedad(PropiedadesDto propiedadDto, List<MultipartFile> files) throws ConflictException {
        try {
            // Crear nueva propiedad
            PropiedadesEntity nuevaPropiedad = new PropiedadesEntity();

            // Validar y setear ubicación geográfica
            if (propiedadDto.getLatitude() != null && propiedadDto.getLongitude() != null) {
                GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
                Point location = geometryFactory.createPoint(new Coordinate(
                        propiedadDto.getLongitude(), propiedadDto.getLatitude()));
                nuevaPropiedad.setUbicacion(location);
            } else {
                throw new RuntimeException("Latitud y longitud son obligatorios para crear la ubicación de la propiedad.");
            }

            // Setear atributos de la propiedad
            nuevaPropiedad.setCodigo(propiedadDto.getCodigo());
            nuevaPropiedad.setCiudad(propiedadDto.getCiudad());
            nuevaPropiedad.setHabitaciones(propiedadDto.getHabitaciones());
            nuevaPropiedad.setBanios(propiedadDto.getBaños()); // asumiendo que se llama así en la entidad

            // Obtener propietario y asociarlo
            Long idPropietario = propiedadDto.getIdPropietario();
            PropietariosEntity propietario = propietariosRepository.findById(idPropietario)
                    .orElseThrow(() -> new NotFoundException("Propietario no encontrado con id " + idPropietario));
            nuevaPropiedad.setPropietario(propietario);

            // Guardar primero la propiedad (sin imágenes)
            propiedadesRepository.save(nuevaPropiedad);

            // Subir archivos y asociarlos si existen
            List<StorageEntity> imagenes = new ArrayList<>();
            if (files != null && !files.isEmpty()) {
                for (MultipartFile file : files) {
                    StorageEntity imagen = storageService.uploadImage(file); // llamado correcto al método que encapsula lógica
                    imagenes.add(imagen);
                }
            }

            // Asignar imágenes a la propiedad y guardar de nuevo
            nuevaPropiedad.setImagenes(imagenes);
            propiedadesRepository.save(nuevaPropiedad); // persistir la relación con imágenes

            return "Propiedad creada correctamente con " + imagenes.size() + " imagen(es)";
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al crear la propiedad: " + e.getMessage(), e);
        }
    }


    // READ

    // Get All
    public List<PropiedadesEntity> llamarTodasPropiedades() {
        List<PropiedadesEntity> propiedades = propiedadesRepository.findAll();
        propiedades.forEach(this::preFirmarImagenes);
        return propiedades;
    }

    // Get by ID
    public Optional<PropiedadesEntity> llamarPropiedadPorId(Long idPropiedad) {
        Optional<PropiedadesEntity> propiedad = propiedadesRepository.findById(idPropiedad);
        propiedad.ifPresent(this::preFirmarImagenes);
        return propiedad;
    }

    // Get by location
    public List<PropiedadesEntity> llamarPropiedadCercanaPor(double lat, double lon, double radius) {
        List<PropiedadesEntity> propiedades = propiedadesRepository.encontrarPropiedadCercanaPor(lat, lon, radius);
        propiedades.forEach(this::preFirmarImagenes);
        return propiedades;
    }

    // UPDATE

    @Transactional
    public PropiedadesEntity actualizarPropiedad(PropiedadesDto editarPropiedadDto, List<MultipartFile> files) throws NotFoundException {
        try {
            PropiedadesEntity propiedad = propiedadesRepository.findById(editarPropiedadDto.getIdPropiedad())
                    .orElseThrow(() -> new NotFoundException("Propiedad no encontrada con id " + editarPropiedadDto.getIdPropiedad()));

            // Actualizar datos básicos
            propiedad.setCodigo(editarPropiedadDto.getCodigo());
            propiedad.setCiudad(editarPropiedadDto.getCiudad());
            propiedad.setHabitaciones(editarPropiedadDto.getHabitaciones());
            propiedad.setBanios(editarPropiedadDto.getBaños());

            // Actualizar propietario si aplica
            if (editarPropiedadDto.getIdPropietario() != null) {
                PropietariosEntity propietario = propietariosRepository.findById(editarPropiedadDto.getIdPropietario())
                        .orElseThrow(() -> new NotFoundException("Propietario no encontrado con id " + editarPropiedadDto.getIdPropietario()));
                propiedad.setPropietario(propietario);
            }

            // Actualizar ubicación geográfica si aplica
            if (editarPropiedadDto.getLatitude() != null && editarPropiedadDto.getLongitude() != null) {
                Point newLocation = geometryFactory.createPoint(
                        new Coordinate(editarPropiedadDto.getLongitude(), editarPropiedadDto.getLatitude()));
                newLocation.setSRID(4326);
                propiedad.setUbicacion(newLocation);
            }

            // Si llegan archivos nuevos
            if (files != null && !files.isEmpty()) {
                List<StorageEntity> nuevasImagenes = new ArrayList<>();

                // Si hay imágenes actuales, actualízalas
                List<StorageEntity> imagenesActuales = propiedad.getImagenes();

                int cantidadActuales = imagenesActuales != null ? imagenesActuales.size() : 0;
                int cantidadNuevas = files.size();

                // Reutiliza y actualiza las existentes si hay suficientes
                for (int i = 0; i < Math.min(cantidadActuales, cantidadNuevas); i++) {
                    MultipartFile file = files.get(i);
                    StorageEntity actualizada = storageService.updateImage(imagenesActuales.get(i).getIdStorage(), file);
                    nuevasImagenes.add(actualizada);
                }

                // Si hay más nuevas que existentes, súbelas
                for (int i = cantidadActuales; i < cantidadNuevas; i++) {
                    StorageEntity nueva = storageService.uploadImage(files.get(i));
                    nuevasImagenes.add(nueva);
                }

                // Si hay más actuales que nuevas, elimina las sobrantes
                for (int i = cantidadNuevas; i < cantidadActuales; i++) {
                    try {
                        storageService.deleteImage(imagenesActuales.get(i).getIdStorage());
                    } catch (Exception e) {
                        System.err.println("No se pudo eliminar imagen antigua ID " + imagenesActuales.get(i).getIdStorage() + ": " + e.getMessage());
                    }
                }

                propiedad.setImagenes(nuevasImagenes);
            }

            return propiedadesRepository.save(propiedad);

        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar la propiedad: " + e.getMessage(), e);
        }
    }




    // DELETE

    @Transactional
    public void eliminarPropiedadPorId(Long idPropiedad) {
        PropiedadesEntity propiedad = propiedadesRepository.findById(idPropiedad)
                .orElseThrow(() -> new NotFoundException("Propiedad no encontrada con id " + idPropiedad));

        // Eliminar imágenes asociadas en R2 y base de datos
        if (propiedad.getImagenes() != null && !propiedad.getImagenes().isEmpty()) {
            for (StorageEntity imagen : propiedad.getImagenes()) {
                try {
                    storageService.deleteImage(imagen.getIdStorage()); // Elimina del R2
                } catch (Exception e) {
                    System.err.println("No se pudo eliminar imagen ID " + imagen.getIdStorage() + ": " + e.getMessage());
                }
            }
        }

        propiedadesRepository.delete(propiedad);
    }


    // MÉTODO PRIVADO para prefirmar imágenes
    private void preFirmarImagenes(PropiedadesEntity propiedad) {
        List<StorageEntity> imagenesFirmadas = new ArrayList<>();

        if (propiedad.getImagenes() != null) {
            for (StorageEntity imagen : propiedad.getImagenes()) {
                try {
                    String urlFirmada = storageService.getPresignedUrl(imagen.getIdStorage());
                    StorageEntity imagenFirmada = new StorageEntity();
                    imagenFirmada.setIdStorage(imagen.getIdStorage());
                    imagenFirmada.setNamePicture(imagen.getNamePicture());
                    imagenFirmada.setUrl(urlFirmada);
                    imagenesFirmadas.add(imagenFirmada);
                } catch (Exception e) {
                    System.err.println("Error firmando URL para imagen ID " + imagen.getIdStorage() + ": " + e.getMessage());
                }
            }
            propiedad.setImagenes(imagenesFirmadas);
        }
    }
}
