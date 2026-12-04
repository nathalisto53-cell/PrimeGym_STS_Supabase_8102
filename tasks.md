# PrimeGym — Seguimiento de Tareas (`tasks.md`)

## Requisitos funcionales originales (RF01 – RF21)

- [x] **RF01**: Inicio y cierre de sesión con Spring Security y sesiones web.
- [x] **RF02**: Control de acceso por roles (`ADMINISTRADOR`, `RECEPCIONISTA`, `ENTRENADOR`, `SOCIO`).
- [x] **RF03**: Administración de cuentas de usuario y asignación de roles.
- [x] **RF04**: Registro de socios con documento único global.
- [x] **RF05**: Consulta de socios según rol (el entrenador solo ve sus socios asignados).
- [x] **RF06**: Edición y baja lógica de socios conservando historial.
- [x] **RF07**: Gestión de entrenadores activos e inactivos.
- [x] **RF08**: Gestión de planes de membresía con validación de precio y duración.
- [x] **RF09**: Consulta de planes disponibles.
- [x] **RF10**: Registro y activación de membresías con cálculo inclusivo de vigencia.
- [x] **RF11**: Consulta y cancelación lógica de membresías.
- [x] **RF12**: Registro de pagos asociados a socio y membresía.
- [x] **RF13**: Consulta histórica de pagos sin borrado físico.
- [x] **RF14**: Registro de asistencia diaria (una asistencia por socio y día).
- [x] **RF15**: Validación de membresía vigente para control de ingreso.
- [x] **RF16**: Consulta de asistencias por periodo y por socio.
- [x] **RF17**: Creación y consulta de rutinas propias por entrenador.
- [x] **RF18**: Registro de ejercicios en rutinas con series, repeticiones y observaciones.
- [x] **RF19**: Asignación de rutinas a socios activos.
- [x] **RF20**: Portal del socio (`/mi/membresia` y `/mi/rutinas`) restringido a sus propios datos.
- [x] **RF21**: Dashboard con indicadores administrativos exclusivos para `ADMINISTRADOR`.

---

## Mejoras visuales, rutinas multimedia y demostración académica

- [x] **Landing page mejorada (`templates/index.html`)**: fotografía principal en hero con degradados oscuros legibles, tarjetas fotográficas de servicios y zonas de entrenamiento, planes dinámicos desde Supabase, carga diferida (`loading="lazy"`) y textos alternativos.
- [x] **Recursos locales optimizados (`static/img/`)**: integración de las imágenes WebP adjuntas (`hero_primegym.webp`, `rutina_press_mancuernas.webp`, `rutina_jalon_pecho.webp`, `rutina_plancha.webp`, `rutina_caminadora.webp`) y generación de fotografías complementarias (`rutina_sentadilla.jpg`, `rutina_peso_muerto.jpg`, `rutina_remo_sentado.jpg`, `rutina_curl_biceps.jpg`).
- [x] **Script SQL incremental (`supabase/03_mejoras_multimedia_catalogo.sql`)**: creación de `primegym.ejercicios_catalogo` y ampliación no destructiva de `primegym.ejercicios_rutina` manteniendo `ddl-auto=validate`.
- [x] **Biblioteca reutilizable de ejercicios (`EjercicioCatalogo` + `EjercicioCatalogoRepository`)**: 8 ejercicios base (Sentadilla, Press de banca con mancuernas, Peso muerto, Remo sentado, Jalón al pecho, Plancha abdominal, Curl de bíceps y Caminadora) sin duplicación al crear rutinas.
- [x] **Soporte multimedia en rutinas (`EjercicioRutina`, `EjercicioForm`, `RutinaController`)**: grupo muscular, imagen demostrativa, video opcional, instrucciones técnicas, tiempo de descanso y observaciones.
- [x] **Modal Bootstrap 5 con reproductor HTML5 (`fragments/layout.html`, `primegym.js`)**: reproducción, pausa, controles, pantalla completa y cierre limpio; oculto automáticamente si no existe video asignado.
- [x] **Panel visual del entrenador (`templates/rutinas/list.html`, `templates/rutinas/ejercicios.html`)**: tarjetas visuales de rutinas, vista de biblioteca, selector con vista previa automática y protección de autoría (`403` ante rutinas de otro entrenador).
- [x] **Panel visual del socio (`templates/mi/rutinas.html`)**: tarjetas modernas por ejercicio con foto, grupo muscular, series, repeticiones, descanso, instrucciones, nota del entrenador y acceso a video cuando exista.
- [x] **Escenario y usuarios de demostración (`BootstrapConfig.java`, `02_datos_demo_opcional.sql`)**: carga idempotente controlada por `primegym.demo.enabled` (`false` por defecto) y `PRIMEGYM_DEMO_PASSWORD` con los 4 roles (`demo.admin`, `demo.recepcion`, `demo.entrenador`, `demo.socio`) y datos relacionados (socio, entrenador, plan, membresía vigente, pago, asistencia, rutina con 5 ejercicios y asignación).
- [x] **Pruebas unitarias y documentación**: `EjercicioRutinaMultimediaTest.java`, actualización de `INSTRUCCIONES_ECLIPSE.md` y verificación de restricciones SDD.


---

## Solicitud de Cambio CR-01: Módulo Mi Evolución y Progreso de Socios

> *Nota SDD:* Esta solicitud de cambio amplía el alcance del sistema mediante nuevas entidades JPA y vistas MVC **sin alterar los 21 requisitos funcionales originales (RF01–RF21)** ni la arquitectura definida en el SDD.

- [x] **CR-01.1 — Esquema SQL incremental (`supabase/04_modulo_evolucion.sql`)**: creación no destructiva de `primegym.objetivos_fisicos`, `primegym.registros_progreso`, `primegym.sesiones_entrenamiento` y `primegym.rendimiento_ejercicios` manteniendo `ddl-auto=validate`.
- [x] **CR-01.2 — Modelo JPA y repositorios**: `TipoObjetivo`, `ObjetivoFisico`, `RegistroProgreso`, `SesionEntrenamiento`, `RendimientoEjercicio` y sus respectivos `JpaRepository`.
- [x] **CR-01.3 — Panel del socio (`EvolucionController`, `mi/evolucion.html`, `mi/evolucion-editar.html`)**:
  - Sección **Mi objetivo** con 9 tipos de objetivo, valor/unidad opcionales, fecha de inicio, meta mensual de sesiones y autorización explícita para compartir con el entrenador.
  - Controles corporales voluntarios (inicial, trimestral cada 3 meses calendario y adicional sin alterar el calendario trimestral), comparativa inicial/anterior/actual y corrección con trazabilidad (`fecha_correccion`, `motivo_correccion`).
  - Gráficas reales con **Chart.js** alimentadas desde el modelo MVC Thymeleaf (sin endpoints REST) y mensajes motivacionales neutrales.
  - Control de sesiones de entrenamiento y registro de cargas levantadas por ejercicio (`carga_kg`, separado del peso corporal).
- [x] **CR-01.4 — Seguimiento por entrenador (`ProgresoEntrenadorController`, `progreso/list.html`, `progreso/detalle.html`)**:
  - Acceso restringido a `ROLE_ENTRENADOR` (`/progreso/**`) únicamente para socios asignados y que hayan autorizado el acceso (`403 FORBIDDEN` en cualquier intento de acceso ajeno).
  - Visualización de objetivo, controles trimestrales, gráfica, sesiones, cargas, rutina asignada y registro de observaciones del entrenador sin alterar medidas históricas.
- [x] **CR-01.5 — Datos ficticios de demostración (`BootstrapConfig.java`)**: 1 objetivo físico, 4 registros trimestrales históricos, 3 sesiones completadas y progresión de cargas para `demo.socio` (idempotente y solo activo cuando `primegym.demo.enabled=true`).
- [x] **CR-01.6 — Pruebas unitarias (`EvolucionCalculoTest.java`)**: cálculo trimestral, diferencias de medidas y validación voluntaria.


---

## Solicitud de Cambio CR-02: Dashboard Administrativo con Gráficas e Indicadores (Ampliación RF21)

> *Nota SDD:* Amplía el requisito **RF21 — Estadísticas** mediante consultas agregadas JPQL y visualización con Chart.js desde el modelo MVC, sin alterar los 21 requisitos funcionales originales ni crear endpoints REST.

- [x] **CR-02.1 — Consultas agregadas JPA (`UsuarioRepository`, `SocioRepository`, `MembresiaRepository`, `EntrenadorRepository`, `PlanRepository`, `AsistenciaRepository`, `PagoRepository`)**: conteos y sumatorias directas sin duplicación ni exposición de datos personales sensibles.
- [x] **CR-02.2 — Filtros de período por formulario GET (`DashboardController`)**: soporte para `30d`, `3m`, `6m` y `12m`, pre-poblando con `0` los meses o días sin registros.
- [x] **CR-02.3 — Indicadores y alertas administrativas (`templates/dashboard.html`)**: separación explícita entre usuarios del sistema (por rol) y socios del gimnasio (activos/inactivos/nuevos del mes), membresías vigentes/vencidas, entrenadores, asistencias, pagos del mes y alertas reales (por vencer en 7 días, vencidas, socios sin membresía vigente, planes inactivos).
- [x] **CR-02.4 — Seis gráficas Chart.js exclusivas para `ADMINISTRADOR`**: crecimiento mensual de socios, estado de membresías, usuarios por rol, asistencias, pagos registrados por mes (COP) y planes más contratados.
- [x] **CR-02.5 — Pruebas unitarias (`DashboardEstadisticasTest.java`)**: normalización de períodos, cálculo de rangos de fecha y cobertura de series mensuales.


---

## Solicitud de Cambio CR-03: Operación de Recepción, Renovaciones, Videos MP4 y Validación Integral

> *Nota SDD:* Mantiene intactos los 21 requisitos funcionales originales (RF01–RF21). La ampliación de permiso de edición exclusiva de datos de contacto (`telefono`, `correo`) para `RECEPCIONISTA` queda documentada aquí como cambio SDD pendiente de aprobación docente formal.

- [x] **CR-03.1 — Panel operativo diario de `RECEPCIONISTA` (`DashboardController`, `dashboard.html`)**: 8 indicadores diarios reales desde JPA (socios activos, altas de hoy, membresías vigentes, por vencer en 7 días, vencidas, asistencias hoy, pagos hoy y monto del día), separado del dashboard gerencial del administrador.
- [x] **CR-03.2 — Gestión mejorada de socios en recepción (`SocioController`, `SocioContactoForm`, `socios/list.html`, `socios/contacto.html`, `SecurityConfig`)**: buscador por nombre/apellido/documento, estado de membresía, accesos rápidos a pagos/asistencias y formulario restringido exclusivamente a teléfono y correo (`/socios/contacto/**`), bloqueando `/socios/editar/**` y `/socios/desactivar/**` para recepción.
- [x] **CR-03.3 — Renovación de membresías sin sobrescribir historial (`MembresiaController`, `MembresiaRepository`, `membresias/renovar.html`)**: cálculo inclusivo en `America/Bogota`, validación anti-solapamiento de períodos activos (`existsSolapamientoActivo`) y creación de nuevo registro histórico.
- [x] **CR-03.4 — Pagos y asistencias mejorados (`PagoController`, `pagos/list.html`, `pagos/comprobante.html`, `AsistenciaController`, `asistencias/list.html`)**: filtro por socio y rango de fechas en pagos, comprobante imprimible desde vista MVC (`GET /pagos/comprobante/{id}`) y acceso directo **Solo hoy** en asistencias.
- [x] **CR-03.5 — Integración de 8 videos MP4 ilustrativos (`static/video/*.mp4`, `supabase/05_actualizacion_url_videos.sql`, `BootstrapConfig`, `rutinas/list.html`, `layout.html`)**: copia de los 8 MP4 y posters, script SQL no destructivo, aviso pedagógico en modal Bootstrap 5 y reproducción para entrenador y socio.
- [x] **CR-03.6 — Endurecimiento de validaciones y pruebas de seguridad (`EvolucionController`, `RutinaController`, `Membresia`, `RecepcionistaSecurityMockMvcTest`)**: verificación estricta de pertenencia del ejercicio a la rutina asignada del socio, prevención de ejercicios duplicados en la misma rutina, zona horaria `America/Bogota` unificada y pruebas MockMvc + Spring Security para `RECEPCIONISTA` (GET, POST, 403 y CSRF).


---

## Solicitud de Cambio CR-04: Registro de Socios con Credenciales Directas desde Recepción

- [x] **CR-04.1 — Formulario de registro de socios (`SocioForm`, `socios/form.html`)**: incorporación de los campos **Nombre de usuario**, **Contraseña** y **Confirmar contraseña** en el alta de socios (ocultos en edición para no exponer contraseñas).
- [x] **CR-04.2 — Creación transaccional `Socio` + `Usuario` (`SocioController.guardar`)**: operación `@Transactional` que valida documento y usuario únicos, coincidencia de contraseñas, almacena la clave con **BCrypt**, fija obligatoriamente `Rol.SOCIO` y vincula `Usuario.socio` habilitando inicio de sesión inmediato sin flujo de aprobación.
- [x] **CR-04.3 — Pruebas automatizadas (`RecepcionistaSecurityMockMvcTest`)**: verificación de registro con BCrypt, rol fijo `SOCIO`, bloqueo de escalación de privilegios y rechazo de documento/usuario duplicados o contraseñas distintas.
