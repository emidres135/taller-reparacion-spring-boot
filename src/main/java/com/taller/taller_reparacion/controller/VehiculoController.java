package com.taller.taller_reparacion.controller;

import com.taller.taller_reparacion.model.EstadoReparacion;
import com.taller.taller_reparacion.model.Vehiculo;
import com.taller.taller_reparacion.repository.AveriaRepository;
import com.taller.taller_reparacion.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoRepository vehiculoRepository;
    private final AveriaRepository averiaRepository;

    public VehiculoController(VehiculoRepository vehiculoRepository, AveriaRepository averiaRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.averiaRepository = averiaRepository;
    }

    @GetMapping
    public List<Vehiculo> listarVehiculos() {
        return vehiculoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> obtenerPorId(@PathVariable Long id) {
        return vehiculoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Vehiculo> crearVehiculo(@RequestBody Vehiculo vehiculo) {
        Vehiculo guardado = vehiculoRepository.save(vehiculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarVehiculo(@PathVariable Long id) {
        if (!vehiculoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        boolean tieneAveriasActivas = averiaRepository.existsByVehiculoIdAndEstadoNot(
                id, EstadoReparacion.TERMINADO
        );
        if (tieneAveriasActivas) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("No se puede eliminar el vehículo porque tiene averías pendientes o en reparación.");
        }

        vehiculoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}