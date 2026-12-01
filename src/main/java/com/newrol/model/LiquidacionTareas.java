package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity(name="liquidaciontareas")
public class LiquidacionTareas {
	
	@Id
	@GeneratedValue
	@Column(name = "id")
	private int id;

	@Column(name = "descripcion")
	private String descripcion; 

	@Column(name = "posicion")
	private Integer posicion; 

	@Column(name = "url")
	private String url; 
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="idliquidaciontipo")
	private LiquidacionTipos liquidacionTipo;
	
	@Column(name = "porcincidencia", columnDefinition = "BIT")
	private int porcIncidencia;
	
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

	public Integer getPosicion() {
		return posicion;
	}

	public void setPosicion(Integer posicion) {
		this.posicion = posicion;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public LiquidacionTipos getLiquidacionTipo() {
		return liquidacionTipo;
	}

	public void setLiquidacionTipo(LiquidacionTipos liquidacionTipo) {
		this.liquidacionTipo = liquidacionTipo;
	}

	public int getPorcIncidencia() {
		return porcIncidencia;
	}

	public void setPorcIncidencia(int porcIncidencia) {
		this.porcIncidencia = porcIncidencia;
	}
	
}
