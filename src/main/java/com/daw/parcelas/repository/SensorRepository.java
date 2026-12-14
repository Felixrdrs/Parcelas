package com.daw.parcelas.repository;

import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    List<Sensor> findAllByTipoEquals(TipoSensor tipoSensor);

    List<Sensor> findAllByNameContainingIgnoreCase(String name);

    List<Sensor> findAllByNameContainingIgnoreCaseAndTipoEquals(String name, TipoSensor tipo);

    List<Sensor> findByParcelaIdOrderByNameAsc(Long parcelaId);

    long countByParcelaId(Long parcelaId);

    Optional<Sensor> findByNameIgnoreCase(String name);

    boolean existsByCodigoAndIdNot(String codigo, Long id);


    @Query("SELECT s FROM Sensor s JOIN FETCH s.parcela")
    List<Sensor> findAllConParcela();
}
