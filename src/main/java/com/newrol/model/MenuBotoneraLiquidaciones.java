package com.newrol.model;


import javax.persistence.*;


@Entity(name="menubotoneraliquidaciones")
public class MenuBotoneraLiquidaciones {
	@Id
	@GeneratedValue
	private int id;

	@Column(name = "nombre")
	private String nombre;


	@Column(name = "url")
	private String url;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

}
