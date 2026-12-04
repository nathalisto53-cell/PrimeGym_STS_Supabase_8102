package com.primegym.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.primegym.controller.*;
import com.primegym.entity.*;
import com.primegym.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de seguridad Spring Security + MockMvc para el rol RECEPCIONISTA (sin H2).
 */
@WebMvcTest(controllers = {
    AuthController.class, DashboardController.class, SocioController.class,
    MembresiaController.class, PagoController.class, AsistenciaController.class,
    PlanController.class, UsuarioController.class, EntrenadorController.class,
    RutinaController.class, ProgresoEntrenadorController.class, EvolucionController.class
})
@Import(SecurityConfig.class)
class RecepcionistaSecurityMockMvcTest {

    @Autowired private MockMvc mvc;
    @Autowired private PasswordEncoder passwordEncoder;

    @MockitoBean private DataSource dataSource;
    @MockitoBean private UsuarioRepository usuarios;
    @MockitoBean private SocioRepository socios;
    @MockitoBean private EntrenadorRepository entrenadores;
    @MockitoBean private PlanRepository planes;
    @MockitoBean private MembresiaRepository membresias;
    @MockitoBean private PagoRepository pagos;
    @MockitoBean private AsistenciaRepository asistencias;
    @MockitoBean private RutinaRepository rutinas;
    @MockitoBean private EjercicioRutinaRepository ejerciciosRutina;
    @MockitoBean private EjercicioCatalogoRepository catalogo;
    @MockitoBean private AsignacionRutinaRepository asignaciones;
    @MockitoBean private ObjetivoFisicoRepository objetivos;
    @MockitoBean private RegistroProgresoRepository registrosProgreso;
    @MockitoBean private SesionEntrenamientoRepository sesiones;
    @MockitoBean private RendimientoEjercicioRepository rendimientos;

    private Socio socioDemo;

    @BeforeEach
    void setup() {
        Usuario uRec = new Usuario();
        uRec.setId(2L);
        uRec.setUsername("demo.recepcion");
        uRec.setRol(Rol.RECEPCIONISTA);
        uRec.setEnabled(true);
        when(usuarios.findByUsername("demo.recepcion")).thenReturn(Optional.of(uRec));

        socioDemo = new Socio();
        socioDemo.setId(10L);
        socioDemo.setTipoDocumento("CC");
        socioDemo.setNumeroDocumento("1000000001");
        socioDemo.setNombres("Laura");
        socioDemo.setApellidos("Mendoza");
        socioDemo.setTelefono("3001112233");
        socioDemo.setCorreo("laura@primegym.test");
        socioDemo.setFechaRegistro(LocalDate.now());
        socioDemo.setActivo(true);

        when(socios.findAll()).thenReturn(List.of(socioDemo));
        when(socios.findById(10L)).thenReturn(Optional.of(socioDemo));
        when(socios.findByActivoTrueOrderByApellidosAscNombresAsc()).thenReturn(List.of(socioDemo));
        when(pagos.sumarImporteEntre(any(), any())).thenReturn(BigDecimal.ZERO);
        when(membresias.findBySocioIdOrderByFechaInicioDesc(10L)).thenReturn(List.of());
    }

    @Test
    @WithMockUser(username = "demo.recepcion", roles = "RECEPCIONISTA")
    void recepcionistaAccedeASusModulosAutorizados() throws Exception {
        mvc.perform(get("/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/socios")).andExpect(status().isOk());
        mvc.perform(get("/socios/nuevo")).andExpect(status().isOk());
        mvc.perform(get("/socios/contacto/10")).andExpect(status().isOk());
        mvc.perform(get("/planes")).andExpect(status().isOk());
        mvc.perform(get("/membresias")).andExpect(status().isOk());
        mvc.perform(get("/pagos")).andExpect(status().isOk());
        mvc.perform(get("/asistencias")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "demo.recepcion", roles = "RECEPCIONISTA")
    void recepcionistaPuedeActualizarSoloContactoConCsrf() throws Exception {
        mvc.perform(post("/socios/contacto/actualizar")
                .with(csrf())
                .param("id", "10")
                .param("telefono", "3112223344")
                .param("correo", "nuevo@primegym.test"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/socios"));
    }

    @Test
    @WithMockUser(username = "demo.recepcion", roles = "RECEPCIONISTA")
    void recepcionistaNoPuedeAccederAFuncionesAdministrativasNiPrivadas() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
        mvc.perform(post("/usuarios/guardar").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/entrenadores")).andExpect(status().isForbidden());
        mvc.perform(get("/planes/nuevo")).andExpect(status().isForbidden());
        mvc.perform(post("/planes/guardar").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/socios/editar/10")).andExpect(status().isForbidden());
        mvc.perform(post("/socios/desactivar/10").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/socios/activar/10").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/socios/eliminar/10").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/membresias/editar/1")).andExpect(status().isForbidden());
        mvc.perform(get("/pagos/editar/1")).andExpect(status().isForbidden());
        mvc.perform(get("/asistencias/editar/1")).andExpect(status().isForbidden());
        mvc.perform(get("/entrenadores/editar/1")).andExpect(status().isForbidden());
        mvc.perform(get("/rutinas")).andExpect(status().isForbidden());
        mvc.perform(get("/progreso")).andExpect(status().isForbidden());
        mvc.perform(get("/mi/evolucion")).andExpect(status().isForbidden());
        mvc.perform(get("/mi/rutinas")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "demo.recepcion", roles = "RECEPCIONISTA")
    void postSinCsrfEsRechazado() throws Exception {
        mvc.perform(post("/socios/contacto/actualizar")
                .param("id", "10")
                .param("telefono", "3112223344"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "demo.recepcion", roles = "RECEPCIONISTA")
    void recepcionistaRegistraSocioConCuentaBcryptYRolSocioFijo() throws Exception {
        when(socios.existsByNumeroDocumento("1099887766")).thenReturn(false);
        when(usuarios.existsByUsername("nuevo.socio")).thenReturn(false);
        when(socios.save(any(Socio.class))).thenAnswer(inv -> {
            Socio s = inv.getArgument(0);
            s.setId(55L);
            return s;
        });

        mvc.perform(post("/socios/guardar")
                .with(csrf())
                .param("tipoDocumento", "CC")
                .param("numeroDocumento", "1099887766")
                .param("nombres", "Camila")
                .param("apellidos", "Gómez")
                .param("telefono", "3120001122")
                .param("correo", "camila@primegym.test")
                .param("username", "nuevo.socio")
                .param("password", "ClaveSocio2026")
                .param("confirmarPassword", "ClaveSocio2026")
                // Intento de escalacion de privilegio ignorado por el controlador
                .param("rol", "ADMINISTRADOR"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/socios"));

        ArgumentCaptor<Usuario> cap = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(cap.capture());
        Usuario creado = cap.getValue();
        assertEquals("nuevo.socio", creado.getUsername());
        assertEquals(Rol.SOCIO, creado.getRol());
        assertTrue(creado.isEnabled());
        assertNotNull(creado.getSocio());
        assertEquals(55L, creado.getSocio().getId());
        assertNotEquals("ClaveSocio2026", creado.getPasswordHash());
        assertTrue(passwordEncoder.matches("ClaveSocio2026", creado.getPasswordHash()));
    }

    @Test
    @WithMockUser(username = "demo.recepcion", roles = "RECEPCIONISTA")
    void rechazaDocumentoOUsuarioDuplicadoYClavesDistintas() throws Exception {
        when(socios.existsByNumeroDocumento("1000000001")).thenReturn(true);
        when(usuarios.existsByUsername("demo.socio")).thenReturn(true);

        mvc.perform(post("/socios/guardar")
                .with(csrf())
                .param("tipoDocumento", "CC")
                .param("numeroDocumento", "1000000001")
                .param("nombres", "Duplicado")
                .param("apellidos", "Test")
                .param("username", "demo.socio")
                .param("password", "Clave123")
                .param("confirmarPassword", "OtraClave"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("form", "numeroDocumento", "username", "confirmarPassword"));

        verify(socios, never()).save(any());
        verify(usuarios, never()).save(any());
    }
}
