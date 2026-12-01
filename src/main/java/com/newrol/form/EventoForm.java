package com.newrol.form;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import com.newrol.model.Usuario;

public class EventoForm {
	
	private int id;
	private String titulo; 
	private String descripcion; 
	private int importancia; 
	private Integer idUsuario; 
	private Date fechaHoraDesde; 
	private Date fechaHoraHasta; 
	
	private String fechaHoraDesdeAlta;
	private String fechaHoraHastaAlta;
	
	private String diaCompleto;
	private Boolean tipoLiquidacion;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getTitulo() {
		return titulo;
	}
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public int getImportancia() {
		return importancia;
	}
	public void setImportancia(int importancia) {
		this.importancia = importancia;
	}
	public Integer getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(Integer idUsuario) {
		this.idUsuario = idUsuario;
	}
	public Date getFechaHoraDesde() {
		return fechaHoraDesde;
	}
	public void setFechaHoraDesde(Date fechaHoraDesde) {
		this.fechaHoraDesde = fechaHoraDesde;
	}
	public Date getFechaHoraHasta() {
		return fechaHoraHasta;
	}
	public void setFechaHoraHasta(Date fechaHoraHasta) {
		this.fechaHoraHasta = fechaHoraHasta;
	}
	
	public String getFechaHoraDesdeAlta() {
		return fechaHoraDesdeAlta;
	}
	public void setFechaHoraDesdeAlta(String fechaHoraDesdeAlta) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(Long.parseLong(fechaHoraDesdeAlta));
		//this.fechaHoraDesdeAlta = fechaHoraDesdeAlta;
		this.fechaHoraDesde = new java.sql.Date(calendar.getTimeInMillis());
	}
	public String getFechaHoraHastaAlta() {
		return fechaHoraHastaAlta;
	}
	public void setFechaHoraHastaAlta(String fechaHoraHastaAlta) throws ParseException {
//		Calendar calendar = Calendar.getInstance();
//		calendar.setTimeInMillis(Long.parseLong(fechaHoraHastaAlta));
//		
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//		
//		Date fecha = new java.sql.Date(calendar.getTimeInMillis());
//		
//		String fechaString = sdf.format(fecha); 
//		Date fechaHoraHasta = sdf.parse(fechaString);
//	
//		this.setFechaHoraHasta(fechaHoraHasta);
		
		Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(Long.parseLong(fechaHoraHastaAlta));
		//this.fechaHoraDesdeAlta = fechaHoraDesdeAlta;
		this.fechaHoraHasta = new java.sql.Date(calendar.getTimeInMillis());
	}
	public String getDiaCompleto() {
		return diaCompleto;
	}
	public void setDiaCompleto(String diaCompleto) {
		this.diaCompleto = diaCompleto;
	}
	public Boolean getTipoLiquidacion() {
		return tipoLiquidacion;
	}
	public void setTipoLiquidacion(Boolean tipoLiquidacion) {
		this.tipoLiquidacion = tipoLiquidacion;
	}
	
	
}
