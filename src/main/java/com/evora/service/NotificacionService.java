package com.evora.service;

import com.evora.domain.Reservacion;
import java.math.BigDecimal;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

/**
 * Avisa por correo al cliente cuando cambia el estado de su reservacion o se registra un pago.
 * Un fallo al enviar el correo nunca debe afectar la operacion principal.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final CorreoService correoService;
    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    public void cambioDeEstado(Reservacion r) {
        if (!correoService.isHabilitado()) {
            return;
        }
        Locale locale = LocaleContextHolder.getLocale();
        String estado = messageSource.getMessage("estado." + r.getEstado().name(), null, locale);
        enviar(r, "notificacion.estado.asunto", new Object[]{r.getIdReservacion()},
                "notificacion.estado.cuerpo",
                new Object[]{r.getUsuario().getNombre(), r.getIdReservacion(), r.getFechaEvento().toString(), estado, enlace(r)});
    }

    public void pagoRegistrado(Reservacion r, BigDecimal monto, BigDecimal saldo) {
        if (!correoService.isHabilitado()) {
            return;
        }
        enviar(r, "notificacion.pago.asunto", new Object[]{r.getIdReservacion()},
                "notificacion.pago.cuerpo",
                new Object[]{r.getUsuario().getNombre(), r.getIdReservacion(), dinero(monto), dinero(saldo), enlace(r)});
    }

    private String enlace(Reservacion r) {
        return constanteService.getValor("app.url", "http://localhost:8080") + "/reservacion/detalle/" + r.getIdReservacion();
    }

    private String dinero(BigDecimal valor) {
        String simbolo = messageSource.getMessage("moneda.simbolo", null, LocaleContextHolder.getLocale());
        return simbolo + String.format(Locale.US, "%,.2f", valor);
    }

    private void enviar(Reservacion r, String claveAsunto, Object[] argsAsunto, String claveCuerpo, Object[] argsCuerpo) {
        try {
            Locale locale = LocaleContextHolder.getLocale();
            correoService.enviarCorreoHtml(r.getUsuario().getCorreo(),
                    messageSource.getMessage(claveAsunto, argsAsunto, locale),
                    messageSource.getMessage(claveCuerpo, argsCuerpo, locale));
        } catch (Exception e) {
            log.warn("No se pudo enviar la notificacion de la reservacion {}", r.getIdReservacion(), e);
        }
    }
}
