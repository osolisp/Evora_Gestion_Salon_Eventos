# Checklist de evidencias de la entrega final

Marquen cada punto cuando esté listo y guarden el enlace o archivo correspondiente.

| # | Evidencia obligatoria | Estado | Dónde está |
|---|---|---|---|
| 1 | Repositorio GitHub definitivo con historial de **todos** los integrantes | ☐ Equipo | URL del repositorio |
| 2 | Historial de ramas, commits y pull requests con revisión entre pares | ☐ Equipo | Ver `docs/CONTRIBUTING.md` |
| 3 | Código fuente completo Java + Spring Boot | ✔ En este proyecto | `src/` |
| 4 | README con instalación, configuración, ejecución, usuarios de prueba y módulos | ✔ | `README.md` |
| 5 | Script SQL para crear y poblar la BD | ✔ | `src/main/resources/creaTablas.sql` |
| 6 | Aplicación ejecutable localmente o desplegada | ✔ local / ☐ despliegue opcional | `mvn spring-boot:run` |
| 7 | Credenciales de prueba por rol | ✔ | README |
| 8 | Artículo científico en formato IEEE | ☐ Equipo | Esqueleto en `docs/articulo-ieee-esqueleto.md` |
| 9 | Presentación de defensa y demostración funcional | ☐ Equipo | Guion de 8 min de la entrega anterior |
| 10 | Evidencia de cliente real/potencial o análisis de mercado | ☐ Equipo | Plantilla en `docs/analisis-mercado-plantilla.md` |

## Requisitos funcionales mínimos

Ver la tabla "Cumplimiento de los requisitos funcionales mínimos" del README. Antes de entregar, verifiquen que:

- La base de datos que ustedes están construyendo mantiene los mismos nombres de tablas y columnas que usan las entidades (`src/main/java/com/evora/domain`), o ajusten las entidades.
- Ejecutaron el flujo completo con los tres roles: registrarse → cotizar → reservar → confirmar → pagar → comprobante PDF → reporte.
- Cada integrante puede explicar el módulo que programó.
