package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import org.hibernate.annotations.Immutable;


public class LegajosVista {
	private int legajo; 
	private String nombre;
	private String fechaNacimiento;
	//private String puesto;
	private int nrodocumento;
	private String ubicacionfisica_1;
	private String fechaingreso;
	
	public int getLegajo() {
		return legajo;
	}
	public void setLegajo(int legajo) {
		this.legajo = legajo;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getFechaNacimiento() {
		return fechaNacimiento;
	}
	public void setFechaNacimiento(String fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}
//	public String getPuesto() {
//		return puesto;
//	}
//	public void setPuesto(String puesto) {
//		this.puesto = puesto;
//	}
	public int getNrodocumento() {
		return nrodocumento;
	}
	public void setNrodocumento(int nrodocumento) {
		this.nrodocumento = nrodocumento;
	}
	public String getUbicacionfisica_1() {
		return ubicacionfisica_1;
	}
	public void setUbicacionfisica_1(String ubicacionfisica_1) {
		this.ubicacionfisica_1 = ubicacionfisica_1;
	}
	public String getFechaingreso() {
		return fechaingreso;
	}
	public void setFechaingreso(String fechaingreso) {
		this.fechaingreso = fechaingreso;
	}
	
}
