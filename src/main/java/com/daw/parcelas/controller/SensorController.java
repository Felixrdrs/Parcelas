package com.daw.parcelas.controller;


import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.Sensor;
import com.daw.parcelas.model.TipoSensor;
import com.daw.parcelas.service.ParcelaService;
import com.daw.parcelas.service.SensorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/sensors")
public class SensorController {

    private final SensorService sensorService;
    private final ParcelaService parcelaService;

    public SensorController(SensorService sensorService, ParcelaService parcelaService) {
        this.sensorService = sensorService;
        this.parcelaService = parcelaService;
    }

    @ModelAttribute("tipos")
    public TipoSensor[] tipos() {
        return TipoSensor.values();
    }

    @ModelAttribute("parcelas")
    public List<Parcela> parcelas() {
        return parcelaService.getAllParcels();
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TipoSensor tipo,
            @RequestParam(required = false) Long parcela,
            Model model) {

        List<Sensor> sensores = sensorService.buscar(q, tipo);
        if (parcela != null) {
            sensores = sensores.stream()
                    .filter(s -> s.getParcela() != null && parcela.equals(s.getParcela().getId()))
                    .toList();
        }

        model.addAttribute("sensors", sensores);
        model.addAttribute("q", q);
        model.addAttribute("tipoSel", tipo);
        model.addAttribute("parcelaSel", parcela);
        return "sensores/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("sensor", sensorService.getSensorById(id));
        return "sensores/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(
            @RequestParam(required = false) Long parcela,
            Model model) {

        Sensor sensor = new Sensor();
        if (parcela != null) {
            sensor.setParcela(parcelaService.getParcelById(parcela));
        }
        model.addAttribute("sensor", sensor);
        return "sensores/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("sensor", sensorService.getSensorById(id));
        return "sensores/formulario";
    }

    @PostMapping
    public String crear(
            @Valid @ModelAttribute("sensor") Sensor sensor,
            BindingResult errores,
            RedirectAttributes flash) {

        if (sensorService.codigoEnUso(sensor.getCodigo(), null)) {
            errores.rejectValue("codigo", "sensor.codigo.duplicado", "Ya existe un sensor con ese código");
        }

        if (errores.hasErrors()) {
            return "sensores/formulario";
        }

        Sensor guardado = sensorService.guardar(sensor);
        flash.addFlashAttribute("mensaje", "Sensor «" + guardado.getName() + "» creado correctamente");
        return "redirect:/sensors";
    }

    @PostMapping("/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("sensor") Sensor sensor,
            BindingResult errores,
            RedirectAttributes flash) {

        sensor.setId(id);

        if (sensorService.codigoEnUso(sensor.getCodigo(), id)) {
            errores.rejectValue("codigo", "sensor.codigo.duplicado", "Ya existe un sensor con ese código");
        }

        if (errores.hasErrors()) {
            return "sensores/formulario";
        }

        Sensor guardado = sensorService.guardar(sensor);
        flash.addFlashAttribute("mensaje", "Sensor «" + guardado.getName() + "» actualizado correctamente");
        return "redirect:/sensors";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        Sensor sensor = sensorService.getSensorById(id);
        int borradas = sensorService.eliminar(id);
        flash.addFlashAttribute(
                "mensaje",
                "Sensor «" + sensor.getName() + "» eliminado junto con " + borradas + " lectura(s)");
        return "redirect:/sensors";
    }
}