package com.newrol.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import com.newrol.form.VariableForm;
import com.newrol.manager.VariablesManager;

@Service
public class TareasConfiguracionService {

    @Autowired
    private VariablesManager variablesManager;

    private final TransactionTemplate transactionTemplate;

    @Autowired
    public TareasConfiguracionService(
            PlatformTransactionManager transactionManager) {

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);

        this.transactionTemplate.setReadOnly(true);
    }


    /*
     * =========================================================
     * MÉTODOS GENERALES PARA LEER VARIABLES
     * =========================================================
     */

    public String obtenerValor(final String codigo) {

        return transactionTemplate.execute(
                new TransactionCallback<String>() {

                    @Override
                    public String doInTransaction(
                            TransactionStatus status) {

                        VariableForm variable =
                                variablesManager.getByCodigo(codigo);

                        if (variable == null) {
                            return null;
                        }

                        return variable.getValor();
                    }
                }
        );
    }


    public String obtenerValorObligatorio(
            String codigo) {

        String valor =
                obtenerValor(codigo);

        if (valor == null
                || valor.trim().isEmpty()) {

            throw new RuntimeException(
                    "No existe la variable: "
                            + codigo
            );
        }

        return valor.trim();
    }


    /*
     * =========================================================
     * CONFIGURACIÓN GENERAL DE EMAIL DE TAREAS
     * =========================================================
     */

    public Boolean obtenerEmailHabilitado() {

        return Boolean.valueOf(
                obtenerValorObligatorio(
                        "TAREAS_EMAIL_HABILITADO"
                )
        );
    }


    public String obtenerMailFrom() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_FROM"
        );
    }


    public String obtenerMailAlias() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_ALIAS"
        );
    }


    public String obtenerLogoCorreo() {

        return obtenerValor(
                "TAREAS_EMAIL_LOGO"
        );
    }


    /*
     * =========================================================
     * RESUMEN DE TAREAS DEL MES
     *
     * El contenido siempre corresponde a las tareas del mes.
     *
     * La frecuencia puede ser:
     *
     * SEMANAL
     *   Ejemplo:
     *   TAREAS_EMAIL_RESUMEN_DIAS_SEMANA = 1,3,5
     *
     * MENSUAL
     *   Ejemplo:
     *   TAREAS_EMAIL_RESUMEN_DIA_MES = 10
     * =========================================================
     */

    public Boolean obtenerResumenHabilitado() {

        return Boolean.valueOf(
                obtenerValorObligatorio(
                        "TAREAS_EMAIL_RESUMEN_HABILITADO"
                )
        );
    }


    public String obtenerResumenFrecuencia() {

        String frecuencia =
                obtenerValorObligatorio(
                        "TAREAS_EMAIL_RESUMEN_FRECUENCIA"
                ).toUpperCase();

        if (!"SEMANAL".equals(frecuencia)
                && !"MENSUAL".equals(frecuencia)) {

            throw new RuntimeException(
                    "TAREAS_EMAIL_RESUMEN_FRECUENCIA "
                            + "debe ser SEMANAL o MENSUAL"
            );
        }

        return frecuencia;
    }


    /*
     * Días de semana:
     *
     * 0 = Domingo
     * 1 = Lunes
     * 2 = Martes
     * 3 = Miércoles
     * 4 = Jueves
     * 5 = Viernes
     * 6 = Sábado
     *
     * Puede tener varios:
     *
     * 1,3,5
     */
    public String obtenerResumenDiasSemana() {

        String valor =
                obtenerValor(
                        "TAREAS_EMAIL_RESUMEN_DIAS_SEMANA"
                );

        if (valor == null
                || valor.trim().isEmpty()) {

            return null;
        }

        return valor.trim();
    }


    public Integer obtenerResumenDiaMes() {

        String valor =
                obtenerValor(
                        "TAREAS_EMAIL_RESUMEN_DIA_MES"
                );

        if (valor == null
                || valor.trim().isEmpty()) {

            return null;
        }

        int dia;

        try {

            dia =
                    Integer.parseInt(
                            valor.trim()
                    );

        } catch (NumberFormatException e) {

            throw new RuntimeException(
                    "TAREAS_EMAIL_RESUMEN_DIA_MES "
                            + "debe ser un número"
            );
        }

        if (dia < 1 || dia > 31) {

            throw new RuntimeException(
                    "TAREAS_EMAIL_RESUMEN_DIA_MES "
                            + "debe estar entre 1 y 31"
            );
        }

        return dia;
    }


    public String obtenerResumenHora() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_RESUMEN_HORA"
        );
    }


    public String obtenerResumenSubject() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_RESUMEN_SUBJECT"
        );
    }


    /*
     * =========================================================
     * TAREAS PRÓXIMAS A VENCER
     * =========================================================
     */

    public Boolean obtenerVencimientoHabilitado() {

        return Boolean.valueOf(
                obtenerValorObligatorio(
                        "TAREAS_EMAIL_VENCIMIENTO_HABILITADO"
                )
        );
    }


    public String obtenerVencimientoHora() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_VENCIMIENTO_HORA"
        );
    }


    public Integer obtenerVencimientoDiasAntes() {

        String valor =
                obtenerValorObligatorio(
                        "TAREAS_EMAIL_VENCIMIENTO_DIAS_ANTES"
                );

        int dias;

        try {

            dias =
                    Integer.parseInt(valor);

        } catch (NumberFormatException e) {

            throw new RuntimeException(
                    "TAREAS_EMAIL_VENCIMIENTO_DIAS_ANTES "
                            + "debe ser un número"
            );
        }

        if (dias < 0) {

            throw new RuntimeException(
                    "TAREAS_EMAIL_VENCIMIENTO_DIAS_ANTES "
                            + "no puede ser negativo"
            );
        }

        return dias;
    }


    public String obtenerVencimientoSubject() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_VENCIMIENTO_SUBJECT"
        );
    }
    public String obtenerAsignacionSubject() {

        return obtenerValorObligatorio(
                "TAREAS_EMAIL_ASIGNACION_SUBJECT"
        );
    }
}