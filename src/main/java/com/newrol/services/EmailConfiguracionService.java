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
public class EmailConfiguracionService {

    @Autowired
    private VariablesManager variablesManager;

    private final TransactionTemplate transactionTemplate;

    @Autowired
    public EmailConfiguracionService(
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
                    "No existe la variable: " + codigo
            );
        }

        return valor.trim();
    }

    public String obtenerSmtpHost() {
        return obtenerValorObligatorio("EMAIL_SMTP_HOST");
    }

    public Integer obtenerSmtpPort() {
        return Integer.valueOf(
                obtenerValorObligatorio("EMAIL_SMTP_PORT")
        );
    }

    public String obtenerSmtpUsuario() {
        return obtenerValorObligatorio("EMAIL_SMTP_USUARIO");
    }

    public String obtenerSmtpPassword() {
        return obtenerValorObligatorio("EMAIL_SMTP_PASSWORD");
    }

    public Boolean obtenerSmtpAuth() {
        return Boolean.valueOf(
                obtenerValorObligatorio("EMAIL_SMTP_AUTH")
        );
    }

    public Boolean obtenerSmtpStartTls() {
        return Boolean.valueOf(
                obtenerValorObligatorio("EMAIL_SMTP_STARTTLS")
        );
    }
}