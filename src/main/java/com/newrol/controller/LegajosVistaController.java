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

import com.newrol.form.LegajosVistaForm;
import com.newrol.manager.LegajosVistaManager;
import com.newrol.model.LegajosVista;

/**
 * LegajosVistaController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de la vista Usuario Accesos.
 */

@Controller
public class LegajosVistaController extends GeneralOperationsController {

	@Autowired(required = true)
	private LegajosVistaManager legajosVistaManager;

	@RequestMapping(value = "legajosVista/listado", method = RequestMethod.GET)
	public @ResponseBody List<LegajosVista> getLegajos(HttpServletRequest request) {
		
		List<LegajosVista> legajos = legajosVistaManager.getAll();
		return legajos;

	}

}
