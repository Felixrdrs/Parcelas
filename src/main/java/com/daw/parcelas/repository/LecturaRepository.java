package com.daw.parcelas.repository;

import com.daw.parcelas.model.Lectura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface LecturaRepository extends JpaRepository<Lectura, Long> {

    Page<Lectura> findAllBySensorIdAndFechaHoraBetween(Long sensorId,
                                                       LocalDateTime fechaHoraAfter,
                                                       LocalDateTime fechaHoraBefore,
                                                       Pageable pageable);

    Page<Lectura> findAllBySensorId(Long sensorId, Pageable pageable);

    Optional<Lectura> findFirstBySensorIdOrderByFechaHoraDesc(Long sensorId);

    long countBySensorId(Long sensorId);

}
