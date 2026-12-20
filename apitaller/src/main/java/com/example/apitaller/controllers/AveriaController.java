package com.example.apitaller.controllers;

import com.example.apitaller.entities.Averia;
import com.example.apitaller.entities.Vehiculo;
import com.example.apitaller.repositories.AveriaRepository;
import com.example.apitaller.repositories.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/averias")
public class AveriaController {

    private final AveriaRepository averiaRepository;
    private final VehiculoRepository vehiculoRepository;

    public AveriaController(AveriaRepository averiaRepository, VehiculoRepository vehiculoRepository) {
        this.averiaRepository = averiaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    // Listar todas las averías (200)
    @GetMapping
    public ResponseEntity<List<Averia>> listarAverias() {
        return ResponseEntity.ok(averiaRepository.findAll());
    }

    // Obtener una avería por su ID (200, 404)
    @GetMapping("/{id}")
    public ResponseEntity<Averia> obtenerAveriaPorId(@PathVariable Long id) {
        return averiaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear una avería para un vehículo (201, 400, 404)
    @PostMapping
    public ResponseEntity<Averia> crearAveria(@RequestBody(required = false) Averia averia) {
        if (averia == null
                || averia.getVehiculo() == null
                || averia.getVehiculo().getId() == null
                || averia.getDescripcion() == null
                || averia.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(averia.getVehiculo().getId());
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Vehiculo vehiculo = vehiculoOpt.get();
        averia.setId(null);
        averia.setDescripcion(averia.getDescripcion().trim());
        vehiculo.addAveria(averia);

        Averia averiaGuardada = averiaRepository.save(averia);
        return ResponseEntity.status(HttpStatus.CREATED).body(averiaGuardada);
    }

    // Modificar una avería: solo descripcion y estado (200, 400, 404)
    @PutMapping("/{id}")
    public ResponseEntity<Averia> actualizarAveria(
            @PathVariable Long id,
            @RequestBody(required = false) Averia averiaDetalles) {

        if (averiaDetalles == null
                || averiaDetalles.getDescripcion() == null
                || averiaDetalles.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Averia> averiaOpt = averiaRepository.findById(id);
        if (averiaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Averia averiaExistente = averiaOpt.get();
        averiaExistente.setDescripcion(averiaDetalles.getDescripcion().trim());
        if (averiaDetalles.getEstado() != null) {
            averiaExistente.setEstado(averiaDetalles.getEstado());
        }

        return ResponseEntity.ok(averiaRepository.save(averiaExistente));
    }

    // Borrar una avería (204, 404)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarAveria(@PathVariable Long id) {
        Optional<Averia> averiaOpt = averiaRepository.findById(id);
        if (averiaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Averia averia = averiaOpt.get();
        Vehiculo vehiculo = averia.getVehiculo();
        if (vehiculo != null) {
            vehiculo.removeAveria(averia);
        }

        averiaRepository.delete(averia);
        return ResponseEntity.noContent().build();
    }
}