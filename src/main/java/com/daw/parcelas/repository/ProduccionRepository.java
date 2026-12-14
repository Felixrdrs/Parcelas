package com.daw.parcelas.repository;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {

    long countByParcelaId(Long parcelaId);
    List<Produccion> findTop5ByOrderByFechaRecoleccionDesc();
    List<Produccion> findByParcelaIdOrderByFechaRecoleccionDesc(Long parcelaId);

    @Query("SELECT p FROM Produccion p JOIN FETCH p.parcela")
    List<Produccion> findAllConParcela();

}
