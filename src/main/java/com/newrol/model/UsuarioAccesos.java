package com.newrol.model;

import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity(name="usuarioaccesos")
public class UsuarioAccesos {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "idUsuario")
	private int idUsuario; 
	
	@Column(name = "idMenuItem")
	private int idMenuItem;
	
	@Column(name = "idPortal")
	private int idPortal; 
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}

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
}
