package com.primegym.controller;

import com.primegym.entity.*;
import com.primegym.repository.*;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/mi")
public class MiController {
    private final UsuarioRepository usuarios;private final MembresiaRepository membresias;
    private final AsignacionRutinaRepository asignaciones;private final EjercicioRutinaRepository ejercicios;
    public MiController(UsuarioRepository usuarios,MembresiaRepository membresias,
        AsignacionRutinaRepository asignaciones,EjercicioRutinaRepository ejercicios){
        this.usuarios=usuarios;this.membresias=membresias;this.asignaciones=asignaciones;this.ejercicios=ejercicios;
    }
    private Socio socio(Authentication auth){
        Usuario u=usuarios.findByUsername(auth.getName()).orElseThrow();
        if(u.getSocio()==null)throw new IllegalStateException("Cuenta de socio sin relación de socio. Contacta al administrador.");
        return u.getSocio();
    }
    @GetMapping("/membresia") String membresia(Authentication auth,Model m){
        Socio s=socio(auth);m.addAttribute("socio",s);m.addAttribute("membresias",membresias.findBySocioIdOrderByFechaInicioDesc(s.getId()));
        return "mi/membresia";
    }
    @GetMapping("/rutinas") String rutinas(Authentication auth,Model m){
        Socio s=socio(auth);var lista=asignaciones.findBySocioIdAndActivoTrueOrderByFechaAsignacionDesc(s.getId());
        Map<Long,List<EjercicioRutina>> porRutina=new HashMap<>();
        for(AsignacionRutina a:lista)porRutina.put(a.getRutina().getId(),ejercicios.findByRutinaId(a.getRutina().getId()));
        m.addAttribute("socio",s);m.addAttribute("asignaciones",lista);m.addAttribute("ejerciciosPorRutina",porRutina);
        return "mi/rutinas";
    }
}
