package com.newrol.form;

import javax.persistence.Column;

public class DependenciaLegajosForm {
	

	private int id;
	private String codigoDependencia;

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
