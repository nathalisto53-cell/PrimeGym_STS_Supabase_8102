package com.primegym.controller;

import com.primegym.form.*;
import com.primegym.entity.*;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Controller
@RequestMapping("/rutinas")
public class RutinaController {
    private final RutinaRepository rutinas;
    private final EjercicioRutinaRepository ejercicios;
    private final EjercicioCatalogoRepository catalogo;
    private final AsignacionRutinaRepository asignaciones;
    private final SocioRepository socios;
    private final EntrenadorRepository entrenadores;
    private final UsuarioRepository usuarios;

    public RutinaController(RutinaRepository rutinas, EjercicioRutinaRepository ejercicios,
        EjercicioCatalogoRepository catalogo, AsignacionRutinaRepository asignaciones,
        SocioRepository socios, EntrenadorRepository entrenadores, UsuarioRepository usuarios) {
        this.rutinas = rutinas;
        this.ejercicios = ejercicios;
        this.catalogo = catalogo;
        this.asignaciones = asignaciones;
        this.socios = socios;
        this.entrenadores = entrenadores;
        this.usuarios = usuarios;
    }

    private Usuario actual(Authentication auth) {
        return usuarios.findByUsername(auth.getName()).orElseThrow();
    }

    private Rutina propia(Long id, Authentication auth) {
        Rutina r = rutinas.findById(id).orElseThrow();
        Usuario u = actual(auth);
        if (u.getRol() == Rol.ENTRENADOR && (u.getEntrenador() == null || !r.getEntrenador().getId().equals(u.getEntrenador().getId())))
            throw new ResponseStatusException(FORBIDDEN, "Rutina de otro entrenador");
        return r;
    }

    @GetMapping
    String lista(Authentication auth, Model m) {
        Usuario u = actual(auth);
        List<Rutina> lista = u.getRol() == Rol.ADMINISTRADOR
            ? rutinas.findAllByOrderByFechaCreacionDesc()
            : (u.getEntrenador() == null ? List.of() : rutinas.findByEntrenadorIdOrderByFechaCreacionDesc(u.getEntrenador().getId()));
        Map<Long, List<EjercicioRutina>> porRutina = new HashMap<>();
        for (Rutina r : lista) {
            porRutina.put(r.getId(), ejercicios.findByRutinaId(r.getId()));
        }
        m.addAttribute("rutinas", lista);
        m.addAttribute("ejerciciosPorRutina", porRutina);
        m.addAttribute("biblioteca", catalogo.findByActivoTrueOrderByGrupoMuscularAscNombreAsc());
        return "rutinas/list";
    }

    @GetMapping("/nueva")
    String nueva(Model m, Authentication auth) {
        m.addAttribute("form", new RutinaForm());
        m.addAttribute("entrenadores", entrenadores.findByActivoTrueOrderByApellidosAscNombresAsc());
        m.addAttribute("esAdmin", actual(auth).getRol() == Rol.ADMINISTRADOR);
        return "rutinas/form";
    }

    @PostMapping("/guardar")
    String guardar(@Valid @ModelAttribute("form") RutinaForm f, BindingResult result,
        Authentication auth, Model m, RedirectAttributes flash) {
        Usuario u = actual(auth);
        Entrenador e = u.getRol() == Rol.ENTRENADOR ? u.getEntrenador()
            : (f.getEntrenadorId() == null ? null : entrenadores.findById(f.getEntrenadorId()).orElse(null));
        if (e == null || !e.isActivo()) result.reject("entrenador", "Debe existir un entrenador activo.");
        if (result.hasErrors()) {
            m.addAttribute("entrenadores", entrenadores.findByActivoTrueOrderByApellidosAscNombresAsc());
            m.addAttribute("esAdmin", u.getRol() == Rol.ADMINISTRADOR);
            return "rutinas/form";
        }
        Rutina r = new Rutina();
        r.setEntrenador(e);
        r.setNombre(f.getNombre());
        r.setDescripcion(f.getDescripcion());
        r.setFechaCreacion(LocalDate.now(java.time.ZoneId.of("America/Bogota")));
        r.setActivo(true);
        rutinas.save(r);
        flash.addFlashAttribute("ok", "Rutina creada. Añade ejercicios desde la biblioteca o personalizados.");
        return "redirect:/rutinas/ejercicios/" + r.getId();
    }

    @GetMapping("/ejercicios/{id}")
    String ejercicios(@PathVariable Long id, Authentication auth, Model m) {
        Rutina r = propia(id, auth);
        m.addAttribute("rutina", r);
        m.addAttribute("ejercicios", ejercicios.findByRutinaId(r.getId()));
        m.addAttribute("catalogo", catalogo.findByActivoTrueOrderByGrupoMuscularAscNombreAsc());
        m.addAttribute("form", new EjercicioForm());
        return "rutinas/ejercicios";
    }

    @PostMapping("/ejercicios/{id}")
    String ejercicioNuevo(@PathVariable Long id, @Valid @ModelAttribute("form") EjercicioForm f,
        BindingResult result, Authentication auth, Model m, RedirectAttributes flash) {
        Rutina r = propia(id, auth);
        EjercicioCatalogo cat = f.getCatalogoId() == null ? null : catalogo.findById(f.getCatalogoId()).orElse(null);
        String nombre = f.getNombreEjercicio() == null ? "" : f.getNombreEjercicio().trim();
        if (cat != null && nombre.isEmpty()) nombre = cat.getNombre();
        if (nombre.isEmpty()) {
            result.rejectValue("nombreEjercicio", "requerido", "Selecciona un ejercicio de la biblioteca o escribe su nombre.");
        } else if (ejercicios.existsByRutinaIdAndNombreEjercicioIgnoreCase(r.getId(), nombre)) {
            result.rejectValue("nombreEjercicio", "duplicado", "Ese ejercicio ya está incluido en esta rutina.");
        }
        if (result.hasErrors()) {
            m.addAttribute("rutina", r);
            m.addAttribute("ejercicios", ejercicios.findByRutinaId(id));
            m.addAttribute("catalogo", catalogo.findByActivoTrueOrderByGrupoMuscularAscNombreAsc());
            return "rutinas/ejercicios";
        }
        EjercicioRutina e = new EjercicioRutina();
        e.setRutina(r);
        e.setCatalogo(cat);
        e.setNombreEjercicio(nombre);
        e.setGrupoMuscular(textoOFallback(f.getGrupoMuscular(), cat != null ? cat.getGrupoMuscular() : "General"));
        e.setImagenUrl(textoOFallback(f.getImagenUrl(), cat != null ? cat.getImagenUrl() : null));
        e.setVideoUrl(textoOFallback(f.getVideoUrl(), cat != null ? cat.getVideoUrl() : null));
        e.setInstrucciones(textoOFallback(f.getInstrucciones(), cat != null ? cat.getInstrucciones() : null));
        e.setSeries(f.getSeries());
        e.setRepeticiones(f.getRepeticiones());
        e.setDescansoSegundos(f.getDescansoSegundos() != null ? f.getDescansoSegundos()
            : (cat != null ? cat.getDescansoSugeridoSegundos() : 60));
        e.setObservaciones(f.getObservaciones() != null && !f.getObservaciones().isBlank() ? f.getObservaciones().trim() : null);
        ejercicios.save(e);
        flash.addFlashAttribute("ok", "Ejercicio agregado a la rutina.");
        return "redirect:/rutinas/ejercicios/" + id;
    }

    @PostMapping("/ejercicios/{rutinaId}/eliminar/{ejercicioId}")
    String eliminarEjercicio(@PathVariable Long rutinaId, @PathVariable Long ejercicioId,
        Authentication auth, RedirectAttributes flash) {
        Rutina r = propia(rutinaId, auth);
        EjercicioRutina er = ejercicios.findById(ejercicioId).orElseThrow();
        if (!er.getRutina().getId().equals(r.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Ejercicio no pertenece a esta rutina");
        }
        ejercicios.delete(er);
        flash.addFlashAttribute("ok", "Ejercicio retirado de la rutina.");
        return "redirect:/rutinas/ejercicios/" + rutinaId;
    }

    @GetMapping("/asignar/{id}")
    String asignar(@PathVariable Long id, Authentication auth, Model m) {
        m.addAttribute("rutina", propia(id, auth));
        m.addAttribute("form", new AsignacionForm());
        m.addAttribute("socios", socios.findByActivoTrueOrderByApellidosAscNombresAsc());
        return "rutinas/asignar";
    }

    @PostMapping("/asignar")
    String guardarAsignacion(@RequestParam("rutinaId") Long id,
        @Valid @ModelAttribute("form") AsignacionForm f, BindingResult result,
        Authentication auth, Model m, RedirectAttributes flash) {
        Rutina r = propia(id, auth);
        Socio s = f.getSocioId() == null ? null : socios.findById(f.getSocioId()).orElse(null);
        if (s == null || !s.isActivo()) result.rejectValue("socioId", "invalido", "Selecciona un socio activo.");
        if (f.getFechaFin() != null && f.getFechaFin().isBefore(LocalDate.now()))
            result.rejectValue("fechaFin", "invalido", "La fecha final no puede ser pasada.");
        if (s != null && asignaciones.existsByRutinaIdAndSocioIdAndActivoTrue(id, s.getId()))
            result.rejectValue("socioId", "duplicado", "Esta rutina ya está asignada a ese socio.");
        if (result.hasErrors()) {
            m.addAttribute("rutina", r);
            m.addAttribute("socios", socios.findByActivoTrueOrderByApellidosAscNombresAsc());
            return "rutinas/asignar";
        }
        AsignacionRutina a = new AsignacionRutina();
        a.setRutina(r);
        a.setSocio(s);
        a.setFechaAsignacion(LocalDate.now());
        a.setFechaFin(f.getFechaFin());
        a.setActivo(true);
        asignaciones.save(a);
        flash.addFlashAttribute("ok", "Rutina asignada al socio.");
        return "redirect:/rutinas";
    }

    private String textoOFallback(String valor, String fallback) {
        if (valor != null && !valor.isBlank()) return valor.trim();
        return fallback != null && !fallback.isBlank() ? fallback : null;
    }
}
