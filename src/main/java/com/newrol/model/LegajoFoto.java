package com.newrol.model;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

@Entity(name="legajofotos")
public class LegajoFoto {
	
	@Id
	@GeneratedValue
	@Column(name="id")
	private int id; 
	
	@OneToOne(cascade={CascadeType.PERSIST,CascadeType.REMOVE})
	 @JoinColumn(name = "idFoto")
	private Foto foto;
	
	@Column(name = "legajo")
	private int legajo;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Foto getFoto() {
		return foto;
	}

	public void setFoto(Foto foto) {
		this.foto = foto;
	}

	public int getLegajo() {
		return legajo;
	}

	public void setLegajo(int legajo) {
		this.legajo = legajo;
	}


}
