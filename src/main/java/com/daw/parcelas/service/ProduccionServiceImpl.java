package com.daw.parcelas.service;

import com.daw.parcelas.excepcion.RecursoNoEncontradoException;
import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.repository.ProduccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProduccionServiceImpl implements ProduccionService {

    private final ProduccionRepository produccionRepository;

    public ProduccionServiceImpl(ProduccionRepository produccionRepository) {
        this.produccionRepository = produccionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Produccion> getAllProducciones() {
        return produccionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Produccion getProduccionById(Long id) {
        return produccionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producción con id " + id + " no encontrada"));
    }

    @Override
    public void saveProduccion(Produccion produccion) {
        produccionRepository.save(produccion);
    }

    @Override
    public void deleteProduccionById(Long id) {
        produccionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Produccion> buscarTodas(Producto producto, Calidad calidad) {
        List<Produccion> todas = produccionRepository.findAll();
        return todas.stream()
                .filter(p -> producto == null || p.getProducto() == producto)
                .filter(p -> calidad == null || p.getCalidad() == calidad)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Produccion> buscarPorId(Long id) {
        return produccionRepository.findById(id);
    }

    @Override
    public Produccion guardar(Produccion produccion) {
        return produccionRepository.save(produccion);
    }

    @Override
    public void eliminar(Long id) {
        produccionRepository.deleteById(id);
    }
}