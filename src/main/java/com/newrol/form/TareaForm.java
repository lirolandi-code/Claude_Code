package com.newrol.form;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class TareaForm {

	
	private int id;
	private String titulo; 
	private String descripcion;
	private String estado;
	private String fechaFormateada;
	private Date fecha;
	private int importancia;
	private int usuarioId;
	private int categoriaId;
	private Integer equipoId;
	private String usuarioAsignadoNombre;
	private String repiteMensual;
	private String usuariosAsignadosNombres;
	private Integer tareaOrigenId;
	private String repeticionActiva;
	private boolean tieneAvances;
	private String observacion;
	private Integer documentoId;
	private boolean tieneArchivos;

	public boolean isTieneArchivos() {
		return tieneArchivos;
	}

	public void setTieneArchivos(boolean tieneArchivos) {
		this.tieneArchivos = tieneArchivos;
	}

	public Integer getDocumentoId() {
		return documentoId;
	}

	public void setDocumentoId(Integer documentoId) {
		this.documentoId = documentoId;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public boolean isTieneAvances() {
		return tieneAvances;
	}

	public void setTieneAvances(boolean tieneAvances) {
		this.tieneAvances = tieneAvances;
	}

	public String getRepeticionActiva() {
		return repeticionActiva;
	}

	public void setRepeticionActiva(String repeticionActiva) {
		this.repeticionActiva = repeticionActiva;
	}

	public Integer getTareaOrigenId() {
		return tareaOrigenId;
	}

	public void setTareaOrigenId(Integer tareaOrigenId) {
		this.tareaOrigenId = tareaOrigenId;
	}

	public String getUsuariosAsignadosNombres() {
		return usuariosAsignadosNombres;
	}

	public void setUsuariosAsignadosNombres(
			String usuariosAsignadosNombres) {
		this.usuariosAsignadosNombres =
				usuariosAsignadosNombres;
	}

	private List<Integer> usuariosAsignados;
	public String getRepiteMensual() {
		return repiteMensual;
	}

	public void setRepiteMensual(String repiteMensual) {
		this.repiteMensual = repiteMensual;
	}

	public List<Integer> getUsuariosAsignados() {
		return usuariosAsignados;
	}

	public void setUsuariosAsignados(
			List<Integer> usuariosAsignados) {
		this.usuariosAsignados = usuariosAsignados;
	}



	public String getUsuarioAsignadoNombre() {
		return usuarioAsignadoNombre;
	}

	public void setUsuarioAsignadoNombre(
			String usuarioAsignadoNombre) {

		this.usuarioAsignadoNombre =
				usuarioAsignadoNombre;
	}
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


	public String getEstado() {
		return estado;
	}


	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getFechaFormateada() {
		return fechaFormateada;
	}


	public void setFechaFormateada(String fechaFormateada) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(Long.parseLong(fechaFormateada));
		//this.fechaHoraDesdeAlta = fechaHoraDesdeAlta;
		this.fecha = new java.sql.Date(calendar.getTimeInMillis());
		this.fechaFormateada = fechaFormateada;
	}


	public Date getFecha() {
		return fecha;
	}


	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}


	public int getUsuarioId() {
		return usuarioId;
	}


	public void setUsuarioId(int usuarioId) {
		this.usuarioId = usuarioId;
	}


	public int getCategoriaId() {
		return categoriaId;
	}


	public void setCategoriaId(int categoriaId) {
		this.categoriaId = categoriaId;
	}

	public Integer getEquipoId() {
		return equipoId;
	}

	public void setEquipoId(Integer equipoId) {
		this.equipoId = equipoId;
	}
	


}
