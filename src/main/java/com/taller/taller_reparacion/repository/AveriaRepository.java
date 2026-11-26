package com.taller.taller_reparacion.repository;

import com.taller.taller_reparacion.model.Averia;
import com.taller.taller_reparacion.model.EstadoReparacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AveriaRepository extends JpaRepository<Averia, Long> {

    List<Averia> findByVehiculoId(Long vehiculoId);

    boolean existsByVehiculoIdAndEstadoNot(Long vehiculoId, EstadoReparacion estado);
}