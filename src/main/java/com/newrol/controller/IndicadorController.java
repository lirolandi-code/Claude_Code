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
import com.newrol.form.IndicadorForm;
import com.newrol.manager.IndicadorManager;

/**
 * Menu Controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Indicadores.
 */
@Controller
public class IndicadorController extends GeneralOperationsController{
	

	@Autowired
	private IndicadorManager indicadorManager;
	
	
	
	@RequestMapping(value = "portales/indicador", method = RequestMethod.GET)
	public @ResponseBody List<IndicadorForm> getIndicadores(HttpServletRequest  request) {

		List<IndicadorForm> menus = indicadorManager.getAll();
		return menus;
		
	}

	@RequestMapping(value = "portales/indicador/{id}", method = RequestMethod.GET)
	public @ResponseBody IndicadorForm getIndicadores(HttpServletRequest request, @PathVariable("id") String id) {

		IndicadorForm indicadorForm = indicadorManager.getById(Integer.parseInt(id));
		return indicadorForm;

	}


	@RequestMapping(value = "portales/indicador", method = RequestMethod.POST)
	public @ResponseBody DataView save(@RequestBody IndicadorForm indicadorForm,HttpServletRequest  request) {
		
		DataView respuesta = new DataView();
		try {
			indicadorManager.saveOrUpdate(indicadorForm);
		}catch (ConstraintViolationException e) {
			respuesta.setError("El nombre del Indicador está siendo utilizando");
			respuesta.setTypeResponse("errorIndicadorRepetido");
			
		} catch (Exception e){
			respuesta.setError("Hubo un problema, por favor intente mas tarde.");
		}
		return respuesta;
		
	}
	
	
	@RequestMapping(value = "portales/indicador", method = RequestMethod.PUT)
	public @ResponseBody DataView update(@RequestBody IndicadorForm indicadorForm, HttpServletRequest  request) {
		DataView respuesta = new DataView();
		try {
			indicadorManager.update(indicadorForm);
		}catch(Exception e){
			if(e.getCause() instanceof ConstraintViolationException){
				respuesta.setError("El nombre del indicador está siendo utilizando.");
				
			} else {
				respuesta.setError("Hubo un problema, por favor intente mas tarde.");
			}
		}
		return respuesta;
		
	}
	
	/*@RequestMapping(value = "portales/create/menu", method = RequestMethod.GET)
	public @ResponseBody MenuForm create(HttpServletRequest request) {

		return menuManager.create();

	}*/
	
	@RequestMapping(value = "portales/delete/indicador/{id}", method = RequestMethod.GET)
	public @ResponseBody String  delete(HttpServletRequest  request, @PathVariable("id") Integer id) {
		return indicadorManager.delete(id);
	}

	public IndicadorManager getIndicadorManager() {
		return indicadorManager;
	}

	public void setIndicadorManager(IndicadorManager indicadorManager) {
		this.indicadorManager = indicadorManager;
	}



}
