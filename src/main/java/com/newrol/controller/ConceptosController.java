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
import com.newrol.services.ServiceGap;
import com.newrol.services.ServiceLiquidaciones;
import com.newrol.services.ServiceNovedades;
import com.newrol.services.ServiceConceptos;
import com.newrol.utils.Util;

@Controller
public class ConceptosController extends GeneralOperationsController {

	@Autowired
	private ServiceConceptos service;

	@RequestMapping(value = "/conceptos/listado/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoConceptos(@PathVariable("sessionId") String sessionId) {

		DataView response = service.getListadoConceptos(sessionId);
		return response;
	}
	
	@RequestMapping(value = "/conceptos/salir/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoConceptosSalir(@PathVariable("sessionId") String sessionId) {

		DataView response = service.getListadoConceptosSalir(sessionId);
		return response;
	}

	@RequestMapping(value = "/conceptos/cambiarTipo/listado/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoCambiarTipo(@PathVariable("sessionId") String sessionId) {

		DataView response = service.getListadoCambiarTipo(sessionId);
		return response;
	}

	@RequestMapping(value = "/conceptosPaginate/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginate(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getConceptosPaginate(sessionId, paginateType);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptosSearch/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSearch(@RequestBody List<Search> search,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getPrincipalConceptoSearch(sessionId, search);
		return searchResponse;
	}

	@RequestMapping(value = "/conceptos/backToList/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getBackToListConsulta(@PathVariable("sessionId") String sessionId,
			@RequestBody String tab) {

		DataView response = service.backToListConceptos(sessionId, tab);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/guardarOperador/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView guardarOperador(@PathVariable("sessionId") String sessionId, 
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.guardarOperador(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/showLookUpCodTabla/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView showLookUpCodTabla(@PathVariable("sessionId") String sessionId, 
			@RequestBody OpcionesCalculoWithFields opciones) {

		DataView response = service.showLookUpCodTabla(sessionId, opciones.getSelected(), opciones.getFields());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptosPaginateListCodTabla/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginateListCodTabla(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getConceptosPaginateListCodTabla(sessionId, paginateType);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/showLookUpConstantes/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView showLookUpConstantes(@PathVariable("sessionId") String sessionId, 
			@RequestBody OpcionesCalculoWithFields opciones) {

		DataView response = service.showLookUpConstantes(sessionId, opciones.getSelected(), opciones.getFields());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/seleccionarTabla/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setTabla(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.setTabla(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptosNew/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getNewConcepto(@RequestBody List<Search> search,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getNewConcepto(sessionId, search);
		return searchResponse;
	}

	@RequestMapping(value = "/conceptosEditar/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getEditConcepto(@RequestBody RowSelected row,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getEditConcepto(sessionId, row);
		return searchResponse;
	}

	@RequestMapping(value = "/conceptosCopy/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getCopyConcepto(@RequestBody RowSelected row,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.getCopyConcepto(sessionId, row);
		return searchResponse;
	}

	@RequestMapping(value = "/saveCopiar/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setCopyConcepto(@RequestBody List<LiquidacionFormField> fields,
			@PathVariable("sessionId") String sessionId) {

		DataView searchResponse = service.setCopyConcepto(sessionId, fields);
		return searchResponse;
	}

	@RequestMapping(value = "/conceptos/suprimir/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSuprimir(@PathVariable("sessionId") String sessionId,
			@RequestBody RowSelected row) {

		DataView response = service.suprimir(sessionId, row);
		return response;
	}

	@RequestMapping(value = "/conceptos/confirm/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getConfirmToList(@PathVariable("sessionId") String sessionId) {

		DataView response = service.confirmToList(sessionId);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/siguiente/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSiguiente(@PathVariable("sessionId") String sessionId,
			@RequestBody Concepto concepto) {

		DataView response = service.siguienteToList(sessionId, concepto.getTab(), concepto.getFields());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/atributos/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getAtributos(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.atributosToList(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/atributosAutomatica/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getAtributosAutmotica(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.atributosAutomaticaToList(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/actualizar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setActualizar(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.actualizarToList(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/conceptos/validar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setValidar(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.validar(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/conceptos/opcionesCalculo/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getOpcionesCalculo(@PathVariable("sessionId") String sessionId,
			@RequestBody OpcionesCalculoWithFields opciones) {

		DataView response = service.opcionesCalculoToList(sessionId, opciones.getSelected(), opciones.getFields(), opciones.getOpcion());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/seleccionarOperadorCalculo/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setOperadorCalculo(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.setOperadorCalculo(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptosPaginateOpCalculo/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginateOpCalculo(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getConceptosPaginateOpCalculo(sessionId, paginateType);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptosPaginateOpCalculo4/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginateOpCalculo4(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {

		DataView response = service.getConceptosPaginateOpCalculo4(sessionId, paginateType);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/infoOpCalculo/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getInfoOpCalculo(@PathVariable("sessionId") String sessionId, 
			@RequestBody OpcionesCalculoWithFields opciones) {

		DataView response = service.getInfoOpCalculo(sessionId, opciones.getSelected(), opciones.getFields());
		
		return response;
	}
	
	@RequestMapping(value = "/conceptos/getFormCreaOperador/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFormCreaOperador(@PathVariable("sessionId") String sessionId,
			@RequestBody OpcionesCalculoConcepto opciones) {

		DataView response = service.getFormCreaOperador(sessionId, opciones.getOpcion());
		
		return response;
	}

	@RequestMapping(value = "/conceptosPaginateGrupoValores/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginateGrupoValores(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType, @PathVariable("grupo") String grupo) {
		
		DataView response = service.getConceptosPaginateGrupoValores(sessionId, paginateType, "");
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptosPaginateGrupoValoresOp7/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginateGrupoValoresOp7(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {
		
		DataView response = service.getConceptosPaginateGrupoValores(sessionId, paginateType, "7");
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptosPaginateGrupoValoresOpValoresDelSistema/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConceptosPaginateGrupoValoresOpValoresDelSistema(@PathVariable("sessionId") String sessionId,
			@PathVariable("paginateType") String paginateType) {
		
		DataView response = service.getConceptosPaginateGrupoValoresOpValoresDelSistema(sessionId, paginateType);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/seleccionarGrupoValores/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView seleccionarOpGrupoValores(@PathVariable("sessionId") String sessionId,
			@RequestBody OpcionesCalculoConcepto opciones) {

		DataView response = service.seleccionarOpGrupoValores(sessionId, opciones.getOpcion());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/seleccionarGrupoValoresOpValoresDelSistema/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView seleccionarGrupoValoresOpValoresDelSistema(@PathVariable("sessionId") String sessionId,
			@RequestBody OpcionesCalculoConcepto opciones) {

		DataView response = service.seleccionarGrupoValoresOpValoresDelSistema(sessionId, opciones.getOpcion());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/seleccionarOperadorGrupoValores/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setOpGrupoValores(@PathVariable("sessionId") String sessionId,
			@RequestBody OpcionesCalculoConcepto opciones) {

		DataView response = service.setOpGrupoValores(sessionId, opciones.getOpcion());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/opcionesTransferir/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getOpcionesTransferir(@PathVariable("sessionId") String sessionId,
			@RequestBody OpcionesCalculoWithFields opciones) {

		DataView response = service.getOpcionesTransferir(sessionId, opciones.getSelected(), opciones.getFields());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/seleccionarOpcionTransferir/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setOpTransferir(@PathVariable("sessionId") String sessionId,
			@RequestBody Concepto concepto) {

		DataView response = service.setOpTransferir(sessionId, concepto.getTab(), concepto.getFields());
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/principal/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookup(@RequestBody RowSelected row,
			@PathVariable("sessionId") String sessionId) {
		DataView response = service.getPrincipalLookup(sessionId, row);

		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/form/cancelLookup/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackForm(@PathVariable("sessionId") String sessionId) {

		DataView response = service.cancelLookup(sessionId);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}

	@RequestMapping(value = "/conceptos/principal/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSeleccion(@RequestBody RowSelected row,
			@PathVariable("sessionId") String sessionId) {

		DataView response = service.getPrincipalLookupSeleccion(sessionId, row);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/conceptos/crearTabla/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getTablas(@PathVariable("sessionId") String sessionId,
			@RequestBody List<LiquidacionFormField> fields) {

		DataView response = service.tablasToList(sessionId, fields);
		// Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
}