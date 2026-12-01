package com.newrol.controller;


import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.newrol.services.ChatMensajeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.UsuarioForm;
import com.newrol.manager.UsuarioManager;

/**
 * NovedadesController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones Usuarios en Portales.
 */
//@WebServlet("/novedadesOperations")
@Controller
public class UsuarioController extends GeneralOperationsController{
	

	@Autowired
	private UsuarioManager usuarioManager;

	@Autowired
	private ChatMensajeService chatMensajeService;

	@RequestMapping(value = "portales/usuario", method = RequestMethod.GET)
	public @ResponseBody List<UsuarioForm> getUsuarios(HttpServletRequest request) {

		String receptorParam = request.getParameter("receptor");

		List<UsuarioForm> usuarios = usuarioManager.getAll();

		if (receptorParam == null) {
			return usuarios;
		}

		Long receptor = Long.parseLong(receptorParam);;

		List<Object[]> noLeidos = chatMensajeService.getCantidadNoLeidosPorEmisor(receptor);
		List<Object[]> ultimasActividades = chatMensajeService.getUltimaActividadPorUsuario(receptor);

		for (UsuarioForm usuario : usuarios) {
			usuario.setMsjNoLeidos(0);

			for (Object[] row : noLeidos) {
				Long emisorId = Long.valueOf(row[0].toString());
				Integer cantidad = Integer.valueOf(row[1].toString());

				if (usuario.getId() == emisorId.intValue()) {
					usuario.setMsjNoLeidos(cantidad);
					break;
				}
			}
			// ULTIMA ACTIVIDAD
			for (Object[] row : ultimasActividades) {

				Long otroUsuarioId = Long.valueOf(row[0].toString());
				Date ultimaFecha = (Date) row[1];

				if (usuario.getId() == otroUsuarioId.intValue()) {
					usuario.setUltimaActividad(ultimaFecha);
					break;
				}
			}
		}

		return usuarios;
	}
	
	@RequestMapping(value = "portales/usuario/{id}", method = RequestMethod.GET)
	public @ResponseBody UsuarioForm getUsuario(HttpServletRequest request, @PathVariable("id") String id) {
		UsuarioForm usuario = usuarioManager.getById(Integer.parseInt(id));
		return usuario;
	}
	
	@RequestMapping(value = "portales/usuario", method = RequestMethod.POST)
	public @ResponseBody DataView  save(@RequestBody UsuarioForm usuario,HttpServletRequest  request) {
		return usuarioManager.saveOrUpdate(usuario);
		
	}
	@RequestMapping(value = "portales/usuario", method = RequestMethod.PUT)
	public @ResponseBody DataView update(@RequestBody UsuarioForm usuario,HttpServletRequest  request) {
		return usuarioManager.saveOrUpdate(usuario);

	}
	
	@RequestMapping(value = "portales/delete/usuario/{id}", method = RequestMethod.GET)
	public @ResponseBody DataView  delete(HttpServletRequest  request, @PathVariable("id") String id) {
		return usuarioManager.delete(Integer.parseInt(id));
	}
	
	@RequestMapping(value = "portales/create/usuario", method = RequestMethod.GET)
	public @ResponseBody UsuarioForm create(HttpServletRequest request) {
		return usuarioManager.create();
	}


}
