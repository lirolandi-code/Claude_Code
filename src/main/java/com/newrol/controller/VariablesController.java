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

import com.newrol.form.VariableForm;
import com.newrol.manager.VariablesManager;
/**
 * VariablesController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Variables.
 */

@Controller
public class VariablesController extends GeneralOperationsController{
	
	
	@Autowired(required=true)
	private VariablesManager variablesManager;
	

	@RequestMapping(value = "variables/listado/{id}", method = RequestMethod.GET)
	public @ResponseBody List<VariableForm> getVariables(HttpServletRequest request) {

		List<VariableForm> variables = variablesManager.getAll();
		return variables;

	}

	@RequestMapping(value = "variables/alta/{id}", method = RequestMethod.POST)
	public @ResponseBody String  save(@RequestBody VariableForm variable,HttpServletRequest  request) {
		variablesManager.saveOrUpdate(variable);
		return "";
		
	}
	
	@RequestMapping(value = "variables/editar/{id}", method = RequestMethod.POST)
	public @ResponseBody String  editar(@RequestBody VariableForm variable,HttpServletRequest  request) {
		variablesManager.saveOrUpdate(variable);
		return "";
		
	}
	
	@RequestMapping(value = "variables/eliminar/{id}", method = RequestMethod.POST)
	public @ResponseBody String delete(@RequestBody VariableForm variable,HttpServletRequest  request) {
		variablesManager.delete(variable);
		return "";
		
	}
}
