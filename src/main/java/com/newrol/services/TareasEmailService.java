package com.newrol.services;

import java.io.File;
import java.util.Properties;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class TareasEmailService {

    @Autowired
    private EmailConfiguracionService emailConfiguracionService;

    @Autowired
    private TareasConfiguracionService tareasConfiguracionService;

    public void enviarNotificacion(
            String destinatario,
            String asunto,
            String cuerpo) {

        try {

            JavaMailSenderImpl mailSender =
                    crearMailSender();

            MimeMessage mensaje =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            mensaje,
                            true,
                            "UTF-8"
                    );

            helper.setFrom(
                    tareasConfiguracionService.obtenerMailFrom(),
                    tareasConfiguracionService.obtenerMailAlias()
            );

            helper.setTo(destinatario);
            helper.setSubject(asunto);

            String rutaLogo =
                    tareasConfiguracionService.obtenerLogoCorreo();

            File logo = null;

            if (rutaLogo != null
                    && !rutaLogo.trim().isEmpty()) {

                logo = new File(rutaLogo.trim());
            }

            boolean mostrarLogo =
                    logo != null
                            && logo.exists()
                            && logo.isFile();

            String cuerpoHtml =
                    construirHtmlCorreo(
                            cuerpo,
                            mostrarLogo
                    );

            helper.setText(
                    cuerpoHtml,
                    true
            );

            if (mostrarLogo) {

                helper.addInline(
                        "logoEmpresa",
                        new FileSystemResource(logo)
                );
            }

            mailSender.send(mensaje);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error enviando correo de tareas.",
                    e
            );
        }
    }

    private JavaMailSenderImpl crearMailSender() {

        JavaMailSenderImpl mailSender =
                new JavaMailSenderImpl();

        mailSender.setHost(
                emailConfiguracionService.obtenerSmtpHost()
        );

        mailSender.setPort(
                emailConfiguracionService.obtenerSmtpPort()
        );

        mailSender.setUsername(
                emailConfiguracionService.obtenerSmtpUsuario()
        );

        mailSender.setPassword(
                emailConfiguracionService.obtenerSmtpPassword()
        );

        mailSender.setDefaultEncoding("UTF-8");

        Properties propiedades =
                new Properties();

        propiedades.put(
                "mail.smtp.auth",
                emailConfiguracionService
                        .obtenerSmtpAuth()
                        .toString()
        );

        propiedades.put(
                "mail.smtp.starttls.enable",
                emailConfiguracionService
                        .obtenerSmtpStartTls()
                        .toString()
        );

        propiedades.put(
                "mail.smtp.ssl.protocols",
                "TLSv1.2"
        );

        mailSender.setJavaMailProperties(
                propiedades
        );

        return mailSender;
    }

    private String construirHtmlCorreo(
            String cuerpo,
            boolean mostrarLogo) {

        StringBuilder html =
                new StringBuilder();

        html.append("<html>");

        html.append(
                "<body style='font-family:Arial,Helvetica,sans-serif;"
                        + "font-size:14px;color:#333;'>"
        );

        html.append(
                cuerpo.replace("\n", "<br>")
        );

        html.append("<br><br>");
        html.append("<hr>");

        html.append(
                "<p style='font-size:12px;color:#777;'>"
        );

        html.append(
                "Este es un correo generado automáticamente "
                        + "por el sistema de tareas."
        );

        html.append("</p>");

        if (mostrarLogo) {

            html.append(
                    "<div style='text-align:center;'>"
            );

            html.append(
                    "<img src='cid:logoEmpresa' "
                            + "style='max-width:180px;'/>"
            );

            html.append("</div>");
        }

        html.append("</body>");
        html.append("</html>");

        return html.toString();
    }
    @Async("tareasEmailExecutor")
    public void enviarNotificacionAsync(
            String destinatario,
            String asunto,
            String cuerpo) {

        enviarNotificacion(
                destinatario,
                asunto,
                cuerpo
        );
    }

}