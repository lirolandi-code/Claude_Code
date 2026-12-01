package com.newrol.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.NovedadPatologiaForm;
import com.newrol.form.PatologiaForm;
import com.newrol.manager.NovedadPatologiaManager;
import com.newrol.manager.PatologiaManager;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;
/**
 * NovedadPatologiaController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Novedades Patologicas (Medicas).
 */
//@WebServlet("/novedadesOperations")
@Controller
public class NovedadPatologiaController extends GeneralOperationsController{
	
	
	@Autowired
	private NovedadPatologiaManager novedadPatologiaManager;
	
	@Autowired
	private PatologiaManager patologiaManager;

	@RequestMapping(value = "novedadpatologia/listado/", method = RequestMethod.GET)
	public @ResponseBody DataView getNovedadesPatologias(HttpServletRequest request) {

		List<NovedadPatologiaForm> novedadPatologia = novedadPatologiaManager.getAll();
		List<PatologiaForm> patologias = patologiaManager.getAll();
		
		DataView respuesta = new DataView();
		respuesta.getResponse().put("novedadPatologia", novedadPatologia);
		respuesta.getResponse().put("patologias", patologias);
		
		return respuesta;

	}

	@RequestMapping(value = "novedadpatologia/principal/{id}", method = RequestMethod.GET)
	public @ResponseBody DataView getPortal(HttpServletRequest request, @PathVariable("id") Integer id) {

		NovedadPatologiaForm novedadPatologia = novedadPatologiaManager.getByNroNovedad(id);
		List<PatologiaForm> patologias = patologiaManager.getAll();
		
		DataView respuesta = new DataView();
		respuesta.getResponse().put("novedadPatologia", novedadPatologia);
		respuesta.getResponse().put("patologias", patologias);
		
		return respuesta;

	}

	@RequestMapping(value = "novedadpatologia/guardar/{id}", method = RequestMethod.POST)
	public @ResponseBody NovedadPatologia  save(@RequestBody NovedadPatologiaForm novedadPatologia, HttpServletRequest  request) {
		return novedadPatologiaManager.saveOrUpdate(novedadPatologia);
		
		
	}
	
}
