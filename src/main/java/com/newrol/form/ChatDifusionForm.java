package com.newrol.form;

public class ChatDifusionForm {
    private Long emisorIdUsuario;
    private Integer idEquipo;
    private String mensaje;

    public Long getEmisorIdUsuario() {
        return emisorIdUsuario;
    }

    public void setEmisorIdUsuario(Long emisorIdUsuario) {
        this.emisorIdUsuario = emisorIdUsuario;
    }

    public Integer getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(Integer idEquipo) {
        this.idEquipo = idEquipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
