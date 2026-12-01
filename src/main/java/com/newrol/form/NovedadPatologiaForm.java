package com.newrol.form;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;

public class NovedadPatologiaForm {
	
	private int id;
	private Integer nronovedad;
	private String observacion;
	private Integer idPatologia;
	private Integer idDocumento;
	private String nombreDocumento;
	private String descripcionDocumento;
		
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public Integer getNronovedad() {
		return nronovedad;
	}
	public void setNronovedad(Integer nronovedad) {
		this.nronovedad = nronovedad;
	}
	public String getObservacion() {
		return observacion;
	}
	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public Integer getIdPatologia() {
		return idPatologia;
	}
	
	public void setIdPatologia(Integer idPatologia) {
		this.idPatologia = idPatologia;
	}
	public Integer getIdDocumento() {
		return idDocumento;
	}
	public void setIdDocumento(Integer idDocumento) {
		this.idDocumento = idDocumento;
	}
	public String getNombreDocumento() {
		return nombreDocumento;
	}
	public void setNombreDocumento(String nombreDocumento) {
		this.nombreDocumento = nombreDocumento;
	}
	public String getDescripcionDocumento() {
		return descripcionDocumento;
	}
	public void setDescripcionDocumento(String descripcionDocumento) {
		this.descripcionDocumento = descripcionDocumento;
	}
	
	
}
