package com.newrol.model;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity(name="liquidaciontareasestados")
public class LiquidacionWorkflow {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "codigo")
	private String codigo; 

	@Column(name = "estado")
	private String estado; 

	@Column(name = "usuario")
	private String usuario; 

	@Column(name = "fechaActualizacion")
	private Timestamp fechaActualizacion; 	
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="idliquidaciontarea")
	private LiquidacionTareas liquidacionTarea;
	
//	@OneToOne(fetch=FetchType.EAGER)
//	@JoinColumn(name="idevento")
//	private Evento evento;
//	
//	@OneToOne(fetch=FetchType.EAGER)
//	@JoinColumn(name="idtarea")
//	private Tarea tarea;
	
	@Column(name = "idEvento")
	private Integer idEvento;
	
	@Column(name = "idTarea")
	private Integer idTarea;
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public Timestamp getFechaActualizacion() {
		return fechaActualizacion;
	}

	public void setFechaActualizacion(Timestamp fechaActualizacion) {
		this.fechaActualizacion = fechaActualizacion;
	}

	public LiquidacionTareas getLiquidacionTarea() {
		return liquidacionTarea;
	}

	public void setLiquidacionTarea(LiquidacionTareas liquidacionTarea) {
		this.liquidacionTarea = liquidacionTarea;
	}

	public Integer getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(Integer idEvento) {
		this.idEvento = idEvento;
	}

	public Integer getIdTarea() {
		return idTarea;
	}

	public void setIdTarea(Integer idTarea) {
		this.idTarea = idTarea;
	}

//	public Evento getEvento() {
//		return evento;
//	}
//
//	public void setEvento(Evento evento) {
//		this.evento = evento;
//	}
//
//	public Tarea getTarea() {
//		return tarea;
//	}
//
//	public void setTarea(Tarea tarea) {
//		this.tarea = tarea;
//	}
	
	
}
