package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

@Entity(name="indicadordependencias")
public class IndicadorDependencias {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "inicioBanda")
	private int inicioBanda; 

	@Column(name = "finalBanda")
	private int finalBanda; 

	@Column(name = "color")
	private String color; 

	@OneToOne()
	@JoinColumn(name = "idIndicador")
	private Indicador indicador;
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}


	public int getInicioBanda() {
		return inicioBanda;
	}

	public void setInicioBanda(int inicioBanda) {
		this.inicioBanda = inicioBanda;
	}

	public int getFinalBanda() {
		return finalBanda;
	}

	public void setFinalBanda(int finalBanda) {
		this.finalBanda = finalBanda;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}


	public Indicador getIndicador() {
		return indicador;
	}

	public void setIndicador(Indicador indicador) {
		this.indicador = indicador;
	}

	

	
}
