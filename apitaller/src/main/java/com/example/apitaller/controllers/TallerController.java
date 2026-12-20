
package com.example.apitaller.controllers;

import com.example.apitaller.entities.Averia;
import com.example.apitaller.entities.EstadoReparacion;
import com.example.apitaller.entities.Taller;
import com.example.apitaller.entities.Vehiculo;
import com.example.apitaller.repositories.TallerRepository;
import com.example.apitaller.repositories.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class TallerController {

    private final TallerRepository tallerRepository;
    private final VehiculoRepository vehiculoRepository;

    public TallerController(TallerRepository tallerRepository, VehiculoRepository vehiculoRepository) {
        this.tallerRepository = tallerRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    // ==========================================
    // OPERACIONES CON TALLERES
    // ==========================================

    @GetMapping("/talleres")
    public ResponseEntity<List<Taller>> listarTalleres() {
        return ResponseEntity.ok(tallerRepository.findAll());
    }

    @GetMapping("/talleres/{id}")
    public ResponseEntity<Taller> obtenerTallerPorId(@PathVariable Long id) {
        return tallerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/talleres")
    public ResponseEntity<Taller> crearTaller(@RequestBody Taller taller) {
        taller.setId(null);
        Taller nuevoTaller = tallerRepository.save(taller);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoTaller);
    }

    @PutMapping("/talleres/{id}")
    public ResponseEntity<Taller> actualizarTaller(
            @PathVariable Long id,
            @RequestBody Taller tallerDetalles) {

        Optional<Taller> tallerOpt = tallerRepository.findById(id);
        if (tallerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Taller tallerExistente = tallerOpt.get();
        tallerExistente.setNombre(tallerDetalles.getNombre());
        tallerExistente.setLocalidad(tallerDetalles.getLocalidad());

        return ResponseEntity.ok(tallerRepository.save(tallerExistente));
    }

    @DeleteMapping("/talleres/{id}")
    public ResponseEntity<Void> eliminarTaller(@PathVariable Long id) {
        Optional<Taller> tallerOpt = tallerRepository.findById(id);
        if (tallerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        tallerRepository.delete(tallerOpt.get());
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // OPERACIONES CON VEHÍCULOS (/api/vehiculos)
    // ==========================================

    @GetMapping("/vehiculos")
    public ResponseEntity<List<Vehiculo>> listarVehiculos() {
        return ResponseEntity.ok(vehiculoRepository.findAll());
    }

    @GetMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> obtenerVehiculoPorId(@PathVariable Long id) {
        return vehiculoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/vehiculos")
    public ResponseEntity<Vehiculo> crearVehiculo(@RequestBody Vehiculo vehiculo) {
        vehiculo.setId(null);
        if (vehiculo.getAverias() != null) {
            for (Averia averia : vehiculo.getAverias()) {
                averia.setVehiculo(vehiculo);
            }
        }
        Vehiculo nuevoVehiculo = vehiculoRepository.save(vehiculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoVehiculo);
    }

    @PutMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> actualizarVehiculo(
            @PathVariable Long id,
            @RequestBody Vehiculo vehiculoDetalles) {

        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(id);
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Vehiculo vehiculoExistente = vehiculoOpt.get();
        vehiculoExistente.setMatricula(vehiculoDetalles.getMatricula());
        vehiculoExistente.setModelo(vehiculoDetalles.getModelo());
        vehiculoExistente.setFechaMatriculacion(vehiculoDetalles.getFechaMatriculacion());

        return ResponseEntity.ok(vehiculoRepository.save(vehiculoExistente));
    }

    @DeleteMapping("/vehiculos/{id}")
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(id);
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Vehiculo vehiculo = vehiculoOpt.get();
        boolean tieneAveriasActivas = vehiculo.getAverias().stream()
                .anyMatch(a -> a.getEstado() == EstadoReparacion.PENDIENTE
                        || a.getEstado() == EstadoReparacion.EN_REPARACION);

        if (tieneAveriasActivas) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        if (vehiculo.getTaller() != null) {
            vehiculo.getTaller().removeVehiculo(vehiculo);
        }

        vehiculoRepository.delete(vehiculo);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/vehiculos/{id}/averias")
    public ResponseEntity<List<Averia>> listarAveriasPorVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(id);
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(vehiculoOpt.get().getAverias());
    }

    // ==========================================
    // RELACIONES ENTRE TALLERES Y VEHÍCULOS
    // ==========================================

    @PostMapping("/talleres/{idTaller}/vehiculos/{idVehiculo}")
    public ResponseEntity<Vehiculo> asignarVehiculoATaller(
            @PathVariable Long idTaller,
            @PathVariable Long idVehiculo) {

        Optional<Taller> tallerOpt = tallerRepository.findById(idTaller);
        if (tallerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(idVehiculo);
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Taller taller = tallerOpt.get();
        Vehiculo vehiculo = vehiculoOpt.get();
        taller.addVehiculo(vehiculo);

        return ResponseEntity.ok(vehiculoRepository.save(vehiculo));
    }

    @DeleteMapping("/talleres/{idTaller}/vehiculos/{idVehiculo}")
    public ResponseEntity<Void> quitarVehiculoDeTaller(
            @PathVariable Long idTaller,
            @PathVariable Long idVehiculo) {

        Optional<Taller> tallerOpt = tallerRepository.findById(idTaller);
        if (tallerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(idVehiculo);
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Taller taller = tallerOpt.get();
        Vehiculo vehiculo = vehiculoOpt.get();

        if (vehiculo.getTaller() != null && vehiculo.getTaller().getId().equals(idTaller)) {
            taller.removeVehiculo(vehiculo);
            vehiculoRepository.save(vehiculo);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}