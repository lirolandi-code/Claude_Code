package com.newrol.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.services.ServiceCommon;

@Controller
public class CommonController extends GeneralOperationsController{
	
	@Autowired
	private ServiceCommon service;

	@RequestMapping(value = "/common/enter/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView doEnter(@PathVariable("sessionId") String sessionId) {
		
		return service.ejecutarEnter(sessionId);

	}	
}
