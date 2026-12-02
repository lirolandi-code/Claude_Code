package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * Equipe: ícono de cada menú. Tabla aparte (menues_iconos) para no modificar
 * la tabla menues ni nada de lo que la usa. Un menú sin fila acá usa el ícono
 * que el frontend elige por su nombre.
 */
@Entity(name = "menues_iconos")
public class MenuIcono {

	@Id
	@Column(name = "id_menu")
	private int id;

	@Column(name = "icono")
	private String icono;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getIcono() {
		return icono;
	}

	public void setIcono(String icono) {
		this.icono = icono;
	}
}
