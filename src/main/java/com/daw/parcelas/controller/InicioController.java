package com.daw.parcelas.controller;

import com.daw.parcelas.repository.LecturaRepository;
import com.daw.parcelas.service.ParcelaService;
import com.daw.parcelas.service.SensorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final ParcelaService parcelaService;
    private final SensorService sensorService;
    private final LecturaRepository lecturaRepository;

    public InicioController(ParcelaService parcelaService, SensorService sensorService,
                            LecturaRepository lecturaRepository) {
        this.parcelaService = parcelaService;
        this.sensorService = sensorService;
        this.lecturaRepository = lecturaRepository;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("superficieTotal", parcelaService.superficieTotal());
        model.addAttribute("totalParcelas", parcelaService.getAllParcels().size());
        model.addAttribute("totalSensores", sensorService.buscar(null, null).size());
        model.addAttribute("totalLecturas", lecturaRepository.count());

        return "inicio";
    }
}