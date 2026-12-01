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

import com.newrol.form.UsuarioAccesosVistaForm;
import com.newrol.manager.UsuarioAccesosVistaManager;

/**
 * UsuarioAccesosVistaController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de la vista Usuario Accesos.
 */

@Controller
public class UsuarioAccesosVistaController extends GeneralOperationsController {

	@Autowired(required = true)
	private UsuarioAccesosVistaManager usuarioAccesosVistaManager;

	@RequestMapping(value = "usuarioAccesosVista/listado/{portalId}/{userId}", method = RequestMethod.GET)
	public @ResponseBody List<Object> getAccesos(HttpServletRequest request,
			@PathVariable("portalId") int portalId, @PathVariable int userId) {
		
		List<Object> accesos = usuarioAccesosVistaManager.getByFilter(portalId, userId);
		return accesos;

	}

}
