package com.newrol.form;

import java.sql.Timestamp;
import java.util.Date;

import com.newrol.model.Evento;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.Tarea;

public class LiquidacionWorkflowForm {
	
	private int id;
	private String codigo; 
	private String estado; 
	private String usuario; 
	private Timestamp fechaActualizacion; 	
	private LiquidacionTareas liquidacionTarea;
//	private Evento evento;
//	private Tarea tarea;
	private Integer idEvento;
	private Date fechaEvento;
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
//	public Evento getEvento() {
//		return evento;
//	}
//	public void setEvento(Evento evento) {
//		this.evento = evento;
//	}
//	public Tarea getTarea() {
//		return tarea;
//	}
//	public void setTarea(Tarea tarea) {
//		this.tarea = tarea;
//	}
	public Integer getIdEvento() {
		return idEvento;
	}
	public void setIdEvento(Integer idEvento) {
		this.idEvento = idEvento;
	}
	
	public Date getFechaEvento() {
		return fechaEvento;
	}
	public void setFechaEvento(Date fechaEvento) {
		this.fechaEvento = fechaEvento;
	}
	public Integer getIdTarea() {
		return idTarea;
	}
	public void setIdTarea(Integer idTarea) {
		this.idTarea = idTarea;
	}
}
