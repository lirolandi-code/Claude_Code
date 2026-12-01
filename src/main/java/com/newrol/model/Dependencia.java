package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="dependencias")
public class Dependencia {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "codigo")
	private String codigo; 

 
	@Column(name = "nombre")
	private String nombre;

	

	@Column(name = "codigoPadre")
	private String codigoPadre;
	
	@Column(name = "nivel")
	private Integer nivel;
	
	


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


	public String getNombre() {
		return nombre;
	}


	public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public String getCodigoPadre() {
		return codigoPadre;
	}


	public void setCodigoPadre(String codigoPadre) {
		this.codigoPadre = codigoPadre;
	}


	public Integer getNivel() {
		return nivel;
	}


	public void setNivel(Integer nivel) {
		this.nivel = nivel;
	}


	
}
