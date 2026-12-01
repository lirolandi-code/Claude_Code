package com.newrol.form;

public class DocumentoNovedadForm {
	
	private int id;

	private int idDocumento;
	private int nroNovedad;
	private String nombreDocumento;
	private String descripcion;

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getIdDocumento() {
		return idDocumento;
	}
	public void setIdDocumento(int idDocumento) {
		this.idDocumento = idDocumento;
	}
	public int getNroNovedad() {
		return nroNovedad;
	}
	public void setNroNovedad(int nroNovedad) {
		this.nroNovedad = nroNovedad;
	}
	public String getNombreDocumento() {
		return nombreDocumento;
	}
	public void setNombreDocumento(String nombreDocumento) {
		this.nombreDocumento = nombreDocumento;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

}
