package com.newrol.form;

import java.util.List;

public class PortalForm {
	
	private int id;
	private String descripcion;
	private String nombre;
	private String fileImagen;
	private String activo;
	private List<PortalForm> portales;
	private List<PanelForm> paneles;
	private List<Integer> panelesSelected;
	
	public String getActivo() {
		return activo;
	}
	public void setActivo(String activo) {
		this.activo = activo;
	}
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
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getFileImagen() {
		return fileImagen;
	}
	public void setFileImagen(String fileImagen) {
		this.fileImagen = fileImagen;
	}
	public List<PortalForm> getPortales() {
		return portales;
	}
	public void setPortales(List<PortalForm> portales) {
		this.portales = portales;
	}
	public List<PanelForm> getPaneles() {
		return paneles;
	}
	public void setPaneles(List<PanelForm> paneles) {
		this.paneles = paneles;
	}
	public List<Integer> getPanelesSelected() {
		return panelesSelected;
	}
	public void setPanelesSelected(List<Integer> panelesSelected) {
		this.panelesSelected = panelesSelected;
	}

	

}
