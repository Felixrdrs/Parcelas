package com.daw.parcelas.service;

import com.daw.parcelas.excepcion.RecursoNoEncontradoException;
import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.TipoCultivo;
import com.daw.parcelas.repository.ParcelaRepository;
import com.daw.parcelas.repository.ProduccionRepository;
import com.daw.parcelas.repository.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ParcelaServiceImpl implements ParcelaService {

    private final ParcelaRepository parcelaRepository;
    private final SensorRepository sensorRepository;
    private final ProduccionRepository produccionRepository;

    public ParcelaServiceImpl(ParcelaRepository parcelaRepository, SensorRepository sensorRepository, ProduccionRepository produccionRepository) {
        this.parcelaRepository = parcelaRepository;
        this.sensorRepository = sensorRepository;
        this.produccionRepository = produccionRepository;
    }

    @Override
    public List<Parcela> getAllParcels() {
        return parcelaRepository.findAllByOrderByNombreAsc();
    }

    @Override
    public double superficieTotal() {
        return parcelaRepository.findAll().stream()
                .mapToDouble(p -> p.getSuperficie() != null
                        ? p.getSuperficie() : 0.0)
                .sum();
    }

    public List<Parcela> getParcel(String texto, TipoCultivo cultivo) {
        String filtro = texto == null
                ? "" : texto.trim().toLowerCase();

        return parcelaRepository.findAll().stream()
                .filter(p -> {
                    if (filtro.isEmpty()) {
                        return true;
                    }

                    String nombre = p.getNombre() == null
                            ? "" : p.getNombre().toLowerCase();

                    String ubicacion = p.getUbicacion() == null
                            ? "" : p.getUbicacion().toLowerCase();

                    return nombre.contains(filtro)
                            || ubicacion.contains(filtro);
                })
                .filter(p -> cultivo == null
                        || cultivo.equals(p.getTipoCultivo()))
                .toList();
    }

    @Override
    public Parcela getParcelById(Long id) {
        return parcelaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Parcela con id " + id + " no encontrada"));
    }

    @Override
    public List<Parcela> buscar(String texto, TipoCultivo cultivo) {
        String filtro = texto == null
                ? "" : texto.trim().toLowerCase();

        return parcelaRepository.findAll().stream()
                .filter(p -> {
                    if (filtro.isEmpty()) {
                        return true;
                    }

                    String nombre = p.getNombre() == null
                            ? "" : p.getNombre().toLowerCase();

                    String ubicacion = p.getUbicacion() == null
                            ? "" : p.getUbicacion().toLowerCase();

                    return nombre.contains(filtro)
                            || ubicacion.contains(filtro);
                })
                .filter(p -> cultivo == null
                        || cultivo.equals(p.getTipoCultivo()))
                .toList();
    }

    @Override
    @Transactional
    public Parcela guardar(Parcela parcela) {
        return parcelaRepository.save(parcela);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Parcela parcela = getParcelById(id);
        long sensores = sensorRepository.countByParcelaId(id);
        long producciones = produccionRepository.countByParcelaId(id);
        if (sensores > 0 || producciones > 0) {
            throw new IllegalStateException(("No se puede eliminar «%s»: tiene %d sensor(es) y %d producción(es) asociados")
                    .formatted(parcela.getNombre(), sensores, producciones));
        }
        parcelaRepository.delete(parcela);
    }
}
