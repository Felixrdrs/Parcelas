package com.daw.parcelas.controller;

import com.daw.parcelas.model.Calidad;
import com.daw.parcelas.model.Parcela;
import com.daw.parcelas.model.Produccion;
import com.daw.parcelas.model.Producto;
import com.daw.parcelas.service.ParcelaService;
import com.daw.parcelas.service.ProduccionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/producciones")
public class ProduccionController {

    private final ProduccionService produccionService;
    private final ParcelaService parcelaService;

    public ProduccionController(ProduccionService produccionService, ParcelaService parcelaService) {
        this.produccionService = produccionService;
        this.parcelaService = parcelaService;
    }

    @ModelAttribute("productos")
    public Producto[] productos() {
        return Producto.values();
    }

    @ModelAttribute("calidades")
    public Calidad[] calidades() {
        return Calidad.values();
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Producto producto,
                         @RequestParam(required = false) Calidad calidad,
                         @RequestParam(required = false) Long parcela,
                         Model model) {
        List<Produccion> partidas = produccionService.buscarTodas(producto, calidad);
        if (parcela != null) {
            partidas = partidas.stream()
                    .filter(p -> p.getParcela() != null && parcela.equals(p.getParcela().getId()))
                    .toList();
        }
        double totalKg = partidas.stream()
                .mapToDouble(p -> p.getCantidadKg() != null ? p.getCantidadKg() : 0.0)
                .sum();

        model.addAttribute("partidas", partidas);
        model.addAttribute("totalPartidas", partidas.size());
        model.addAttribute("totalKg", totalKg);
        model.addAttribute("productoSeleccionado", producto);
        model.addAttribute("calidadSeleccionada", calidad);
        model.addAttribute("parcelaSeleccionada", parcela);
        return "producciones/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioAlta(
            @RequestParam(required = false) Long parcela,
            Model model) {
        Produccion produccion = new Produccion();
        produccion.setFechaRecoleccion(LocalDate.now());
        if (parcela != null) {
            produccion.setParcela(parcelaService.getParcelById(parcela));
        }
        model.addAttribute("produccion", produccion);
        model.addAttribute("modoEdicion", false);
        return "producciones/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("produccion") Produccion produccion,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("modoEdicion", produccion.getId() != null);
            return "producciones/formulario";
        }
        produccionService.guardar(produccion);
        redirectAttributes.addFlashAttribute("mensaje", "Partida de producción guardada correctamente.");
        return "redirect:/producciones";
    }

    @GetMapping("/{id}")
    public String verFicha(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return produccionService.buscarPorId(id)
                .map(produccion -> {
                    model.addAttribute("produccion", produccion);
                    return "producciones/detalle";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "La partida solicitada no existe.");
                    return "redirect:/producciones";
                });
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return produccionService.buscarPorId(id)
                .map(produccion -> {
                    model.addAttribute("produccion", produccion);
                    model.addAttribute("modoEdicion", true);
                    return "producciones/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensaje", "La partida solicitada no existe.");
                    return "redirect:/producciones";
                });
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        produccionService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Partida eliminada correctamente.");
        return "redirect:/producciones";
    }

    @ModelAttribute("parcelas")
    public List<Parcela> parcelas() {
        return parcelaService.getAllParcels(); // ajusta al nombre exacto de tu ParcelaService
    }
}
