package com.primegym.controller;

import com.primegym.form.SocioForm;
import com.primegym.entity.Socio;
import com.primegym.repository.AsignacionRutinaRepository;
import com.primegym.repository.SocioRepository;
import com.primegym.repository.UsuarioRepository;
import com.primegym.entity.Usuario;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/socios")
public class SocioController {
    private final SocioRepository socios;
    private final UsuarioRepository usuarios;
    private final AsignacionRutinaRepository asignaciones;
    public SocioController(SocioRepository socios, UsuarioRepository usuarios, AsignacionRutinaRepository asignaciones) {
        this.socios = socios; this.usuarios = usuarios; this.asignaciones = asignaciones;
    }
    // RF05: administrador y recepcion ven todos; el entrenador solo los socios que tiene asignados.
    @GetMapping public String listar(Authentication auth, Model model) {
        boolean esEntrenador = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ENTRENADOR"));
        List<Socio> lista;
        if (esEntrenador) {
            Usuario u = usuarios.findByUsername(auth.getName()).orElseThrow();
            lista = u.getEntrenador() == null ? List.of() : asignaciones.sociosAsignadosAlEntrenador(u.getEntrenador().getId());
        } else {
            lista = socios.findAll();
        }
        model.addAttribute("socios", lista); return "socios/list";
    }
    @GetMapping("/nuevo") public String nuevo(Model model) {
        model.addAttribute("form", new SocioForm()); model.addAttribute("edicion", false);
        return "socios/form";
    }
    @PostMapping("/guardar") public String guardar(@Valid @ModelAttribute("form") SocioForm f, BindingResult result,
        Model model, RedirectAttributes redirect) {
        if (socios.existsByNumeroDocumento(f.getNumeroDocumento().trim()))
            result.rejectValue("numeroDocumento", "duplicado", "Ese documento ya existe.");
        if (result.hasErrors()) { model.addAttribute("edicion", false); return "socios/form"; }
        Socio socio = new Socio(); actualizar(socio, f);
        socio.setFechaRegistro(LocalDate.now()); socio.setActivo(true);
        socios.save(socio); redirect.addFlashAttribute("ok", "Socio registrado exitosamente.");
        return "redirect:/socios";
    }
    @GetMapping("/editar/{id}") public String editar(@PathVariable Long id, Model model) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        SocioForm f = new SocioForm(); f.setTipoDocumento(s.getTipoDocumento());f.setNumeroDocumento(s.getNumeroDocumento());
        f.setNombres(s.getNombres());f.setApellidos(s.getApellidos());f.setTelefono(s.getTelefono());f.setCorreo(s.getCorreo());
        model.addAttribute("form", f); model.addAttribute("edicion", true);model.addAttribute("id", id);
        return "socios/form";
    }
    @PostMapping("/actualizar") public String actualizarSocio(@RequestParam Long id,
        @Valid @ModelAttribute("form") SocioForm f, BindingResult result, Model model, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        if (!s.getNumeroDocumento().equals(f.getNumeroDocumento()) && socios.existsByNumeroDocumento(f.getNumeroDocumento().trim()))
            result.rejectValue("numeroDocumento", "duplicado", "Ese documento ya existe.");
        if (result.hasErrors()) { model.addAttribute("edicion", true); model.addAttribute("id", id); return "socios/form"; }
        actualizar(s, f); socios.save(s); redirect.addFlashAttribute("ok", "Datos del socio actualizados.");
        return "redirect:/socios";
    }
    @PostMapping("/desactivar/{id}") public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        s.setActivo(false); socios.save(s); redirect.addFlashAttribute("ok", "Socio desactivado, historial conservado.");
        return "redirect:/socios";
    }
    private void actualizar(Socio s, SocioForm f) {
        s.setTipoDocumento(f.getTipoDocumento().trim());s.setNumeroDocumento(f.getNumeroDocumento().trim());
        s.setNombres(f.getNombres().trim());s.setApellidos(f.getApellidos().trim());
        s.setTelefono(f.getTelefono());s.setCorreo(f.getCorreo());
    }
}
