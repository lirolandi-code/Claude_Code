package com.newrol.form;

import java.util.List;

public class MenuForm {
	
	private int id;
	private String descripcion;
	private String nombre;
	private int idPortal;
	private String nombrePortal;
	private String activo;
	private List<PortalForm> portales;
	private List<MenuPortalForm> menuPortal;
	private List<Integer> portalesSelected;
    private int[] portalesLista;
	private List<MenuForm> menues;
	private List<MenuItemForm> menuesItems;
	private List<ServicioForm> servicios;
	private Integer posicion;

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
	public String getActivo() {
		return activo;
	}
	public void setActivo(String activo) {
		this.activo = activo;
	}
	public int getIdPortal() {
		return idPortal;
	}
	public void setIdPortal(int idPortal) {
		this.idPortal = idPortal;
	}
	public String getNombrePortal() {
		return nombrePortal;
	}
	public void setNombrePortal(String nombrePortal) {
		this.nombrePortal = nombrePortal;
	}
	public List<PortalForm> getPortales() {
		return portales;
	}
	public void setPortales(List<PortalForm> portales) {
		this.portales = portales;
	}
	public List<MenuForm> getMenues() {
		return menues;
	}
	public void setMenues(List<MenuForm> menues) {
		this.menues = menues;
	}
	public List<MenuItemForm> getMenuesItems() {
		return menuesItems;
	}
	public void setMenuesItems(List<MenuItemForm> menuesItems) {
		this.menuesItems = menuesItems;
	}
	public List<ServicioForm> getServicios() {
		return servicios;
	}
	public void setServicios(List<ServicioForm> servicios) {
		this.servicios = servicios;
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
	public List<MenuPortalForm> getMenuPortal() {
		return menuPortal;
	}
	public void setMenuPortal(List<MenuPortalForm> menuPortal) {
		this.menuPortal = menuPortal;
	}

	public Integer getPosicion() {
		return posicion;
	}

	public void setPosicion(Integer posicion) {
		this.posicion = posicion;
	}
}
