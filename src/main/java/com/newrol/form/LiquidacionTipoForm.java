package com.newrol.form;

import java.sql.Timestamp;

import com.newrol.model.Evento;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.Tarea;

public class LiquidacionTipoForm {
	
	private int id;
	private String descripcion;
	private String codigo; 
	private String tipo;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public String getCodigo() {
		return codigo;
	}
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	public String getTipo() {
		return tipo;
	}
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
		
}
