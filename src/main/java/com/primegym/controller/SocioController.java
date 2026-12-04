package com.primegym.controller;

import com.primegym.entity.Membresia;
import com.primegym.entity.Rol;
import com.primegym.entity.Socio;
import com.primegym.entity.Usuario;
import com.primegym.form.SocioContactoForm;
import com.primegym.form.SocioForm;
import com.primegym.repository.AsignacionRutinaRepository;
import com.primegym.repository.AsistenciaRepository;
import com.primegym.repository.MembresiaRepository;
import com.primegym.repository.ObjetivoFisicoRepository;
import com.primegym.repository.PagoRepository;
import com.primegym.repository.RegistroProgresoRepository;
import com.primegym.repository.RendimientoEjercicioRepository;
import com.primegym.repository.SesionEntrenamientoRepository;
import com.primegym.repository.SocioRepository;
import com.primegym.repository.UsuarioRepository;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/socios")
public class SocioController {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    private final SocioRepository socios;
    private final UsuarioRepository usuarios;
    private final AsignacionRutinaRepository asignaciones;
    private final MembresiaRepository membresias;
    private final PagoRepository pagos;
    private final AsistenciaRepository asistencias;
    private final ObjetivoFisicoRepository objetivos;
    private final RegistroProgresoRepository registrosProgreso;
    private final SesionEntrenamientoRepository sesiones;
    private final RendimientoEjercicioRepository rendimientos;
    private final PasswordEncoder encoder;

    public SocioController(SocioRepository socios, UsuarioRepository usuarios,
        AsignacionRutinaRepository asignaciones, MembresiaRepository membresias,
        PagoRepository pagos, AsistenciaRepository asistencias,
        ObjetivoFisicoRepository objetivos, RegistroProgresoRepository registrosProgreso,
        SesionEntrenamientoRepository sesiones, RendimientoEjercicioRepository rendimientos,
        PasswordEncoder encoder) {
        this.socios = socios;
        this.usuarios = usuarios;
        this.asignaciones = asignaciones;
        this.membresias = membresias;
        this.pagos = pagos;
        this.asistencias = asistencias;
        this.objetivos = objetivos;
        this.registrosProgreso = registrosProgreso;
        this.sesiones = sesiones;
        this.rendimientos = rendimientos;
        this.encoder = encoder;
    }

    // RF05: administrador y recepcion ven todos (con busqueda); entrenador solo los socios que tiene asignados.
    @GetMapping
    public String listar(@RequestParam(required = false) String q, Authentication auth, Model model) {
        boolean esEntrenador = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ENTRENADOR"));
        List<Socio> lista;
        String filtro = q == null ? "" : q.trim();
        if (esEntrenador) {
            Usuario u = usuarios.findByUsername(auth.getName()).orElseThrow();
            lista = u.getEntrenador() == null ? List.of() : asignaciones.sociosAsignadosAlEntrenador(u.getEntrenador().getId());
        } else {
            lista = filtro.isEmpty() ? socios.findAll() : socios.buscarPorTexto(filtro);
        }
        Map<Long, String> estadoMembresia = new HashMap<>();
        if (!esEntrenador) {
            for (Socio s : lista) {
                Membresia ultima = membresias.findBySocioIdOrderByFechaInicioDesc(s.getId()).stream().findFirst().orElse(null);
                estadoMembresia.put(s.getId(), ultima == null ? "SIN MEMBRESÍA" : ultima.getEstadoCalculado());
            }
        }
        model.addAttribute("socios", lista);
        model.addAttribute("estadoMembresia", estadoMembresia);
        model.addAttribute("q", filtro);
        return "socios/list";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new SocioForm());
        model.addAttribute("edicion", false);
        return "socios/form";
    }

    @PostMapping("/guardar")
    @Transactional
    public String guardar(@Valid @ModelAttribute("form") SocioForm f, BindingResult result,
        Model model, RedirectAttributes redirect) {
        if (f.getNumeroDocumento() != null && socios.existsByNumeroDocumento(f.getNumeroDocumento().trim()))
            result.rejectValue("numeroDocumento", "duplicado", "Ese documento ya existe.");

        String username = f.getUsername() == null ? "" : f.getUsername().trim();
        if (username.length() < 3) {
            result.rejectValue("username", "requerido", "Ingresa un nombre de usuario (mínimo 3 caracteres).");
        } else if (usuarios.existsByUsername(username)) {
            result.rejectValue("username", "duplicado", "Ese nombre de usuario ya existe.");
        }

        if (f.getPassword() == null || f.getPassword().length() < 5) {
            result.rejectValue("password", "invalido", "La contraseña debe tener al menos 5 caracteres.");
        }
        if (f.getConfirmarPassword() == null || !f.getConfirmarPassword().equals(f.getPassword())) {
            result.rejectValue("confirmarPassword", "noCoincide", "Las contraseñas no coinciden.");
        }

        if (result.hasErrors()) {
            f.setPassword(null);
            f.setConfirmarPassword(null);
            model.addAttribute("edicion", false);
            return "socios/form";
        }

        Socio socio = new Socio();
        actualizar(socio, f);
        socio.setFechaRegistro(LocalDate.now(BOGOTA));
        socio.setActivo(true);
        socio = socios.save(socio);

        // Crea la cuenta vinculada siempre con rol SOCIO en la misma transaccion (BCrypt)
        Usuario cuenta = new Usuario();
        cuenta.setUsername(username);
        cuenta.setPasswordHash(encoder.encode(f.getPassword()));
        cuenta.setRol(Rol.SOCIO);
        cuenta.setEnabled(true);
        cuenta.setSocio(socio);
        cuenta.setEntrenador(null);
        usuarios.save(cuenta);

        redirect.addFlashAttribute("ok", "Socio registrado y cuenta '" + username + "' habilitada con rol SOCIO para iniciar sesión.");
        return "redirect:/socios";
    }

    // Edicion completa (solo ADMINISTRADOR via SecurityConfig /socios/**)
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        SocioForm f = new SocioForm();
        f.setTipoDocumento(s.getTipoDocumento());
        f.setNumeroDocumento(s.getNumeroDocumento());
        f.setNombres(s.getNombres());
        f.setApellidos(s.getApellidos());
        f.setTelefono(s.getTelefono());
        f.setCorreo(s.getCorreo());
        model.addAttribute("form", f);
        model.addAttribute("edicion", true);
        model.addAttribute("id", id);
        return "socios/form";
    }

    @PostMapping("/actualizar")
    public String actualizarSocio(@RequestParam Long id,
        @Valid @ModelAttribute("form") SocioForm f, BindingResult result, Model model, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        if (f.getNumeroDocumento() != null && !s.getNumeroDocumento().equals(f.getNumeroDocumento().trim())
            && socios.existsByNumeroDocumento(f.getNumeroDocumento().trim()))
            result.rejectValue("numeroDocumento", "duplicado", "Ese documento ya existe.");
        if (result.hasErrors()) {
            model.addAttribute("edicion", true);
            model.addAttribute("id", id);
            return "socios/form";
        }
        actualizar(s, f);
        socios.save(s);
        redirect.addFlashAttribute("ok", "Datos del socio actualizados.");
        return "redirect:/socios";
    }

    // Edicion exclusiva de datos de contacto (telefono y correo) para RECEPCIONISTA y ADMINISTRADOR (CR-03)
    @GetMapping("/contacto/{id}")
    public String editarContacto(@PathVariable Long id, Model model) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        SocioContactoForm f = new SocioContactoForm();
        f.setTelefono(s.getTelefono());
        f.setCorreo(s.getCorreo());
        model.addAttribute("socio", s);
        model.addAttribute("form", f);
        return "socios/contacto";
    }

    @PostMapping("/contacto/actualizar")
    public String actualizarContacto(@RequestParam Long id,
        @Valid @ModelAttribute("form") SocioContactoForm f, BindingResult result,
        Model model, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        if (result.hasErrors()) {
            model.addAttribute("socio", s);
            return "socios/contacto";
        }
        s.setTelefono(f.getTelefono() == null || f.getTelefono().isBlank() ? null : f.getTelefono().trim());
        s.setCorreo(f.getCorreo() == null || f.getCorreo().isBlank() ? null : f.getCorreo().trim());
        socios.save(s);
        redirect.addFlashAttribute("ok", "Datos de contacto de " + s.getNombreCompleto() + " actualizados.");
        return "redirect:/socios";
    }

    @PostMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        s.setActivo(false);
        socios.save(s);
        redirect.addFlashAttribute("ok", "Socio desactivado, historial conservado.");
        return "redirect:/socios";
    }

    @PostMapping("/activar/{id}")
    public String activar(@PathVariable Long id, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        s.setActivo(true);
        socios.save(s);
        redirect.addFlashAttribute("ok", "Socio reactivado correctamente.");
        return "redirect:/socios";
    }

    @PostMapping("/eliminar/{id}")
    @Transactional
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        Socio s = socios.findById(id).orElseThrow(() -> new IllegalArgumentException("Socio inexistente"));
        rendimientos.deleteBySesionSocioId(id);
        sesiones.deleteBySocioId(id);
        registrosProgreso.deleteBySocioId(id);
        objetivos.deleteBySocioId(id);
        asignaciones.deleteBySocioId(id);
        asistencias.deleteBySocioId(id);
        pagos.deleteBySocioId(id);
        membresias.deleteBySocioId(id);
        usuarios.deleteBySocioId(id);
        socios.delete(s);
        redirect.addFlashAttribute("ok", "Socio eliminado permanentemente.");
        return "redirect:/socios";
    }

    private void actualizar(Socio s, SocioForm f) {
        s.setTipoDocumento(f.getTipoDocumento().trim());
        s.setNumeroDocumento(f.getNumeroDocumento().trim());
        s.setNombres(f.getNombres().trim());
        s.setApellidos(f.getApellidos().trim());
        s.setTelefono(f.getTelefono() == null || f.getTelefono().isBlank() ? null : f.getTelefono().trim());
        s.setCorreo(f.getCorreo() == null || f.getCorreo().isBlank() ? null : f.getCorreo().trim());
    }
}
