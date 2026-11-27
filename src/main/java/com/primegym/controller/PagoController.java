package com.primegym.controller;

import com.primegym.form.PagoForm;
import com.primegym.entity.*;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pagos")
public class PagoController {
    private final PagoRepository pagos; private final SocioRepository socios; private final MembresiaRepository membresias;
    public PagoController(PagoRepository pagos,SocioRepository socios,MembresiaRepository membresias){this.pagos=pagos;this.socios=socios;this.membresias=membresias;}
    @GetMapping String lista(@RequestParam(required=false) Long socioId,Model m){
        m.addAttribute("pagos",socioId==null?pagos.findAllByOrderByFechaPagoDescIdDesc():pagos.findBySocioIdOrderByFechaPagoDesc(socioId));
        m.addAttribute("socios",socios.findAll());m.addAttribute("socioId",socioId);
        return "pagos/list";}
    @GetMapping("/nuevo") String nuevo(Model m){m.addAttribute("form",new PagoForm());opciones(m);return "pagos/form";}
    private void opciones(Model m){m.addAttribute("socios",socios.findByActivoTrueOrderByApellidosAscNombresAsc());m.addAttribute("membresias",membresias.findAllByOrderByFechaInicioDesc());}
    @PostMapping("/guardar") String guardar(@Valid @ModelAttribute("form") PagoForm f,BindingResult result,Model m,RedirectAttributes flash){
        Socio socio=f.getSocioId()==null?null:socios.findById(f.getSocioId()).orElse(null);
        Membresia mem=f.getMembresiaId()==null?null:membresias.findById(f.getMembresiaId()).orElse(null);
        if(socio==null)result.rejectValue("socioId","invalido","Socio no encontrado.");
        if(f.getMembresiaId()!=null && (mem==null || socio==null || !mem.getSocio().getId().equals(socio.getId())))
            result.rejectValue("membresiaId","invalido","La membresía debe corresponder al socio seleccionado.");
        if(result.hasErrors()){opciones(m);return "pagos/form";}
        Pago pago=new Pago();pago.setSocio(socio);pago.setMembresia(mem);pago.setImporte(f.getImporte());
        pago.setFechaPago(LocalDate.now());pago.setMetodo(f.getMetodo());pago.setReferencia(f.getReferencia());
        pago.setObservacion(f.getObservacion());pagos.save(pago);
        flash.addFlashAttribute("ok","Pago registrado; se conserva el historial.");return "redirect:/pagos";
    }
}
