package com.evora.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/** Envio de correos HTML. Si evora.correo.habilitado=false no se envia nada. */
@Slf4j
@Service
public class CorreoService {

    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean habilitado;

    public CorreoService(ObjectProvider<JavaMailSender> mailSender,
            @Value("${evora.correo.habilitado:false}") boolean habilitado) {
        this.mailSender = mailSender;
        this.habilitado = habilitado;
    }

    public boolean isHabilitado() {
        return habilitado;
    }

    public void enviarCorreoHtml(String para, String asunto, String contenido) throws MessagingException {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (!habilitado || sender == null) {
            log.info("Correo deshabilitado: no se envio '{}' a {}", asunto, para);
            return;
        }
        MimeMessage mensaje = sender.createMimeMessage();
        MimeMessageHelper correo = new MimeMessageHelper(mensaje, true, "UTF-8");
        correo.setTo(para);
        correo.setSubject(asunto);
        correo.setText(contenido, true);
        sender.send(mensaje);
    }
}
