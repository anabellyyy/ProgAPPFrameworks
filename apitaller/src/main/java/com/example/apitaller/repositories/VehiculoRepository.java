package com.example.apitaller.repositories;

import com.example.apitaller.entities.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    static List<Vehiculo> findAllVehiculos() {
        return null;
    }
}
