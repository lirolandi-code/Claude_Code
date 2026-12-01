package com.newrol.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.UsuarioAccesosForm;
import com.newrol.manager.UsuarioAccesosManager;

/**
 * UsuarioAccesosController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Usuario Accesos.
 */

@Controller
public class UsuarioAccesosController extends GeneralOperationsController {

	@Autowired(required = true)
	private UsuarioAccesosManager usuarioAccesosManager;

	@RequestMapping(value = "usuarioAccesos/alta/{id}", method = RequestMethod.POST)
	public @ResponseBody String save(@RequestBody UsuarioAccesosForm usuarioAccesos, HttpServletRequest request) {
		usuarioAccesosManager.saveOrUpdate(usuarioAccesos);
		return "";

	}

}
