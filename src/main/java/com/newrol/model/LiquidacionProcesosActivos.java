package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="liquidacionprocesosactivos")
public class LiquidacionProcesosActivos {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "proceso")
	private String proceso;
 
	@Column(name = "mensaje")
	private String mensaje;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getProceso() {
		return proceso;
	}

	public void setProceso(String proceso) {
		this.proceso = proceso;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}
}
