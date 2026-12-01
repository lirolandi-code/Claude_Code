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

import com.newrol.form.PanelForm;
import com.newrol.manager.PanelesManager;
/**
 * VariablesController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Variables.
 */

@Controller
public class PanelesController extends GeneralOperationsController{
	
	
	@Autowired(required=true)
	private PanelesManager panelesManager;
	

	@RequestMapping(value = "paneles/listado/{id}", method = RequestMethod.GET)
	public @ResponseBody List<PanelForm> getPaneles(HttpServletRequest request) {

		List<PanelForm> paneles = panelesManager.getAll();
		return paneles;

	}

}
