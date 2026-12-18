# Évora – Sistema web para salón de eventos

Proyecto del curso de Desarrollo de Aplicaciones Web (Universidad Fidélitas) – **Entrega final**.

Évora permite a los clientes consultar la disponibilidad del salón, cotizar paquetes y servicios, reservar una fecha y dar seguimiento a sus pagos. El personal del salón (encargado y administrador) gestiona reservaciones, pagos, cotizaciones, servicios, paquetes, usuarios y reportes.

## Tecnologías

- Java 21 · Spring Boot 4.1.1 (Spring MVC, Spring Data JPA / Hibernate, Spring Security, Validation, Mail)
- Thymeleaf + Bootstrap 5.3 + Font Awesome + jQuery (webjars)
- MySQL 8 · Maven · Lombok
- **Investigadas por el equipo (no vistas en clase):** generación de comprobantes PDF con **OpenPDF** y gráficos con **Chart.js** (panel de reportes). Además, restricción de fecha única mediante columna generada + índice único en MySQL.

## Arquitectura (por capas)

```
com.evora
├── EvoraApplication, ProjectConfig, SecurityConfig, StorageConfig, DatosDemo
├── controller   → peticiones web (public, registro, perfil, servicio, paquete, usuario, constante,
│                  cotizacion, reservacion, consulta, pago, reporte)
├── service      → reglas de negocio (disponibilidad, precios, pagos, estados, correo, imágenes, PDF, reportes)
├── repository   → acceso a datos con Spring Data JPA (consultas derivadas, JPQL y SQL nativo)
├── domain       → entidades JPA y enumeraciones
├── dto          → formularios y objetos de apoyo para las vistas
└── util         → excepción de negocio, fechas, seguridad
src/main/resources
├── templates    → vistas Thymeleaf (general/fragmentos.html = head, menú por rol, footer, toast, modal eliminar)
├── static       → css y js (rutinas.js + modulos/*.js)
├── messages.properties (español) · messages_en.properties (inglés)
├── application.properties
└── creaTablas.sql
docs/            → guía de GitHub, checklist de evidencias, esqueletos del artículo IEEE y del análisis de mercado
```

## Instalación, configuración y ejecución

**Requisitos:** JDK 21, Maven 3.9+, MySQL 8.

1. **Base de datos:** `src/main/resources/creaTablas.sql` crea la base `evora`, los usuarios de BD y las 13 tablas, y la puebla con datos de ejemplo (información del salón, servicios, paquetes, roles, rutas de seguridad, 5 usuarios, 7 reservaciones, 6 pagos y 3 cotizaciones).
   > **Atención:** el script borra y vuelve a crear la base `evora` y sus usuarios de BD. Se perderán los datos que ya tenga.

   Desde la carpeta del proyecto, en PowerShell (pide la clave de `root`):

   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source src/main/resources/creaTablas.sql"
   ```

   También se puede abrir el archivo en MySQL Workbench y ejecutarlo completo.
2. **Configuración:** revisar `src/main/resources/application.properties`:
   - `spring.datasource.url / username / password` (por defecto `usuario_evora` / `Usuar1o_Evora.` del script).
   - `server.port` (8080; en clases se usó el 80).
   - `evora.correo.habilitado` (por defecto `false`, ver *Correo*).
   - `evora.almacenamiento` (`local` por defecto, o `firebase`).
3. **Ejecutar:** `mvn spring-boot:run` (o ejecutar `EvoraApplication` desde el IDE) y abrir <http://localhost:8080>.
4. **Pruebas unitarias:** `mvn test`.

Si la base de datos se alojará en la nube (por ejemplo Aiven), basta con cambiar `spring.datasource.url`.

### Correo (opcional)
Con `evora.correo.habilitado=true` el sistema envía: correo de **activación de cuenta**, enlace para **recuperar la contraseña** y **notificaciones** al cliente cuando cambia el estado de su reservación o se registra un pago. Configure el servidor SMTP con variables de entorno (**nunca suba contraseñas a GitHub**): `EVORA_MAIL_HOST`, `EVORA_MAIL_USER`, `EVORA_MAIL_PASSWORD` (para Gmail use una contraseña de aplicación). La dirección pública del sitio para los enlaces está en la constante `app.url`.
Con `false` (valor por defecto) las cuentas se activan al registrarse y no se envía nada.

### Imágenes (opcional Firebase)
Por defecto las imágenes de servicios, paquetes y perfiles se guardan en la carpeta `uploads/` (ignorada por Git) y se sirven en `/imagenes/**`. Para usar Firebase Storage: `evora.almacenamiento=firebase`, configurar `FIREBASE_BUCKET` y `FIREBASE_JSON` y colocar el JSON de credenciales en `src/main/resources/firebase/` (esa carpeta está en `.gitignore`).

## Usuarios de prueba (uno por rol)

Los crea `creaTablas.sql`, con las contraseñas cifradas con BCrypt:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@evora.com | Admin123! |
| Encargado de eventos | encargado@evora.com | Encargado123! |
| Cliente | cliente@evora.com | Cliente123! |

Hay dos clientes más (`laura@evora.com` y `diego@evora.com`) con la misma contraseña de cliente. Las fechas de las reservaciones de ejemplo se calculan a partir del día en que se ejecuta el script, así que siempre hay eventos pasados y futuros.

## Módulos y rutas

| Módulo | Rol | Rutas principales |
|---|---|---|
| Sitio público: salón, paquetes y servicios, calendario de disponibilidad (HU01–HU03) | Visitante | `/`, `/salon`, `/paquetes`, `/calendario` |
| Registro, activación por correo, login, recuperar contraseña (HU04, HU05) | Visitante | `/registro/nuevo`, `/login`, `/registro/recordar` |
| Perfil: datos, foto y contraseña | Autenticado | `/perfil` |
| Cotizaciones del cliente (HU06, HU07) | Cliente | `/cotizacion/nueva`, `/cotizacion/mis` |
| Reservaciones del cliente: solicitar, estado, detalle, pagos, cancelar, comprobante PDF (HU08–HU12) | Cliente | `/reservacion/nueva`, `/reservacion/mis`, `/reservacion/detalle/{id}` |
| Gestión de eventos: calendario, confirmar, estados, pagos, detalles, datos del cliente (HU13–HU18) | Encargado / Admin | `/reservacion/calendario`, `/reservacion/listado` |
| Respuesta de cotizaciones | Encargado / Admin | `/cotizacion/listado` |
| Consultas por rango de fechas (derivada, JPQL y SQL nativo) | Encargado / Admin | `/reservacion/consultas` |
| Reportes con gráficos | Encargado / Admin | `/reportes` |
| Servicios y paquetes (HU19, HU20) con imágenes | Admin | `/servicio/listado`, `/paquete/listado` |
| Usuarios y roles | Admin | `/usuario/listado` |
| Constantes del sistema (datos del salón, capacidad, precio base) | Admin | `/constante/listado` |

## Cumplimiento de los requisitos funcionales mínimos

| Requisito | Cómo se cumple |
|---|---|
| BD con al menos 8 tablas | 13 tablas: `constante`, `rol`, `usuario`, `usuario_rol`, `ruta`, `servicio`, `paquete`, `paquete_servicio`, `reservacion`, `reservacion_servicio`, `pago`, `cotizacion`, `cotizacion_servicio`. |
| Tabla transaccional | `reservacion`, `pago` y `cotizacion` registran las operaciones del sistema. |
| Autenticación y autorización con roles reales | Spring Security, contraseñas con BCrypt, roles `ADMIN`, `ENCARGADO`, `CLIENTE`; las rutas por rol se leen de la tabla `ruta`. |
| Restricción de accesos por rol | Rutas (tabla `ruta`), menú por rol (`sec:authorize`) y validación en servicios (un cliente solo ve sus reservaciones). |
| Uso medular de la BD | Toda la información (disponibilidad, precios, pagos, usuarios, seguridad, textos del salón) se lee y escribe en MySQL con JPA; un índice único sobre una columna generada impide dos eventos el mismo día. |
| Internacionalización | `messages.properties` (es) y `messages_en.properties` (en), cambio con `?lang=` desde el menú. |
| 6 o más temas vistos en clase | Spring MVC por capas · Thymeleaf y fragmentos · Bootstrap · JPA/Hibernate y relaciones · consultas derivadas/JPQL/SQL · Validación · Spring Security con rutas desde BD · internacionalización · envío de correo · subida de archivos (local/Firebase). |
| Tecnología investigada | OpenPDF (comprobantes PDF) y Chart.js (reportes). |
| Diseño coherente con el prototipo | Paleta ciruela/dorado, navegación según rol; ver `docs/EVIDENCIAS.md`. |

## Reglas de negocio principales

- Un solo evento activo por fecha. Bloquean la fecha las reservaciones `PENDIENTE`, `CONFIRMADA` y `COMPLETADA`; al cancelar, la fecha queda libre (validado en el servicio y garantizado en la BD).
- Estados: `PENDIENTE → CONFIRMADA | CANCELADA`, `CONFIRMADA → COMPLETADA | CANCELADA`. No se completa un evento futuro ni se confirma uno con fecha pasada.
- Total = alquiler base (`salon.precio_base`) + paquete + servicios adicionales (los incluidos en el paquete no se cobran dos veces).
- Pagos: monto > 0, no mayor al saldo, no en reservaciones canceladas.

## Trabajo colaborativo

Ver `docs/CONTRIBUTING.md` (flujo de ramas y *pull requests*) y `docs/EVIDENCIAS.md` (checklist de la entrega).
