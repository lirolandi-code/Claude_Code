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
import com.newrol.form.GapFormField;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.Search;
import com.newrol.services.ServiceLiquidacionesMovimientos;

@Controller
public class LiquidacionesMovimientoController extends GeneralOperationsController{
	
	@Autowired
	private ServiceLiquidacionesMovimientos service;

	
	
	@RequestMapping(value = "/liquidacionesmov/listado/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoLiquidaciones(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoLegajos(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/conceptos/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoConceptos(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getConceptos(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/principal/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalLookupSeleccion(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/principal/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookup(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/principal/lookup/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getLookupPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getLookupPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getLiquidacionesMovimientoPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/volverLegajos/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getVolverLegajos(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.doVolverLegajos(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/editarConcepto/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getEditarConcepto(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getEdicionConcepto(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/saveEditarConcepto/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveEditarConcepto(@RequestBody List<GapFormField> fields,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.saveEditConcepto(sessionId,fields);
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/saveAltaConcepto/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveAltaConcepto(@RequestBody List<GapFormField> fields,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.saveAltaConcepto(sessionId,fields);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/backLegajos/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToLegajo(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.backToLegajo(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSearch(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getPrincipalSearch(sessionId,search);
		return searchResponse;
	}
	@RequestMapping(value = "/liquidacionesmov/principal/lookup/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSearch(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getPrincipalLookupSearch(sessionId,search);
		return searchResponse;
	}
	@RequestMapping(value = "/liquidacionesmov/concepto/alta/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getLiquidacionAlta(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getConceptoAlta(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/concepto/alta/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getLookupValorizar(@RequestBody RowSelectedWithFields row, 
			@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookupAlta(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesmov/concepto/suprimir/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSuprimir(@PathVariable("sessionId") String sessionId, @RequestBody RowSelected row) {
		
		DataView response=service.suprimirConcepto(sessionId, row);
		return response;
	}
}
