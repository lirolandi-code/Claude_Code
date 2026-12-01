package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="dependencialegajos")
public class DependenciaLegajos {
	
	@Id
	@GeneratedValue
	private int id;

	@Column(name = "codigoDependencia")
	private String codigoDependencia;
	
	@Column(name = "legajo")
	private Integer legajo;
	
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getCodigoDependencia() {
		return codigoDependencia;
	}


	public void setCodigoDependencia(String codigoDependencia) {
		this.codigoDependencia = codigoDependencia;
	}


	public Integer getLegajo() {
		return legajo;
	}


	public void setLegajo(Integer legajo) {
		this.legajo = legajo;
	}


}
