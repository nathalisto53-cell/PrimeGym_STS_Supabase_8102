package com.primegym.controller;

import com.primegym.entity.*;
import com.primegym.form.PagoForm;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pagos")
public class PagoController {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private final PagoRepository pagos;
    private final SocioRepository socios;
    private final MembresiaRepository membresias;

    public PagoController(PagoRepository pagos, SocioRepository socios, MembresiaRepository membresias) {
        this.pagos = pagos;
        this.socios = socios;
        this.membresias = membresias;
    }

    @GetMapping
    String lista(@RequestParam(required = false) Long socioId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        Model m) {
        List<Pago> resultado;
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            m.addAttribute("error", "La fecha final no puede ser anterior a la inicial.");
            resultado = List.of();
        } else if (desde != null || hasta != null) {
            LocalDate hoy = LocalDate.now(BOGOTA);
            LocalDate d = desde != null ? desde : hoy.minusDays(30);
            LocalDate h = hasta != null ? hasta : hoy;
            resultado = socioId == null
                ? pagos.findByFechaPagoBetweenOrderByFechaPagoDescIdDesc(d, h)
                : pagos.findBySocioIdAndFechaPagoBetweenOrderByFechaPagoDescIdDesc(socioId, d, h);
        } else {
            resultado = socioId == null
                ? pagos.findAllByOrderByFechaPagoDescIdDesc()
                : pagos.findBySocioIdOrderByFechaPagoDesc(socioId);
        }
        m.addAttribute("pagos", resultado);
        m.addAttribute("socios", socios.findAll());
        m.addAttribute("socioId", socioId);
        m.addAttribute("desde", desde);
        m.addAttribute("hasta", hasta);
        return "pagos/list";
    }

    @GetMapping("/nuevo")
    String nuevo(Model m) {
        m.addAttribute("form", new PagoForm());
        opciones(m);
        return "pagos/form";
    }

    private void opciones(Model m) {
        m.addAttribute("socios", socios.findByActivoTrueOrderByApellidosAscNombresAsc());
        m.addAttribute("membresias", membresias.findAllByOrderByFechaInicioDesc());
    }

    @PostMapping("/guardar")
    String guardar(@Valid @ModelAttribute("form") PagoForm f, BindingResult result, Model m, RedirectAttributes flash) {
        Socio socio = f.getSocioId() == null ? null : socios.findById(f.getSocioId()).orElse(null);
        Membresia mem = f.getMembresiaId() == null ? null : membresias.findById(f.getMembresiaId()).orElse(null);
        if (socio == null) result.rejectValue("socioId", "invalido", "Socio no encontrado.");
        if (f.getMembresiaId() != null && (mem == null || socio == null || !mem.getSocio().getId().equals(socio.getId())))
            result.rejectValue("membresiaId", "invalido", "La membresía debe corresponder al socio seleccionado.");
        if (result.hasErrors()) {
            opciones(m);
            return "pagos/form";
        }
        Pago pago = new Pago();
        pago.setSocio(socio);
        pago.setMembresia(mem);
        pago.setImporte(f.getImporte());
        pago.setFechaPago(LocalDate.now(BOGOTA));
        pago.setMetodo(f.getMetodo());
        pago.setReferencia(f.getReferencia());
        pago.setObservacion(f.getObservacion());
        pagos.save(pago);
        flash.addFlashAttribute("ok", "Pago registrado; se conserva el historial.");
        return "redirect:/pagos";
    }

    // Comprobante imprimible desde vista MVC (sin modificar historial)
    @GetMapping("/comprobante/{id}")
    String comprobante(@PathVariable Long id, Model m) {
        Pago pago = pagos.findById(id).orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));
        m.addAttribute("pago", pago);
        return "pagos/comprobante";
    }

    // Edicion exclusiva para ADMINISTRADOR (protegida en SecurityConfig; sin borrado fisico)
    @GetMapping("/editar/{id}")
    String editar(@PathVariable Long id, Model m) {
        Pago p = pagos.findById(id).orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));
        PagoForm f = new PagoForm();
        f.setSocioId(p.getSocio().getId());
        f.setMembresiaId(p.getMembresia() != null ? p.getMembresia().getId() : null);
        f.setImporte(p.getImporte());
        f.setMetodo(p.getMetodo());
        f.setReferencia(p.getReferencia());
        f.setObservacion(p.getObservacion());
        m.addAttribute("pago", p);
        m.addAttribute("form", f);
        m.addAttribute("membresiasSocio", membresias.findBySocioIdOrderByFechaInicioDesc(p.getSocio().getId()));
        return "pagos/editar";
    }

    @PostMapping("/actualizar")
    String actualizar(@RequestParam Long id,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaPago,
        @Valid @ModelAttribute("form") PagoForm f, BindingResult result, Model m, RedirectAttributes flash) {
        Pago p = pagos.findById(id).orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));
        Membresia mem = f.getMembresiaId() == null ? null : membresias.findById(f.getMembresiaId()).orElse(null);
        if (f.getMembresiaId() != null && (mem == null || !mem.getSocio().getId().equals(p.getSocio().getId()))) {
            result.rejectValue("membresiaId", "invalido", "La membresía debe corresponder al socio de este pago.");
        }
        if (result.hasErrors()) {
            m.addAttribute("pago", p);
            m.addAttribute("membresiasSocio", membresias.findBySocioIdOrderByFechaInicioDesc(p.getSocio().getId()));
            return "pagos/editar";
        }
        p.setFechaPago(fechaPago != null ? fechaPago : p.getFechaPago());
        p.setMembresia(mem);
        p.setImporte(f.getImporte());
        p.setMetodo(f.getMetodo());
        p.setReferencia(f.getReferencia() == null || f.getReferencia().isBlank() ? null : f.getReferencia().trim());
        p.setObservacion(f.getObservacion() == null || f.getObservacion().isBlank() ? null : f.getObservacion().trim());
        pagos.save(p);
        flash.addFlashAttribute("ok", "Pago #" + p.getId() + " actualizado correctamente.");
        return "redirect:/pagos";
    }
}
