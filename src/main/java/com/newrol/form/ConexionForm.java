package com.newrol.form;

import java.util.Date;

public class ConexionForm {
    private int id;
    private String idSesionSV;
    private Date fechaHoraUltimaActividad;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIdSesionSV() {
        return idSesionSV;
    }

    public void setIdSesionSV(String idSesionSV) {
        this.idSesionSV = idSesionSV;
    }

    public Date getFechaHoraUltimaActividad() {
        return fechaHoraUltimaActividad;
    }

    public void setFechaHoraUltimaActividad(Date fechaHoraUltimaActividad) {
        this.fechaHoraUltimaActividad = fechaHoraUltimaActividad;
    }
}
