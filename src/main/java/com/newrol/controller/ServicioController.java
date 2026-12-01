package com.newrol.controller;


import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.ServicioForm;
import com.newrol.manager.ServicioManager;

/**
 * NovedadesController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones Usuarios en Portales.
 */
//@WebServlet("/novedadesOperations")
@Controller
@RequestMapping("portales/servicio")
public class ServicioController extends GeneralOperationsController{
	

	@Autowired
	private ServicioManager servicioManager;
	
	@RequestMapping(method = RequestMethod.GET)
	public @ResponseBody List<ServicioForm> getServicio(HttpServletRequest  request) {
		List<ServicioForm> servicios = servicioManager.getAll();
		return servicios;
	}

	public ServicioManager getServicioManager() {
		return servicioManager;
	}

	public void setServicioManager(ServicioManager servicioManager) {
		this.servicioManager = servicioManager;
	}
	
//	@RequestMapping(value = "/{id}", method = RequestMethod.GET)
//	public @ResponseBody ServicioForm getUsuario(HttpServletRequest request, @PathVariable("id") String id) {
//		ServicioForm servicio = servicioManager.getById(Integer.parseInt(id));
//		return usuario;
//	}
//	
//	@RequestMapping(method = RequestMethod.POST)
//	public @ResponseBody String  save(@RequestBody UsuarioForm usuario,HttpServletRequest  request) {
//		usuarioManager.saveOrUpdate(usuario);
//		return "";
//		
//	}
//	@RequestMapping(method = RequestMethod.PUT)
//	public @ResponseBody String update(@RequestBody UsuarioForm usuario,HttpServletRequest  request) {
//		usuarioManager.saveOrUpdate(usuario);
//		return "";
//	}
//	
//	@RequestMapping(value = "portales/create/servicio", method = RequestMethod.GET)
//	public @ResponseBody UsuarioForm create(HttpServletRequest request) {
//		return usuarioManager.create();
//	}

}
