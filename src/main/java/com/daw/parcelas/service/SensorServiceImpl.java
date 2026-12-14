package com.daw.parcelas.service;

import com.daw.parcelas.excepcion.RecursoNoEncontradoException;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.repository.LecturaRepository;
import com.daw.parcelas.repository.SensorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SensorServiceImpl implements SensorService {

    private static final Logger logger = LoggerFactory.getLogger(SensorServiceImpl.class);

    private final SensorRepository sensorRepository;
    private final LecturaRepository lecturaRepository;

    public SensorServiceImpl(SensorRepository sensorRepository, LecturaRepository lecturaRepository) {
        this.sensorRepository = sensorRepository;
        this.lecturaRepository = lecturaRepository;
    }

    @Override
    public List<Sensor> getAllSensors() {
        return sensorRepository.findAllConParcela();
    }

    @Override
    public List<Sensor> buscar(String q, TipoSensor tipo) {
        String filtro = (q == null) ? "" : q.trim().toLowerCase();

        return sensorRepository.findAllConParcela().stream()
                .filter(s -> filtro.isEmpty()
                        || (s.getName() != null && s.getName().toLowerCase().contains(filtro))
                        || (s.getModel() != null && s.getModel().toLowerCase().contains(filtro)))
                .filter(s -> tipo == null || s.getTipo() == tipo)
                .toList();
    }

    @Override
    public Sensor getSensorById(Long id) {
        return sensorRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Sensor con id " + id + " no encontrado"));
    }

    @Override
    public List<Sensor> getAllSensorsTemperatura() {
        logger.debug("Obteniendo todos los sensores de temperatura");
        return sensorRepository.findAllByTipoEquals(TipoSensor.TEMPERATURA);
    }

    @Override
    @Transactional
    public Sensor guardar(Sensor sensor) {
        return sensorRepository.save(sensor);
    }

    @Override
    @Transactional
    public int eliminar(Long id) {
        Sensor sensor = getSensorById(id);
        int borradas = lecturaRepository.borrarPorSensor(id);
        sensorRepository.delete(sensor);
        return borradas;
    }

    @Override
    public List<Sensor> buscarPorParcela(Long parcelaId) {
        return sensorRepository.findByParcelaIdOrderByNameAsc(parcelaId);
    }

    @Override
    public boolean codigoEnUso(String codigo, Long id) {
        if (codigo == null || codigo.isBlank()) {
            return false;
        }
        Long idExcluir = (id != null) ? id : -1L;
        return sensorRepository.existsByCodigoAndIdNot(codigo.trim(), idExcluir);
    }
}
