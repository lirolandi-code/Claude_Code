package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="liquidacionEstados")
public class LiquidacionEstados {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "codigo")
	private String codigo; 

	@Column(name = "porcAvance",columnDefinition = "BIT")
	private int porcAvance;
 
	@Column(name = "estado")
	private String estado;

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


	public int getPorcAvance() {
		return porcAvance;
	}


	public void setPorcAvance(int porcAvance) {
		this.porcAvance = porcAvance;
	}


	public String getEstado() {
		return estado;
	}


	public void setEstado(String estado) {
		this.estado = estado;
	}
	
}
