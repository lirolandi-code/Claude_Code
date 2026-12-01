package com.newrol.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.ColorForm;
import com.newrol.manager.ColoresManager;
/**
 * coloresController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de colores.
 */

@Controller
public class ColoresController extends GeneralOperationsController{
	
	@Autowired
	private ColoresManager coloresManager;
	
	@RequestMapping(value = "colores/listado", method = RequestMethod.GET)
	public @ResponseBody List<ColorForm> getColores(HttpServletRequest request) {
		List<ColorForm> colores = coloresManager.getAll();
		return colores;
	}

	@RequestMapping(value = "colores/alta/{id}", method = RequestMethod.POST)
	public @ResponseBody String  save(@RequestBody ColorForm color, HttpServletRequest request) {
		coloresManager.saveOrUpdate(color);
		return "";
	}
	
	@RequestMapping(value = "colores/guardar", method = RequestMethod.POST)
	public @ResponseBody String  editar(@RequestBody ColorForm color, HttpServletRequest request) {
		coloresManager.saveOrUpdate(color);
		return "";
	}
	
	@RequestMapping(value = "colores/eliminar/{id}", method = RequestMethod.POST)
	public @ResponseBody String delete(@RequestBody ColorForm color, HttpServletRequest request) {
		coloresManager.delete(color);
		return "";
	}
}
