package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="dependencias_v")
public class DependenciaVista {
	
	@Id
	@GeneratedValue
	@Column(name="idDependencia")
	private int idDependencia; 
	
	@Column(name = "codigo")
	private String codigo; 
	
	@Column(name = "nombre")
	private String nombre; 

	@Column(name = "codigoPadre")
	private String codigoPadre;
	
	@Column(name = "nivel")
	private Integer nivel;
	
	@Column(name = "legajo")
	private Integer legajo;
	
	@Column(name = "cargo")
	private String cargo; 

	@Column(name = "idFoto")
	private Integer idFoto;
	
	@Column(name = "nombreFoto")
	private String nombreFoto;
	
	@Column(name = "CantidadLegajos")
	private Long cantidadLegajos;
	
	@Column(name = "CantidadHijos")
	private Long cantidadHijos;
	
	@Column(name = "NombreLegajoACargo")
	private String responsable;
	
	
	public int getIdDependencia() {
		return idDependencia;
	}

	public void setIdDependencia(int idDependencia) {
		this.idDependencia = idDependencia;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCodigoPadre() {
		return codigoPadre;
	}

	public void setCodigoPadre(String codigoPadre) {
		this.codigoPadre = codigoPadre;
	}

	public Integer getNivel() {
		return nivel;
	}

	public void setNivel(Integer nivel) {
		this.nivel = nivel;
	}

	public Integer getLegajo() {
		return legajo;
	}

	public void setLegajo(Integer legajo) {
		this.legajo = legajo;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public Integer getIdFoto() {
		return idFoto;
	}

	public void setIdFoto(Integer idFoto) {
		this.idFoto = idFoto;
	}

	public String getNombreFoto() {
		return nombreFoto;
	}

	public void setNombreFoto(String nombreFoto) {
		this.nombreFoto = nombreFoto;
	}

	public Long getCantidadLegajos() {
		return cantidadLegajos;
	}

	public void setCantidadLegajos(Long cantidadLegajos) {
		this.cantidadLegajos = cantidadLegajos;
	}

	public String getResponsable() {
		return responsable;
	}

	public void setResponsable(String responsable) {
		this.responsable = responsable;
	}

	public Long getCantidadHijos() {
		return cantidadHijos;
	}

	public void setCantidadHijos(Long cantidadHijos) {
		this.cantidadHijos = cantidadHijos;
	} 
	
	
}
