package com.primegym.controller;

import com.primegym.form.EntrenadorForm;
import com.primegym.entity.Entrenador;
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
    public EntrenadorController(EntrenadorRepository repo){this.repo=repo;}
    @GetMapping public String lista(Model model){model.addAttribute("entrenadores",repo.findAll());return "entrenadores/list";}
    @GetMapping("/nuevo") public String nuevo(Model model){model.addAttribute("form",new EntrenadorForm());return "entrenadores/form";}
    @PostMapping("/guardar") public String guardar(@Valid @ModelAttribute("form") EntrenadorForm f,BindingResult result,RedirectAttributes flash){
        if(result.hasErrors())return "entrenadores/form";
        Entrenador e=new Entrenador();e.setNombres(f.getNombres());e.setApellidos(f.getApellidos());
        e.setEspecialidad(f.getEspecialidad());e.setTelefono(f.getTelefono());e.setCorreo(f.getCorreo());e.setActivo(true);
        repo.save(e);flash.addFlashAttribute("ok","Entrenador registrado.");return "redirect:/entrenadores";
    }
}
