package com.newrol.form;


public class PerfilMenuPortalForm {
	
	private int id;
	private PerfilForm perfil;
	private MenuForm menu;
	private PortalForm portal;
	public PerfilForm getPerfil() {
		return perfil;
	}
	public void setPerfil(PerfilForm perfil) {
		this.perfil = perfil;
	}
	public MenuForm getMenu() {
		return menu;
	}
	public void setMenu(MenuForm menu) {
		this.menu = menu;
	}
	public PortalForm getPortal() {
		return portal;
	}
	public void setPortal(PortalForm portal) {
		this.portal = portal;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getId() {
		return id;
	}
	

	

}
