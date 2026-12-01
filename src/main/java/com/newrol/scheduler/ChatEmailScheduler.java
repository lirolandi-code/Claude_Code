package com.newrol.scheduler;

import com.newrol.form.UsuarioForm;
import com.newrol.manager.UsuarioManager;
import com.newrol.model.ChatMensaje;
import com.newrol.services.ChatConfiguracionService;
import com.newrol.services.ChatEmailService;
import com.newrol.services.ChatMensajeService;
import com.newrol.services.EmailConfiguracionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatEmailScheduler {

    @Autowired
    private ChatConfiguracionService chatConfiguracionService;

    @Autowired
    private EmailConfiguracionService emailConfiguracionService;

    @Autowired
    private ChatMensajeService chatMensajeService;

    @Autowired
    private UsuarioManager usuarioManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private ChatEmailService chatEmailService;

    private final Map<String, LocalDate> ultimaEjecucionPorCron =
            new HashMap<String, LocalDate>();

    @Scheduled(fixedDelay = 60000)
    public void revisarConfiguracion() {

        System.out.println(
                emailConfiguracionService.obtenerSmtpHost()
        );

        System.out.println(
                emailConfiguracionService.obtenerSmtpPort()
        );

        System.out.println(
                emailConfiguracionService.obtenerSmtpUsuario()
        );

        System.out.println(
                chatConfiguracionService.obtenerMailFrom()
        );

        List<String> crons =
                chatConfiguracionService.obtenerCronsEmail();

        System.out.println("Horarios configurados:");

        for (String cron : crons) {
            System.out.println(cron);
        }

        LocalTime ahora = LocalTime.now();

        LocalTime ahoraSinSegundos =
                LocalTime.of(
                        ahora.getHour(),
                        ahora.getMinute()
                );

        boolean esHorarioDeEnvio = false;
        String cronAProcesar = null;

        LocalDate hoy = LocalDate.now();

        for (String cron : crons) {

            LocalTime horaConfigurada =
                    obtenerHoraCron(cron);

            if (ahoraSinSegundos.equals(horaConfigurada)) {

                LocalDate ultimaEjecucion =
                        ultimaEjecucionPorCron.get(cron);

                if (hoy.equals(ultimaEjecucion)) {

                    System.out.println(
                            "El horario ya fue ejecutado hoy: "
                                    + cron
                    );

                    continue;
                }

                esHorarioDeEnvio = true;
                cronAProcesar = cron;

                break;
            }
        }

        System.out.println(
                "Es horario de envio?: "
                        + esHorarioDeEnvio
        );

        if (!esHorarioDeEnvio) {
            return;
        }

        try {

            List<ChatMensaje> mensajes =
                    chatMensajeService
                            .getMensajesPendientesNotificacion();

            if (mensajes == null || mensajes.isEmpty()) {

                System.out.println(
                        "No hay mensajes pendientes. "
                                + "No se envían correos."
                );

                ultimaEjecucionPorCron.put(
                        cronAProcesar,
                        hoy
                );

                return;
            }

            Map<Long, List<ChatMensaje>> mensajesPorUsuario =
                    new HashMap<Long, List<ChatMensaje>>();

            for (ChatMensaje mensaje : mensajes) {

                Long receptor =
                        mensaje.getReceptorIdUsuario();

                List<ChatMensaje> lista =
                        mensajesPorUsuario.get(receptor);

                if (lista == null) {

                    lista =
                            new ArrayList<ChatMensaje>();

                    mensajesPorUsuario.put(
                            receptor,
                            lista
                    );
                }

                lista.add(mensaje);
            }

            TransactionTemplate transactionTemplate =
                    new TransactionTemplate(
                            transactionManager
                    );

            for (Map.Entry<Long, List<ChatMensaje>> entry
                    : mensajesPorUsuario.entrySet()) {

                UsuarioForm usuario =
                        transactionTemplate.execute(
                                status ->
                                        usuarioManager.getById(
                                                entry.getKey().intValue()
                                        )
                        );

                if (usuario == null) {

                    System.out.println(
                            "No se encontro el usuario: "
                                    + entry.getKey()
                    );

                    continue;
                }

                if (usuario.getEmail() == null
                        || usuario.getEmail().trim().isEmpty()) {

                    System.out.println(
                            "El usuario "
                                    + usuario.getId()
                                    + " no tiene email configurado."
                    );

                    continue;
                }

                String cuerpo =
                        construirCuerpoCorreo(
                                usuario,
                                entry.getValue(),
                                transactionTemplate
                        );

                String asunto =
                        chatConfiguracionService
                                .obtenerEmailSubject();

                asunto = asunto.replace(
                        "{CANTIDAD}",
                        String.valueOf(
                                entry.getValue().size()
                        )
                );

                /*
                 * Primero enviamos.
                 * Si falla, no marcamos nada.
                 */
                chatEmailService.enviarNotificacion(
                        usuario.getEmail(),
                        asunto,
                        cuerpo
                );

                /*
                 * Después del envío correcto,
                 * marcamos cada mensaje como notificado
                 * mediante UPDATE, no mediante save().
                 */
                Date fechaNotificacion =
                        new Date();

                for (ChatMensaje mensaje
                        : entry.getValue()) {

                    chatMensajeService
                            .marcarNotificacionEmail(
                                    mensaje.getId(),
                                    fechaNotificacion
                            );
                }

                System.out.println(
                        "Correo enviado correctamente a: "
                                + usuario.getEmail()
                                + " - Mensajes notificados: "
                                + entry.getValue().size()
                );
            }

            ultimaEjecucionPorCron.put(
                    cronAProcesar,
                    hoy
            );

            System.out.println(
                    "Proceso finalizado. "
                            + "Horario marcado como ejecutado: "
                            + cronAProcesar
            );

        } catch (Exception e) {

            System.err.println(
                    "Error al procesar las notificaciones "
                            + "del horario: "
                            + cronAProcesar
            );

            e.printStackTrace();
        }
    }

    private LocalTime obtenerHoraCron(
            String horaConfigurada) {

        String[] partes =
                horaConfigurada.split(":");

        int hora =
                Integer.parseInt(partes[0]);

        int minuto =
                Integer.parseInt(partes[1]);

        return LocalTime.of(
                hora,
                minuto
        );
    }

    private String construirCuerpoCorreo(
            UsuarioForm usuario,
            List<ChatMensaje> mensajes,
            TransactionTemplate transactionTemplate) {

        StringBuilder cuerpo =
                new StringBuilder();

        cuerpo.append("Hola ")
                .append(usuario.getNombre())
                .append(",\n\n");

        cuerpo.append("Tenés ")
                .append(mensajes.size())
                .append(
                        mensajes.size() == 1
                                ? " mensaje sin leer.\n\n"
                                : " mensajes sin leer.\n\n"
                );

        cuerpo.append("Mensajes:\n\n");

        int i = 1;

        for (ChatMensaje mensaje : mensajes) {

            UsuarioForm emisor =
                    transactionTemplate.execute(
                            status ->
                                    usuarioManager.getById(
                                            mensaje
                                                    .getEmisorIdUsuario()
                                                    .intValue()
                                    )
                    );

            cuerpo.append(i++)
                    .append(") De: ")
                    .append(
                            emisor != null
                                    ? emisor.getNombre()
                                    : "Desconocido"
                    )
                    .append("\n");

            cuerpo.append("   ")
                    .append(mensaje.getMensaje())
                    .append("\n\n");
        }

        cuerpo.append(
                "Ingresá al sistema para responderlos."
        );

        return cuerpo.toString();
    }
}