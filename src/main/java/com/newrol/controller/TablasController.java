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

import com.newrol.form.Concepto;
import com.newrol.form.DataView;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.Login;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.form.OpcionesCalculoConcepto;
import com.newrol.form.OpcionesCalculoWithFields;
import com.newrol.services.ServiceTablas;
import com.newrol.utils.Util;

@Controller
public class TablasController extends GeneralOperationsController {

	@Autowired
	private ServiceTablas service;

	@RequestMapping(value = "/tablas/crearTabla/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoCrearTabla(@PathVariable("sessionId") String sessionId) {

		DataView response = service.getListadoCrearTabla(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/tablasPaginate/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginate(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getTablasPaginate(sessionId, paginateType);
		return response;
	}
	
	@RequestMapping(value = "/tablasNew/principal/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getNewTabla(@RequestBody List<Search> search,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getNewTabla(sessionId, search);
		return searchResponse;
	}
	
	@RequestMapping(value = "/tablas/suprimir/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSuprimir(@PathVariable("sessionId") String sessionId,
			@RequestBody RowSelected row) {

		DataView response = service.suprimir(sessionId, row);
		return response;
	}
	
	@RequestMapping(value = "/tablas/confirmEnter/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView confirmEnter(@PathVariable("sessionId") String sessionId) {

		DataView response = service.confirmEnter(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/tablas/confirmDelete/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView confirmDelete(@PathVariable("sessionId") String sessionId) {

		DataView response = service.confirmDelete(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/tablas/confirm/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getConfirmToList(@PathVariable("sessionId") String sessionId, 
			@RequestBody Concepto concepto) {

		DataView response = service.confirm(sessionId, concepto.getTab(), concepto.getFields());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/tablas/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSearch(@RequestBody List<Search> search,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getTablasSearch(sessionId, search);
		return searchResponse;
	}

	@RequestMapping(value = "/tablas/back/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToList(@PathVariable("sessionId") String sessionId,
			@RequestBody String tab) {

		DataView response = service.backToList(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/tablas/backFormNew/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToFormNew(@PathVariable("sessionId") String sessionId,
			@RequestBody String tab) {

		DataView response = service.backToFormNew(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/tablas/visualizar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListVisualizar(@PathVariable("sessionId") String sessionId,
			@RequestBody RowSelected row) {

		DataView searchResponse = service.getListVisualizar(sessionId, row);
		return searchResponse;
	}
	
	@RequestMapping(value = "/paginateVisualizar/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getVisualizarPaginate(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getVisualizarPaginate(sessionId, paginateType);
		return response;
	}
	
	@RequestMapping(value = "/tablas/editar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFormEditar(@PathVariable("sessionId") String sessionId,
			@RequestBody RowSelected row) {

		DataView searchResponse = service.getFormEditar(sessionId, row);
		return searchResponse;
	}
	
	@RequestMapping(value = "/paginateEditar/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getEditarPaginate(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getEditarPaginate(sessionId, paginateType);
		return response;
	}
	
	@RequestMapping(value = "/tablasEditar/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getEditarSearch(@RequestBody List<Search> search,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getEditarSearch(sessionId, search);
		return searchResponse;
	}
	
	@RequestMapping(value = "/tablas/cambiarArgumento/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getCambiarArgumento(@PathVariable("sessionId") String sessionId,
			@RequestBody RowSelected row) {

		DataView response = service.getCambiarArgumento(sessionId, row);
		return response;
	}
	
	@RequestMapping(value = "/tablasEditar/newArgumento/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getNewArgumento(@RequestBody List<Search> newArgumento,
			@PathVariable("sessionId") String sessionId) {

		DataView response = service.getNewArgumento(sessionId, newArgumento);
		return response;
	}
	
	@RequestMapping(value = "/tablas/salir/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getSalir(@PathVariable("sessionId") String sessionId) {

		DataView response = service.getSalir(sessionId);
		return response;
	}
}