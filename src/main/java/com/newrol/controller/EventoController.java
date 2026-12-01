package com.newrol.controller;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.EventoForm;
import com.newrol.manager.EventoManager;

/**
 * EventoController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Patologias.
 */

@Controller
public class EventoController extends GeneralOperationsController {

	@Autowired(required = true)
	private EventoManager eventoManager;

	@RequestMapping(value = "eventos/listado/{viewType}/{datetime}/{userId}", method = RequestMethod.GET)
	public @ResponseBody List<EventoForm> getEventos(HttpServletRequest request,
			@PathVariable("viewType") String viewType, @PathVariable("datetime") String datetime, @PathVariable int userId) {
		
		List<EventoForm> eventos = eventoManager.getByFilter(datetime, userId);
		return eventos;

	}

	@RequestMapping(value = "eventos/alta/{id}", method = RequestMethod.POST)
	public @ResponseBody String save(@RequestBody EventoForm evento, HttpServletRequest request) {
		eventoManager.saveOrUpdate(evento);
		return "";

	}

//	@RequestMapping(value = "eventos/editar/{id}", method = RequestMethod.POST)
//	public @ResponseBody String editar(@RequestBody EventoForm evento, HttpServletRequest request) {
//		eventoManager.saveOrUpdate(evento);
//		return "";
//
//	}

	@RequestMapping(value = "eventos/eliminar/{id}", method = RequestMethod.POST)
	public @ResponseBody DataView delete(@RequestBody EventoForm evento, HttpServletRequest request) {
		return eventoManager.delete(evento);

	}
	
	@RequestMapping(value = "eventos/eventoshoy/{userId}", method = RequestMethod.GET)
	public @ResponseBody DataView countEventos(HttpServletRequest request, @PathVariable int userId) {
		DataView respuesta = new DataView();
		JSONObject data = new JSONObject();
		
		Long eventos = eventoManager.countEventos(userId);
		
		data.put("eventos", eventos);
		respuesta.addResponse(data);
		
		return respuesta;

	}
}
