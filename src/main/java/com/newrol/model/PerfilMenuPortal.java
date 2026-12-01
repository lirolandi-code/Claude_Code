package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

@Entity(name="portalmenuperfiles")
public class PerfilMenuPortal {
	
	@Id
	@GeneratedValue
	private int id;
	
	@OneToOne()
	@JoinColumn(name = "idMenu")
	private Menu menu; 

	@ManyToOne()
	@JoinColumn(name = "idPerfil")
	private Perfil perfil;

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
	public Perfil getPerfil() {
		return perfil;
	}
	public void setPerfil(Perfil perfil) {
		this.perfil = perfil;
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


