package com.evora.service;

import com.evora.domain.Pago;
import com.evora.domain.Reservacion;
import com.evora.domain.Servicio;
import com.evora.dto.ResumenPago;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

/**
 * Genera el comprobante de la reservacion en PDF con OpenPDF (libreria investigada por el equipo,
 * no vista en clase). Incluye datos del evento, servicios, pagos y saldo.
 */
@Service
@RequiredArgsConstructor
public class ComprobanteService {

    private static final Color CIRUELA = new Color(75, 29, 63);
    private static final Color DORADO = new Color(184, 146, 63);
    private static final Color GRIS = new Color(244, 235, 242);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final MessageSource messageSource;
    private final ConstanteService constanteService;

    public byte[] generar(Reservacion r, List<Servicio> servicios, List<Pago> pagos,
            ResumenPago resumen, Locale locale) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, CIRUELA);
            Font fSub = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Font fSeccion = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, CIRUELA);
            Font fEtiqueta = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
            Font fTexto = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font fTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK);

            documento.add(new Paragraph(constanteService.getValor("salon.nombre", "Évora"), fTitulo));
            documento.add(new Paragraph(constanteService.getValor("salon.ubicacion", "")
                    + "  |  " + constanteService.getValor("salon.telefono", ""), fSub));
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(msg("comprobante.titulo", locale) + " #" + r.getIdReservacion(), fSeccion));
            documento.add(new Paragraph(msg("reservacion.estado", locale) + ": "
                    + msg("estado." + r.getEstado().name(), locale), fTexto));
            documento.add(new Paragraph(" "));

            // Datos del evento
            PdfPTable evento = tabla(2, new float[]{1f, 2.2f});
            fila(evento, msg("cotizacion.cliente", locale), r.getUsuario().getNombreCompleto(), fEtiqueta, fTexto);
            fila(evento, msg("usuario.correo", locale), r.getUsuario().getCorreo(), fEtiqueta, fTexto);
            fila(evento, msg("evento.tipo", locale), msg("tipoEvento." + r.getTipoEvento().name(), locale), fEtiqueta, fTexto);
            fila(evento, msg("evento.fecha", locale), r.getFechaEvento().format(FECHA), fEtiqueta, fTexto);
            fila(evento, msg("evento.horario", locale),
                    r.getHoraInicio().format(HORA) + " - " + r.getHoraFin().format(HORA), fEtiqueta, fTexto);
            fila(evento, msg("evento.invitados", locale), String.valueOf(r.getCantidadInvitados()), fEtiqueta, fTexto);
            fila(evento, msg("evento.paquete", locale),
                    r.getPaquete() != null ? r.getPaquete().getNombre() : msg("evento.sinPaquete", locale), fEtiqueta, fTexto);
            documento.add(evento);

            // Servicios contratados
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(msg("reservacion.serviciosContratados", locale), fSeccion));
            if (servicios.isEmpty()) {
                documento.add(new Paragraph(msg("reservacion.sinServicios", locale), fTexto));
            } else {
                for (Servicio s : servicios) {
                    documento.add(new Paragraph("- " + s.getNombre(), fTexto));
                }
            }

            // Pagos
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(msg("pago.titulo", locale), fSeccion));
            if (pagos.isEmpty()) {
                documento.add(new Paragraph(msg("pago.vacio", locale), fTexto));
            } else {
                PdfPTable tPagos = tabla(3, new float[]{1.2f, 2f, 1.5f});
                encabezado(tPagos, msg("pago.fecha", locale), fEtiqueta);
                encabezado(tPagos, msg("pago.metodo", locale), fEtiqueta);
                encabezado(tPagos, msg("pago.monto", locale), fEtiqueta);
                for (Pago p : pagos) {
                    celda(tPagos, p.getFechaPago().format(FECHA), fTexto, Element.ALIGN_LEFT);
                    celda(tPagos, msg("metodo." + p.getMetodo().name(), locale)
                            + (p.getReferencia() != null ? " (" + p.getReferencia() + ")" : ""), fTexto, Element.ALIGN_LEFT);
                    celda(tPagos, dinero(p.getMonto()), fTexto, Element.ALIGN_RIGHT);
                }
                documento.add(tPagos);
            }

            // Totales
            documento.add(new Paragraph(" "));
            PdfPTable totales = tabla(2, new float[]{2f, 1.5f});
            totalFila(totales, msg("pago.total", locale), dinero(resumen.getTotal()), fEtiqueta);
            totalFila(totales, msg("pago.pagado", locale), dinero(resumen.getPagado()), fEtiqueta);
            totalFila(totales, msg("pago.saldo", locale), dinero(resumen.getSaldo()), fTotal);
            documento.add(totales);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(msg("comprobante.pie", locale), fSub));
            documento.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el comprobante PDF", e);
        }
        return salida.toByteArray();
    }

    private String msg(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, locale);
    }

    //En el PDF se usa el codigo CRC porque la fuente estandar no incluye el simbolo del colon
    private String dinero(BigDecimal valor) {
        return "CRC " + String.format(Locale.US, "%,.2f", valor);
    }

    private PdfPTable tabla(int columnas, float[] anchos) throws DocumentException {
        PdfPTable t = new PdfPTable(columnas);
        t.setWidthPercentage(100);
        t.setWidths(anchos);
        return t;
    }

    private void fila(PdfPTable t, String etiqueta, String valor, Font fEtiqueta, Font fTexto) {
        PdfPCell a = new PdfPCell(new Phrase(etiqueta, fEtiqueta));
        a.setBorder(Rectangle.BOTTOM);
        a.setBorderColor(Color.LIGHT_GRAY);
        a.setPadding(5);
        a.setBackgroundColor(GRIS);
        PdfPCell b = new PdfPCell(new Phrase(valor, fTexto));
        b.setBorder(Rectangle.BOTTOM);
        b.setBorderColor(Color.LIGHT_GRAY);
        b.setPadding(5);
        t.addCell(a);
        t.addCell(b);
    }

    private void encabezado(PdfPTable t, String texto, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(texto, f));
        c.setBackgroundColor(GRIS);
        c.setBorderColor(DORADO);
        c.setPadding(5);
        t.addCell(c);
    }

    private void celda(PdfPTable t, String texto, Font f, int alineacion) {
        PdfPCell c = new PdfPCell(new Phrase(texto, f));
        c.setHorizontalAlignment(alineacion);
        c.setBorderColor(Color.LIGHT_GRAY);
        c.setPadding(5);
        t.addCell(c);
    }

    private void totalFila(PdfPTable t, String etiqueta, String valor, Font f) {
        PdfPCell a = new PdfPCell(new Phrase(etiqueta, f));
        a.setBorder(Rectangle.NO_BORDER);
        a.setHorizontalAlignment(Element.ALIGN_RIGHT);
        PdfPCell b = new PdfPCell(new Phrase(valor, f));
        b.setBorder(Rectangle.NO_BORDER);
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(a);
        t.addCell(b);
    }
}
