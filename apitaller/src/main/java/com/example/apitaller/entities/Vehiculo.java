package com.example.apitaller.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehiculo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"averias", "taller"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @Column(nullable = false, length = 100)
    private String modelo;

    @Column(nullable = false)
    private LocalDate fechaMatriculacion;

    @OneToMany(
            mappedBy = "vehiculo",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    @JsonManagedReference
    private List<Averia> averias = new ArrayList<>();

    // Mantener si tu TallerController actual sigue usando vehiculo.getTaller()
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taller_id")
    private Taller taller;

    public void addAveria(Averia averia) {
        averias.add(averia);
        averia.setVehiculo(this);
    }

    public void removeAveria(Averia averia) {
        averias.remove(averia);
        averia.setVehiculo(null);
    }
}