package com.newrol.controller;

import java.text.ParseException;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.form.Login;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.form.Seccion;
import com.newrol.form.TipoPantallaEnum;
import com.newrol.services.ServiceNovedades;

/**
 * NovedadesController
 *
 * Author:Belasoft
 *
 * Esta clase manejara las operaciones de novedades.
 */
//@WebServlet("/novedadesOperations")
@Controller
public class NovedadesController extends GeneralOperationsController{

	@Autowired
	private ServiceNovedades service;

	@RequestMapping(value = "/connectToNovedades", method = RequestMethod.POST)
	public @ResponseBody DataView connectToNovedades(HttpServletRequest  request,@RequestBody Login credentials) {
		DataView loginResponse=service.getPantallaPrincipal(credentials);
		request.getSession().setAttribute("pantalla",null);
		request.getSession().setAttribute("user",credentials.getUser());
		request.getSession().setAttribute("conexionId", loginResponse.getResponse().get("conexionId"));
		//Integer conexionId = (Integer) loginResponse.getResponse().get("conexionId");
		return loginResponse;
	}

	@RequestMapping(value = "/cleanSessionInactiva", method = RequestMethod.POST)
	public @ResponseBody DataView cleanSessionInactiva(HttpServletRequest  request) {
		return service.cleanSesionesInactivas((Integer) request.getSession().getAttribute("conexionId"));
		//return creatSuccefulResponse();
	}

	@RequestMapping(value = "/novedad/nueva/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView altaNovedad(HttpServletRequest  request,@PathVariable("sessionId") String sessionId) {
		DataView responseAltaNovedad=service.getAltaNovedad(sessionId,getCurrentScreen(request));
		request.getSession().setAttribute("pantalla",TipoPantallaEnum.NuevaNovedad.getMessage());
		return responseAltaNovedad;
	}

	@RequestMapping(value = "/novedad/novedadesSinFirmar/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getNovedadesSinFirmar(HttpServletRequest  request,@PathVariable("sessionId") String sessionId) {
		DataView responseNovedadesSinFirmar=service.getNovedadesSinFirmar(sessionId,getCurrentScreen(request));
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		request.getSession().setAttribute("pantalla",TipoPantallaEnum.NovedadesSinFirma.getMessage());
		return responseNovedadesSinFirmar;
	}

	@RequestMapping(value = "/novedad/firmaNovedades/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getFirmaNovedades(HttpServletRequest  request,@PathVariable("sessionId") String sessionId) {
		DataView responseFirmaNovedades=service.getFirmaNovedades(sessionId,getCurrentScreen(request));
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		request.getSession().setAttribute("pantalla",TipoPantallaEnum.FirmaNovedades.getMessage());
		return responseFirmaNovedades;
	}

	public String getCurrentScreen(HttpServletRequest  request){
		return (String) request.getSession().getAttribute("pantalla");
	}

	@RequestMapping(value = "/novedad/firmaNovedades/delete/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFirmaNovedadesForDelete(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView responseNovedadesSinFirmar=service.getDeleteFirmaNovedad(sessionId,row);
		return responseNovedadesSinFirmar;
	}

	@RequestMapping(value = "/novedad/deleteMultiple/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getDeleteAll(@RequestBody List<RowSelected> list,@PathVariable("sessionId") String sessionId) {
		DataView responseNovedadesSinFirmar=service.getDeleteMultiple(sessionId,list);
		return responseNovedadesSinFirmar;
	}

	@RequestMapping(value = "/novedad/novedadesSinFirmar/view/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getNovedadSinFirmar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView responseNovedadesSinFirmar=service.getNovedadSinFirmar(sessionId,row);
		return responseNovedadesSinFirmar;
	}

	@RequestMapping(value = "/novedad/seleccionAgente/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView setAgenteSociadoANovedad(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView response=service.getAgenteSeleccionado(sessionId,row);
		return response;
	}

	@RequestMapping(value = "/novedad/firmaNovedades/view/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFirmaNovedades(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView responseNovedadesSinFirmar=service.getFirmaNovedad(sessionId,row);
		return responseNovedadesSinFirmar;
	}

	@RequestMapping(value = "/novedad/novedadesSinFirmar/delete/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getNovedadSinFirmarForDelete(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView responseNovedadesSinFirmar=service.getDeleteNovedadSinFirmar(sessionId,row);
		return responseNovedadesSinFirmar;
	}

	@RequestMapping(value = "/novedad/seleccionarFamiliar/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView seleccionarFamiliar(@PathVariable("sessionId") String sessionId) {
		//DataView responseSeleccionFamiliar=service.getNovedadesSinFirmar(sessionId);
		//return responseSeleccionFamiliar;
		return null;
	}

	@RequestMapping(value = "/novedad/continue/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView continueWithEnter(@PathVariable("sessionId") String sessionId) {
		DataView continueWithEnter=service.getContinueWithEnter(sessionId);
		return continueWithEnter;
	}

	@RequestMapping(value = "/novedad/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView search(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		DataView searchResponse=service.getSearch(sessionId,search);
		return searchResponse;
	}

	@RequestMapping(value = "/novedad/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView loockup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		DataView searchResponse=service.getLookup(sessionId,row);
		return searchResponse;
	}

	@RequestMapping(value = "/novedad/firmaNovedades/continue/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView continueWithEnterFirmaNovedades(@PathVariable("sessionId") String sessionId) {
		DataView continueWithEnter=service.getContinueWithEnterFirmaNovedades(sessionId);
		return continueWithEnter;
	}

	@RequestMapping(value = "/novedad/return/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView returnWithF12(@PathVariable("sessionId") String sessionId) {
		DataView continueWithEnter=service.getReturnWithF12(sessionId);
		return continueWithEnter;
	}

	@RequestMapping(value = "/novedad/returnSeccion/{sessionId}/{seccionId}", method = RequestMethod.GET)
	public @ResponseBody DataView returnWithF12Seccion(@PathVariable("sessionId") String sessionId,@PathVariable("seccionId") String seccionId) throws ParseException {
		DataView result=service.getReturnWithF12Seccion(sessionId,seccionId);
		return result;
	}

	@RequestMapping(value = "/novedad/novedadesSinFirmar/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getNovedadesSinFirmarPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {

		DataView paginatedData=service.getNovedadesSinFirmarPaginate(sessionId,paginateType);
		return paginatedData;
	}

	@RequestMapping(value = "/novedad/agentes/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getAgentesPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		DataView paginatedData=service.getAgentesPaginate(sessionId,paginateType);
		return paginatedData;
	}

	@RequestMapping(value = "/borrarNovedad", method = RequestMethod.GET)
	public String borrarNovedad(HttpServletRequest request) {
		return "";
	}

	@RequestMapping(value = "/proximaSeccionAlta/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSeccionAlta(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.getProximaSeccion(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveNovedad(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.saveNovedad(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/rangoHoras/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveRangoHoras(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.saveRangoHoras(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/periodo/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView savePeriodo(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.savePeriodo(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/licencia/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveLicencia(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.saveLicencia(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/familiar/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveFamiliar(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.saveFamiliar(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/periodoJustificado/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView savePeriodoJustificado(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.savePeriodoJustificado(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/periodoJustificadoConLeyenda/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView savePeriodoJustificadoConLeyenda(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.savePeriodoJustificadoConLeyenda(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "novedad/domicilio/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveDomicilio(@RequestBody Seccion seccion,@PathVariable("sessionId") String sessionId) throws ParseException {
		DataView respuesta=service.saveDomicilio(seccion,sessionId);
		return respuesta;
	}

	@RequestMapping(value = "/familiarAsociadoANovedad/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody String setFamiliarANovedad(@PathVariable("sessionId") String sessionId) {
		//String respuesta=service.seleccionarFamiliar(sessionId);	
		return null;
	}

	@RequestMapping(value = "/common/logSession/{sessionId}/{conexionId}", method = RequestMethod.POST)
	public @ResponseBody DataView logSesion(@PathVariable("sessionId") String sessionId, @PathVariable("conexionId") String conexionId) {
		service.logSesion(sessionId, conexionId);
		return creatSuccefulResponse();
	}

	@RequestMapping(value = "/common/out/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView closeSesion(@PathVariable("sessionId") String sessionId) {
		service.exit(sessionId);
		return creatSuccefulResponse();
	}

	@RequestMapping(value = "/common/confirmarYSalir/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView doConfirmarYsalir(@PathVariable("sessionId") String sessionId) {
		service.doConfirmarYsalir(sessionId);
		return creatSuccefulResponse();
	}
}
