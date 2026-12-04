package com.primegym.controller;

import com.primegym.entity.Entrenador;
import com.primegym.form.EntrenadorForm;
import com.primegym.repository.EntrenadorRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenadores")
public class EntrenadorController {
    private final EntrenadorRepository repo;

    public EntrenadorController(EntrenadorRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("entrenadores", repo.findAll());
        return "entrenadores/list";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new EntrenadorForm());
        model.addAttribute("edicion", false);
        return "entrenadores/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("form") EntrenadorForm f, BindingResult result,
        Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("edicion", false);
            return "entrenadores/form";
        }
        Entrenador e = new Entrenador();
        aplicar(e, f);
        e.setActivo(true);
        repo.save(e);
        flash.addFlashAttribute("ok", "Entrenador registrado.");
        return "redirect:/entrenadores";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Entrenador e = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Entrenador inexistente"));
        EntrenadorForm f = new EntrenadorForm();
        f.setNombres(e.getNombres());
        f.setApellidos(e.getApellidos());
        f.setEspecialidad(e.getEspecialidad());
        f.setTelefono(e.getTelefono());
        f.setCorreo(e.getCorreo());
        model.addAttribute("form", f);
        model.addAttribute("edicion", true);
        model.addAttribute("id", id);
        model.addAttribute("activo", e.isActivo());
        return "entrenadores/form";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Long id, @RequestParam(defaultValue = "true") boolean activo,
        @Valid @ModelAttribute("form") EntrenadorForm f, BindingResult result,
        Model model, RedirectAttributes flash) {
        Entrenador e = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Entrenador inexistente"));
        if (result.hasErrors()) {
            model.addAttribute("edicion", true);
            model.addAttribute("id", id);
            model.addAttribute("activo", activo);
            return "entrenadores/form";
        }
        aplicar(e, f);
        e.setActivo(activo);
        repo.save(e);
        flash.addFlashAttribute("ok", "Datos del entrenador actualizados.");
        return "redirect:/entrenadores";
    }

    private void aplicar(Entrenador e, EntrenadorForm f) {
        e.setNombres(f.getNombres().trim());
        e.setApellidos(f.getApellidos().trim());
        e.setEspecialidad(f.getEspecialidad() == null || f.getEspecialidad().isBlank() ? null : f.getEspecialidad().trim());
        e.setTelefono(f.getTelefono() == null || f.getTelefono().isBlank() ? null : f.getTelefono().trim());
        e.setCorreo(f.getCorreo() == null || f.getCorreo().isBlank() ? null : f.getCorreo().trim());
    }
}
