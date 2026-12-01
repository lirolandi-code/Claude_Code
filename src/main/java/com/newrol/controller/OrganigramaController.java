package com.newrol.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DependenciaForm;
import com.newrol.form.DependenciaLegajosForm;
import com.newrol.form.DependenciaVistaForm;
import com.newrol.form.LegajosVistaForm;
import com.newrol.manager.DependenciaManager;
/**
 * DependenciaController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones Organigrama.
 */
@Controller
public class OrganigramaController extends GeneralOperationsController{
	
	
	@Autowired
	private DependenciaManager dependenciaManager;
	

	@RequestMapping(value = "org/dependencias/{userId}", method = RequestMethod.GET)
	public @ResponseBody List<DependenciaVistaForm> getDependencias(HttpServletRequest request) {

		List<DependenciaVistaForm> dependencias = dependenciaManager.getDependenciasPrincipales();
		return dependencias;
	}
	
	@RequestMapping(value = "org/dependencias/hijos/{codigoPadre}/{nivel}", method = RequestMethod.GET)
	public @ResponseBody List<Object> getHijosDependencias(HttpServletRequest request, @PathVariable("codigoPadre") String codigoPadre, @PathVariable("nivel") int nivel) {

		List<Object> dependenciasHijos = dependenciaManager.getDependenciasHijos(codigoPadre, nivel);
		return dependenciasHijos;
	}
	
	@RequestMapping(value = "org/dependencia/legajos/{codigo}", method = RequestMethod.GET)
	public @ResponseBody List<LegajosVistaForm> getLegajosDependencia(HttpServletRequest request,@PathVariable("codigo") String codigo) {

		List<LegajosVistaForm> dependenciasHijos = dependenciaManager.getLegajosHijosDeDependencias(codigo);
		return dependenciasHijos;
	}
}
