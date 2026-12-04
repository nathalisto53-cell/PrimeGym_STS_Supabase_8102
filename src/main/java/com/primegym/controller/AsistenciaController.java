package com.primegym.controller;

import com.primegym.form.AsistenciaForm;
import com.primegym.entity.*;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.time.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/asistencias")
public class AsistenciaController {
    private final AsistenciaRepository repo;private final SocioRepository socios;private final MembresiaRepository membresias;
    public AsistenciaController(AsistenciaRepository repo,SocioRepository socios,MembresiaRepository membresias){
        this.repo=repo;this.socios=socios;this.membresias=membresias;
    }
    @GetMapping String lista(@RequestParam(required=false) Long socioId,
        @RequestParam(required=false) @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required=false) @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate hasta,Model m){
        LocalDate hoy=LocalDate.now(ZoneId.of("America/Bogota"));
        if(hasta==null)hasta=hoy;
        if(desde==null)desde=hasta.minusDays(30);
        if(hasta.isBefore(desde)){
            m.addAttribute("error","La fecha final no puede ser anterior a la inicial.");
            m.addAttribute("asistencias",java.util.List.of());
        } else {
            m.addAttribute("asistencias",socioId==null?repo.findByFechaBetweenOrderByFechaHoraDesc(desde,hasta)
                :repo.findBySocioIdAndFechaBetweenOrderByFechaHoraDesc(socioId,desde,hasta));
        }
        m.addAttribute("socios",socios.findAll());m.addAttribute("socioId",socioId);m.addAttribute("desde",desde);m.addAttribute("hasta",hasta);m.addAttribute("hoy",hoy);
        return "asistencias/list";}
    @GetMapping("/nueva") String nueva(Model m){m.addAttribute("form",new AsistenciaForm());opciones(m);return "asistencias/form";}
    private void opciones(Model m){m.addAttribute("socios",socios.findByActivoTrueOrderByApellidosAscNombresAsc());}
    @PostMapping("/registrar") String registrar(@Valid @ModelAttribute("form") AsistenciaForm f,BindingResult result,Model m,RedirectAttributes flash){
        Socio socio=f.getSocioId()==null?null:socios.findById(f.getSocioId()).orElse(null);
        LocalDate hoy=LocalDate.now(ZoneId.of("America/Bogota"));
        if(socio==null||!socio.isActivo())result.rejectValue("socioId","invalido","Se requiere un socio activo.");
        else {
            if(membresias.findBySocioIdOrderByFechaInicioDesc(socio.getId()).stream().noneMatch(Membresia::isVigente))
                result.rejectValue("socioId","membresia","El socio no tiene una membresía vigente.");
            if(repo.existsBySocioIdAndFecha(socio.getId(),hoy))
                result.rejectValue("socioId","duplicada","Ya existe una asistencia de este socio hoy.");
        }
        if(result.hasErrors()){opciones(m);return "asistencias/form";}
        Asistencia a=new Asistencia();a.setSocio(socio);a.setFecha(hoy);
        a.setFechaHora(LocalDateTime.now(ZoneId.of("America/Bogota")));a.setObservacion(f.getObservacion());
        try {repo.saveAndFlush(a);} catch(DataIntegrityViolationException ex) {
            result.rejectValue("socioId","duplicada","No se pudo guardar (asistencia duplicada u otra restricción).");
            opciones(m);return "asistencias/form";
        }
        flash.addFlashAttribute("ok","Asistencia de hoy registrada.");return "redirect:/asistencias";
    }

    // Edicion exclusiva para ADMINISTRADOR (protegida en SecurityConfig; sin borrado fisico)
    @GetMapping("/editar/{id}")
    String editar(@PathVariable Long id, Model m) {
        Asistencia a = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Asistencia no encontrada"));
        m.addAttribute("asistencia", a);
        return "asistencias/editar";
    }

    @PostMapping("/actualizar")
    String actualizar(@RequestParam Long id,
        @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate fecha,
        @RequestParam(required = false) String observacion,
        Model m, RedirectAttributes flash) {
        Asistencia a = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Asistencia no encontrada"));
        if (fecha == null) {
            m.addAttribute("asistencia", a);
            m.addAttribute("error", "La fecha es obligatoria.");
            return "asistencias/editar";
        }
        if (!fecha.equals(a.getFecha()) && repo.existsBySocioIdAndFecha(a.getSocio().getId(), fecha)) {
            m.addAttribute("asistencia", a);
            m.addAttribute("error", "Ya existe una asistencia registrada para este socio en la fecha " + fecha + ".");
            return "asistencias/editar";
        }
        if (!fecha.equals(a.getFecha())) {
            a.setFecha(fecha);
            a.setFechaHora(LocalDateTime.of(fecha, a.getFechaHora().toLocalTime()));
        }
        a.setObservacion(observacion == null || observacion.isBlank() ? null : observacion.trim());
        repo.save(a);
        flash.addFlashAttribute("ok", "Asistencia actualizada correctamente.");
        return "redirect:/asistencias";
    }
}
