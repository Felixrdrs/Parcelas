package com.daw.parcelas.controller;

import com.daw.parcelas.model.Lectura;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.repository.LecturaRepository;
import com.daw.parcelas.service.SensorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/lecturas")
public class LecturasController {

    private final LecturaRepository lecturaRepository;
    private final SensorService sensorService;

    public LecturasController(LecturaRepository lecturaRepository, SensorService sensorService) {
        this.lecturaRepository = lecturaRepository;
        this.sensorService = sensorService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) Long sensor,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 20, sort = "fechaHora", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {

        model.addAttribute("sensores", sensorService.getAllSensors());
        model.addAttribute("sensorSel", sensor);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            model.addAttribute("errorFechas", "La fecha 'desde' no puede ser posterior a la fecha 'hasta'.");
            model.addAttribute("pagina", Page.empty(pageable));
            return "lecturas/lista";
        }

        LocalDateTime inicio = (desde == null) ? null : desde.atStartOfDay();
        LocalDateTime fin = (hasta == null) ? null : hasta.plusDays(1).atStartOfDay();

        Page<Lectura> pagina = lecturaRepository.buscar(sensor, inicio, fin, pageable);
        model.addAttribute("pagina", pagina);

        return "lecturas/lista";
    }
}