package com.primegym.controller;

import com.primegym.form.PlanForm;
import com.primegym.entity.Plan;
import com.primegym.repository.PlanRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/planes")
public class PlanController {
    private final PlanRepository repo;
    public PlanController(PlanRepository repo) { this.repo = repo; }
    @GetMapping String lista(Model model) { model.addAttribute("planes", repo.findAll()); return "planes/list"; }
    @GetMapping("/nuevo") String nuevo(Model model) {
        model.addAttribute("form", new PlanForm());model.addAttribute("edicion", false);return "planes/form";
    }
    @PostMapping("/guardar") String guardar(@Valid @ModelAttribute("form") PlanForm f, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("edicion", false); return "planes/form"; }
        if (repo.findAll().stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(f.getNombre()))) {
            result.rejectValue("nombre", "duplicado", "Ya existe un plan con este nombre.");
            model.addAttribute("edicion", false);return "planes/form";
        }
        Plan p = new Plan(); copiar(p,f);p.setActivo(true);repo.save(p);
        flash.addFlashAttribute("ok", "Plan registrado.");return "redirect:/planes";
    }
    @GetMapping("/editar/{id}") String editar(@PathVariable Long id, Model model) {
        Plan p=repo.findById(id).orElseThrow(); PlanForm f = new PlanForm();
        f.setNombre(p.getNombre());f.setDescripcion(p.getDescripcion());f.setDuracionDias(p.getDuracionDias());f.setPrecio(p.getPrecio());
        model.addAttribute("form", f);model.addAttribute("edicion", true);model.addAttribute("id", id);
        return "planes/form";
    }
    @PostMapping("/actualizar") String actualizar(@RequestParam Long id, @Valid @ModelAttribute("form") PlanForm f,
        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("edicion", true);model.addAttribute("id", id);return "planes/form"; }
        Plan p=repo.findById(id).orElseThrow();
        if(repo.findAll().stream().anyMatch(other -> !other.getId().equals(id) && other.getNombre().equalsIgnoreCase(f.getNombre().trim()))) {
            result.rejectValue("nombre", "duplicado", "Ya existe otro plan con ese nombre.");
            model.addAttribute("edicion",true);model.addAttribute("id",id);return "planes/form";
        }
        copiar(p,f);repo.save(p);
        flash.addFlashAttribute("ok", "Plan modificado.");return "redirect:/planes";
    }
    private void copiar(Plan p,PlanForm f) {
        p.setNombre(f.getNombre().trim());p.setDescripcion(f.getDescripcion());
        p.setDuracionDias(f.getDuracionDias());p.setPrecio(f.getPrecio());
    }
}
