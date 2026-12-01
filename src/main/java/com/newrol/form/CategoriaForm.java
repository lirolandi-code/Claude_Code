package com.newrol.form;

import java.util.List;
import java.util.Set;

public class CategoriaForm {

	
	private int id;
	private String nombre; 
	private String descripcion;
	private List<TareaForm> tareas;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public List<TareaForm> getTareas() {
		return tareas;
	}
	public void setTareas(List<TareaForm> tareas) {
		this.tareas = tareas;
	}


	


}
