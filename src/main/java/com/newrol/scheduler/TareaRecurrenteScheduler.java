package com.newrol.scheduler;

import com.newrol.manager.TareaManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;

@Component

public class TareaRecurrenteScheduler {
    @Autowired
    private TareaManager tareaManager;

    @Scheduled(cron = "0 0 2 * * ?")
    public void generarTareasRecurrentes() {

        Calendar hoy =
                Calendar.getInstance();

        int diaActual =
                hoy.get(Calendar.DAY_OF_MONTH);

        int ultimoDiaMes =
                hoy.getActualMaximum(
                        Calendar.DAY_OF_MONTH
                );

        int diasRestantes =
                ultimoDiaMes - diaActual;


        /*
         * Solo hacemos algo durante
         * los últimos 7 días del mes.
         */
        if (diasRestantes > 6) {
            return;
        }


        try {

            tareaManager.generarTareasMesSiguiente();

        } catch (Exception e) {

            System.err.println(
                    "Error al generar tareas recurrentes del próximo mes."
            );

            e.printStackTrace();
        }
    }}
