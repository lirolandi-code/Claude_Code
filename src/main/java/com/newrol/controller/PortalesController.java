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

import com.newrol.form.MenuForm;
import com.newrol.form.PortalForm;
import com.newrol.manager.PortalManager;
/**
 * NovedadesController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones Portales de Portales.
 */
//@WebServlet("/novedadesOperations")
@Controller
public class PortalesController extends GeneralOperationsController{
	
	
	@Autowired
	private PortalManager portalManager;
	

	
	@RequestMapping(value = "portales/portal", method = RequestMethod.GET)
	public @ResponseBody List<PortalForm> getPortales(HttpServletRequest request) {

		List<PortalForm> portales = portalManager.getAll();
		return portales;

	}

	@RequestMapping(value = "portales/portal/{id}", method = RequestMethod.GET)
	public @ResponseBody PortalForm getPortal(HttpServletRequest request, @PathVariable("id") String id) {

		PortalForm portal = portalManager.getById(Integer.parseInt(id));
		return portal;

	}

	@RequestMapping(value = "portales/portal", method = RequestMethod.POST)
	public @ResponseBody String  save(@RequestBody PortalForm portal,HttpServletRequest  request) {
		portalManager.saveOrUpdate(portal);
		return "";
		
	}
	@RequestMapping(value = "portales/portal", method = RequestMethod.PUT)
	public @ResponseBody String update(@RequestBody PortalForm portal,HttpServletRequest  request) {
		portalManager.saveOrUpdate(portal);
		return "";
		
	}
	
	@RequestMapping(value = "portales/delete/portal/{id}", method = RequestMethod.GET)
	public @ResponseBody String  delete(HttpServletRequest  request, @PathVariable("id") String id) {
		return portalManager.delete(Integer.parseInt(id));
	}
	
	@RequestMapping(value = "portales/create/portal", method = RequestMethod.GET)
	public @ResponseBody PortalForm create(HttpServletRequest request) {

		return portalManager.create();

	}

}
