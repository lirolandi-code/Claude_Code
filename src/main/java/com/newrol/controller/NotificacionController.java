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
import com.newrol.form.NotificacionForm;
import com.newrol.form.PortalForm;
import com.newrol.manager.NotificacionManager;

/**
 * Notificacion Controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Notificaciones.
 */
@Controller
public class NotificacionController extends GeneralOperationsController{
	

	@Autowired
	private NotificacionManager notificacionManager;
	
	@RequestMapping(value = "portales/notificaciones", method = RequestMethod.GET)
	public @ResponseBody List<NotificacionForm> getNotificaciones(HttpServletRequest  request) {
		return notificacionManager.getAll();
	}

	@RequestMapping(value = "portales/notificaciones/{user}", method = RequestMethod.GET)
	public @ResponseBody List<NotificacionForm> getNotificacionesByUser(HttpServletRequest  request, @PathVariable("user") String user) {
		return notificacionManager.getByUser(user);
	}

//	@RequestMapping(value = "portales/notificaciones", method = RequestMethod.POST)
//	public @ResponseBody String  save(@RequestBody NotificacionForm notificacion,HttpServletRequest  request) {
//		notificacionManager.saveOrUpdate(notificacion);
//		return "";
//		
//	}
	
	@RequestMapping(value = "portales/notificaciones", method = RequestMethod.POST)
	public @ResponseBody String update(@RequestBody List<NotificacionForm> notificaciones) {
		notificacionManager.saveOrUpdate(notificaciones);
		return "";
		
	}
	
	public NotificacionManager getNotificacionManager() {
		return notificacionManager;
	}

	public void setNotificacionManager(NotificacionManager notificacionManager) {
		this.notificacionManager = notificacionManager;
	}
}
