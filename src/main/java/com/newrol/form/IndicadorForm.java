package com.newrol.form;

import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import com.newrol.model.IndicadorDependencias;

public class IndicadorForm {
	
	private int id;
	private String codigo; 
	private String descripcion; 
	private String activo; 
	private String aplicacion; 
	private String porDefectoEnDependencias; 
	private Integer tipoDeGraficoEnLegajos; 	

	private List<IndicadorDependenciasForm> indicadores;

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public String getCodigo() {
		return codigo;
	}
	public void setCodigo(String codigo) {
		this.codigo = codigo;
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
	public List<IndicadorDependenciasForm> getIndicadores() {
		return indicadores;
	}
	public void setIndicadores(List<IndicadorDependenciasForm> indicadores) {
		this.indicadores = indicadores;
	}
	

}
