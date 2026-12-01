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

import com.newrol.form.DataView;
import com.newrol.form.PatologiaForm;
import com.newrol.manager.PatologiaManager;
/**
 * PatologiaController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Patologias.
 */

@Controller
public class PatologiaController extends GeneralOperationsController{
	
	
	@Autowired(required=true)
	private PatologiaManager patologiaManager;
	

	@RequestMapping(value = "patologias/listado/{id}", method = RequestMethod.GET)
	public @ResponseBody List<PatologiaForm> getPatologias(HttpServletRequest request) {

		List<PatologiaForm> patologias = patologiaManager.getAll();
		return patologias;

	}

	@RequestMapping(value = "patologias/alta/{id}", method = RequestMethod.POST)
	public @ResponseBody String  save(@RequestBody PatologiaForm patologia,HttpServletRequest  request) {
		patologiaManager.saveOrUpdate(patologia);
		return "";
		
	}
	
	@RequestMapping(value = "patologias/editar/{id}", method = RequestMethod.POST)
	public @ResponseBody String  editar(@RequestBody PatologiaForm patologia,HttpServletRequest  request) {
		patologiaManager.saveOrUpdate(patologia);
		return "";
		
	}
	
	@RequestMapping(value = "patologias/eliminar/{id}", method = RequestMethod.POST)
	public @ResponseBody DataView delete(@RequestBody PatologiaForm patologia,HttpServletRequest  request) {
		return patologiaManager.delete(patologia);
		
	}
}
