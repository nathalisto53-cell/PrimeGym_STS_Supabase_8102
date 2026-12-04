# PrimeGym — Spring Tools (Eclipse) + Supabase PostgreSQL

Sistema web de gestión de gimnasio, según el documento *PrimeGym – Fases 3 y 4 (SDD)*:
Java 21 · Spring Boot 3.5 · Spring MVC · Thymeleaf · Bootstrap 5 · Spring Data JPA · Spring Security · Supabase PostgreSQL.
**Puerto: 8102** · Sin API REST · Sin MongoDB · Sin capa/clases `@Service` · Sin H2.

## Capturas de la plataforma

### Página de aterrizaje inicial
![Página de aterrizaje PrimeGym](docs/capturas/01-landing.jpg)

### Inicio de sesión
![Inicio de sesión PrimeGym](docs/capturas/02-login.jpg)

### Dashboard administrativo con alertas e indicadores
![Dashboard administrativo PrimeGym](docs/capturas/03-dashboard-admin.png)

### Panel del socio — Mis rutinas multimedia
![Mis rutinas PrimeGym](docs/capturas/04-mis-rutinas.jpg)

## Estructura de la base de datos (Modelo Entidad-Relación)
![Estructura de la Base de Datos PrimeGym](docs/capturas/05-estructura-bd.jpg)

## 1. Preparar la base de datos (una sola vez)
En Supabase > SQL Editor del proyecto PrimeGym:
1. Ejecuta `supabase/01_esquema.sql` (crea el esquema privado `primegym` con las 10 tablas).
2. Opcional, para probar los 4 roles: edita `v_clave` en `supabase/02_datos_demo_opcional.sql` y ejecútalo.
   Crea los usuarios `admin`, `recepcion`, `entrenador` y `socio` (todos con la clave que pongas, guardada como hash BCrypt).

## 2. Configurar la conexión (RNF05 y RNF06)
1. Copia `primegym-local.properties.example` como `primegym-local.properties` (junto al `pom.xml`).
2. Pon la **contraseña de la base de datos** en `SUPABASE_DB_PASSWORD`
   (Supabase > Project Settings > Database > Database password; si no la recuerdas, usa *Reset database password*).
3. Host y usuario: copia desde Supabase > Connect.
   - Session pooler (red sin IPv6): usuario `postgres.rdfcyugvmhcsehtprsdo`, host `...pooler.supabase.com`, puerto 5432.
   - Conexión directa (con IPv6): `db.rdfcyugvmhcsehtprsdo.supabase.co`, usuario `postgres`.
4. Las llaves *publishable* y *secret* de la API **no se usan**: el SDD define JDBC directo, sin Data API ni REST.
   `primegym-local.properties` está en `.gitignore`; nunca lo subas ni lo compartas.

## 3. Importar y ejecutar en Spring Tools
1. `File > Import > Maven > Existing Maven Projects` y elige la carpeta `PrimeGym`.
2. Si Eclipse no usa Java 21: clic derecho en el proyecto > `Properties > Java Build Path` / `Java Compiler` > 21.
3. Clic derecho en el proyecto > `Maven > Update Project…` (marca *Force Update*).
4. Clic derecho en `PrimeGymApplication` > `Run As > Spring Boot App`.
5. Abre http://localhost:8102 e inicia sesión.

Si no ejecutaste el script demo, puedes crear el primer administrador definiendo en `primegym-local.properties`
`PRIMEGYM_ADMIN_USERNAME` y `PRIMEGYM_ADMIN_PASSWORD` (mínimo 12 caracteres), y luego borrar esas líneas.

## 4. Roles y permisos (documento 3.1 y 4.8)
| Rol | Acceso |
| --- | --- |
| ADMINISTRADOR | Todo: socios (alta, edición, baja lógica), entrenadores, planes, membresías, pagos, asistencias, usuarios y panel con indicadores. |
| RECEPCIONISTA | Alta y consulta de socios, consulta de planes, membresías, pagos y asistencias. |
| ENTRENADOR | Sus rutinas (crear, ejercicios, asignar) y consulta de los socios que tiene asignados. |
| SOCIO | Solo `/mi/membresia` y `/mi/rutinas` (sus propios datos). |

## 5. Estructura (documento 4.3)
`com.primegym` → `config/` (seguridad) · `controller/` (Auth, Dashboard, Socio, Entrenador, Plan, Membresia, Pago, Asistencia, Rutina, Mi, Usuario) ·
`entity/` · `repository/` · `form/`. Plantillas en `templates/` con `fragments/layout.html`; estilos dorado/negro en `static/css/primegym.css`.

## 6. Pruebas
`Run As > JUnit Test` sobre `src/test`: vigencia de membresías y verificación de las restricciones del SDD (sin REST, sin Service, sin H2/Mongo).

## Decisiones pendientes del documento (4.2)
Se implementó la propuesta vigente: documento de socio único global, vencimiento inclusivo (inicio + días − 1),
una asistencia por socio y día, zona horaria America/Bogota, sin borrado físico de pagos ni asistencias.
