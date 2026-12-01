package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="seccionesnovedad")
public class SeccionesNovedad {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "cod_nov")
	private String cod_nov; 
	@Column(name = "paso")
	private int paso; 
	@Column(name = "idSeccion")
	private int idSeccion; 
	@Column(name = "descripcion")
	private String descripcion;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getCod_nov() {
		return cod_nov;
	}
	public void setCod_nov(String cod_nov) {
		this.cod_nov = cod_nov;
	}
	public int getPaso() {
		return paso;
	}
	public void setPaso(int paso) {
		this.paso = paso;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public int getIdSeccion() {
		return idSeccion;
	}
	public void setIdSeccion(int idSeccion) {
		this.idSeccion = idSeccion;
	} 


}
