package com.newrol.form;

import java.util.List;

public class PerfilForm {
	
	private int id;
	private String descripcion;
	private String nombre;
	private String activo;
	private List<MenuForm> menues;
	private List<PortalForm> portales;
    private List<Integer> menuesSelected;
    private List<Integer> portalesSelected;
    private int[] portalesLista;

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
	public List<MenuForm> getMenues() {
		return menues;
	}
	public void setMenues(List<MenuForm> menues) {
		this.menues = menues;
	}
	public List<PortalForm> getPortales() {
		return portales;
	}
	public void setPortales(List<PortalForm> portales) {
		this.portales = portales;
	}
	public List<Integer> getMenuesSelected() {
		return menuesSelected;
	}
	public void setMenuesSelected(List<Integer> menuesSelected) {
		this.menuesSelected = menuesSelected;
	}
	public List<Integer> getPortalesSelected() {
		return portalesSelected;
	}
	public void setPortalesSelected(List<Integer> portalesSelected) {
		this.portalesSelected = portalesSelected;
	}
	public int[] getPortalesLista() {
		return portalesLista;
	}
	public void setPortalesLista(int[] portalesLista) {
		this.portalesLista = portalesLista;
	}
	public String getActivo() {
		return activo;
	}
	public void setActivo(String activo) {
		this.activo = activo;
	}
	


	

}
