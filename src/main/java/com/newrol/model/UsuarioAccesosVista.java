package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import org.hibernate.annotations.Immutable;


public class UsuarioAccesosVista {
	
	
	private int idUsuario; 
	
	
	private int idMenuItem;
	

	private int idPortal; 
	
	
	private int cantidadAccesos;
	
	
	private String menuItemNombre;
	
	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public int getIdMenuItem() {
		return idMenuItem;
	}

	public void setIdMenuItem(int idMenuItem) {
		this.idMenuItem = idMenuItem;
	}

	public int getIdPortal() {
		return idPortal;
	}

	public void setIdPortal(int idPortal) {
		this.idPortal = idPortal;
	}

	public int getCantidadAccesos() {
		return cantidadAccesos;
	}

	public void setCantidadAccesos(int cantidadAccesos) {
		this.cantidadAccesos = cantidadAccesos;
	}

	public String getMenuItemNombre() {
		return menuItemNombre;
	}

	public void setMenuItemNombre(String menuItemNombre) {
		this.menuItemNombre = menuItemNombre;
	}
	
}
