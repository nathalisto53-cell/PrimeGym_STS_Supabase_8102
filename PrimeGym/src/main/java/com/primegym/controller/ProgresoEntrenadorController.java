package com.primegym.controller;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import com.primegym.entity.*;
import com.primegym.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/progreso")
public class ProgresoEntrenadorController {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private final UsuarioRepository usuarios;
    private final SocioRepository socios;
    private final AsignacionRutinaRepository asignaciones;
    private final ObjetivoFisicoRepository objetivos;
    private final RegistroProgresoRepository registros;
    private final SesionEntrenamientoRepository sesiones;
    private final RendimientoEjercicioRepository rendimientos;

    public ProgresoEntrenadorController(UsuarioRepository usuarios, SocioRepository socios,
        AsignacionRutinaRepository asignaciones, ObjetivoFisicoRepository objetivos,
        RegistroProgresoRepository registros, SesionEntrenamientoRepository sesiones,
        RendimientoEjercicioRepository rendimientos) {
        this.usuarios = usuarios;
        this.socios = socios;
        this.asignaciones = asignaciones;
        this.objetivos = objetivos;
        this.registros = registros;
        this.sesiones = sesiones;
        this.rendimientos = rendimientos;
    }

    private Entrenador entrenadorActual(Authentication auth) {
        Usuario u = usuarios.findByUsername(auth.getName()).orElseThrow();
        if (u.getEntrenador() == null) {
            throw new ResponseStatusException(FORBIDDEN, "Cuenta sin entrenador vinculado.");
        }
        return u.getEntrenador();
    }

    private Socio validarAccesoAutorizado(Long socioId, Entrenador entrenador) {
        List<Socio> asignados = asignaciones.sociosAsignadosAlEntrenador(entrenador.getId());
        boolean estaAsignado = asignados.stream().anyMatch(s -> s.getId().equals(socioId));
        if (!estaAsignado) {
            throw new ResponseStatusException(FORBIDDEN, "No tienes autorización para consultar socios que no tienes asignados.");
        }
        ObjetivoFisico obj = objetivos.findFirstBySocioIdAndEstadoOrderByFechaInicioDescIdDesc(socioId, "ACTIVO").orElse(null);
        if (obj != null && !obj.isCompartirConEntrenador()) {
            throw new ResponseStatusException(FORBIDDEN, "Este socio no ha autorizado compartir su evolución física con su entrenador.");
        }
        return socios.findById(socioId).orElseThrow();
    }

    @GetMapping
    String lista(Authentication auth, Model m) {
        Entrenador e = entrenadorActual(auth);
        List<Socio> asignados = asignaciones.sociosAsignadosAlEntrenador(e.getId());
        Map<Long, ObjetivoFisico> objPorSocio = new HashMap<>();
        Map<Long, Boolean> autorizadoPorSocio = new HashMap<>();
        Map<Long, RegistroProgreso> ultimoPorSocio = new HashMap<>();
        Map<Long, Long> sesionesPorSocio = new HashMap<>();

        for (Socio s : asignados) {
            ObjetivoFisico obj = objetivos.findFirstBySocioIdAndEstadoOrderByFechaInicioDescIdDesc(s.getId(), "ACTIVO").orElse(null);
            boolean autorizado = (obj == null) || obj.isCompartirConEntrenador();
            autorizadoPorSocio.put(s.getId(), autorizado);
            if (autorizado) {
                if (obj != null) objPorSocio.put(s.getId(), obj);
                List<RegistroProgreso> regs = registros.findBySocioIdOrderByFechaRegistroDescIdDesc(s.getId());
                if (!regs.isEmpty()) ultimoPorSocio.put(s.getId(), regs.get(0));
                sesionesPorSocio.put(s.getId(), sesiones.countBySocioIdAndEstado(s.getId(), "COMPLETADA"));
            }
        }

        m.addAttribute("entrenador", e);
        m.addAttribute("socios", asignados);
        m.addAttribute("objetivoPorSocio", objPorSocio);
        m.addAttribute("autorizadoPorSocio", autorizadoPorSocio);
        m.addAttribute("ultimoPorSocio", ultimoPorSocio);
        m.addAttribute("sesionesPorSocio", sesionesPorSocio);
        return "progreso/list";
    }

    @GetMapping("/socio/{socioId}")
    String detalle(@PathVariable Long socioId, Authentication auth, Model m) {
        Entrenador e = entrenadorActual(auth);
        Socio s = validarAccesoAutorizado(socioId, e);
        LocalDate hoy = LocalDate.now(BOGOTA);

        ObjetivoFisico obj = objetivos.findFirstBySocioIdAndEstadoOrderByFechaInicioDescIdDesc(s.getId(), "ACTIVO").orElse(null);
        List<RegistroProgreso> cronologico = registros.findBySocioIdOrderByFechaRegistroAscIdAsc(s.getId());
        List<RegistroProgreso> descendente = new ArrayList<>(cronologico);
        Collections.reverse(descendente);

        RegistroProgreso inicial = cronologico.isEmpty() ? null : cronologico.get(0);
        RegistroProgreso actual = cronologico.isEmpty() ? null : cronologico.get(cronologico.size() - 1);

        LocalDate fechaBase = cronologico.stream()
            .filter(r -> !"ADICIONAL".equals(r.getTipoControl()))
            .map(RegistroProgreso::getFechaRegistro)
            .reduce((first, second) -> second)
            .orElse(inicial != null ? inicial.getFechaRegistro() : null);

        List<String> fechasPeso = new ArrayList<>();
        List<BigDecimal> valoresPeso = new ArrayList<>();
        for (RegistroProgreso r : cronologico) {
            if (r.getPesoKg() != null) {
                fechasPeso.add(r.getFechaRegistro().toString());
                valoresPeso.add(r.getPesoKg());
            }
        }

        List<AsignacionRutina> rutinasAsignadas = asignaciones.findBySocioIdAndActivoTrueOrderByFechaAsignacionDesc(s.getId())
            .stream()
            .filter(a -> a.getRutina().getEntrenador().getId().equals(e.getId()))
            .toList();

        List<SesionEntrenamiento> histSesiones = sesiones.findBySocioIdOrderByFechaRealizacionDescIdDesc(s.getId());
        List<RendimientoEjercicio> histRendimiento = rendimientos.findBySesionSocioIdOrderBySesionFechaRealizacionDescIdDesc(s.getId());
        long sesionesMes = sesiones.countBySocioIdAndEstadoAndFechaRealizacionBetween(s.getId(), "COMPLETADA", hoy.withDayOfMonth(1), hoy);

        m.addAttribute("entrenador", e);
        m.addAttribute("socio", s);
        m.addAttribute("objetivo", obj);
        m.addAttribute("registroInicial", inicial);
        m.addAttribute("registroActual", actual);
        m.addAttribute("historialRegistros", descendente);
        m.addAttribute("proximoControl", fechaBase == null ? null : fechaBase.plusMonths(3));
        m.addAttribute("diffPesoInicial", actual != null && inicial != null ? RegistroProgreso.diferencia(actual.getPesoKg(), inicial.getPesoKg()) : null);
        m.addAttribute("fechasPeso", fechasPeso);
        m.addAttribute("valoresPeso", valoresPeso);
        m.addAttribute("rutinasAsignadas", rutinasAsignadas);
        m.addAttribute("sesiones", histSesiones);
        m.addAttribute("rendimientos", histRendimiento);
        m.addAttribute("sesionesMes", sesionesMes);
        m.addAttribute("programadasMes", obj != null ? obj.getSesionesProgramadasMes() : 12);
        return "progreso/detalle";
    }

    @PostMapping("/socio/{socioId}/observacion/{registroId}")
    String guardarObservacion(@PathVariable Long socioId, @PathVariable Long registroId,
        @RequestParam String observacionEntrenador, Authentication auth, RedirectAttributes flash) {
        Entrenador e = entrenadorActual(auth);
        Socio s = validarAccesoAutorizado(socioId, e);
        RegistroProgreso r = registros.findById(registroId).orElseThrow();
        if (!r.getSocio().getId().equals(s.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "El registro no pertenece a este socio.");
        }
        r.setObservacionEntrenador(observacionEntrenador == null || observacionEntrenador.isBlank() ? null : observacionEntrenador.trim());
        registros.save(r);
        flash.addFlashAttribute("ok", "Observación del entrenador guardada sin alterar medidas históricas.");
        return "redirect:/progreso/socio/" + socioId;
    }
}
