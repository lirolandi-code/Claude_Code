package com.newrol.form;

import java.util.Date;
import java.util.List;

import com.newrol.model.TareaAvanceArchivo;

public class AvanceForm {

    private Long id;
    private Long tareaId;
    private String avance;
    private Date fecha;
    private Long usuarioId;
    private List<TareaAvanceArchivo> archivos;
    private String usuarioNombre;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTareaId() {
        return tareaId;
    }

    public void setTareaId(Long tareaId) {
        this.tareaId = tareaId;
    }

    public String getAvance() {
        return avance;
    }

    public void setAvance(String avance) {
        this.avance = avance;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<TareaAvanceArchivo> getArchivos() {
        return archivos;
    }

    public void setArchivos(List<TareaAvanceArchivo> archivos) {
        this.archivos = archivos;
    }

    public String getUsuarioNombre() {
        return usuarioNombre;
    }

    public void setUsuarioNombre(String usuarioNombre) {
        this.usuarioNombre = usuarioNombre;
    }
}