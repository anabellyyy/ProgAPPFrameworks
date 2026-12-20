package com.example.apitaller.repositories;

import com.example.apitaller.entities.Averia;
import com.example.apitaller.entities.EstadoReparacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AveriaRepository extends JpaRepository<Averia, Long> {

    List<Averia> findByVehiculoId(Long vehiculoId);

    List<Averia> findByEstado(EstadoReparacion estado);

    boolean existsByVehiculoIdAndEstadoIn(Long vehiculoId, List<EstadoReparacion> estados);
}