package com.newrol.dao;

import java.util.List;

import com.newrol.model.Dependencia;
import com.newrol.model.DependenciaCargo;
import com.newrol.model.DependenciaLegajos;
import com.newrol.model.DependenciaVista;

public interface DependenciaDao extends GenericDao<Dependencia> {
	public List<Dependencia> getDependenciasPrincipales();
	public List<DependenciaVista> getDependenciasHijas(String codigoPadre, int nivel);
	public List<DependenciaLegajos> getLegajosHijosDeDependencias(String codigoDependencia);
	public DependenciaCargo getDependenciaCargo(String codigoDependencia);
	public List<DependenciaVista> getDependenciasPrincipalesNuevo();



}