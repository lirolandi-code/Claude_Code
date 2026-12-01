package com.newrol.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.Search;
import com.newrol.services.ServiceAdmNovedades;

@Controller
public class AdmNovedadesController extends GeneralOperationsController {

	@Autowired
	private ServiceAdmNovedades service;

	@RequestMapping(value = "/admNovedades/listado/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListado(@RequestBody GapDinamico field,@PathVariable("sessionId") String sessionId) {
		
		DataView response = service.getListado(sessionId, field);
		
		return response;
	}
	
	@RequestMapping(value = "/admNovedades/consultaNovedades/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getConsultaNovedades(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		 
		DataView data=service.getConsultaNovedades(sessionId,row);
		return data;
	}
	
	@RequestMapping(value = "/admNovedades/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getPrincipalPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getPrincipalPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/admNovedades/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getLookupValorizar(@RequestBody RowSelectedWithFields row, 
			@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookupAdmNovedades(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/admNovedades/principal/lookup/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSearch(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getPrincipalLookupSearch(sessionId,search);
		return searchResponse;
	}
	
	@RequestMapping(value = "/admNovedades/return/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView returnWithF12(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.doReturnF12(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/admNovedades/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSearch(@RequestBody RowSelectedWithFields row, 
			@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getSearchAdmNovedades(sessionId,row);
		return searchResponse;
	}
	
	@RequestMapping(value = "/admNovedades/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSearch(@RequestBody RowSelectedWithFields row,
			@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getSearchAdmNovedades(sessionId,row);
		//DataView searchResponse=service.getPrincipalSearch(sessionId,row);
		return searchResponse;
	}
	
	@RequestMapping(value = "/admNovedades/actualizar/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getActualizar(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.doActualizarAdmNovedades(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/admNovedades/principal/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalLookupSeleccion(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/admNovedades/principal/anular/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getAnular(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getAnularPrincipal(sessionId,row);
		return data;
	}
	
	@RequestMapping(value = "/admNovedades/principal/justificar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getJustificar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getJustificarPrincipal(sessionId,row);
		return data;
	}
	
	@RequestMapping(value = "/admNovedades/principal/injustificar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getInjustificar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getInjustificarPrincipal(sessionId,row);
		return data;
	}
}
