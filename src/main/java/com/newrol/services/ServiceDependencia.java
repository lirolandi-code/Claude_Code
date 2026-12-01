package com.newrol.services;


import java.util.List;

import com.newrol.model.Dependencia;
import com.newrol.model.DependenciaCargo;
import com.newrol.model.DependenciaLegajos;
import com.newrol.model.DependenciaVista;


public interface ServiceDependencia extends GenericService<Dependencia> {
	public List<Dependencia> getDependenciasPrincipales();
	public List<DependenciaLegajos> getLegajosHijosDeDependencias(String codigoDependencia);
	public List<DependenciaVista> getDependenciasHijas(String codigoPadre, int nivel);
	public DependenciaCargo getDependenciaCargo(String codigoDependencia);
	public List<DependenciaVista> getDependenciasPrincipalesNuevo();


}
