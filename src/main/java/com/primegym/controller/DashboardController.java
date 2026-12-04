package com.primegym.controller;

import com.primegym.entity.*;
import com.primegym.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {
    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final DateTimeFormatter MES_FMT = DateTimeFormatter.ofPattern("MMM yyyy", Locale.forLanguageTag("es-CO"));
    private static final DateTimeFormatter DIA_FMT = DateTimeFormatter.ofPattern("dd/MM");

    private final UsuarioRepository usuarios;
    private final SocioRepository socios;
    private final EntrenadorRepository entrenadores;
    private final PlanRepository planes;
    private final MembresiaRepository membresias;
    private final PagoRepository pagos;
    private final AsistenciaRepository asistencias;
    private final RutinaRepository rutinas;

    public DashboardController(UsuarioRepository usuarios, SocioRepository socios,
        EntrenadorRepository entrenadores, PlanRepository planes,
        MembresiaRepository membresias, PagoRepository pagos, AsistenciaRepository asistencias,
        RutinaRepository rutinas) {
        this.usuarios = usuarios;
        this.socios = socios;
        this.entrenadores = entrenadores;
        this.planes = planes;
        this.membresias = membresias;
        this.pagos = pagos;
        this.asistencias = asistencias;
        this.rutinas = rutinas;
    }

    @GetMapping("/dashboard")
    String dashboard(@RequestParam(name = "periodo", defaultValue = "6m") String periodoParam,
        Authentication auth, Model model) {
        Usuario u = usuarios.findByUsername(auth.getName()).orElseThrow();
        LocalDate hoy = LocalDate.now(BOGOTA);
        model.addAttribute("usuario", u);
        model.addAttribute("rol", u.getRol().name());

        // RF21: las estadisticas y graficas administrativas solo se calculan y muestran para ADMINISTRADOR.
        if (u.getRol() == Rol.ADMINISTRADOR) {
            cargarEstadisticasAdmin(normalizarPeriodo(periodoParam), hoy, model);
        }
        // Panel operativo diario exclusivo para RECEPCIONISTA (sin finanzas globales ni administracion).
        if (u.getRol() == Rol.RECEPCIONISTA) {
            cargarOperacionRecepcion(hoy, model);
        }
        if (u.getRol() == Rol.ENTRENADOR && u.getEntrenador() != null) {
            model.addAttribute("totalRutinas", rutinas.findByEntrenadorIdOrderByFechaCreacionDesc(u.getEntrenador().getId()).size());
        }
        if (u.getRol() == Rol.SOCIO && u.getSocio() != null) {
            model.addAttribute("miMembresia", membresias.findBySocioIdOrderByFechaInicioDesc(u.getSocio().getId()).stream().findFirst().orElse(null));
        }
        return "dashboard";
    }

    private void cargarOperacionRecepcion(LocalDate hoy, Model model) {
        model.addAttribute("recFechaHoy", hoy);
        model.addAttribute("recSociosActivos", socios.countByActivoTrue());
        model.addAttribute("recSociosHoy", socios.countByFechaRegistroBetween(hoy, hoy));
        model.addAttribute("recVigentes", membresias.countByEstadoAndFechaInicioLessThanEqualAndFechaVencimientoGreaterThanEqual("ACTIVA", hoy, hoy));
        model.addAttribute("recPorVencer7Dias", membresias.countByEstadoAndFechaVencimientoBetween("ACTIVA", hoy, hoy.plusDays(7)));
        model.addAttribute("recVencidas", membresias.countByEstadoAndFechaVencimientoBefore("ACTIVA", hoy));
        model.addAttribute("recAsistenciasHoy", asistencias.countByFecha(hoy));
        model.addAttribute("recPagosHoyCantidad", pagos.countByFechaPagoBetween(hoy, hoy));
        model.addAttribute("recPagosHoyMonto", pagos.sumarImporteEntre(hoy, hoy));
    }

    private void cargarEstadisticasAdmin(String periodo, LocalDate hoy, Model model) {
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate desde = fechaInicioPeriodo(periodo, hoy);
        int mesesGrafica = cantidadMeses(periodo);

        // 1. Indicadores principales (distinguiendo claramente usuarios del sistema vs socios del gimnasio)
        long totalUsuarios = usuarios.count();
        long uAdmin = usuarios.countByRol(Rol.ADMINISTRADOR);
        long uRecep = usuarios.countByRol(Rol.RECEPCIONISTA);
        long uEntrenador = usuarios.countByRol(Rol.ENTRENADOR);
        long uSocio = usuarios.countByRol(Rol.SOCIO);

        long totalSociosRegistrados = socios.count();
        long sociosActivos = socios.countByActivoTrue();
        long sociosInactivos = socios.countByActivoFalse();
        long nuevosSociosMes = socios.countByFechaRegistroBetween(inicioMes, hoy);

        long vigentes = membresias.countByEstadoAndFechaInicioLessThanEqualAndFechaVencimientoGreaterThanEqual("ACTIVA", hoy, hoy);
        long vencidas = membresias.countByEstadoAndFechaVencimientoBefore("ACTIVA", hoy);
        long canceladas = membresias.countByEstado("CANCELADA");

        long totalEntrenadores = entrenadores.count();
        long entrenadoresActivos = entrenadores.countByActivoTrue();
        long asistenciasHoy = asistencias.countByFecha(hoy);
        long asistenciasPeriodo = asistencias.countByFechaBetween(desde, hoy);

        long pagosMesCantidad = pagos.countByFechaPagoBetween(inicioMes, hoy);
        BigDecimal pagosMesMonto = pagos.sumarImporteEntre(inicioMes, hoy);
        BigDecimal pagosPeriodoMonto = pagos.sumarImporteEntre(desde, hoy);

        // 2. Alertas administrativas basadas en registros reales
        long porVencer7Dias = membresias.countByEstadoAndFechaVencimientoBetween("ACTIVA", hoy, hoy.plusDays(7));
        long sociosSinMembresia = socios.countSociosActivosSinMembresiaVigente(hoy);
        long planesInactivos = planes.countByActivoFalse();

        // 3. Series mensuales base (garantiza que los meses sin registros aparezcan en 0)
        YearMonth mesFin = YearMonth.from(hoy);
        YearMonth mesIni = mesFin.minusMonths(mesesGrafica - 1L);
        Map<YearMonth, Long> sociosPorMes = new LinkedHashMap<>();
        Map<YearMonth, BigDecimal> pagosPorMes = new LinkedHashMap<>();
        Map<YearMonth, Long> asistenciasPorMes = new LinkedHashMap<>();
        for (YearMonth ym = mesIni; !ym.isAfter(mesFin); ym = ym.plusMonths(1)) {
            sociosPorMes.put(ym, 0L);
            pagosPorMes.put(ym, BigDecimal.ZERO);
            asistenciasPorMes.put(ym, 0L);
        }

        LocalDate desdeMeses = mesIni.atDay(1);
        for (LocalDate f : socios.fechasRegistroEntre(desdeMeses, hoy)) {
            YearMonth ym = YearMonth.from(f);
            if (sociosPorMes.containsKey(ym)) sociosPorMes.put(ym, sociosPorMes.get(ym) + 1L);
        }
        for (Object[] fila : pagos.pagosEntre(desdeMeses, hoy)) {
            LocalDate f = (LocalDate) fila[0];
            BigDecimal imp = (BigDecimal) fila[1];
            YearMonth ym = YearMonth.from(f);
            if (pagosPorMes.containsKey(ym) && imp != null) {
                pagosPorMes.put(ym, pagosPorMes.get(ym).add(imp));
            }
        }

        // Gráfica 4 — Asistencias: por día en 30d, o por mes en 3m/6m/12m
        List<String> labelsAsistencia = new ArrayList<>();
        List<Long> datosAsistencia = new ArrayList<>();
        List<Object[]> asistenciasRaw = asistencias.contarPorFechaEntre("30d".equals(periodo) ? desde : desdeMeses, hoy);
        if ("30d".equals(periodo)) {
            Map<LocalDate, Long> porDia = new LinkedHashMap<>();
            for (LocalDate d = desde; !d.isAfter(hoy); d = d.plusDays(1)) porDia.put(d, 0L);
            for (Object[] fila : asistenciasRaw) {
                LocalDate f = (LocalDate) fila[0];
                long c = ((Number) fila[1]).longValue();
                if (porDia.containsKey(f)) porDia.put(f, c);
            }
            for (var e : porDia.entrySet()) {
                labelsAsistencia.add(e.getKey().format(DIA_FMT));
                datosAsistencia.add(e.getValue());
            }
        } else {
            for (Object[] fila : asistenciasRaw) {
                LocalDate f = (LocalDate) fila[0];
                long c = ((Number) fila[1]).longValue();
                YearMonth ym = YearMonth.from(f);
                if (asistenciasPorMes.containsKey(ym)) asistenciasPorMes.put(ym, asistenciasPorMes.get(ym) + c);
            }
            for (var e : asistenciasPorMes.entrySet()) {
                labelsAsistencia.add(e.getKey().format(MES_FMT));
                datosAsistencia.add(e.getValue());
            }
        }

        // Gráfica 6 — Planes más contratados en el período
        List<String> labelsPlanes = new ArrayList<>();
        List<Long> datosPlanes = new ArrayList<>();
        for (Object[] fila : membresias.contarPorPlanEnPeriodo(desde, hoy)) {
            labelsPlanes.add((String) fila[0]);
            datosPlanes.add(((Number) fila[1]).longValue());
        }

        List<String> labelsMeses = sociosPorMes.keySet().stream().map(ym -> ym.format(MES_FMT)).toList();

        model.addAttribute("periodo", periodo);
        model.addAttribute("periodoEtiqueta", etiquetaPeriodo(periodo));
        model.addAttribute("fechaDesde", desde);
        model.addAttribute("fechaHasta", hoy);

        // KPIs
        model.addAttribute("totalUsuarios", totalUsuarios);
        model.addAttribute("usuariosAdmin", uAdmin);
        model.addAttribute("usuariosRecep", uRecep);
        model.addAttribute("usuariosEntrenador", uEntrenador);
        model.addAttribute("usuariosSocio", uSocio);
        model.addAttribute("totalSociosRegistrados", totalSociosRegistrados);
        model.addAttribute("totalSocios", sociosActivos);
        model.addAttribute("sociosInactivos", sociosInactivos);
        model.addAttribute("nuevosSociosMes", nuevosSociosMes);
        model.addAttribute("vigentes", vigentes);
        model.addAttribute("membresiasVencidas", vencidas);
        model.addAttribute("membresiasCanceladas", canceladas);
        model.addAttribute("totalEntrenadores", totalEntrenadores);
        model.addAttribute("entrenadoresActivos", entrenadoresActivos);
        model.addAttribute("asistenciasHoy", asistenciasHoy);
        model.addAttribute("asistenciasPeriodo", asistenciasPeriodo);
        model.addAttribute("pagosMesCantidad", pagosMesCantidad);
        model.addAttribute("pagosMesMonto", pagosMesMonto);
        model.addAttribute("pagosPeriodoMonto", pagosPeriodoMonto);

        // Alertas reales
        model.addAttribute("alertaPorVencer", porVencer7Dias);
        model.addAttribute("alertaVencidas", vencidas);
        model.addAttribute("alertaSinMembresia", sociosSinMembresia);
        model.addAttribute("alertaPlanesInactivos", planesInactivos);

        // Datos Chart.js (sin REST)
        model.addAttribute("labelsMeses", labelsMeses);
        model.addAttribute("datosSociosMes", new ArrayList<>(sociosPorMes.values()));
        model.addAttribute("datosPagosMes", new ArrayList<>(pagosPorMes.values()));
        model.addAttribute("datosMembresiasEstado", List.of(vigentes, vencidas, canceladas));
        model.addAttribute("datosUsuariosRol", List.of(uAdmin, uRecep, uEntrenador, uSocio));
        model.addAttribute("labelsAsistencia", labelsAsistencia);
        model.addAttribute("datosAsistencia", datosAsistencia);
        model.addAttribute("labelsPlanes", labelsPlanes);
        model.addAttribute("datosPlanes", datosPlanes);
    }

    public static String normalizarPeriodo(String periodo) {
        if ("30d".equals(periodo) || "3m".equals(periodo) || "6m".equals(periodo) || "12m".equals(periodo)) {
            return periodo;
        }
        return "6m";
    }

    public static LocalDate fechaInicioPeriodo(String periodo, LocalDate hoy) {
        return switch (normalizarPeriodo(periodo)) {
            case "30d" -> hoy.minusDays(29);
            case "3m" -> hoy.withDayOfMonth(1).minusMonths(2);
            case "12m" -> hoy.withDayOfMonth(1).minusMonths(11);
            default -> hoy.withDayOfMonth(1).minusMonths(5);
        };
    }

    public static int cantidadMeses(String periodo) {
        return switch (normalizarPeriodo(periodo)) {
            case "30d" -> 2;
            case "3m" -> 3;
            case "12m" -> 12;
            default -> 6;
        };
    }

    private String etiquetaPeriodo(String periodo) {
        return switch (periodo) {
            case "30d" -> "Últimos 30 días";
            case "3m" -> "Últimos 3 meses";
            case "12m" -> "Últimos 12 meses";
            default -> "Últimos 6 meses";
        };
    }
}
