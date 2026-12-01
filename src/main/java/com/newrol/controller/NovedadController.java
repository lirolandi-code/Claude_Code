package com.newrol.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.NovedadForm;
import com.newrol.manager.NovedadManager;
/**
 * NovedadController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Novedades (Medicas).
 */
//@WebServlet("/novedadesOperations")
@Controller
public class NovedadController extends GeneralOperationsController{
	
	
	@Autowired
	private NovedadManager novedadManager;
	

	@RequestMapping(value = "novedad/listado/", method = RequestMethod.GET)
	public @ResponseBody List<NovedadForm> getNovedades(HttpServletRequest request) {

		List<NovedadForm> novedades = novedadManager.getAll();
		return novedades;

	}
//
//	@RequestMapping(value = "portales/portal/{id}", method = RequestMethod.GET)
//	public @ResponseBody PortalForm getPortal(HttpServletRequest request, @PathVariable("id") String id) {
//
//		PortalForm portal = portalManager.getById(Integer.parseInt(id));
//		return portal;
//
//	}
//
//	@RequestMapping(value = "portales/portal", method = RequestMethod.POST)
//	public @ResponseBody String  save(@RequestBody PortalForm portal,HttpServletRequest  request) {
//		portalManager.saveOrUpdate(portal);
//		return "";
//		
//	}
//	@RequestMapping(value = "portales/portal", method = RequestMethod.PUT)
//	public @ResponseBody String update(@RequestBody PortalForm portal,HttpServletRequest  request) {
//		portalManager.saveOrUpdate(portal);
//		return "";
//		
//	}


}
