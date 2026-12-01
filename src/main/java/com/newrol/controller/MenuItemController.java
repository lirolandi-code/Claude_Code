package com.newrol.controller;

import java.util.List;


import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.manager.MenuItemManager;

import com.newrol.form.MenuItemForm;


/**
 * Menu Item Controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones Menu Items de Portales.
 */
//@WebServlet("/novedadesOperations")
@Controller
public class MenuItemController extends GeneralOperationsController{
	

	@Autowired
	private MenuItemManager menuItemManager;
	
	@RequestMapping(value = "portales/menuItem", method = RequestMethod.GET)
	public @ResponseBody List<MenuItemForm> getUsuarios(HttpServletRequest  request) {
		List<MenuItemForm> menuItemes=menuItemManager.getAll();
		return menuItemes;
		
	}
	@RequestMapping(value = "portales/menuItem", method = RequestMethod.POST)
	public @ResponseBody String save(@RequestBody MenuItemForm menuItem,HttpServletRequest  request) {
		menuItemManager.saveOrUpdate(menuItem);
		return "";
		
	}
	@RequestMapping(value = "portales/menuItem", method = RequestMethod.PUT)
	public @ResponseBody String update(@RequestBody MenuItemForm menuItem,HttpServletRequest  request) {
		menuItemManager.saveOrUpdate(menuItem);
		return "";
		
	}
	
}
