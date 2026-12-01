package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="dependenciacargos")
public class DependenciaCargo {
	
	@Id
	@GeneratedValue
	@Column(name = "codigoDependencia")
	private String codigoDependencia; 


	@Column(name = "legajo")
	private Integer legajo;
	
	@Column(name = "cargo")
	private String cargo;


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

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	} 	
	




	
}
