package com.newrol.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import com.newrol.form.VariableForm;
import com.newrol.manager.VariablesManager;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatConfiguracionService {

    @Autowired
    private VariablesManager variablesManager;

    private final TransactionTemplate transactionTemplate;

    @Autowired
    public ChatConfiguracionService(
            PlatformTransactionManager transactionManager) {

        this.transactionTemplate =
                new TransactionTemplate(transactionManager);

        this.transactionTemplate.setReadOnly(true);
    }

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

    public String obtenerValorObligatorio(String codigo) {

        String valor = obtenerValor(codigo);

        if (valor == null || valor.trim().isEmpty()) {
            throw new RuntimeException(
                    "No existe la variable: " + codigo);
        }

        return valor.trim();
    }
    public List<String> obtenerCronsEmail() {

        final List<String> crons = new ArrayList<String>();

        for (int i = 1; i <= 20; i++) {

            String codigo = "CHAT_EMAIL_CRON_" + i;
            String valor = obtenerValor(codigo);

            if (valor != null && !valor.trim().isEmpty()) {
                crons.add(valor.trim());
            }
        }

        return crons;
    }
    public String obtenerSmtpHost() {
        return obtenerValor("CHAT_EMAIL_SMTP_HOST");
    }

    public Integer obtenerSmtpPort() {
        return Integer.valueOf(
                obtenerValor("CHAT_EMAIL_SMTP_PORT")
        );
    }

    public String obtenerSmtpUsuario() {
        return obtenerValor("CHAT_EMAIL_SMTP_USUARIO");
    }

    public String obtenerSmtpPassword() {
        return obtenerValor("CHAT_EMAIL_SMTP_PASSWORD");
    }

    public String obtenerMailFrom() {
        return obtenerValor("CHAT_EMAIL_FROM");
    }

    public Boolean obtenerSmtpAuth() {
        return Boolean.valueOf(
                obtenerValor("CHAT_EMAIL_SMTP_AUTH")
        );
    }

    public Boolean obtenerSmtpStartTls() {
        return Boolean.valueOf(
                obtenerValor("CHAT_EMAIL_SMTP_STARTTLS")
        );
    }
    public String obtenerMailAlias() {
        return obtenerValor("CHAT_EMAIL_ALIAS");
    }
    public String obtenerLogoCorreo() {
        return obtenerValor("CHAT_EMAIL_LOGO");
    }
    public String obtenerEmailSubject() {
        return obtenerValorObligatorio(
                "CHAT_EMAIL_SUBJECT"
        );
    }
}