
package com.newrol.form;

public class IndicadorDependenciasForm {
	

	private int id;
	private int inicioBanda; 
	private int finalBanda; 
	private String color; 	
	//private IndicadorForm indicador;
	private Integer idIndicador;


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
//	public IndicadorForm getIndicador() {
//		return indicador;
//	}
//	public void setIndicador(IndicadorForm indicador) {
//		this.indicador = indicador;
//	}
	public Integer getIdIndicador() {
		return idIndicador;
	}
	public void setIdIndicador(Integer idIndicador) {
		this.idIndicador = idIndicador;
	}


}
