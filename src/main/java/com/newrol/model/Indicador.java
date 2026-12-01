package com.newrol.model;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity(name="indicadores")
public class Indicador {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "codigo")
	private String codigo; 

	@Column(name = "descripcion")
	private String descripcion; 

	@Column(name = "activo")
	private String activo; 

	@Column(name = "aplicacion")
	private String aplicacion; 
	
	@Column(name = "porDefectoEnDependencias")
	private String porDefectoEnDependencias; 
	
	@Column(name = "tipoDeGraficoEnLegajos")
	private Integer tipoDeGraficoEnLegajos; 	
	
	
	@OneToMany(fetch = FetchType.EAGER, mappedBy = "indicador", cascade=CascadeType.ALL, orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	@OrderBy("id")
	private Set<IndicadorDependencias> indicadores;
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getActivo() {
		return activo;
	}

	public void setActivo(String activo) {
		this.activo = activo;
	}

	public String getAplicacion() {
		return aplicacion;
	}

	public void setAplicacion(String aplicacion) {
		this.aplicacion = aplicacion;
	}

	public String getPorDefectoEnDependencias() {
		return porDefectoEnDependencias;
	}

	public void setPorDefectoEnDependencias(String porDefectoEnDependencias) {
		this.porDefectoEnDependencias = porDefectoEnDependencias;
	}

	public Integer getTipoDeGraficoEnLegajos() {
		return tipoDeGraficoEnLegajos;
	}

	public void setTipoDeGraficoEnLegajos(Integer tipoDeGraficoEnLegajos) {
		this.tipoDeGraficoEnLegajos = tipoDeGraficoEnLegajos;
	}

	public Set<IndicadorDependencias> getIndicadores() {
		return indicadores;
	}

	public void setIndicadores(Set<IndicadorDependencias> indicadores) {
		this.indicadores = indicadores;
	}
	

	
}
