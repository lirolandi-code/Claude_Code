package com.newrol.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.form.DataView;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.Login;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.services.ServiceGap;
import com.newrol.services.ServiceLiquidacionesCierre;
import com.newrol.services.ServiceNovedades;
import com.newrol.utils.Util;

@Controller
public class LiquidacionesCierreController extends GeneralOperationsController{
	
	@Autowired
	private ServiceLiquidacionesCierre service;

	
	
	/*@RequestMapping(value = "/liquidacionesCierre/listado/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoLiquidacionesCierre(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoLiquidacionesCierre(sessionId);
		return response;
	}*/
	
	@RequestMapping(value = "/liquidacionesCierreDefinir/listado/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoLiquidacionesCierreDefinir(@PathVariable("sessionId") String sessionId, @RequestBody RowSelected row) {
		
		DataView response=service.getListadoLiquidacionesCierreDefinir(sessionId, row);
		return response;
	}
	
	@RequestMapping(value = "/liquidacionesCierre/backToList/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToList(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.backToList(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/liquidacionesCierre/suprimir/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSuprimir(@PathVariable("sessionId") String sessionId, @RequestBody RowSelected row) {
		
		DataView response=service.suprimir(sessionId, row);
		return response;
	}
	
	@RequestMapping(value = "/liquidacionesCierre/confirm/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getConfirmToList(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.confirmToList(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/liquidacionesCierreDefinir/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveCierreDefinir(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.saveCierreDefinir(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
}