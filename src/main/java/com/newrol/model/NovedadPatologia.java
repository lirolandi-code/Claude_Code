package com.newrol.model;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Type;

@Entity(name="novedadespatologias")
public class NovedadPatologia {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nronovedad")
	private Integer nronovedad; 

	@Column(name = "observacion")
	@Type(type="text")
	private String observacion;
	
	@OneToOne()
	@JoinColumn(name = "idPatologia")
	private Patologia patologia;
	
	@OneToOne()
	@JoinColumn(name = "idDocumento")
	private Documento documento;
	

	public Documento getDocumento() {
		return documento;
	}

	public void setDocumento(Documento documento) {
		this.documento = documento;
	}

	public Patologia getPatologia() {
		return patologia;
	}

	public void setPatologia(Patologia patologia) {
		this.patologia = patologia;
	}

	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}

	public Integer getNronovedad() {
		return nronovedad;
	}

	public void setNronovedad(Integer nronovedad) {
		this.nronovedad = nronovedad;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

}
