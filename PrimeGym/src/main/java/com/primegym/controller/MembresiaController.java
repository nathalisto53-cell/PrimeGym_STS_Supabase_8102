package com.primegym.controller;

import com.primegym.form.MembresiaForm;
import com.primegym.entity.*;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/membresias")
public class MembresiaController {
    private final MembresiaRepository repo;
    private final SocioRepository socios;
    private final PlanRepository planes;
    public MembresiaController(MembresiaRepository repo,SocioRepository socios,PlanRepository planes){
        this.repo=repo;this.socios=socios;this.planes=planes;
    }
    @GetMapping String lista(Model m){m.addAttribute("membresias",repo.findAllByOrderByFechaInicioDesc());return "membresias/list";}
    @GetMapping("/nueva") String nueva(Model m){
        MembresiaForm f=new MembresiaForm();f.setFechaInicio(java.time.LocalDate.now());m.addAttribute("form",f);opciones(m);return "membresias/form";
    }
    private void opciones(Model m){m.addAttribute("socios",socios.findByActivoTrueOrderByApellidosAscNombresAsc());m.addAttribute("planes",planes.findByActivoTrueOrderByNombreAsc());}
    @PostMapping("/guardar") String guardar(@Valid @ModelAttribute("form") MembresiaForm f,BindingResult result,Model m,RedirectAttributes flash){
        Socio socio=f.getSocioId()==null?null:socios.findById(f.getSocioId()).orElse(null);
        Plan plan=f.getPlanId()==null?null:planes.findById(f.getPlanId()).orElse(null);
        if(socio==null||!socio.isActivo())result.rejectValue("socioId","invalido","Selecciona un socio activo.");
        if(plan==null||!plan.isActivo())result.rejectValue("planId","invalido","Selecciona un plan activo.");
        if(result.hasErrors()){opciones(m);return "membresias/form";}
        Membresia mm=new Membresia();mm.setSocio(socio);mm.setPlan(plan);
        mm.setFechaInicio(f.getFechaInicio());
        // Vigencia inclusiva: si inicia el 1 y dura 30 días, vence el día 30.
        mm.setFechaVencimiento(f.getFechaInicio().plusDays(plan.getDuracionDias()-1L));
        mm.setEstado("ACTIVA");repo.save(mm);
        flash.addFlashAttribute("ok","Membresía registrada; fecha de vencimiento calculada.");return "redirect:/membresias";
    }
}
