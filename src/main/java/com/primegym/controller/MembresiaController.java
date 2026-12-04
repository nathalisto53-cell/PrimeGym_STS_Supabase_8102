package com.primegym.controller;

import com.primegym.entity.*;
import com.primegym.form.MembresiaForm;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/membresias")
public class MembresiaController {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private final MembresiaRepository repo;
    private final SocioRepository socios;
    private final PlanRepository planes;

    public MembresiaController(MembresiaRepository repo, SocioRepository socios, PlanRepository planes) {
        this.repo = repo;
        this.socios = socios;
        this.planes = planes;
    }

    @GetMapping
    String lista(Model m) {
        m.addAttribute("membresias", repo.findAllByOrderByFechaInicioDesc());
        return "membresias/list";
    }

    @GetMapping("/nueva")
    String nueva(Model m) {
        MembresiaForm f = new MembresiaForm();
        f.setFechaInicio(LocalDate.now(BOGOTA));
        m.addAttribute("form", f);
        opciones(m);
        return "membresias/form";
    }

    private void opciones(Model m) {
        m.addAttribute("socios", socios.findByActivoTrueOrderByApellidosAscNombresAsc());
        m.addAttribute("planes", planes.findByActivoTrueOrderByNombreAsc());
    }

    @PostMapping("/guardar")
    @Transactional
    String guardar(@Valid @ModelAttribute("form") MembresiaForm f, BindingResult result, Model m, RedirectAttributes flash) {
        Socio socio = f.getSocioId() == null ? null : socios.findById(f.getSocioId()).orElse(null);
        Plan plan = f.getPlanId() == null ? null : planes.findById(f.getPlanId()).orElse(null);
        if (socio == null || !socio.isActivo()) result.rejectValue("socioId", "invalido", "Selecciona un socio activo.");
        if (plan == null || !plan.isActivo()) result.rejectValue("planId", "invalido", "Selecciona un plan activo.");
        if (!result.hasErrors() && socio != null && plan != null) {
            LocalDate fin = f.getFechaInicio().plusDays(plan.getDuracionDias() - 1L);
            if (repo.existsSolapamientoActivo(socio.getId(), f.getFechaInicio(), fin)) {
                result.rejectValue("fechaInicio", "solapamiento",
                    "Ya existe una membresía activa del socio que se cruza con ese período.");
            }
        }
        if (result.hasErrors()) {
            opciones(m);
            return "membresias/form";
        }
        Membresia mm = new Membresia();
        mm.setSocio(socio);
        mm.setPlan(plan);
        mm.setFechaInicio(f.getFechaInicio());
        // Vigencia inclusiva: si inicia el 1 y dura 30 dias, vence el dia 30.
        mm.setFechaVencimiento(f.getFechaInicio().plusDays(plan.getDuracionDias() - 1L));
        mm.setEstado("ACTIVA");
        repo.save(mm);
        flash.addFlashAttribute("ok", "Membresía registrada; fecha de vencimiento calculada (" + mm.getFechaVencimiento() + ").");
        return "redirect:/membresias";
    }

    // Renovacion conservando historial anterior (CR-03, ADMINISTRADOR y RECEPCIONISTA)
    @GetMapping("/renovar/{id}")
    String renovarFormulario(@PathVariable Long id, Model m, RedirectAttributes flash) {
        Membresia anterior = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Membresía inexistente"));
        if (!anterior.getSocio().isActivo()) {
            flash.addFlashAttribute("error", "No se puede renovar una membresía de un socio inactivo.");
            return "redirect:/membresias";
        }
        LocalDate hoy = LocalDate.now(BOGOTA);
        LocalDate inicioSugerido = anterior.isVigente() ? anterior.getFechaVencimiento().plusDays(1) : hoy;
        MembresiaForm f = new MembresiaForm();
        f.setSocioId(anterior.getSocio().getId());
        f.setPlanId(anterior.getPlan().isActivo() ? anterior.getPlan().getId() : null);
        f.setFechaInicio(inicioSugerido);
        m.addAttribute("anterior", anterior);
        m.addAttribute("form", f);
        m.addAttribute("planes", planes.findByActivoTrueOrderByNombreAsc());
        return "membresias/renovar";
    }

    @PostMapping("/renovar")
    @Transactional
    String renovarGuardar(@RequestParam("membresiaAnteriorId") Long anteriorId,
        @Valid @ModelAttribute("form") MembresiaForm f, BindingResult result, Model m, RedirectAttributes flash) {
        Membresia anterior = repo.findById(anteriorId).orElseThrow(() -> new IllegalArgumentException("Membresía inexistente"));
        Socio socio = anterior.getSocio();
        Plan plan = f.getPlanId() == null ? null : planes.findById(f.getPlanId()).orElse(null);
        LocalDate hoy = LocalDate.now(BOGOTA);
        if (!socio.isActivo()) result.reject("socio", "El socio debe estar activo para renovar.");
        if (plan == null || !plan.isActivo()) result.rejectValue("planId", "invalido", "Selecciona un plan activo.");
        if (f.getFechaInicio() != null && f.getFechaInicio().isBefore(hoy)) {
            result.rejectValue("fechaInicio", "pasada", "La fecha de inicio de renovación no puede ser anterior a hoy.");
        }
        if (!result.hasErrors() && plan != null) {
            LocalDate fin = f.getFechaInicio().plusDays(plan.getDuracionDias() - 1L);
            if (repo.existsSolapamientoActivo(socio.getId(), f.getFechaInicio(), fin)) {
                result.rejectValue("fechaInicio", "solapamiento",
                    "Ese período se cruza con una membresía activa existente del socio.");
            }
        }
        if (result.hasErrors()) {
            m.addAttribute("anterior", anterior);
            m.addAttribute("planes", planes.findByActivoTrueOrderByNombreAsc());
            return "membresias/renovar";
        }
        // Se crea un nuevo registro sin sobrescribir ni borrar la membresia historica.
        Membresia nueva = new Membresia();
        nueva.setSocio(socio);
        nueva.setPlan(plan);
        nueva.setFechaInicio(f.getFechaInicio());
        nueva.setFechaVencimiento(f.getFechaInicio().plusDays(plan.getDuracionDias() - 1L));
        nueva.setEstado("ACTIVA");
        repo.save(nueva);
        flash.addFlashAttribute("ok", "Membresía renovada para " + socio.getNombreCompleto()
            + " (" + nueva.getFechaInicio() + " al " + nueva.getFechaVencimiento() + "). Historial conservado.");
        return "redirect:/membresias";
    }
}
