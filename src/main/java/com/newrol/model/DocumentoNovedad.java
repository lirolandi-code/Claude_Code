package com.newrol.model;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity(name="novedadesdocumentos")
public class DocumentoNovedad {
	
	@Id
	@GeneratedValue
	@Column(name="id")
	private int id; 
	
	@OneToOne(cascade=CascadeType.REMOVE)
	 @JoinColumn(name = "idDocumento")
	private Documento idDocumento;
	
	@Column(name = "NroNovedad")
	private int nroNovedad;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}


	public int getNroNovedad() {
		return nroNovedad;
	}

	public void setNroNovedad(int nroNovedad) {
		this.nroNovedad = nroNovedad;
	}

	public Documento getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Documento idDocumento) {
		this.idDocumento = idDocumento;
	} 

}
