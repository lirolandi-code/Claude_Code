package com.newrol.manager;

import java.util.List;

import com.newrol.form.DependenciaVistaForm;
import com.newrol.form.LegajosVistaForm;

public interface DependenciaManager {
	
	public List<Object> getDependenciasHijos(String codigoDependenciaPadre, int nivel);

	public List<DependenciaVistaForm> getDependenciasPrincipales();
	
	public List<LegajosVistaForm> getLegajosHijosDeDependencias(String codigo);

}
