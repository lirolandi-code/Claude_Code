package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.Date;

@Entity(name="conexiones")
public class Conexion {
    @Id
    @GeneratedValue
    private int id;

    @Column(name = "idSesionSV")
    private String idSesionSV;

    @Column(name = "FechaHoraUltimaActividad")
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
