package com.newrol.model;

import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity(name="novedades")
public class Novedad {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 

	@Column(name = "codigo")
	private String codigo;
	
	@Column(name = "esnovedadmedica")
	private String esnovedadmedica;
	
	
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
	
	public String getCodigo() {
		return codigo;
	}
	
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	
	public String getEsnovedadmedica() {
		return esnovedadmedica;
	}
	
	public void setEsnovedadmedica(String esnovedadmedica) {
		this.esnovedadmedica = esnovedadmedica;
	}
}
