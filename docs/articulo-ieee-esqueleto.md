# Esqueleto del artículo científico (formato IEEE)

> Borrador de estructura. Complétenlo con **datos reales** de su investigación (cliente, encuestas, métricas, referencias). Usen la plantilla oficial de IEEE (Word/LaTeX, dos columnas, referencias numeradas [1]).

**Título:** Évora: sistema web para la gestión de reservaciones, cotizaciones y pagos de un salón de eventos

**Autores:** [Nombre 1], [Nombre 2], [Nombre 3], [Nombre 4] — Universidad Fidélitas, Costa Rica

**Resumen (150–250 palabras):** Problema (gestión manual y conflictos de fechas en salones de eventos), solución (aplicación web Spring Boot con roles cliente/encargado/administrador), resultados (qué se logró y cómo se validó) y conclusión.

**Palabras clave:** gestión de eventos, Spring Boot, aplicación web, reservaciones, MySQL.

## I. Introducción
Contexto del sector de eventos en Costa Rica, problema, objetivo general y específicos, alcance. *(Datos del cliente o del mercado en el documento `analisis-mercado-plantilla.md`.)*

## II. Trabajos relacionados
Compare 3–5 sistemas o artículos de gestión de reservaciones (con referencias IEEE). Indique qué aporta Évora.

## III. Metodología
Metodología de desarrollo del equipo, historias de usuario (20), prototipo, modelo de datos (14 tablas), reparto de trabajo en GitHub.

## IV. Diseño e implementación
- Arquitectura por capas (Controller, Service, Repository, Domain) y diagrama.
- Modelo de datos y regla de fecha única (columna generada + índice único).
- Seguridad: roles, BCrypt y rutas leídas de la base de datos.
- Tecnologías investigadas: OpenPDF (comprobantes) y Chart.js (reportes).
- Internacionalización (es/en) y notificaciones por correo.

## V. Resultados y validación
Pruebas funcionales por historia de usuario, pruebas unitarias, retroalimentación del cliente (encuesta/entrevista), métricas (tiempo para reservar, errores evitados).

## VI. Conclusiones y trabajo futuro
Logros, limitaciones y mejoras (pasarela de pago real, despliegue en la nube, aplicación móvil).

## Referencias (formato IEEE)
[1] Autor, "Título," *Medio*, vol., no., pp., año.
