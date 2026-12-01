package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.Date;

@Entity(name="chat_mensaje")
public class ChatMensaje {

    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;

    @Column(name = "emisor_id_usuario")
    private Long emisorIdUsuario;

    @Column(name = "receptor_id_usuario")
    private Long receptorIdUsuario;

    @Column(name = "mensaje")
    private String mensaje;

    @Column(name = "fecha_hora")
    private Date fechaHora;

    @Column(name = "leido")
    private Integer leido;

    @Column(name = "tiene_adjunto")
    private Integer tieneAdjunto;

    @Column(name = "id_documento")
    private Long idDocumento;

    @Column(name = "nombre_adjunto")
    private String nombreAdjunto;

    @Column(name = "fecha_notificacion_email")
    private Date fechaNotificacionEmail;
    @Column(name = "idEquipo")
    private Integer idEquipo;

    @Column(name = "esDifusion")
    private Integer esDifusion;

    @Column(name = "idDifusion")
    private String idDifusion;

    public String getIdDifusion() {
        return idDifusion;
    }

    public void setIdDifusion(String idDifusion) {
        this.idDifusion = idDifusion;
    }

    public Integer getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(Integer idEquipo) {
        this.idEquipo = idEquipo;
    }

    public Integer getEsDifusion() {
        return esDifusion;
    }

    public void setEsDifusion(Integer esDifusion) {
        this.esDifusion = esDifusion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmisorIdUsuario() {
        return emisorIdUsuario;
    }

    public void setEmisorIdUsuario(Long emisorIdUsuario) {
        this.emisorIdUsuario = emisorIdUsuario;
    }

    public Long getReceptorIdUsuario() {
        return receptorIdUsuario;
    }

    public void setReceptorIdUsuario(Long receptorIdUsuario) {
        this.receptorIdUsuario = receptorIdUsuario;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Integer getLeido() {
        return leido;
    }

    public void setLeido(Integer leido) {
        this.leido = leido;
    }
    public Integer getTieneAdjunto() {
        return tieneAdjunto;
    }

    public void setTieneAdjunto(Integer tieneAdjunto) {
        this.tieneAdjunto = tieneAdjunto;
    }

    public Long getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(Long idDocumento) {
        this.idDocumento = idDocumento;
    }

    public String getNombreAdjunto() {
        return nombreAdjunto;
    }

    public void setNombreAdjunto(String nombreAdjunto) {
        this.nombreAdjunto = nombreAdjunto;
    }

    public Date getFechaNotificacionEmail() {
        return fechaNotificacionEmail;
    }

    public void setFechaNotificacionEmail(Date fechaNotificacionEmail) {
        this.fechaNotificacionEmail = fechaNotificacionEmail;
    }
}
