package com.finanzas.controller;

import com.finanzas.model.Categoria;
import com.finanzas.model.Tipo;
import com.finanzas.model.Transaccion;
import com.finanzas.repository.TransaccionRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/transacciones")
public class TransaccionController {

    private final TransaccionRepository repo;

    public TransaccionController(TransaccionRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public String listar(Model model) {
        List<Transaccion> lista = repo.findAllByOrderByFechaDescIdDesc();

        BigDecimal ingresos = lista.stream()
                .filter(t -> t.getTipo() == Tipo.INGRESO)
                .map(Transaccion::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal gastos = lista.stream()
                .filter(t -> t.getTipo() == Tipo.GASTO)
                .map(Transaccion::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("transacciones", lista);
        model.addAttribute("totalIngresos", ingresos);
        model.addAttribute("totalGastos", gastos);
        model.addAttribute("balance", ingresos.subtract(gastos));
        return "transacciones";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        Transaccion t = new Transaccion();
        t.setFecha(LocalDate.now());
        model.addAttribute("transaccion", t);
        cargarListas(model);
        return "formulario";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("transaccion") Transaccion transaccion,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            cargarListas(model);
            return "formulario";
        }
        repo.save(transaccion);
        redirect.addFlashAttribute("mensaje", "Transacci\u00f3n registrada correctamente");
        return "redirect:/transacciones";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<Transaccion> existente = repo.findById(id);
        if (existente.isEmpty()) {
            redirect.addFlashAttribute("mensajeError", "La transacci\u00f3n no existe");
            return "redirect:/transacciones";
        }
        model.addAttribute("transaccion", existente.get());
        cargarListas(model);
        return "formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("transaccion") Transaccion transaccion,
                             BindingResult resultado,
                             Model model,
                             RedirectAttributes redirect) {
        if (!repo.existsById(id)) {
            redirect.addFlashAttribute("mensajeError", "La transacci\u00f3n no existe");
            return "redirect:/transacciones";
        }
        transaccion.setId(id);
        if (resultado.hasErrors()) {
            cargarListas(model);
            return "formulario";
        }
        repo.save(transaccion);
        redirect.addFlashAttribute("mensaje", "Transacci\u00f3n actualizada correctamente");
        return "redirect:/transacciones";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            redirect.addFlashAttribute("mensaje", "Transacci\u00f3n eliminada correctamente");
        } else {
            redirect.addFlashAttribute("mensajeError", "La transacci\u00f3n no existe");
        }
        return "redirect:/transacciones";
    }

    private void cargarListas(Model model) {
        model.addAttribute("tipos", Tipo.values());
        model.addAttribute("categorias", Categoria.values());
    }
}