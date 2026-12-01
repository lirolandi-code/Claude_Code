package com.newrol.model;

import javax.persistence.*;

@Entity(name="menuportales")
public class MenuPortal {
	
	@Id
	@GeneratedValue
	private int id;
	
	@OneToOne()
	@JoinColumn(name = "idMenu")
	private Menu menu; 

	@OneToOne()
	@JoinColumn(name = "idPortal")
	private Portal portal;

	@Column(name = "posicion")
	private Integer posicion;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Menu getMenu() {
		return menu;
	}

	public void setMenu(Menu menu) {
		this.menu = menu;
	}

	public Portal getPortal() {
		return portal;
	}
	public void setPortal(Portal portal) {
		this.portal = portal;
	}

	public Integer getPosicion() {
		return posicion;
	}

	public void setPosicion(Integer posicion) {
		this.posicion = posicion;
	}
}
