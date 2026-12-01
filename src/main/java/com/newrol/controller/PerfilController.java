package com.newrol.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.PerfilForm;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.manager.PerfilManager;

/**
 * Perfil controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Perfil en Portales.
 */
// @WebServlet("/novedadesOperations")
@Controller
public class PerfilController extends GeneralOperationsController {

	@Autowired
	private PerfilManager perfilManager;

	@RequestMapping(value = "portales/perfil", method = RequestMethod.GET)
	public @ResponseBody List<PerfilForm> getPerfiles(HttpServletRequest request) {

		List<PerfilForm> perfiles = perfilManager.getAll();
		return perfiles;

	}


	@RequestMapping(value = "portales/perfil/{id}", method = RequestMethod.GET)
	public @ResponseBody PerfilForm getPerfil(HttpServletRequest request, @PathVariable("id") String id) {

		PerfilForm perfil = perfilManager.getById(Integer.parseInt(id));
		return perfil;

	}

	@RequestMapping(value = "portales/perfil", method = RequestMethod.POST)
	public @ResponseBody DataView save(@RequestBody PerfilForm perfil, HttpServletRequest request) {
		DataView response = new DataView();
		try {
			perfilManager.saveOrUpdate(perfil);
		} catch (ConstraintViolationException e) {
			response.setError(e.getCause().getMessage());
			response.setTypeResponse("errorPerfil");
			
		} catch (Exception e){
			response.setError("Hubo un problema, por favor intente mas tarde.");
		}
		return response;

	}

	public PerfilManager getPerfilManager() {
		return perfilManager;
	}

	public void setPerfilManager(PerfilManager perfilManager) {
		this.perfilManager = perfilManager;
	}

	@RequestMapping(value = "portales/perfil", method = RequestMethod.PUT)
	public @ResponseBody DataView update(@RequestBody PerfilForm perfil, HttpServletRequest request) {
		DataView response = new DataView();
		try {
			perfilManager.update(perfil);
		} catch (ConstraintViolationException e) {
			response.setError(e.getCause().getMessage());
			response.setTypeResponse("errorPerfil");
			
		} catch (Exception e){
			response.setError("Hubo un problema, por favor intente mas tarde.");
		}
		return response;

	}

	@RequestMapping(value = "portales/create/perfil", method = RequestMethod.GET)
	public @ResponseBody PerfilForm create(HttpServletRequest request) {
		return perfilManager.create();
	}
	
	@RequestMapping(value = "portales/delete/perfil/{id}", method = RequestMethod.GET)
	public @ResponseBody DataView  delete(HttpServletRequest  request, @PathVariable("id") String id) {
		return perfilManager.delete(Integer.parseInt(id));
	}
}
