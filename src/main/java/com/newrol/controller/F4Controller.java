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
import com.newrol.form.LookupForm;
import com.newrol.form.PerfilForm;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.manager.LookupManager;
import com.newrol.manager.PerfilManager;

/**
 * Perfil controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara los f4 Especiales.
 */
// @WebServlet("/novedadesOperations")
@Controller
public class F4Controller extends GeneralOperationsController {

	@Autowired
	private LookupManager lookupManager;



	@RequestMapping(value = "lookup/descripcion", method = RequestMethod.POST)
	public @ResponseBody LookupForm save(@RequestBody LookupForm lookup, HttpServletRequest request) {
		LookupForm response = new LookupForm();
		try {
			response=lookupManager.getByCodigo(lookup.getCodigoLookup(), lookup.getCodigo());
		} catch (Exception e) {

			return response;
		}
		return response;
	
	}

}
