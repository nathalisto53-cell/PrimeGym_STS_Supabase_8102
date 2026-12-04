package com.primegym.controller;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import com.primegym.entity.*;
import com.primegym.form.*;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mi/evolucion")
public class EvolucionController {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private final UsuarioRepository usuarios;
    private final ObjetivoFisicoRepository objetivos;
    private final RegistroProgresoRepository registros;
    private final AsignacionRutinaRepository asignaciones;
    private final EjercicioRutinaRepository ejerciciosRutina;
    private final SesionEntrenamientoRepository sesiones;
    private final RendimientoEjercicioRepository rendimientos;

    public EvolucionController(UsuarioRepository usuarios, ObjetivoFisicoRepository objetivos,
        RegistroProgresoRepository registros, AsignacionRutinaRepository asignaciones,
        EjercicioRutinaRepository ejerciciosRutina, SesionEntrenamientoRepository sesiones,
        RendimientoEjercicioRepository rendimientos) {
        this.usuarios = usuarios;
        this.objetivos = objetivos;
        this.registros = registros;
        this.asignaciones = asignaciones;
        this.ejerciciosRutina = ejerciciosRutina;
        this.sesiones = sesiones;
        this.rendimientos = rendimientos;
    }

    private Socio socioActual(Authentication auth) {
        Usuario u = usuarios.findByUsername(auth.getName()).orElseThrow();
        if (u.getSocio() == null) {
            throw new IllegalStateException("Cuenta de socio sin relación de socio. Contacta al administrador.");
        }
        return u.getSocio();
    }

    @GetMapping
    String panel(Authentication auth, Model m) {
        Socio s = socioActual(auth);
        cargarDatosPanel(s, m, null, null, null);
        return "mi/evolucion";
    }

    @PostMapping("/objetivo")
    String guardarObjetivo(@Valid @ModelAttribute("objetivoForm") ObjetivoForm f,
        BindingResult result, Authentication auth, Model m, RedirectAttributes flash) {
        Socio s = socioActual(auth);
        if (result.hasErrors()) {
            cargarDatosPanel(s, m, f, null, null);
            return "mi/evolucion";
        }
        ObjetivoFisico obj = objetivos.findFirstBySocioIdAndEstadoOrderByFechaInicioDescIdDesc(s.getId(), "ACTIVO")
            .orElseGet(ObjetivoFisico::new);
        obj.setSocio(s);
        obj.setTipoObjetivo(f.getTipoObjetivo());
        obj.setDescripcion(limpiar(f.getDescripcion()));
        obj.setValorObjetivo(f.getValorObjetivo());
        obj.setUnidad(limpiar(f.getUnidad()));
        obj.setFechaInicio(f.getFechaInicio());
        obj.setEstado("ACTIVO");
        obj.setCompartirConEntrenador(f.isCompartirConEntrenador());
        obj.setSesionesProgramadasMes(f.getSesionesProgramadasMes());
        objetivos.save(obj);
        flash.addFlashAttribute("ok", "Tu objetivo físico y preferencias de privacidad se guardaron correctamente.");
        return "redirect:/mi/evolucion";
    }

    @PostMapping("/medidas")
    String registrarMedidas(@Valid @ModelAttribute("registroForm") RegistroProgresoForm f,
        BindingResult result, Authentication auth, Model m, RedirectAttributes flash) {
        Socio s = socioActual(auth);
        if (!f.tieneAlgunaMedida()) {
            result.reject("vacio", "Registra al menos un dato corporal (peso o alguna medida) para guardar el control.");
        }
        if (result.hasErrors()) {
            cargarDatosPanel(s, m, null, f, null);
            return "mi/evolucion";
        }
        boolean esPrimero = registros.findBySocioIdOrderByFechaRegistroAscIdAsc(s.getId()).isEmpty();
        RegistroProgreso r = new RegistroProgreso();
        r.setSocio(s);
        r.setFechaRegistro(f.getFechaRegistro());
        r.setTipoControl(esPrimero ? "INICIAL" : validarTipoControl(f.getTipoControl()));
        aplicarMedidas(r, f);
        registros.save(r);
        flash.addFlashAttribute("ok", esPrimero
            ? "Registro inicial guardado. Se estableció tu punto de partida y el calendario trimestral."
            : "Control corporal registrado conservando tu historial completo.");
        return "redirect:/mi/evolucion";
    }

    @GetMapping("/medidas/editar/{id}")
    String editarMedida(@PathVariable Long id, Authentication auth, Model m) {
        Socio s = socioActual(auth);
        RegistroProgreso r = registros.findById(id).orElseThrow(() -> new IllegalArgumentException("Registro no encontrado"));
        if (!r.getSocio().getId().equals(s.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "No puedes acceder a registros de otro socio.");
        }
        RegistroProgresoForm f = new RegistroProgresoForm();
        f.setFechaRegistro(r.getFechaRegistro());
        f.setTipoControl(r.getTipoControl());
        f.setPesoKg(r.getPesoKg());
        f.setEstaturaCm(r.getEstaturaCm());
        f.setCinturaCm(r.getCinturaCm());
        f.setCaderaCm(r.getCaderaCm());
        f.setPechoCm(r.getPechoCm());
        f.setBrazoCm(r.getBrazoCm());
        f.setMusloCm(r.getMusloCm());
        f.setObservaciones(r.getObservaciones());
        f.setMotivoCorreccion(r.getMotivoCorreccion());
        m.addAttribute("registro", r);
        m.addAttribute("form", f);
        return "mi/evolucion-editar";
    }

    @PostMapping("/medidas/actualizar/{id}")
    String actualizarMedida(@PathVariable Long id, @Valid @ModelAttribute("form") RegistroProgresoForm f,
        BindingResult result, Authentication auth, Model m, RedirectAttributes flash) {
        Socio s = socioActual(auth);
        RegistroProgreso r = registros.findById(id).orElseThrow(() -> new IllegalArgumentException("Registro no encontrado"));
        if (!r.getSocio().getId().equals(s.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "No puedes modificar registros de otro socio.");
        }
        if (!f.tieneAlgunaMedida()) {
            result.reject("vacio", "Debes conservar al menos una medida corporal en el registro.");
        }
        if (f.getMotivoCorreccion() == null || f.getMotivoCorreccion().isBlank()) {
            result.rejectValue("motivoCorreccion", "requerido", "Indica brevemente el motivo de la corrección para trazabilidad.");
        }
        if (result.hasErrors()) {
            m.addAttribute("registro", r);
            return "mi/evolucion-editar";
        }
        r.setFechaRegistro(f.getFechaRegistro());
        r.setTipoControl(validarTipoControl(f.getTipoControl()));
        aplicarMedidas(r, f);
        r.setFechaCorreccion(LocalDateTime.now(BOGOTA));
        r.setMotivoCorreccion(f.getMotivoCorreccion().trim());
        registros.save(r);
        flash.addFlashAttribute("ok", "Registro corregido con trazabilidad guardada.");
        return "redirect:/mi/evolucion";
    }

    @PostMapping("/sesiones")
    String registrarSesion(@Valid @ModelAttribute("sesionForm") SesionForm f,
        BindingResult result, Authentication auth, Model m, RedirectAttributes flash) {
        Socio s = socioActual(auth);
        AsignacionRutina asig = f.getAsignacionRutinaId() == null ? null
            : asignaciones.findById(f.getAsignacionRutinaId()).orElse(null);
        if (asig == null || !asig.getSocio().getId().equals(s.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Asignación de rutina no válida para tu cuenta.");
        }
        if (result.hasErrors()) {
            cargarDatosPanel(s, m, null, null, f);
            return "mi/evolucion";
        }
        SesionEntrenamiento ses = new SesionEntrenamiento();
        ses.setAsignacionRutina(asig);
        ses.setSocio(s);
        ses.setFechaRealizacion(f.getFechaRealizacion());
        ses.setEstado(validarEstadoSesion(f.getEstado()));
        ses.setObservaciones(limpiar(f.getObservaciones()));
        sesiones.save(ses);

        // Si el socio registró también rendimiento de un ejercicio en la sesión, lo guardamos aparte
        boolean tieneEjercicio = f.getEjercicioRutinaId() != null
            || (f.getNombreEjercicio() != null && !f.getNombreEjercicio().isBlank());
        if (tieneEjercicio && f.getSeriesRealizadas() != null && f.getRepeticionesRealizadas() != null) {
            EjercicioRutina ej = f.getEjercicioRutinaId() == null ? null
                : ejerciciosRutina.findById(f.getEjercicioRutinaId()).orElse(null);
            if (f.getEjercicioRutinaId() != null && (ej == null || !ej.getRutina().getId().equals(asig.getRutina().getId()))) {
                throw new ResponseStatusException(FORBIDDEN, "El ejercicio seleccionado no pertenece a tu rutina asignada.");
            }
            String nombreEj = (f.getNombreEjercicio() != null && !f.getNombreEjercicio().isBlank())
                ? f.getNombreEjercicio().trim()
                : (ej != null ? ej.getNombreEjercicio() : "Ejercicio de rutina");
            RendimientoEjercicio ren = new RendimientoEjercicio();
            ren.setSesion(ses);
            ren.setEjercicioRutina(ej);
            ren.setNombreEjercicio(nombreEj);
            ren.setSeriesRealizadas(f.getSeriesRealizadas());
            ren.setRepeticionesRealizadas(f.getRepeticionesRealizadas());
            ren.setCargaKg(f.getCargaKg());
            ren.setObservaciones(limpiar(f.getObsEjercicio()));
            rendimientos.save(ren);
        }

        flash.addFlashAttribute("ok", "Sesión de entrenamiento registrada en tu historial.");
        return "redirect:/mi/evolucion#entrenamientos";
    }

    @PostMapping("/sesiones/{sesionId}/rendimiento")
    String agregarRendimiento(@PathVariable Long sesionId,
        @RequestParam(required = false) Long ejercicioRutinaId,
        @RequestParam(required = false) String nombreEjercicio,
        @RequestParam Integer seriesRealizadas,
        @RequestParam Integer repeticionesRealizadas,
        @RequestParam(required = false) BigDecimal cargaKg,
        @RequestParam(required = false) String observaciones,
        Authentication auth, RedirectAttributes flash) {
        Socio s = socioActual(auth);
        SesionEntrenamiento ses = sesiones.findById(sesionId).orElseThrow();
        if (!ses.getSocio().getId().equals(s.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "No puedes modificar sesiones de otro socio.");
        }
        if (seriesRealizadas == null || seriesRealizadas < 1 || repeticionesRealizadas == null || repeticionesRealizadas < 1) {
            flash.addFlashAttribute("error", "Series y repeticiones deben ser mayores a cero.");
            return "redirect:/mi/evolucion#entrenamientos";
        }
        EjercicioRutina ej = ejercicioRutinaId == null ? null : ejerciciosRutina.findById(ejercicioRutinaId).orElse(null);
        if (ejercicioRutinaId != null && (ej == null || !ej.getRutina().getId().equals(ses.getAsignacionRutina().getRutina().getId()))) {
            throw new ResponseStatusException(FORBIDDEN, "El ejercicio no pertenece a la rutina de esta sesión.");
        }
        String nombre = (nombreEjercicio != null && !nombreEjercicio.isBlank())
            ? nombreEjercicio.trim()
            : (ej != null ? ej.getNombreEjercicio() : "Ejercicio");
        RendimientoEjercicio ren = new RendimientoEjercicio();
        ren.setSesion(ses);
        ren.setEjercicioRutina(ej);
        ren.setNombreEjercicio(nombre);
        ren.setSeriesRealizadas(seriesRealizadas);
        ren.setRepeticionesRealizadas(repeticionesRealizadas);
        ren.setCargaKg(cargaKg);
        ren.setObservaciones(limpiar(observaciones));
        rendimientos.save(ren);
        flash.addFlashAttribute("ok", "Rendimiento del ejercicio guardado.");
        return "redirect:/mi/evolucion#entrenamientos";
    }

    private void cargarDatosPanel(Socio s, Model m, ObjetivoForm objFormOpt,
        RegistroProgresoForm regFormOpt, SesionForm sesFormOpt) {
        LocalDate hoy = LocalDate.now(BOGOTA);
        ObjetivoFisico obj = objetivos.findFirstBySocioIdAndEstadoOrderByFechaInicioDescIdDesc(s.getId(), "ACTIVO").orElse(null);
        List<RegistroProgreso> cronologico = registros.findBySocioIdOrderByFechaRegistroAscIdAsc(s.getId());
        List<RegistroProgreso> descendente = new ArrayList<>(cronologico);
        Collections.reverse(descendente);

        RegistroProgreso inicial = cronologico.isEmpty() ? null : cronologico.get(0);
        RegistroProgreso actual = cronologico.isEmpty() ? null : cronologico.get(cronologico.size() - 1);
        RegistroProgreso anterior = cronologico.size() >= 2 ? cronologico.get(cronologico.size() - 2) : null;

        // Calendario trimestral basado en registros INICIAL / TRIMESTRAL (controles ADICIONALES no alteran el calendario)
        LocalDate fechaBaseTrimestral = cronologico.stream()
            .filter(r -> !"ADICIONAL".equals(r.getTipoControl()))
            .map(RegistroProgreso::getFechaRegistro)
            .reduce((first, second) -> second)
            .orElse(inicial != null ? inicial.getFechaRegistro() : null);
        LocalDate proximoControl = fechaBaseTrimestral == null ? null : fechaBaseTrimestral.plusMonths(3);
        Long diasParaControl = proximoControl == null ? null : ChronoUnit.DAYS.between(hoy, proximoControl);

        // Series reales desde JPA para Chart.js (sin REST)
        List<String> fechasPeso = new ArrayList<>();
        List<BigDecimal> valoresPeso = new ArrayList<>();
        List<String> fechasMedidas = new ArrayList<>();
        List<BigDecimal> serieCintura = new ArrayList<>();
        List<BigDecimal> serieCadera = new ArrayList<>();
        List<BigDecimal> seriePecho = new ArrayList<>();
        List<BigDecimal> serieBrazo = new ArrayList<>();
        List<BigDecimal> serieMuslo = new ArrayList<>();

        for (RegistroProgreso r : cronologico) {
            if (r.getPesoKg() != null) {
                fechasPeso.add(r.getFechaRegistro().toString());
                valoresPeso.add(r.getPesoKg());
            }
            if (r.getCinturaCm() != null || r.getCaderaCm() != null || r.getPechoCm() != null
                || r.getBrazoCm() != null || r.getMusloCm() != null) {
                fechasMedidas.add(r.getFechaRegistro().toString());
                serieCintura.add(r.getCinturaCm());
                serieCadera.add(r.getCaderaCm());
                seriePecho.add(r.getPechoCm());
                serieBrazo.add(r.getBrazoCm());
                serieMuslo.add(r.getMusloCm());
            }
        }

        // Entrenamientos y rendimiento
        List<AsignacionRutina> asigs = asignaciones.findBySocioIdAndActivoTrueOrderByFechaAsignacionDesc(s.getId());
        List<EjercicioRutina> ejerciciosDisponibles = new ArrayList<>();
        for (AsignacionRutina a : asigs) {
            ejerciciosDisponibles.addAll(ejerciciosRutina.findByRutinaId(a.getRutina().getId()));
        }
        List<SesionEntrenamiento> histSesiones = sesiones.findBySocioIdOrderByFechaRealizacionDescIdDesc(s.getId());
        List<RendimientoEjercicio> histRendimiento = rendimientos.findBySesionSocioIdOrderBySesionFechaRealizacionDescIdDesc(s.getId());
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        long sesionesMes = sesiones.countBySocioIdAndEstadoAndFechaRealizacionBetween(s.getId(), "COMPLETADA", inicioMes, hoy);
        long sesionesTotales = sesiones.countBySocioIdAndEstado(s.getId(), "COMPLETADA");
        int programadasMes = obj != null ? obj.getSesionesProgramadasMes() : 12;

        // Formularios precargados
        ObjetivoForm oForm = objFormOpt != null ? objFormOpt : new ObjetivoForm();
        if (objFormOpt == null && obj != null) {
            oForm.setTipoObjetivo(obj.getTipoObjetivo());
            oForm.setDescripcion(obj.getDescripcion());
            oForm.setValorObjetivo(obj.getValorObjetivo());
            oForm.setUnidad(obj.getUnidad());
            oForm.setFechaInicio(obj.getFechaInicio());
            oForm.setCompartirConEntrenador(obj.isCompartirConEntrenador());
            oForm.setSesionesProgramadasMes(obj.getSesionesProgramadasMes());
        } else if (objFormOpt == null) {
            oForm.setFechaInicio(hoy);
        }

        RegistroProgresoForm rForm = regFormOpt != null ? regFormOpt : new RegistroProgresoForm();
        if (regFormOpt == null) {
            rForm.setFechaRegistro(hoy);
            rForm.setTipoControl(cronologico.isEmpty() ? "INICIAL" : "TRIMESTRAL");
        }

        SesionForm sForm = sesFormOpt != null ? sesFormOpt : new SesionForm();
        if (sesFormOpt == null) {
            sForm.setFechaRealizacion(hoy);
            if (!asigs.isEmpty()) sForm.setAsignacionRutinaId(asigs.get(0).getId());
        }

        m.addAttribute("socio", s);
        m.addAttribute("objetivo", obj);
        m.addAttribute("tiposObjetivo", TipoObjetivo.values());
        m.addAttribute("objetivoForm", oForm);
        m.addAttribute("registroForm", rForm);
        m.addAttribute("sesionForm", sForm);

        m.addAttribute("registroInicial", inicial);
        m.addAttribute("registroActual", actual);
        m.addAttribute("registroAnterior", anterior);
        m.addAttribute("historialRegistros", descendente);
        m.addAttribute("proximoControl", proximoControl);
        m.addAttribute("diasParaControl", diasParaControl);

        m.addAttribute("diffPesoInicial", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getPesoKg(), inicial.getPesoKg()) : null);
        m.addAttribute("diffPesoAnterior", actual != null && anterior != null ? RegistroProgreso.diferencia(actual.getPesoKg(), anterior.getPesoKg()) : null);
        m.addAttribute("diffCintura", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getCinturaCm(), inicial.getCinturaCm()) : null);
        m.addAttribute("diffCadera", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getCaderaCm(), inicial.getCaderaCm()) : null);
        m.addAttribute("diffPecho", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getPechoCm(), inicial.getPechoCm()) : null);
        m.addAttribute("diffBrazo", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getBrazoCm(), inicial.getBrazoCm()) : null);
        m.addAttribute("diffMuslo", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getMusloCm(), inicial.getMusloCm()) : null);

        m.addAttribute("fechasPeso", fechasPeso);
        m.addAttribute("valoresPeso", valoresPeso);
        m.addAttribute("fechasMedidas", fechasMedidas);
        m.addAttribute("serieCintura", serieCintura);
        m.addAttribute("serieCadera", serieCadera);
        m.addAttribute("seriePecho", seriePecho);
        m.addAttribute("serieBrazo", serieBrazo);
        m.addAttribute("serieMuslo", serieMuslo);

        m.addAttribute("asignaciones", asigs);
        m.addAttribute("ejerciciosDisponibles", ejerciciosDisponibles);
        m.addAttribute("sesiones", histSesiones);
        m.addAttribute("rendimientos", histRendimiento);
        m.addAttribute("sesionesMes", sesionesMes);
        m.addAttribute("sesionesTotales", sesionesTotales);
        m.addAttribute("programadasMes", programadasMes);
        m.addAttribute("mensajeNeutral", construirMensajeNeutral(cronologico.size(), sesionesMes));
    }

    private String construirMensajeNeutral(int totalRegistros, long sesionesMes) {
        if (totalRegistros == 0 && sesionesMes == 0) {
            return "Tu espacio está listo. Registra tu punto de partida cuando te sientas cómodo y lleva el seguimiento a tu propio ritmo.";
        }
        if (sesionesMes > 0) {
            return "Llevas " + sesionesMes + " sesión(es) completada(s) este mes. La constancia en tus registros te ayuda a tomar mejores decisiones junto a tu entrenador.";
        }
        return "Tienes " + totalRegistros + " registro(s) en tu historial. Cada control documenta tu proceso de forma objetiva para ajustar tu entrenamiento.";
    }

    private void aplicarMedidas(RegistroProgreso r, RegistroProgresoForm f) {
        r.setPesoKg(f.getPesoKg());
        r.setEstaturaCm(f.getEstaturaCm());
        r.setCinturaCm(f.getCinturaCm());
        r.setCaderaCm(f.getCaderaCm());
        r.setPechoCm(f.getPechoCm());
        r.setBrazoCm(f.getBrazoCm());
        r.setMusloCm(f.getMusloCm());
        r.setObservaciones(limpiar(f.getObservaciones()));
    }

    private String validarTipoControl(String tipo) {
        if ("INICIAL".equals(tipo) || "TRIMESTRAL".equals(tipo) || "ADICIONAL".equals(tipo)) return tipo;
        return "TRIMESTRAL";
    }

    private String validarEstadoSesion(String estado) {
        if ("COMPLETADA".equals(estado) || "PARCIAL".equals(estado) || "PROGRAMADA".equals(estado)) return estado;
        return "COMPLETADA";
    }

    private String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
