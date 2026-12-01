package com.newrol.scheduler;

import com.newrol.form.UsuarioForm;
import com.newrol.manager.UsuarioManager;
import com.newrol.model.Tarea;
import com.newrol.services.ServiceTarea;
import com.newrol.services.TareasConfiguracionService;
import com.newrol.services.TareasEmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TareasEmailScheduler {

    @Autowired
    private TareasConfiguracionService tareasConfiguracionService;

    @Autowired
    private ServiceTarea tareaService;

    @Autowired
    private TareasEmailService tareasEmailService;

    @Autowired
    private UsuarioManager usuarioManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    /*
     * Solamente sirven para evitar que el scheduler
     * ejecute dos veces el mismo proceso durante el mismo día.
     */
    private LocalDate ultimaEjecucionResumen;

    private LocalDate ultimaEjecucionVencimiento;


    @Scheduled(fixedDelay = 60000)
    public void revisarTareas() {

        /*
         * Habilitación general de emails de tareas.
         */
        try {

            if (!tareasConfiguracionService
                    .obtenerEmailHabilitado()) {

                return;
            }

        } catch (Exception e) {

            System.err.println(
                    "Error al leer la configuración general de emails de tareas."
            );

            e.printStackTrace();

            return;
        }


        /*
         * Los dos procesos son independientes.
         *
         * Si falla uno, igualmente intentamos ejecutar el otro.
         */
        try {

            revisarResumen();

        } catch (Exception e) {

            System.err.println(
                    "Error al procesar el resumen de tareas."
            );

            e.printStackTrace();
        }


        try {

            revisarTareasProximasAVencer();

        } catch (Exception e) {

            System.err.println(
                    "Error al procesar tareas próximas a vencer."
            );

            e.printStackTrace();
        }
    }


    /*
     * =========================================================
     * RESUMEN DE TAREAS DEL MES
     * =========================================================
     *
     * El contenido siempre son las tareas del mes actual.
     *
     * La frecuencia puede ser:
     *
     * SEMANAL:
     *   TAREAS_EMAIL_RESUMEN_DIAS_SEMANA = 1,3,5
     *
     * MENSUAL:
     *   TAREAS_EMAIL_RESUMEN_DIA_MES = 10
     *
     */
    private void revisarResumen() {

        if (!tareasConfiguracionService
                .obtenerResumenHabilitado()) {

            return;
        }

        LocalDate hoy =
                LocalDate.now();

        LocalTime ahora =
                LocalTime.now();

        LocalTime horaConfigurada =
                LocalTime.parse(
                        tareasConfiguracionService
                                .obtenerResumenHora()
                );

        /*
         * Primero verificamos la hora.
         */
        if (!esHorario(
                ahora,
                horaConfigurada)) {

            return;
        }

        /*
         * Verificamos si hoy corresponde ejecutar
         * según la frecuencia configurada.
         */
        if (!correspondeEjecutarResumen(hoy)) {

            return;
        }

        /*
         * Evita repetir el envío durante el mismo día.
         */
        if (ultimaEjecucionResumen != null
                && hoy.equals(
                ultimaEjecucionResumen)) {

            return;
        }

        System.out.println(
                "Procesando resumen de tareas abiertas."
        );

        /*
         * Ahora trae TODAS las tareas abiertas,
         * sin importar la fecha.
         */
        List<Tarea> tareas =
                tareaService.getTareasAbiertas();

        if (tareas == null
                || tareas.isEmpty()) {

            System.out.println(
                    "No hay tareas abiertas para enviar."
            );

            ultimaEjecucionResumen =
                    hoy;

            return;
        }

        enviarResumen(
                tareas
        );

        ultimaEjecucionResumen =
                hoy;

        System.out.println(
                "Proceso de resumen de tareas finalizado."
        );
    }
    private boolean correspondeEjecutarResumen(
            LocalDate hoy) {

        String frecuencia =
                tareasConfiguracionService
                        .obtenerResumenFrecuencia();


        /*
         * ==========================
         * FRECUENCIA SEMANAL
         * ==========================
         */
        if ("SEMANAL".equals(frecuencia)) {

            String diasConfigurados =
                    tareasConfiguracionService
                            .obtenerResumenDiasSemana();


            if (diasConfigurados == null
                    || diasConfigurados
                    .trim().isEmpty()) {

                throw new RuntimeException(
                        "TAREAS_EMAIL_RESUMEN_DIAS_SEMANA "
                                + "debe estar configurado cuando "
                                + "la frecuencia es SEMANAL"
                );
            }


            /*
             * Java devuelve:
             *
             * Lunes = 1
             * ...
             * Domingo = 7
             *
             * Nosotros usamos:
             *
             * Domingo = 0
             * Lunes = 1
             * ...
             * Sábado = 6
             */
            int diaActual =
                    hoy.getDayOfWeek()
                            .getValue() % 7;


            String[] dias =
                    diasConfigurados.split(",");


            for (String diaTexto : dias) {

                String valor =
                        diaTexto.trim();

                if (valor.isEmpty()) {
                    continue;
                }


                int dia;

                try {

                    dia =
                            Integer.parseInt(
                                    valor
                            );

                } catch (NumberFormatException e) {

                    throw new RuntimeException(
                            "Día de semana inválido en "
                                    + "TAREAS_EMAIL_RESUMEN_DIAS_SEMANA: "
                                    + valor
                    );
                }


                if (dia < 0 || dia > 6) {

                    throw new RuntimeException(
                            "Los días configurados en "
                                    + "TAREAS_EMAIL_RESUMEN_DIAS_SEMANA "
                                    + "deben estar entre 0 y 6"
                    );
                }


                if (dia == diaActual) {

                    return true;
                }
            }


            return false;
        }


        /*
         * ==========================
         * FRECUENCIA MENSUAL
         * ==========================
         */
        if ("MENSUAL".equals(frecuencia)) {

            Integer diaMes =
                    tareasConfiguracionService
                            .obtenerResumenDiaMes();


            if (diaMes == null) {

                throw new RuntimeException(
                        "TAREAS_EMAIL_RESUMEN_DIA_MES "
                                + "debe estar configurado cuando "
                                + "la frecuencia es MENSUAL"
                );
            }


            return hoy.getDayOfMonth()
                    == diaMes;
        }


        /*
         * En realidad nunca debería llegar acá,
         * porque TareasConfiguracionService ya valida
         * SEMANAL / MENSUAL.
         */
        return false;
    }


    /*
     * =========================================================
     * ENVÍO DEL RESUMEN
     * =========================================================
     */
    private void enviarResumen(
            List<Tarea> tareas) {

        Map<Integer, List<Tarea>> tareasPorUsuario =
                agruparTareasPorUsuario(
                        tareas
                );


        TransactionTemplate transactionTemplate =
                new TransactionTemplate(
                        transactionManager
                );


        for (Map.Entry<Integer, List<Tarea>> entry
                : tareasPorUsuario.entrySet()) {

            Integer idUsuario =
                    entry.getKey();

            List<Tarea> tareasDelUsuario =
                    entry.getValue();


            UsuarioForm usuario =
                    obtenerUsuario(
                            transactionTemplate,
                            idUsuario
                    );


            if (!usuarioValido(
                    usuario,
                    idUsuario)) {

                continue;
            }


            String cuerpo =
                    construirCuerpoCorreoResumen(
                            usuario,
                            tareasDelUsuario
                    );


            String asunto =
                    tareasConfiguracionService
                            .obtenerResumenSubject();


            asunto =
                    asunto.replace(
                            "{CANTIDAD}",
                            String.valueOf(
                                    tareasDelUsuario.size()
                            )
                    );


            tareasEmailService
                    .enviarNotificacion(
                            usuario.getEmail(),
                            asunto,
                            cuerpo
                    );


            /*
             * Guardamos cuándo apareció por última vez
             * en un resumen.
             *
             * IMPORTANTE:
             *
             * getTareasDelMes() NO filtra usando esta fecha.
             * Por eso la tarea puede volver a aparecer
             * la semana siguiente.
             */
            transactionTemplate.execute(
                    status -> {

                        Date fechaNotificacion =
                                new Date();


                        for (Tarea tarea
                                : tareasDelUsuario) {

                            tarea.setFechaNotificacionEmailMensual(
                                    fechaNotificacion
                            );

                            tareaService.saveOrUpdate(
                                    tarea
                            );
                        }

                        return null;
                    }
            );


            System.out.println(
                    "Resumen de tareas enviado a: "
                            + usuario.getEmail()
                            + " - Cantidad: "
                            + tareasDelUsuario.size()
            );
        }
    }


    /*
     * =========================================================
     * TAREAS PRÓXIMAS A VENCER
     * =========================================================
     *
     * Este proceso NO depende de SEMANAL/MENSUAL.
     *
     * Se revisa todos los días a la hora configurada.
     *
     * Si DIAS_ANTES = 2:
     *
     * hoy 10 -> busca tareas que vencen el día 12.
     */
    private void revisarTareasProximasAVencer() {

        if (!tareasConfiguracionService
                .obtenerVencimientoHabilitado()) {

            return;
        }


        LocalDate hoy =
                LocalDate.now();

        LocalTime ahora =
                LocalTime.now();


        LocalTime horaConfigurada =
                LocalTime.parse(
                        tareasConfiguracionService
                                .obtenerVencimientoHora()
                );


        if (!esHorario(
                ahora,
                horaConfigurada)) {

            return;
        }


        if (ultimaEjecucionVencimiento != null
                && hoy.equals(
                ultimaEjecucionVencimiento)) {

            return;
        }


        int diasAntes =
                tareasConfiguracionService
                        .obtenerVencimientoDiasAntes();


        LocalDate fechaObjetivo =
                hoy.plusDays(
                        diasAntes
                );


        Date fechaDesde =
                convertirADate(
                        fechaObjetivo
                );


        Date fechaHasta =
                convertirADate(
                        fechaObjetivo.plusDays(1)
                );


        System.out.println(
                "Buscando tareas que vencen el: "
                        + fechaObjetivo
        );


        List<Tarea> tareas =
                tareaService
                        .getTareasProximasAVencer(
                                fechaDesde,
                                fechaHasta
                        );


        if (tareas == null
                || tareas.isEmpty()) {

            System.out.println(
                    "No hay tareas próximas a vencer."
            );

            ultimaEjecucionVencimiento =
                    hoy;

            return;
        }


        enviarTareasProximasAVencer(
                tareas
        );


        ultimaEjecucionVencimiento =
                hoy;


        System.out.println(
                "Proceso de vencimientos finalizado."
        );
    }


    /*
     * =========================================================
     * ENVÍO DE TAREAS PRÓXIMAS A VENCER
     * =========================================================
     */
    private void enviarTareasProximasAVencer(
            List<Tarea> tareas) {

        Map<Integer, List<Tarea>> tareasPorUsuario =
                agruparTareasPorUsuario(
                        tareas
                );


        TransactionTemplate transactionTemplate =
                new TransactionTemplate(
                        transactionManager
                );


        for (Map.Entry<Integer, List<Tarea>> entry
                : tareasPorUsuario.entrySet()) {

            Integer idUsuario =
                    entry.getKey();

            List<Tarea> tareasDelUsuario =
                    entry.getValue();


            UsuarioForm usuario =
                    obtenerUsuario(
                            transactionTemplate,
                            idUsuario
                    );


            if (!usuarioValido(
                    usuario,
                    idUsuario)) {

                continue;
            }


            String cuerpo =
                    construirCuerpoCorreoVencimiento(
                            usuario,
                            tareasDelUsuario
                    );


            String asunto =
                    tareasConfiguracionService
                            .obtenerVencimientoSubject();


            asunto =
                    asunto.replace(
                            "{CANTIDAD}",
                            String.valueOf(
                                    tareasDelUsuario.size()
                            )
                    );


            tareasEmailService
                    .enviarNotificacion(
                            usuario.getEmail(),
                            asunto,
                            cuerpo
                    );


            /*
             * El aviso de vencimiento SÍ se envía
             * una sola vez por tarea.
             */
            transactionTemplate.execute(
                    status -> {

                        Date fechaNotificacion =
                                new Date();


                        for (Tarea tarea
                                : tareasDelUsuario) {

                            tarea.setFechaNotificacionEmailVencimiento(
                                    fechaNotificacion
                            );

                            tareaService.saveOrUpdate(
                                    tarea
                            );
                        }

                        return null;
                    }
            );


            System.out.println(
                    "Correo de vencimientos enviado a: "
                            + usuario.getEmail()
                            + " - Cantidad: "
                            + tareasDelUsuario.size()
            );
        }
    }


    /*
     * =========================================================
     * AUXILIARES
     * =========================================================
     */

    private boolean esHorario(
            LocalTime ahora,
            LocalTime horaConfigurada) {

        return ahora.getHour()
                == horaConfigurada.getHour()
                &&
                ahora.getMinute()
                        == horaConfigurada.getMinute();
    }


    private UsuarioForm obtenerUsuario(
            TransactionTemplate transactionTemplate,
            final Integer idUsuario) {

        return transactionTemplate.execute(
                status ->
                        usuarioManager.getById(
                                idUsuario
                        )
        );
    }


    private boolean usuarioValido(
            UsuarioForm usuario,
            Integer idUsuario) {

        if (usuario == null) {

            System.out.println(
                    "No se encontró el usuario: "
                            + idUsuario
            );

            return false;
        }


        if (usuario.getEmail() == null
                || usuario.getEmail()
                .trim().isEmpty()) {

            System.out.println(
                    "El usuario "
                            + usuario.getId()
                            + " no tiene email configurado."
            );

            return false;
        }


        return true;
    }


    private Map<Integer, List<Tarea>>
    agruparTareasPorUsuario(
            List<Tarea> tareas) {

        Map<Integer, List<Tarea>> tareasPorUsuario =
                new HashMap<Integer, List<Tarea>>();


        for (Tarea tarea : tareas) {

            Integer idUsuario =
                    tarea.getIdUsuario();


            if (idUsuario == null) {

                System.out.println(
                        "La tarea "
                                + tarea.getId()
                                + " no tiene usuario asignado."
                );

                continue;
            }


            List<Tarea> lista =
                    tareasPorUsuario.get(
                            idUsuario
                    );


            if (lista == null) {

                lista =
                        new ArrayList<Tarea>();

                tareasPorUsuario.put(
                        idUsuario,
                        lista
                );
            }


            lista.add(
                    tarea
            );
        }


        return tareasPorUsuario;
    }


    /*
     * =========================================================
     * CUERPO DEL RESUMEN
     * =========================================================
     */
    private String construirCuerpoCorreoResumen(
            UsuarioForm usuario,
            List<Tarea> tareas) {

        StringBuilder cuerpo =
                new StringBuilder();


        SimpleDateFormat formatoFecha =
                new SimpleDateFormat(
                        "dd/MM/yyyy"
                );


        cuerpo.append("Hola ")
                .append(usuario.getNombre())
                .append(",\n\n");


        /*
         * Sacamos la frase:
         *
         * "Este es el resumen de tus tareas del mes"
         *
         * porque habíamos hablado de no dejar
         * ese texto fijo acá.
         *
         * Por ahora directamente mostramos la lista.
         */
        cuerpo.append("Tareas del mes:\n\n");


        int numero = 1;


        for (Tarea tarea : tareas) {

            cuerpo.append(numero++)
                    .append(") ")
                    .append(tarea.getTitulo())
                    .append("\n");


            if (tarea.getDescripcion() != null
                    && !tarea.getDescripcion()
                    .trim().isEmpty()) {

                cuerpo.append(
                                "   Descripción: "
                        )
                        .append(
                                tarea.getDescripcion()
                        )
                        .append("\n");
            }


            if (tarea.getFecha() != null) {

                cuerpo.append(
                                "   Fecha: "
                        )
                        .append(
                                formatoFecha.format(
                                        tarea.getFecha()
                                )
                        )
                        .append("\n");
            }


            cuerpo.append(
                            "   Estado: "
                    )
                    .append(
                            obtenerDescripcionEstado(
                                    tarea.getEstado()
                            )
                    )
                    .append("\n\n");
        }


        cuerpo.append(
                "Ingresá al sistema para gestionar las tareas."
        );


        return cuerpo.toString();
    }


    /*
     * =========================================================
     * CUERPO DE VENCIMIENTOS
     * =========================================================
     */
    private String construirCuerpoCorreoVencimiento(
            UsuarioForm usuario,
            List<Tarea> tareas) {

        StringBuilder cuerpo =
                new StringBuilder();


        SimpleDateFormat formatoFecha =
                new SimpleDateFormat(
                        "dd/MM/yyyy"
                );


        cuerpo.append("Hola ")
                .append(usuario.getNombre())
                .append(",\n\n");


        cuerpo.append("Tenés ")
                .append(tareas.size())
                .append(
                        tareas.size() == 1
                                ? " tarea próxima a vencer.\n\n"
                                : " tareas próximas a vencer.\n\n"
                );


        int numero = 1;


        for (Tarea tarea : tareas) {

            cuerpo.append(numero++)
                    .append(") ")
                    .append(tarea.getTitulo())
                    .append("\n");


            if (tarea.getDescripcion() != null
                    && !tarea.getDescripcion()
                    .trim().isEmpty()) {

                cuerpo.append(
                                "   Descripción: "
                        )
                        .append(
                                tarea.getDescripcion()
                        )
                        .append("\n");
            }


            if (tarea.getFecha() != null) {

                cuerpo.append(
                                "   Fecha de vencimiento: "
                        )
                        .append(
                                formatoFecha.format(
                                        tarea.getFecha()
                                )
                        )
                        .append("\n");
            }


            cuerpo.append("\n");
        }


        cuerpo.append(
                "Ingresá al sistema para gestionar las tareas."
        );


        return cuerpo.toString();
    }


    private String obtenerDescripcionEstado(
            String estado) {

        if ("A".equals(estado)) {
            return "Abierta";
        }

        if ("C".equals(estado)) {
            return "Cerrada";
        }

        return estado != null
                ? estado
                : "";
    }


    private Date convertirADate(
            LocalDate fecha) {

        return Date.from(
                fecha.atStartOfDay(
                        ZoneId.systemDefault()
                ).toInstant()
        );
    }
}