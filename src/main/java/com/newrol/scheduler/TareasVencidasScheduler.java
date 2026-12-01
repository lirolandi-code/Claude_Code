package com.newrol.scheduler;

import com.newrol.services.ServiceTarea;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TareasVencidasScheduler {

    @Autowired
    private ServiceTarea tareaService;


    /*
     * Todos los días a las 00:05.
     */
    @Scheduled(cron = "0 5 0 * * *")
    public void marcarTareasVencidas() {

        try {

            int cantidad =
                    tareaService.marcarTareasVencidas();

            System.out.println(
                    "Tareas marcadas como vencidas: "
                            + cantidad
            );

        } catch (Exception e) {

            System.err.println(
                    "Error al marcar tareas vencidas."
            );

            e.printStackTrace();
        }
    }
}