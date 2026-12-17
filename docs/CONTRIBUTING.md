# Flujo de trabajo en GitHub

El historial de ramas, commits y pull requests es evidencia obligatoria: **cada integrante debe aportar código real con su propia cuenta**.

## Reglas

1. `main` siempre debe compilar y ejecutarse. Nadie sube directo a `main`: se protege la rama (Settings → Branches → *Require a pull request before merging* y al menos 1 aprobación).
2. Cada funcionalidad se trabaja en una rama `feature/<tema>` creada desde `main` actualizada.
3. Commits pequeños y con mensaje claro (`feat: ...`, `fix: ...`, `docs: ...`, `test: ...`).
4. Todo cambio entra por *pull request*, que **revisa otro integrante** (comentarios, solicitud de cambios y aprobación visibles en GitHub).
5. Cada commit debe tener el correo asociado a la cuenta de GitHub de quien lo hizo (`git config user.name` / `user.email`).

## Comandos

```bash
git clone <url-del-repositorio>
git checkout main && git pull
git checkout -b feature/nombre-del-tema
# ... trabajar ...
git add .
git commit -m "feat: descripcion corta"
git push -u origin feature/nombre-del-tema
# abrir el Pull Request en GitHub y pedir revision a un companero
```

## Sugerencia de reparto (una rama por tema; ajústenla a quien programó cada parte)

| Rama | Contenido |
|---|---|
| `feature/seguridad-registro` | Spring Security, tabla `ruta`, registro, login, recuperación de contraseña, perfil |
| `feature/catalogo-publico` | Salón, paquetes, calendario público, internacionalización |
| `feature/servicios-paquetes` | CRUD de servicios y paquetes, subida de imágenes, constantes |
| `feature/cotizaciones-reservaciones` | Cotizaciones y reservaciones del cliente |
| `feature/gestion-personal` | Calendario del personal, estados, pagos, consultas |
| `feature/reportes-pdf` | Reportes con Chart.js y comprobante PDF con OpenPDF |
| `feature/correo-notificaciones` | Correo de activación y notificaciones |

## Seguridad del repositorio

No suban contraseñas, claves SMTP ni el JSON de credenciales de Firebase. Usen variables de entorno (ver README). Si una credencial se subió por error, **cámbienla de inmediato**: borrar el commit no basta.
