package com.primegym.controller;

import com.primegym.form.UsuarioForm;
import com.primegym.entity.*;
import com.primegym.repository.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioRepository usuarios;
    private final SocioRepository socios;
    private final EntrenadorRepository entrenadores;
    private final PasswordEncoder encoder;
    public UsuarioController(UsuarioRepository usuarios,SocioRepository socios,EntrenadorRepository entrenadores,PasswordEncoder encoder){
        this.usuarios=usuarios;this.socios=socios;this.entrenadores=entrenadores;this.encoder=encoder;
    }
    @GetMapping String lista(Model m){m.addAttribute("usuarios",usuarios.findAll());return "usuarios/list";}
    @GetMapping("/nuevo") String nuevo(Model m){m.addAttribute("form",new UsuarioForm());m.addAttribute("edicion",false);opciones(m);return "usuarios/form";}
    private void opciones(Model m){m.addAttribute("roles",Rol.values());m.addAttribute("socios",socios.findByActivoTrueOrderByApellidosAscNombresAsc());m.addAttribute("entrenadores",entrenadores.findByActivoTrueOrderByApellidosAscNombresAsc());}

    @PostMapping("/guardar") String guardar(@Valid @ModelAttribute("form") UsuarioForm f,BindingResult result,Model m,RedirectAttributes flash){
        String username = f.getUsername() == null ? "" : f.getUsername().trim();
        if(!username.isEmpty() && usuarios.existsByUsername(username))
            result.rejectValue("username","duplicado","Ese usuario ya existe.");
        if(f.getPassword()==null || f.getPassword().length()<5)
            result.rejectValue("password","invalido","La contraseña debe tener al menos 5 caracteres.");
        validarVinculos(f, null, result);
        if(result.hasErrors()){m.addAttribute("edicion",false);opciones(m);return "usuarios/form";}
        Usuario u=new Usuario();
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(f.getPassword()));
        u.setRol(f.getRol());
        u.setEnabled(true);
        aplicarVinculos(u, f);
        usuarios.save(u);
        flash.addFlashAttribute("ok","Cuenta creada con permisos de "+f.getRol().name()+".");
        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}") String editar(@PathVariable Long id,Model m){
        Usuario u=usuarios.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario inexistente"));
        UsuarioForm f=new UsuarioForm();
        f.setUsername(u.getUsername());
        f.setRol(u.getRol());
        if(u.getSocio()!=null) f.setSocioId(u.getSocio().getId());
        if(u.getEntrenador()!=null) f.setEntrenadorId(u.getEntrenador().getId());
        m.addAttribute("form",f);
        m.addAttribute("edicion",true);
        m.addAttribute("id",id);
        opciones(m);
        return "usuarios/form";
    }

    @PostMapping("/actualizar") String actualizar(@RequestParam Long id,@Valid @ModelAttribute("form") UsuarioForm f,
        BindingResult result,Authentication auth,Model m,RedirectAttributes flash){
        Usuario u=usuarios.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario inexistente"));
        String username = f.getUsername() == null ? "" : f.getUsername().trim();
        boolean esPropia = u.getUsername().equals(auth.getName());
        if(esPropia && !u.getUsername().equals(username))
            result.rejectValue("username","propio","No puedes cambiar el nombre de tu propia sesión activa.");
        if(esPropia && f.getRol()!=Rol.ADMINISTRADOR)
            result.rejectValue("rol","propio","No puedes quitarte el rol de ADMINISTRADOR en tu propia sesión.");
        if(!username.isEmpty() && !u.getUsername().equals(username) && usuarios.existsByUsername(username))
            result.rejectValue("username","duplicado","Ese usuario ya existe.");
        if(f.getPassword()!=null && !f.getPassword().isBlank() && f.getPassword().length()<5)
            result.rejectValue("password","invalido","Si cambias la contraseña, debe tener al menos 5 caracteres.");
        validarVinculos(f, id, result);
        if(result.hasErrors()){m.addAttribute("edicion",true);m.addAttribute("id",id);opciones(m);return "usuarios/form";}
        u.setUsername(username);
        if(f.getPassword()!=null && !f.getPassword().isBlank()) u.setPasswordHash(encoder.encode(f.getPassword()));
        u.setRol(f.getRol());
        aplicarVinculos(u, f);
        usuarios.save(u);
        flash.addFlashAttribute("ok","Usuario actualizado correctamente.");
        return "redirect:/usuarios";
    }

    @PostMapping("/estado/{id}") String estado(@PathVariable Long id,Authentication auth,RedirectAttributes flash){
        Usuario u=usuarios.findById(id).orElseThrow();
        if (u.getUsername().equals(auth.getName()) && u.isEnabled()) {
            flash.addFlashAttribute("error","No puedes bloquear tu propia sesión administrativa.");
            return "redirect:/usuarios";
        }
        u.setEnabled(!u.isEnabled());usuarios.save(u);
        flash.addFlashAttribute("ok","Acceso del usuario actualizado.");return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}") String eliminar(@PathVariable Long id,Authentication auth,RedirectAttributes flash){
        Usuario u=usuarios.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario inexistente"));
        if (u.getUsername().equals(auth.getName())) {
            flash.addFlashAttribute("error","No puedes eliminar tu propia cuenta administrativa.");
            return "redirect:/usuarios";
        }
        usuarios.delete(u);
        flash.addFlashAttribute("ok","Usuario eliminado correctamente.");
        return "redirect:/usuarios";
    }

    private void validarVinculos(UsuarioForm f, Long idActual, BindingResult result){
        if(f.getRol()==Rol.SOCIO && f.getSocioId()!=null){
            if(socios.findById(f.getSocioId()).filter(Socio::isActivo).isEmpty())
                result.rejectValue("socioId","invalido","El socio seleccionado no está activo.");
            else if(idActual==null ? usuarios.existsBySocioId(f.getSocioId()) : usuarios.existsBySocioIdAndIdNot(f.getSocioId(), idActual))
                result.rejectValue("socioId","duplicado","Ese socio ya tiene una cuenta vinculada.");
        }
        if(f.getRol()==Rol.ENTRENADOR && f.getEntrenadorId()!=null){
            if(entrenadores.findById(f.getEntrenadorId()).filter(Entrenador::isActivo).isEmpty())
                result.rejectValue("entrenadorId","invalido","El entrenador seleccionado no está activo.");
            else if(idActual==null ? usuarios.existsByEntrenadorId(f.getEntrenadorId()) : usuarios.existsByEntrenadorIdAndIdNot(f.getEntrenadorId(), idActual))
                result.rejectValue("entrenadorId","duplicado","Ese entrenador ya tiene una cuenta vinculada.");
        }
    }

    private void aplicarVinculos(Usuario u, UsuarioForm f){
        if(f.getRol()==Rol.SOCIO){
            if(f.getSocioId()!=null){
                u.setSocio(socios.findById(f.getSocioId()).orElseThrow());
            } else if(u.getSocio()==null){
                u.setSocio(crearSocioAutomatico(u.getUsername()));
            }
            u.setEntrenador(null);
        } else if(f.getRol()==Rol.ENTRENADOR){
            if(f.getEntrenadorId()!=null){
                u.setEntrenador(entrenadores.findById(f.getEntrenadorId()).orElseThrow());
            } else if(u.getEntrenador()==null){
                u.setEntrenador(crearEntrenadorAutomatico(u.getUsername()));
            }
            u.setSocio(null);
        } else {
            u.setSocio(null);
            u.setEntrenador(null);
        }
    }

    private Socio crearSocioAutomatico(String username){
        String[] partes = separarNombre(username);
        Socio s = new Socio();
        s.setTipoDocumento("CC");
        s.setNumeroDocumento("AUTO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        s.setNombres(partes[0]);
        s.setApellidos(partes[1]);
        s.setFechaRegistro(LocalDate.now(ZoneId.of("America/Bogota")));
        s.setActivo(true);
        return socios.save(s);
    }

    private Entrenador crearEntrenadorAutomatico(String username){
        String[] partes = separarNombre(username);
        Entrenador e = new Entrenador();
        e.setNombres(partes[0]);
        e.setApellidos(partes[1]);
        e.setEspecialidad("Entrenamiento general");
        e.setActivo(true);
        return entrenadores.save(e);
    }

    private String[] separarNombre(String username){
        String limpio = username == null ? "Usuario" : username.trim();
        int idx = limpio.indexOf(' ');
        if(idx > 0 && idx < limpio.length() - 1){
            return new String[]{limpio.substring(0, idx).trim(), limpio.substring(idx + 1).trim()};
        }
        return new String[]{limpio, "PrimeGym"};
    }
}
