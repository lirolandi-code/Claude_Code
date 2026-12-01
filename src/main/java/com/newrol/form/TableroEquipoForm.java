package com.newrol.form;

public class TableroEquipoForm {

    private Integer equipoId;
    private String nombre;

    private Integer porcentaje;

    private Integer tareasCompletadas;
    private Integer totalTareas;
    private Integer personas;

    private Integer vencidas;
    private Integer abiertas;
    private Integer porVencer;
    private Integer sinAvance;

    private Integer estrellas;
    private Integer vencidasHistoricas;

    public Integer getVencidasHistoricas() {
        return vencidasHistoricas;
    }

    public void setVencidasHistoricas(
            Integer vencidasHistoricas) {

        this.vencidasHistoricas =
                vencidasHistoricas;
    }

    public Integer getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(Integer estrellas) {
        this.estrellas = estrellas;
    }


    public Integer getEquipoId() {
        return equipoId;
    }

    public void setEquipoId(Integer equipoId) {
        this.equipoId = equipoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(Integer porcentaje) {
        this.porcentaje = porcentaje;
    }

    public Integer getTareasCompletadas() {
        return tareasCompletadas;
    }

    public void setTareasCompletadas(Integer tareasCompletadas) {
        this.tareasCompletadas = tareasCompletadas;
    }

    public Integer getTotalTareas() {
        return totalTareas;
    }

    public void setTotalTareas(Integer totalTareas) {
        this.totalTareas = totalTareas;
    }

    public Integer getPersonas() {
        return personas;
    }

    public void setPersonas(Integer personas) {
        this.personas = personas;
    }

    public Integer getVencidas() {
        return vencidas;
    }

    public void setVencidas(Integer vencidas) {
        this.vencidas = vencidas;
    }

    public Integer getAbiertas() {
        return abiertas;
    }

    public void setAbiertas(Integer abiertas) {
        this.abiertas = abiertas;
    }

    public Integer getPorVencer() {
        return porVencer;
    }

    public void setPorVencer(Integer porVencer) {
        this.porVencer = porVencer;
    }

    public Integer getSinAvance() {
        return sinAvance;
    }

    public void setSinAvance(Integer sinAvance) {
        this.sinAvance = sinAvance;
    }
}