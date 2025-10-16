package com.propiedades.Gestor_propiedades.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.propiedades.Gestor_propiedades.entity.PropiedadesEntity;
import com.propiedades.Gestor_propiedades.entity.dto.PropiedadesDto;
import com.propiedades.Gestor_propiedades.infraestructur.exceptions.ConflictException;
import com.propiedades.Gestor_propiedades.infraestructur.exceptions.NotFoundException;
import com.propiedades.Gestor_propiedades.service.PropiedadesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/propiedades")
@Tag(name = "Gestion de Propiedades", description = "Operaciones Crud para la administracion de las propiedades")
public class PropiedadesController {
    //Atributo
    private PropiedadesService propiedadesService;

    private ObjectMapper objectMapper;

    //Constructor
    @Autowired
    public PropiedadesController(ObjectMapper objectMapper, PropiedadesService eventsService) {
        this.propiedadesService = eventsService;
        this.objectMapper = objectMapper;
    }

    //Metodos
    //GET ALL
    @Operation(summary = "Obtener todos las propiedades", description = "Recupera una lista de todos las propiedades" +
            " desde la base de datos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de propiedades obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = PropiedadesEntity.class)))),
            @ApiResponse(responseCode = "204", description = "No hay propiedades disponibles")
    })

    @GetMapping("/todas")
    public List<PropiedadesEntity> llamarTodasPropiedades() {
        return propiedadesService.llamarTodasPropiedades();
    }

    //Get for location
    @Operation(summary = "Buscar un propiedad cercana a la localizacion", description =
            "Busca un propiedad cercano a la localizacion actual de la propiedad")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Propiedades cercanas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PropiedadesEntity.class))),
            @ApiResponse(responseCode = "404", description = "Propiedades cercanas no encontradas"),
            @ApiResponse(responseCode = "500", description = "Error interno al procesar la solicitud")
    })

    @GetMapping("/cercanas")
    public List<PropiedadesEntity> llamarPropiedadCercanaPor(@RequestParam double lat, @RequestParam double lon, @RequestParam(defaultValue = "5000") double radius) {
        return propiedadesService.llamarPropiedadCercanaPor(lat, lon, radius);
    }

    //GET UNIQUE GET BY ID
    @Operation(summary = "Buscar un evento por id", description = "Busca un propiedad por id en la base de datos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Propiedad encontrado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PropiedadesEntity.class))),
            @ApiResponse(responseCode = "404", description = "Propiedad no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno al procesar la solicitud")
    })

    @GetMapping("/{idPropiedad}")
    public ResponseEntity<?> llamarPropiedadPorId(@PathVariable Long idPropiedad){
        try {
            Optional<PropiedadesEntity> propiedad = propiedadesService.llamarPropiedadPorId(idPropiedad);
            if (propiedad.isPresent()) {
                return ResponseEntity.status(HttpStatus.OK).body(propiedad.get());
            }else {
                return ResponseEntity.status(404).body("Propiedad no encontrado");
            }
        }catch (Exception e){
            return ResponseEntity.status(500).body("Error interno al procesar la solicitud");
        }
    }

    //POST
    @Operation(summary = "Guardar una propiedad", description =
            "Crea y guarda una nueva propiedad en la base de datos con las imagenes asociadas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Se creó exitosamente la propiedad",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PropiedadesEntity.class))),
            @ApiResponse(responseCode = "409", description = "Datos de la propiedad invalidos")
    })

    @PostMapping(value = "/guardar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> guardarPropiedad(
            @Parameter(
                    description = "Datos de la propiedad en JSON (como String)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PropiedadesDto.class))
            )
            @RequestPart("propiedad") String propiedadDtoJson,

            @Parameter(
                    description = "Archivo de imagen para la propiedad (Opcional)",
                    required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
            @RequestPart(value = "file", required = false) List<MultipartFile> files){
        try {
            PropiedadesDto propiedad = objectMapper.readValue(propiedadDtoJson, PropiedadesDto.class);
            propiedadesService.guardarPropiedad(propiedad, files);
            return ResponseEntity.status(HttpStatus.CREATED).body("Se creó exitosamente la propiedad");
        }catch (ConflictException e){
            return ResponseEntity.status(409).body(e.getMessage());
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    //PUT
    @Operation(summary = "Actualizar una propiedad", description =
            "Actualiza y guarda una propiedad en la base de datos con imágenes nuevas si se proporcionan")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Se actualizó correctamente la propiedad",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PropiedadesEntity.class))),
            @ApiResponse(responseCode = "404", description = "Propiedad no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno al actualizar la propiedad")
    })

    @PutMapping(value = "/actualizar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> actualizarPropiedad(
            @Parameter(
                    description = "Datos actualizados de la propiedad en JSON (como String)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PropiedadesDto.class))
            )
            @RequestPart("propiedad") String propiedadDtoJson,

            @Parameter(
                    description = "Listado de nuevas imágenes (opcional)",
                    required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
            @RequestPart(value = "file", required = false) List<MultipartFile> files) {
        try {
            PropiedadesDto propiedad = objectMapper.readValue(propiedadDtoJson, PropiedadesDto.class);
            PropiedadesEntity propiedadActualizada = propiedadesService.actualizarPropiedad(propiedad, files);

            return ResponseEntity.ok(propiedadActualizada);
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error al procesar los datos de la propiedad");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno al actualizar la propiedad");
        }
    }

    //DELETE
    @Operation(summary = "Eliminar una propiedad", description = "Elimina una propiedad en la base de datos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Propiedad eliminada Correctamente.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PropiedadesEntity.class))),
            @ApiResponse(responseCode = "404", description = "Propiedad no encontrado"),
    })

    @DeleteMapping("/eliminar/{idPropiedad}")
    public ResponseEntity<String> deleteEvent(@PathVariable Long idPropiedad){
        try {
            propiedadesService.eliminarPropiedadPorId(idPropiedad);

            return ResponseEntity.ok("Propiedad eliminada Correctamente.");
        }catch (RuntimeException e){
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
}
