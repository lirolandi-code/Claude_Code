package com.newrol.controller;

import com.newrol.form.*;
import com.newrol.services.MiLegajoService;
import com.newrol.services.ServiceLiquidaciones;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class LiquidacionesController extends GeneralOperationsController{
	
	@Autowired
	private ServiceLiquidaciones service;
	@Autowired
	private MiLegajoService miLegajoService;

	@RequestMapping(value = "/liquidaciones/listado/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getListadoLiquidaciones(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoLiquidaciones(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/seleccion/editar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSeleccionLiquidacion(@RequestBody String codLiquidacion, @PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLiquidacionSeleccionadaParaEditar(sessionId, codLiquidacion);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/seleccion/visualizar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSeleccionVisualizar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLiquidacionSeleccionadaParaVisualizar(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/seleccion/info/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getInfoAdicional(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getInfoAdicional(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveForm(@RequestBody List<LiquidacionFormField> fields,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.save(sessionId,fields);
		return response;
	}
	
	@RequestMapping(value = "/liquidaciones/porcentaje/{sessionId}/{codLiquidacion}", method = RequestMethod.GET)
	public @ResponseBody DataView getPorcentaje(@PathVariable("sessionId") String sessionId, @PathVariable("codLiquidacion") String codLiquidacion) {
		
		DataView response=service.getPorcentaje(sessionId, codLiquidacion);
		return response;
	}
	
	@RequestMapping(value = "/liquidaciones/return/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView returnWithF12(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.doReturnF12(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/principal/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView response=service.getPrincipalLookup(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/alta/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getAltaLookup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView response=service.getAltaLookup(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/principal/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSeleccion(@RequestBody Search search,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalLookupSeleccion(sessionId, search);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/alta/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getAltaLookupSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getAltaLookupSeleccion(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/backToList/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToList(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.backToList(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/form/cancelLookup/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackForm(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.cancelLookup(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/listado/cambiarTipo/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView cambiarTipo(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.cambiarTipo(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/listado/cambiarEstado/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView cambiarEstado(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.cambiarEstado(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/principal/lookup/verInfoAdicional/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView verInfoAdicional(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.verInfoAdicional(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidacionesValorizar/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getLookupValorizar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookupValorizar(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/seleccion/alta/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getLiquidacionAlta(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLiquidacionAlta(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidaciones/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getPrincipalPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getLiquidacionesPaginate(sessionId,paginateType);
		return response;
	}
	
	@RequestMapping(value = "/liquidaciones/listadoCierre/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoLiquidacionesCierre(@RequestBody RowSelected row, @PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoLiquidacionesCierre(sessionId, row);
		return response;
	}

	@RequestMapping(value = "/liquidaciones/chequearValorizar/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView chequearValorizar(@PathVariable("sessionId") String sessionId) {
		DataView response=service.chequearValorizar();
		return response;
	}

	@RequestMapping(value = "/liquidaciones/getBotoneraLiquidaciones/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBotoneraLiquidaciones(@PathVariable("sessionId") String sessionId) {
		DataView response=service.getBotoneraLiquidaciones();
		return response;
	}
	
	@RequestMapping(value = "/liquidaciones/listadoValorizar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoValorizar(@RequestBody RowSelected row, @PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoValorizar(sessionId, row);
		return response;
	}
	
	@RequestMapping(value = "/liquidacionesValorizar/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveValorizar(@RequestBody List<LiquidacionFormField> fields, @PathVariable("sessionId") String sessionId) {
		
		DataView response=service.saveValorizar(sessionId, fields);
		return response;
	}
	
	@RequestMapping(value = "/liquidaciones/reValorizar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView reValorizar(@RequestBody RowSelected row, @PathVariable("sessionId") String sessionId) {
		
		DataView response=service.reValorizar(sessionId, row);
		return response;
	}
	
	
	/* ********** LIQUIDACIONES CONSULTAR ************** */
	
	@RequestMapping(value = "/liquidacionesConsulta/listado/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoLiquidaciones(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoConsultaLegajos(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsulta/backToList/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackToListConsulta(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.backToListConsulta(sessionId);
		return response;
	}	
	@RequestMapping(value = "/liquidacionesConsultaSeleccionar/listado/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoSeleccionarConsulta(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoSeleccionarConsulta(sessionId,row);
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsultaSeleccionar/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getConsultaSeleccionarPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getConsultaSeleccionarPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsultaOtrosConceptos/listado/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getListadoOtrosConceptos(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoOtrosConceptos(sessionId);
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsulta/principal/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getConsultaPrincipalLookup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookupConsultaPrinciapl(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsulta/principal/lookup/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getLookupPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getLookupConsultaPrincipalPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsulta/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getPrincipalConsultaPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getLiquidacionesConsultaPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
		}
	@RequestMapping(value = "/liquidacionesConsulta/principal/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalConsultaLookupSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalLookupSeleccionConsulta(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/liquidacionesConsulta/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSearch(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getPrincipalConsultaSearch(sessionId,search);
		return searchResponse;
	}
	@RequestMapping(value = "/liquidacionesLookup/{usuario}",
			method = RequestMethod.GET)
	public @ResponseBody DataView getLiquidacionesLookup(
			@PathVariable String usuario) {

		System.out.println("LOOKUP CONTROLLER - INICIO: " + usuario);

		DataView dataView = new DataView();
		JSONObject respuesta = new JSONObject();

		List<Object[]> empresas =
				miLegajoService.getLiquidacionesLookup(usuario);

		System.out.println("LOOKUP CONTROLLER - Empresas: "
				+ empresas.size());

		respuesta.put("list", empresas);
		dataView.addResponse(respuesta);

		System.out.println("LOOKUP CONTROLLER - FIN");

		return dataView;
	}
	@RequestMapping(value = "/buscarLiquidaciones", method = RequestMethod.POST)
	@ResponseBody
	public DataView buscarLiquidaciones(@RequestBody LiquidacionesSearchForm request) {
		DataView dataView = new DataView();
		JSONObject respuesta = new JSONObject();

		respuesta.put("list", miLegajoService.buscarLiquidaciones(
				request.getEstado(),
				request.getTipo(),
				request.getCodigoEmpresa()
		));

		dataView.addResponse(respuesta);
		return dataView;
	}
	
	/* ********** FIN LIQUIDACIONES CONSULTAR ************** */
	
	@RequestMapping(value = "/liquidaciones/volverPrincipal/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView volverPrincipal(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getListadoLiquidaciones(sessionId);
		return response;
	}
}
