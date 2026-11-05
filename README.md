# Évora – Sistema web para salón de eventos

Proyecto del curso de Desarrollo de Aplicaciones Web (Universidad Fidélitas) – **Avance 2: implementación funcional**.

Évora permite a los clientes consultar la disponibilidad del salón, cotizar paquetes y servicios, solicitar reservaciones y dar seguimiento a sus pagos; y al personal del salón (encargado y administrador) gestionar reservaciones, pagos, cotizaciones, servicios, paquetes y usuarios.

## Tecnologías

- Java 21 · Spring Boot 4.1.1 (Spring MVC, Spring Data JPA / Hibernate, Spring Security, Validation)
- Thymeleaf + Bootstrap 5.3 + Font Awesome + jQuery (webjars)
- MySQL 8
- Maven · Lombok · Internacionalización (español / inglés con `messages*.properties`)

## Arquitectura (por capas)

```
com.evora
├── EvoraApplication, ProjectConfig, SecurityConfig, DatosDemo
├── controller   → recibe las peticiones y prepara el modelo para las vistas
├── service      → reglas de negocio (disponibilidad, precios, pagos, estados)
├── repository   → acceso a datos (JpaRepository)
├── domain       → entidades JPA y enumeraciones
├── dto          → formularios y objetos de apoyo para las vistas
└── util         → excepciones de negocio, fechas, seguridad
src/main/resources
├── templates    → vistas Thymeleaf (general/fragmentos.html = head, header, footer, toast, modal eliminar)
├── static       → css, js (rutinas.js y modulos/*.js)
├── messages.properties / messages_en.properties
├── application.properties
└── creaTablas.sql
```

## Cómo ejecutar

1. Instalar MySQL 8 y ejecutar el script `src/main/resources/creaTablas.sql` (crea la base `evora`, los usuarios de BD, las tablas y datos de ejemplo: información del salón, servicios y paquetes).
2. Revisar `src/main/resources/application.properties` (URL de MySQL, usuario `usuario_evora`, clave del script).
3. Ejecutar: `mvn spring-boot:run` (o ejecutar `EvoraApplication` desde el IDE).
4. Abrir <http://localhost:8080> (en clases se usó el puerto 80; se puede cambiar con `server.port`).

Al arrancar por primera vez, `DatosDemo` crea tres usuarios (la clave se guarda cifrada con BCrypt):

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@evora.com | Admin123! |
| Encargado de eventos | encargado@evora.com | Encargado123! |
| Cliente | cliente@evora.com | Cliente123! |

(Se desactiva con `evora.datos-demo=false`.)

## Historias de usuario implementadas

| HU | Descripción | Dónde |
|---|---|---|
| HU01 | Información del salón | `/salon` |
| HU02 | Consultar fechas disponibles | `/calendario` |
| HU03 | Ver paquetes y servicios con precios | `/paquetes` |
| HU04 | Registro de cliente | `/registro/nuevo` |
| HU05 | Inicio de sesión | `/login` |
| HU06 | Solicitar cotización | `/cotizacion/nueva` |
| HU07 | Consultar mis cotizaciones | `/cotizacion/mis` |
| HU08 | Solicitar reservación de una fecha disponible | `/reservacion/nueva` |
| HU09 | Ver estado de mis reservaciones | `/reservacion/mis` |
| HU10 | Ver pagos y saldo pendiente | `/reservacion/detalle/{id}` |
| HU11 | Ver detalles de mi evento | `/reservacion/detalle/{id}` |
| HU12 | Cancelar una reservación | `/reservacion/detalle/{id}` |
| HU13 | Calendario de reservaciones (personal) | `/reservacion/calendario` |
| HU14 | Confirmar solicitudes pendientes | `/reservacion/listado` |
| HU15 | Registrar pagos | `/reservacion/detalle/{id}` |
| HU16 | Actualizar detalles del evento | `/reservacion/detalle/{id}` |
| HU17 | Información del cliente de una reservación | `/reservacion/detalle/{id}` |
| HU18 | Cambiar el estado del evento | `/reservacion/detalle/{id}` |
| HU19 | Administrar servicios (CRUD) | `/servicio/listado` |
| HU20 | Administrar paquetes (CRUD) | `/paquete/listado` |

Extras: responder cotizaciones (`/cotizacion/listado`) y administrar usuarios y roles (`/usuario/listado`).

## Reglas de negocio principales

- Un solo evento activo por fecha. Bloquean la fecha las reservaciones `PENDIENTE`, `CONFIRMADA` y `COMPLETADA`; al cancelar, la fecha queda libre. Además de validarse en el servicio, la BD lo garantiza con un índice único sobre una columna generada (`fecha_ocupada`).
- Estados: `PENDIENTE → CONFIRMADA | CANCELADA`, `CONFIRMADA → COMPLETADA | CANCELADA`. No se completa un evento futuro ni se confirma uno con fecha pasada.
- Total = alquiler base del salón (`salon.precio_base`) + paquete + servicios adicionales (los que ya incluye el paquete no se cobran dos veces).
- Pagos: el monto debe ser > 0 y no puede superar el saldo; no se registran pagos en reservaciones canceladas.
- Seguridad por rol: `ADMIN`, `ENCARGADO` y `CLIENTE`; un cliente solo ve sus propias reservaciones.

## Trabajo colaborativo en GitHub (sugerencia)

Rama principal `main` protegida; cada integrante trabaja en ramas `feature/...` y abre *pull requests* que otro compañero revisa antes de fusionar. Ejemplo de reparto:

- `feature/seguridad-registro` (HU04, HU05)
- `feature/catalogo-publico` (HU01, HU02, HU03)
- `feature/servicios-paquetes` (HU19, HU20)
- `feature/cotizaciones` (HU06, HU07)
- `feature/reservaciones-cliente` (HU08, HU09, HU11, HU12)
- `feature/gestion-personal` (HU13–HU18, pagos HU10)

## Estado del avance

Funcional: todas las historias HU01–HU20. Pendiente para el Avance final: subida de imágenes (hoy se usa un enlace a la imagen), notificaciones por correo y reportes.
