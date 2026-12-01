package com.newrol.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.codehaus.jackson.annotate.JsonIgnore;

@Entity(name = "tareas")
public class Tarea {

	@Id
	@GeneratedValue
	private int id;

	@Column(name = "titulo")
	private String titulo;

	@Column(name = "descripcion")
	private String descripcion;

	private Integer idUsuario;

	@OneToOne()
	@JoinColumn(name = "idCategoria")
	@JsonIgnore
	private Categoria categoria;

	@Column(name = "estado")
	private String estado;

	@Column(name = "importancia")
	private int importancia;

	@Column(name = "fecha")
	@Temporal(TemporalType.DATE)
	private Date fecha;

	@Column(name = "fecha_notificacion_email_mensual")
	@Temporal(TemporalType.TIMESTAMP)
	private Date fechaNotificacionEmailMensual;

	@Column(name = "fecha_notificacion_email_vencimiento")
	@Temporal(TemporalType.TIMESTAMP)
	private Date fechaNotificacionEmailVencimiento;

	@OneToOne()
	@JoinColumn(name = "IdEquipo")
	private Equipo equipo;

	@Column(name = "repite_mensual", length = 1, nullable = false)
	private String repiteMensual = "N";
	@Column(name = "tarea_origen_id")
	private Integer tareaOrigenId;
	@Column(name = "observacion", length = 1000)
	private String observacion;
	@Column(name = "documento_id")
	private Integer documentoId;
	@Column(name = "vencida")
	private int vencida;


	public Integer getDocumentoId() {
		return documentoId;
	}

	public void setDocumentoId(Integer documentoId) {
		this.documentoId = documentoId;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public Integer getTareaOrigenId() {
		return tareaOrigenId;
	}

	public void setTareaOrigenId(Integer tareaOrigenId) {
		this.tareaOrigenId = tareaOrigenId;
	}

	public String getRepiteMensual() {
		return repiteMensual;
	}

	public void setRepiteMensual(String repiteMensual) {
		this.repiteMensual = repiteMensual;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(Integer idUsuario) {
		this.idUsuario = idUsuario;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public int getImportancia() {
		return importancia;
	}

	public void setImportancia(int importancia) {
		this.importancia = importancia;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public Date getFechaNotificacionEmailMensual() {
		return fechaNotificacionEmailMensual;
	}

	public void setFechaNotificacionEmailMensual(
			Date fechaNotificacionEmailMensual) {

		this.fechaNotificacionEmailMensual =
				fechaNotificacionEmailMensual;
	}

	public Date getFechaNotificacionEmailVencimiento() {
		return fechaNotificacionEmailVencimiento;
	}

	public void setFechaNotificacionEmailVencimiento(
			Date fechaNotificacionEmailVencimiento) {

		this.fechaNotificacionEmailVencimiento =
				fechaNotificacionEmailVencimiento;
	}

	public Equipo getEquipo() {
		return equipo;
	}

	public void setEquipo(Equipo equipo) {
		this.equipo = equipo;
	}

	public int isVencida() {
		return vencida;
	}

	public void setVencida(int vencida) {
		this.vencida = vencida;
	}
}