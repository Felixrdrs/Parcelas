package com.daw.parcelas.service;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Producto;

import java.util.List;
import java.util.Optional;

public interface ProduccionService {

    List<Produccion> getAllProducciones();

    Produccion getProduccionById(Long id);

    void saveProduccion(Produccion produccion);

    void deleteProduccionById(Long id);

    List<Produccion> buscarTodas(Producto producto, Calidad calidad);

    Optional<Produccion> buscarPorId(Long id);

    Produccion guardar(Produccion produccion);

    void eliminar(Long id);

    List<Produccion> buscarPorParcela(Long parcelaId);
}