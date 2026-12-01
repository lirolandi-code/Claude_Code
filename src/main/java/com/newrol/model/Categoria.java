package com.newrol.model;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Entity(name="categorias")
@FilterDef(
		name = "filtroTareas",
		parameters = {
				@ParamDef(name = "filtroUsuario", type = "integer"),
				@ParamDef(name = "filtroEquipo", type = "integer")
		}
)
public class Categoria {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 

	@Column(name = "descripcion")
	private String descripcion;

	@OneToMany(fetch = FetchType.EAGER, mappedBy = "categoria", orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	@Filter(
			name = "filtroTareas",
			condition =
					"(idUsuario = :filtroUsuario AND IdEquipo IS NULL) " +
							"OR IdEquipo = :filtroEquipo"
	)
	private Set<Tarea> tareas;
	public int getId() {
		return id;
	}


	public void setId(int id) {
		this.id = id;
	}


	public String getNombre() {
		return nombre;
	}


	public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public String getDescripcion() {
		return descripcion;
	}


	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}


	public Set<Tarea> getTareas() {
		return tareas;
	}


	public void setTareas(Set<Tarea> tareas) {
		this.tareas = tareas;
	}
		

}
