package com.newrol.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.services.ServiceNovedades;
import com.newrol.services.ServicesBase;

/**
 * GeneralOperationsController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones basicas.
 */
//@WebServlet("/generalOperations")
public class GeneralOperationsController {
	
	@Autowired 
	private HttpSession httpSession;
	
	
	/*
	private ServicesBase service =new ServicesBase();
	@RequestMapping(value = "/common/out/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView closeSesion(@RequestBody List<RowSelected> list,@PathVariable("sessionId") String sessionId) {
		
		String logout = null;
		try {
			logout = service.doLogout(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return createError(e.getMessage());
		}
		return creatSuccefulResponse();
	}
	public DataView createError(String ex){
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}*/
	public DataView creatSuccefulResponse(){
		DataView modelView = new DataView();
		modelView.setTypeResponse("OK");

		return modelView;
	}
	public HttpSession getHttpSession() {
		return httpSession;
	}
	public void setHttpSession(HttpSession httpSession) {
		this.httpSession = httpSession;
	}

	
	
}
