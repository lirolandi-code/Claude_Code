package com.newrol.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.services.ServiceConsultaNovedades;

@Controller
public class ConsultaNovedadesController extends GeneralOperationsController {

	@Autowired
	private ServiceConsultaNovedades service;
	
	

	@RequestMapping(value = "/consultaNovedades/back/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToList(@PathVariable("sessionId") String sessionId,
			@RequestBody String tab) {

		DataView response = service.backToList(sessionId);
		return response;
	}
	
}