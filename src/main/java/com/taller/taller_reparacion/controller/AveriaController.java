package com.taller.taller_reparacion.controller;

import com.taller.taller_reparacion.model.Averia;
import com.taller.taller_reparacion.model.EstadoReparacion;
import com.taller.taller_reparacion.model.Vehiculo;
import com.taller.taller_reparacion.repository.AveriaRepository;
import com.taller.taller_reparacion.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/averias")
public class AveriaController {

    private final AveriaRepository averiaRepository;
    private final VehiculoRepository vehiculoRepository;

    public AveriaController(AveriaRepository averiaRepository, VehiculoRepository vehiculoRepository) {
        this.averiaRepository = averiaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    @GetMapping
    public List<Averia> listarAverias(@RequestParam(required = false) Long vehiculoId) {
        if (vehiculoId != null) {
            return averiaRepository.findByVehiculoId(vehiculoId);
        }
        return averiaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Averia> obtenerPorId(@PathVariable Long id) {
        return averiaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crearAveria(@RequestBody Averia averia) {
        if (averia.getVehiculo() == null || averia.getVehiculo().getId() == null) {
            return ResponseEntity.badRequest().body("Debe indicar un vehículo válido (vehiculo.id).");
        }

        Vehiculo vehiculo = vehiculoRepository.findById(averia.getVehiculo().getId()).orElse(null);
        if (vehiculo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No existe ningún vehículo con ID " + averia.getVehiculo().getId());
        }

        averia.setVehiculo(vehiculo);
        if (averia.getEstado() == null) {
            averia.setEstado(EstadoReparacion.PENDIENTE);
        }

        Averia guardada = averiaRepository.save(averia);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarAveria(@PathVariable Long id, @RequestBody Averia datosActualizados) {
        return averiaRepository.findById(id).map(averiaExistente -> {
            if (datosActualizados.getDescripcion() != null) {
                averiaExistente.setDescripcion(datosActualizados.getDescripcion());
            }
            if (datosActualizados.getEstado() != null) {
                averiaExistente.setEstado(datosActualizados.getEstado());
            }
            if (datosActualizados.getVehiculo() != null && datosActualizados.getVehiculo().getId() != null) {
                Vehiculo nuevoVehiculo = vehiculoRepository.findById(datosActualizados.getVehiculo().getId())
                        .orElse(null);
                if (nuevoVehiculo == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("No existe ningún vehículo con ID " + datosActualizados.getVehiculo().getId());
                }
                averiaExistente.setVehiculo(nuevoVehiculo);
            }

            Averia actualizada = averiaRepository.save(averiaExistente);
            return ResponseEntity.ok(actualizada);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarAveria(@PathVariable Long id) {
        if (!averiaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        averiaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}