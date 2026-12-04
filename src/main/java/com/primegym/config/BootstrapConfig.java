package com.primegym.config;

import com.primegym.entity.*;
import com.primegym.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapConfig {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

    // El usuario inicial sólo se crea cuando se definen variables de configuración y no existe.
    @Bean
    CommandLineRunner bootstrapAdmin(UsuarioRepository usuarios, PasswordEncoder encoder,
        @Value("${primegym.bootstrap.username:}") String username,
        @Value("${primegym.bootstrap.password:}") String password) {
        return args -> {
            if (username.isBlank() || password.isBlank()) {
                System.out.println("PrimeGym: configura PRIMEGYM_ADMIN_USERNAME y PRIMEGYM_ADMIN_PASSWORD en el primer inicio.");
                return;
            }
            if (password.length() < 4) throw new IllegalStateException("La clave inicial requiere al menos 4 caracteres.");
            if (usuarios.existsByUsername(username)) return;
            Usuario nuevo = new Usuario();
            nuevo.setUsername(username.trim());
            nuevo.setPasswordHash(encoder.encode(password));
            nuevo.setRol(Rol.ADMINISTRADOR);
            nuevo.setEnabled(true);
            usuarios.save(nuevo);
            System.out.println("PrimeGym: administrador inicial creado (no se imprime la contraseña).");
        };
    }

    // Carga idempotente de biblioteca de ejercicios y escenario demo (solo si primegym.demo.enabled=true).
    @Bean
    CommandLineRunner bootstrapDemo(
        @Value("${primegym.demo.enabled:false}") boolean demoEnabled,
        @Value("${primegym.demo.password:}") String demoPassword,
        EjercicioCatalogoRepository catalogo,
        UsuarioRepository usuarios,
        SocioRepository socios,
        EntrenadorRepository entrenadores,
        PlanRepository planes,
        MembresiaRepository membresias,
        PagoRepository pagos,
        AsistenciaRepository asistencias,
        RutinaRepository rutinas,
        EjercicioRutinaRepository ejerciciosRutina,
        AsignacionRutinaRepository asignaciones,
        ObjetivoFisicoRepository objetivos,
        RegistroProgresoRepository registrosProgreso,
        SesionEntrenamientoRepository sesionesEntrenamiento,
        RendimientoEjercicioRepository rendimientosEjercicio,
        PasswordEncoder encoder) {
        return args -> {
            // Asegura la biblioteca base de 8 ejercicios sin duplicar registros existentes.
            asegurarCatalogoBase(catalogo);

            if (!demoEnabled) return;
            if (demoPassword.isBlank() || demoPassword.length() < 8) {
                throw new IllegalStateException("Para habilitar primegym.demo.enabled=true debes definir PRIMEGYM_DEMO_PASSWORD (mín. 8 caracteres).");
            }

            LocalDate hoy = LocalDate.now(BOGOTA);

            // 1. Socio de demostracion
            Socio socioDemo = socios.findByNumeroDocumento("1000000001").orElseGet(() -> {
                Socio s = new Socio();
                s.setTipoDocumento("CC");
                s.setNumeroDocumento("1000000001");
                s.setNombres("Laura");
                s.setApellidos("Mendoza Demo");
                s.setTelefono("3001234567");
                s.setCorreo("socio.demo@primegym.test");
                s.setFechaRegistro(hoy);
                s.setActivo(true);
                return socios.save(s);
            });

            // 2. Entrenador de demostracion
            Entrenador entrenadorDemo = entrenadores.findByCorreoIgnoreCase("entrenador.demo@primegym.test").orElseGet(() -> {
                Entrenador e = new Entrenador();
                e.setNombres("Carlos");
                e.setApellidos("Ramírez Demo");
                e.setEspecialidad("Fuerza e hipertrofia");
                e.setTelefono("3017654321");
                e.setCorreo("entrenador.demo@primegym.test");
                e.setActivo(true);
                return entrenadores.save(e);
            });

            // 3. Plan mensual activo
            Plan planDemo = planes.findByNombreIgnoreCase("Plan Mensual Oro").orElseGet(() -> {
                Plan p = new Plan();
                p.setNombre("Plan Mensual Oro");
                p.setDescripcion("Acceso completo a zona de pesas, cardio y seguimiento de rutinas durante 30 días.");
                p.setDuracionDias(30);
                p.setPrecio(new BigDecimal("95000.00"));
                p.setActivo(true);
                return planes.save(p);
            });

            // 4. Membresia vigente para el socio demo
            List<Membresia> memsSocio = membresias.findBySocioIdOrderByFechaInicioDesc(socioDemo.getId());
            Membresia membresiaDemo = memsSocio.stream().filter(Membresia::isVigente).findFirst().orElseGet(() -> {
                Membresia m = new Membresia();
                m.setSocio(socioDemo);
                m.setPlan(planDemo);
                m.setFechaInicio(hoy);
                m.setFechaVencimiento(hoy.plusDays(planDemo.getDuracionDias() - 1L));
                m.setEstado("ACTIVA");
                return membresias.save(m);
            });

            // 5. Pago de prueba asociado a la membresia
            if (pagos.findBySocioIdOrderByFechaPagoDesc(socioDemo.getId()).isEmpty()) {
                Pago pago = new Pago();
                pago.setSocio(socioDemo);
                pago.setMembresia(membresiaDemo);
                pago.setFechaPago(hoy);
                pago.setImporte(planDemo.getPrecio());
                pago.setMetodo("TRANSFERENCIA");
                pago.setReferencia("DEMO-PG-001");
                pago.setObservacion("Pago de demostración académica");
                pagos.save(pago);
            }

            // 6. Asistencia valida de hoy
            if (!asistencias.existsBySocioIdAndFecha(socioDemo.getId(), hoy)) {
                Asistencia a = new Asistencia();
                a.setSocio(socioDemo);
                a.setFecha(hoy);
                a.setFechaHora(LocalDateTime.now(BOGOTA));
                a.setObservacion("Ingreso de demostración");
                asistencias.save(a);
            }

            // 7. Rutina demo del entrenador con 5 ejercicios con imagen
            Rutina rutinaDemo = rutinas.findByEntrenadorIdAndNombreIgnoreCase(entrenadorDemo.getId(), "Fuerza Total PrimeGym")
                .orElseGet(() -> {
                    Rutina r = new Rutina();
                    r.setEntrenador(entrenadorDemo);
                    r.setNombre("Fuerza Total PrimeGym");
                    r.setDescripcion("Rutina integral de cuerpo completo enfocada en fuerza funcional, técnica controlada y acondicionamiento.");
                    r.setFechaCreacion(hoy);
                    r.setActivo(true);
                    return rutinas.save(r);
                });

            agregarSiFalta(rutinaDemo, catalogo, ejerciciosRutina, "Sentadilla", 4, 10, 90, "Mantener espalda neutra y bajar hasta paralelo.");
            agregarSiFalta(rutinaDemo, catalogo, ejerciciosRutina, "Press de banca con mancuernas", 4, 10, 75, "Controlar el descenso en 2 segundos.");
            agregarSiFalta(rutinaDemo, catalogo, ejerciciosRutina, "Jalón al pecho", 3, 12, 60, "Evitar balancear el tronco hacia atrás.");
            agregarSiFalta(rutinaDemo, catalogo, ejerciciosRutina, "Plancha abdominal", 3, 45, 45, "45 segundos por serie con abdomen firme.");
            agregarSiFalta(rutinaDemo, catalogo, ejerciciosRutina, "Caminadora", 1, 20, 30, "20 minutos a ritmo moderado para cierre cardiovascular.");

            // 8. Asignacion de la rutina al socio demo
            AsignacionRutina asigDemo = asignaciones.findBySocioIdAndActivoTrueOrderByFechaAsignacionDesc(socioDemo.getId())
                .stream()
                .filter(a -> a.getRutina().getId().equals(rutinaDemo.getId()))
                .findFirst()
                .orElseGet(() -> {
                    AsignacionRutina asig = new AsignacionRutina();
                    asig.setRutina(rutinaDemo);
                    asig.setSocio(socioDemo);
                    asig.setFechaAsignacion(hoy.minusMonths(3));
                    asig.setFechaFin(hoy.plusDays(30));
                    asig.setActivo(true);
                    return asignaciones.save(asig);
                });

            // 9. Objetivo fisico, 4 registros trimestrales y sesiones demo (idempotente)
            if (objetivos.findBySocioIdOrderByFechaInicioDescIdDesc(socioDemo.getId()).isEmpty()) {
                ObjetivoFisico obj = new ObjetivoFisico();
                obj.setSocio(socioDemo);
                obj.setTipoObjetivo(TipoObjetivo.AUMENTAR_MASA_MUSCULAR);
                obj.setDescripcion("Ganar fuerza progresiva en tren inferior y superior manteniendo constancia 3 veces por semana.");
                obj.setValorObjetivo(new BigDecimal("68.00"));
                obj.setUnidad("kg");
                obj.setFechaInicio(hoy.minusMonths(9));
                obj.setEstado("ACTIVO");
                obj.setCompartirConEntrenador(true);
                obj.setSesionesProgramadasMes(12);
                objetivos.save(obj);
            }

            if (registrosProgreso.findBySocioIdOrderByFechaRegistroAscIdAsc(socioDemo.getId()).isEmpty()) {
                crearRegistroDemo(registrosProgreso, socioDemo, hoy.minusMonths(9), "INICIAL",
                    "64.20", "167.0", "76.0", "96.0", "90.0", "29.5", "53.0",
                    "Evaluación inicial al comenzar el programa de fuerza.", "Buen punto de partida; enfocaremos técnica base.");
                crearRegistroDemo(registrosProgreso, socioDemo, hoy.minusMonths(6), "TRIMESTRAL",
                    "65.10", "167.0", "75.2", "96.8", "91.5", "30.4", "54.2",
                    "Primer control trimestral con buena adaptación.", "Se observa constancia en entrenamientos y mejor postura.");
                crearRegistroDemo(registrosProgreso, socioDemo, hoy.minusMonths(3), "TRIMESTRAL",
                    "66.00", "167.0", "74.8", "97.4", "92.8", "31.2", "55.1",
                    "Segundo control trimestral; aumento gradual de cargas.", "Mantener progresión controlada en sentadilla y press.");
                crearRegistroDemo(registrosProgreso, socioDemo, hoy, "TRIMESTRAL",
                    "66.80", "167.0", "74.5", "98.0", "93.6", "32.0", "56.0",
                    "Control trimestral actual con energía estable.", "Excelente adherencia al plan asignado.");
            }

            if (sesionesEntrenamiento.findBySocioIdOrderByFechaRealizacionDescIdDesc(socioDemo.getId()).isEmpty()) {
                List<EjercicioRutina> ejRutina = ejerciciosRutina.findByRutinaId(rutinaDemo.getId());
                EjercicioRutina ejSentadilla = ejRutina.stream().filter(x -> x.getNombreEjercicio().equalsIgnoreCase("Sentadilla")).findFirst().orElse(null);
                EjercicioRutina ejPress = ejRutina.stream().filter(x -> x.getNombreEjercicio().toLowerCase().contains("press")).findFirst().orElse(null);

                crearSesionDemo(sesionesEntrenamiento, rendimientosEjercicio, asigDemo, socioDemo,
                    hoy.minusDays(14), "Sesión completa con buena técnica.",
                    ejSentadilla, "Sentadilla", 4, 10, "40.00",
                    ejPress, "Press de banca con mancuernas", 4, 10, "12.00");
                crearSesionDemo(sesionesEntrenamiento, rendimientosEjercicio, asigDemo, socioDemo,
                    hoy.minusDays(7), "Aumento ligero de carga sin molestias.",
                    ejSentadilla, "Sentadilla", 4, 10, "45.00",
                    ejPress, "Press de banca con mancuernas", 4, 10, "14.00");
                crearSesionDemo(sesionesEntrenamiento, rendimientosEjercicio, asigDemo, socioDemo,
                    hoy.minusDays(2), "Control de tempo y descansos respetados.",
                    ejSentadilla, "Sentadilla", 4, 10, "50.00",
                    ejPress, "Press de banca con mancuernas", 4, 10, "16.00");
            }

            // 10. Cuatro cuentas de demostracion (idempotentes, sin sobrescribir existentes)
            crearUsuarioSiFalta(usuarios, encoder, "demo.admin", demoPassword, Rol.ADMINISTRADOR, null, null);
            crearUsuarioSiFalta(usuarios, encoder, "demo.recepcion", demoPassword, Rol.RECEPCIONISTA, null, null);
            crearUsuarioSiFalta(usuarios, encoder, "demo.entrenador", demoPassword, Rol.ENTRENADOR, null, entrenadorDemo);
            crearUsuarioSiFalta(usuarios, encoder, "demo.socio", demoPassword, Rol.SOCIO, socioDemo, null);

            System.out.println("PrimeGym: escenario de demostración verificado/cargado (demo.admin, demo.recepcion, demo.entrenador, demo.socio).");
        };
    }

    private void crearRegistroDemo(RegistroProgresoRepository repo, Socio socio, LocalDate fecha, String tipo,
        String peso, String estatura, String cintura, String cadera, String pecho, String brazo, String muslo,
        String obs, String obsEntrenador) {
        RegistroProgreso r = new RegistroProgreso();
        r.setSocio(socio);
        r.setFechaRegistro(fecha);
        r.setTipoControl(tipo);
        r.setPesoKg(new BigDecimal(peso));
        r.setEstaturaCm(new BigDecimal(estatura));
        r.setCinturaCm(new BigDecimal(cintura));
        r.setCaderaCm(new BigDecimal(cadera));
        r.setPechoCm(new BigDecimal(pecho));
        r.setBrazoCm(new BigDecimal(brazo));
        r.setMusloCm(new BigDecimal(muslo));
        r.setObservaciones(obs);
        r.setObservacionEntrenador(obsEntrenador);
        repo.save(r);
    }

    private void crearSesionDemo(SesionEntrenamientoRepository sesRepo, RendimientoEjercicioRepository renRepo,
        AsignacionRutina asig, Socio socio, LocalDate fecha, String obs,
        EjercicioRutina ej1, String nom1, int ser1, int rep1, String carga1,
        EjercicioRutina ej2, String nom2, int ser2, int rep2, String carga2) {
        SesionEntrenamiento s = new SesionEntrenamiento();
        s.setAsignacionRutina(asig);
        s.setSocio(socio);
        s.setFechaRealizacion(fecha);
        s.setEstado("COMPLETADA");
        s.setObservaciones(obs);
        s = sesRepo.save(s);

        RendimientoEjercicio r1 = new RendimientoEjercicio();
        r1.setSesion(s);
        r1.setEjercicioRutina(ej1);
        r1.setNombreEjercicio(nom1);
        r1.setSeriesRealizadas(ser1);
        r1.setRepeticionesRealizadas(rep1);
        r1.setCargaKg(new BigDecimal(carga1));
        renRepo.save(r1);

        RendimientoEjercicio r2 = new RendimientoEjercicio();
        r2.setSesion(s);
        r2.setEjercicioRutina(ej2);
        r2.setNombreEjercicio(nom2);
        r2.setSeriesRealizadas(ser2);
        r2.setRepeticionesRealizadas(rep2);
        r2.setCargaKg(new BigDecimal(carga2));
        renRepo.save(r2);
    }

    private void asegurarCatalogoBase(EjercicioCatalogoRepository catalogo) {
        registrarCatalogo(catalogo, "Sentadilla", "Piernas y glúteos", "/img/rutina_sentadilla.jpg", "/video/sentadilla.mp4",
            "Coloca los pies al ancho de los hombros, activa el abdomen, desciende llevando la cadera atrás manteniendo la espalda neutra y empuja con los talones al subir.", 90);
        registrarCatalogo(catalogo, "Press de banca con mancuernas", "Pecho y tríceps", "/img/rutina_press_mancuernas.webp", "/video/press_mancuernas.mp4",
            "Apoya escápulas y pies con firmeza, desciende las mancuernas controladamente a la altura del pecho con codos a 45° y empuja arriba sin bloquear bruscamente.", 75);
        registrarCatalogo(catalogo, "Peso muerto", "Espalda baja e isquiotibiales", "/img/rutina_peso_muerto.jpg", "/video/peso_muerto.mp4",
            "Mantén la barra pegada a las tibias, espalda recta y pecho alto; extiende cadera y rodillas simultáneamente empujando el suelo y controla el descenso.", 120);
        registrarCatalogo(catalogo, "Remo sentado", "Espalda media y bíceps", "/img/rutina_remo_sentado.jpg", "/video/remo_sentado.mp4",
            "Con el torso erguido y el core firme, lleva el agarre hacia el abdomen juntando las escápulas al final del recorrido y regresa de forma controlada.", 60);
        registrarCatalogo(catalogo, "Jalón al pecho", "Dorsales y espalda alta", "/img/rutina_jalon_pecho.webp", "/video/jalon_pecho.mp4",
            "Toma la barra ligeramente más abierta que los hombros, inclina levemente el torso y tracciona la barra hacia la parte superior del pecho bajando los codos.", 60);
        registrarCatalogo(catalogo, "Plancha abdominal", "Core y abdomen", "/img/rutina_plancha.webp", "/video/plancha.mp4",
            "Apoya antebrazos debajo de los hombros, alinea cabeza, espalda y talones, contrae glúteos y abdomen evitando que la zona lumbar se arquee.", 45);
        registrarCatalogo(catalogo, "Curl de bíceps", "Bíceps y antebrazos", "/img/rutina_curl_biceps.jpg", "/video/curl_biceps.mp4",
            "Mantén los codos pegados al costado del torso, flexiona los brazos elevando las mancuernas sin balancear la espalda y desciende lentamente.", 45);
        registrarCatalogo(catalogo, "Caminadora", "Cardiovascular", "/img/rutina_caminadora.webp", "/video/caminadora.mp4",
            "Mantén postura erguida, mirada al frente y zancada constante; ajusta velocidad e inclinación según la intensidad indicada por tu entrenador.", 30);
    }

    private void registrarCatalogo(EjercicioCatalogoRepository repo, String nombre, String grupo,
        String imagenUrl, String videoUrl, String instrucciones, int descanso) {
        var existente = repo.findByNombreIgnoreCase(nombre);
        if (existente.isPresent()) {
            EjercicioCatalogo c = existente.get();
            // Completa video_url solo si estaba vacio; nunca sobrescribe rutas personalizadas.
            if ((c.getVideoUrl() == null || c.getVideoUrl().isBlank()) && videoUrl != null) {
                c.setVideoUrl(videoUrl);
                repo.save(c);
            }
            return;
        }
        EjercicioCatalogo c = new EjercicioCatalogo();
        c.setNombre(nombre);
        c.setGrupoMuscular(grupo);
        c.setImagenUrl(imagenUrl);
        c.setVideoUrl(videoUrl);
        c.setInstrucciones(instrucciones);
        c.setDescansoSugeridoSegundos(descanso);
        c.setActivo(true);
        repo.save(c);
    }

    private void agregarSiFalta(Rutina rutina, EjercicioCatalogoRepository catalogo,
        EjercicioRutinaRepository repo, String nombre, int series, int reps, int descanso, String obs) {
        if (repo.existsByRutinaIdAndNombreEjercicioIgnoreCase(rutina.getId(), nombre)) return;
        EjercicioCatalogo cat = catalogo.findByNombreIgnoreCase(nombre).orElse(null);
        EjercicioRutina er = new EjercicioRutina();
        er.setRutina(rutina);
        er.setCatalogo(cat);
        er.setNombreEjercicio(cat != null ? cat.getNombre() : nombre);
        er.setGrupoMuscular(cat != null ? cat.getGrupoMuscular() : "General");
        er.setImagenUrl(cat != null ? cat.getImagenUrl() : null);
        er.setVideoUrl(cat != null ? cat.getVideoUrl() : null);
        er.setInstrucciones(cat != null ? cat.getInstrucciones() : null);
        er.setSeries(series);
        er.setRepeticiones(reps);
        er.setDescansoSegundos(descanso);
        er.setObservaciones(obs);
        repo.save(er);
    }

    private void crearUsuarioSiFalta(UsuarioRepository usuarios, PasswordEncoder encoder,
        String username, String rawPassword, Rol rol, Socio socio, Entrenador entrenador) {
        if (usuarios.existsByUsername(username)) return;
        if (socio != null && usuarios.existsBySocioId(socio.getId())) return;
        if (entrenador != null && usuarios.existsByEntrenadorId(entrenador.getId())) return;
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRol(rol);
        u.setEnabled(true);
        u.setSocio(socio);
        u.setEntrenador(entrenador);
        usuarios.save(u);
    }
}
