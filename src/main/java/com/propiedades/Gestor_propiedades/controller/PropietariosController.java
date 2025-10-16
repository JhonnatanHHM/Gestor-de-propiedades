package com.propiedades.Gestor_propiedades.controller;

import com.propiedades.Gestor_propiedades.entity.PropietariosEntity;
import com.propiedades.Gestor_propiedades.service.PropietariosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/propietarios")
public class PropietariosController {

    // Atributos

    private PropietariosService propietariosService;

    // Constructor

    @Autowired
    public PropietariosController(PropietariosService propietariosService) {
        this.propietariosService = propietariosService;
    }

    // Metodos

    @PostMapping("/guardar")
    public ResponseEntity<?> crearPropietario (@RequestBody PropietariosEntity propietario) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of("mensaje", propietariosService.crearPropietario(propietario)));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @GetMapping("/{idPropietario}")
    public ResponseEntity<?> llamarPropietarioPorId (@PathVariable Long idPropietario) {
        try {
            return ResponseEntity.ok(propietariosService.llamarPropietarioPorId(idPropietario));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Propietario no encontrado"));
        }
    }

    @GetMapping("/todos")
    public ResponseEntity<?> llamarPropietarios () {
        try {
            return ResponseEntity.ok(propietariosService.llamarTodosPropietarios());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @PutMapping("/actualizar")
    public ResponseEntity<?> actualizarPropietario (@RequestBody PropietariosEntity propietario) {

        try {
            return ResponseEntity.status(HttpStatus.OK).body(
                    Map.of("mensaje", propietariosService.actualizarPropietario(propietario)));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @DeleteMapping("/eliminar/{idPropietario}")
    public ResponseEntity<?> eliminarPropietarioPorId (@PathVariable Long idPropietario) {
        try {
            propietariosService.eliminarPropietarioPorId(idPropietario);
            return ResponseEntity.status(HttpStatus.OK).body(Map.of(
                    "Mensaje", "Propietario elminado correctamente"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Propietario no encontrado"));
        }
    }

    private ResponseEntity<?> handleException(Exception e) {
        if ("Propietario no encontrado".equals(e.getMessage())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
    }

}
