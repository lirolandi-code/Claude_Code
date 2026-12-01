package com.newrol.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.servlet.ServletContext;

import com.newrol.form.*;
import com.newrol.model.LiquidacionProcesosActivos;
import com.newrol.model.MenuBotoneraLiquidaciones;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.dao.LiquidacionEstadosDao;
import com.newrol.dao.LiquidacionWorkflowDao;
import com.newrol.exceptions.ConnectorException;
import com.newrol.interprete.GapInterprete;
import com.newrol.interprete.LiquidacionesInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.model.LiquidacionEstados;
import com.newrol.model.LiquidacionWorkflow;
import com.newrol.utils.Util;

@Service("serviceLiquidaciones")

public class ServiceLiquidaciones extends ServicesBase {
	@Autowired
	private LiquidacionesInterprete interprete;
	
	@Autowired
	private LiquidacionEstadosDao liquidacionEstadosDao;
	
	@Autowired
	private LiquidacionWorkflowDao liquidacionWorflowDao;

	public DataView getLiquidacionSeleccionadaParaEditar(String sessionId, String codLiquidacion) {
		DataView respuesta = new DataView();
		String screen;
		String respuestaCall; 
		
		try {
			screen = doRefresh(sessionId);

			while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {

				if (!interprete.getInterpreteView().isKeyAllowed(screen)) {
					screen = doBackF12(sessionId);

				} else {
					screen = doExit(sessionId);
				}

				DataView hasError = interprete.getInterpreteView().hasSesionError(screen);

				if (hasError != null) {
					hasError.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
					return hasError;
				}
			}

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionSeleccionadaEdicion(sessionId, codLiquidacion);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsParsed(respuestaCall);
		return respuesta;
	}
	
	public DataView getLiquidacionSeleccionadaParaVisualizar(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionSeleccionadaVisualizar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsParsedVisualizar(respuestaCall);
		return respuesta;
	}

	public DataView getInfoAdicional(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionInfoAdicional(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsParsedInfoAdicional(respuestaCall);
		return respuesta;
	}
	
	public DataView doReturnF12(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta=new DataView();

		String screen ="";
		try {
		
			screen=doBackF12(sessionId);
	
			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				return getError(e.getMessage());
			}
			
		return respuesta;
	}
	
	public DataView save(String sessionId, List<LiquidacionFormField> fields) {
		DataView respuesta = new DataView();

		String respuestaCall;
		Boolean confirmSave = true;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getSave(sessionId, fields);
			respuestaCall = doEnviar(jsonAEnviar);
			//JSONObject jsonObject = (JSONObject) JSONValue.parse(respuestaCall);
			//JSONArray fieldsTest = (JSONArray) jsonObject.get("fields");
			DataView responseWithError=interprete.getInterpreteView().hasAnyErrorWithMessage(respuestaCall);
			if (responseWithError!=null ){
				return responseWithError;
			}else{
				respuestaCall = doF1(sessionId);

			}

			// confirmSave=isConfirma(respuestaCall);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		
		return getListadoLiquidaciones(sessionId);
	}

	public DataView getListadoLiquidaciones(String sessionId) {
		DataView respuesta = new DataView();
		String screen;
		String respuestaConector;
		String respuestaCall; 
		try {
			screen = doRefresh(sessionId);

			while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {

				if (!interprete.getInterpreteView().isKeyAllowed(screen)) {
					screen = doBackF12(sessionId);

				} else {
					screen = doExit(sessionId);
				}

				DataView hasError = interprete.getInterpreteView().hasSesionError(screen);

				if (hasError != null) {
					hasError.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
					return hasError;
				}
			}

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionesListado(sessionId);
			respuestaCall = doEnviar(jsonAEnviar);
			respuestaConector = doF4(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaConector);
		
		if(respuesta.getResponse().get("values") != null) {
			JSONObject response = (JSONObject) respuesta.getResponse().get("values");
			response.put("empresa", getEmpresaInicial(respuestaCall));

			JSONArray liquidaciones = (JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list");
			for(int i=0; i< liquidaciones.size(); i++) {
				JSONObject liquidacionCurrent = (JSONObject) liquidaciones.get(i);
				String codLiquidacion = (String) ((JSONObject) liquidacionCurrent.get(7)).get("text");
				LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
				liquidacionCurrent.put("estado", result);
				
				List<LiquidacionWorkflow> tareas = liquidacionWorflowDao.getAll(codLiquidacion);
				Boolean permiteCerrar = true;
				if(tareas.size() > 0) {
					for(LiquidacionWorkflow tarea : tareas) {
						if(tarea.getEstado() == null) {
							permiteCerrar = false;
							break;
						}
					}
				} else {
					permiteCerrar = false;
				}
				
				liquidacionCurrent.put("permiteCerrar", permiteCerrar);
			}
		}
		
		return respuesta;
	}

	private String getEmpresaInicial(String respuestaCall) {
		JSONArray fields = interprete.getInterpreteView().getFields(respuestaCall);
		String empresa = "";

		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if(iX == 26 && iY == 14) {
				empresa = value;
			}
		}
		return empresa;
	}

	public LiquidacionesInterprete getInterprete() {
		return interprete;
	}

	public void setInterprete(LiquidacionesInterprete interprete) {
		this.interprete = interprete;
	}

	public DataView getPrincipalLookup(String sessionId, RowSelected row) {
		DataView modelView = null;
		JSONArray listTotalElements = new JSONArray();
		
		try {
			String result = doLookup(sessionId, row);
			modelView = interprete.getInterpreteView().getListadoPrincipalLookup(result);
			listTotalElements.addAll(modelView.getList());

			int countMoreData = 1;
			while (modelView.isListHasMore()) {
				
				result = doMoreData(sessionId);
				modelView = interprete.getInterpreteView().getListadoPrincipalLookup(result);
				listTotalElements.addAll(modelView.getList());

				countMoreData++;
			}

			doBackF12(sessionId);

		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView.setListValue(listTotalElements);
		return modelView;
	}
	
	public DataView getAltaLookup(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookUp(sessionId, row);
		try {
			screen = doEnviar(call);
			doReturnF12(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoPrincipalLookup(screen);
		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}

	public DataView getPrincipalLookupSeleccion(String sessionId, Search search) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookupSeleccion(sessionId, search);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);

		if(respuesta.getResponse().get("values") != null) {
			JSONArray liquidaciones = (JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list");
			for(int i=0; i< liquidaciones.size(); i++) {
				JSONObject liquidacionCurrent = (JSONObject) liquidaciones.get(i);
				String codLiquidacion = (String) ((JSONObject) liquidacionCurrent.get(7)).get("text");
				LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
				//Integer porcentaje = (result != null) ? result.getPorcAvance() : null;
				liquidacionCurrent.put("estado", result);
				
				List<LiquidacionWorkflow> tareas = liquidacionWorflowDao.getAll(codLiquidacion);
				Boolean permiteCerrar = true;
				if(tareas.size() > 0) {
					for(LiquidacionWorkflow tarea : tareas) {
						if(tarea.getEstado() == null) {
							permiteCerrar = false;
							break;
						}
					}
				} else {
					permiteCerrar = false;
				}
				
				liquidacionCurrent.put("permiteCerrar", permiteCerrar);
			}
		}
		
		return respuesta;
	}

	public DataView getPrincipalLookupSeleccionConsulta(String sessionId, RowSelected row) {
		DataView respuesta=new DataView();
		String screen ="";
		String sendEnter="";
		String call = interprete.getInterpreteCom().getPrincipalLookupSeleccionConsulta(sessionId,row);
		try {
		screen = doEnviar(call);
		sendEnter=doEnterSeleccionLookupPrincipal(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta=interprete.getInterpreteView().getListadoConsultaSeleccionar(sendEnter); //getListadoConsultaPrincipalFromLookup(sendEnter);
		//En esta pantalla,cuando no encuentra legajo,se mueve una pantalla para adelante poniendo el proximo listado en vacio,asi que vuelvo para atras
		if (respuesta.getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage())){
			try {
				doBackF12(sessionId);
			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				return getError(e.getMessage());

			}
		}

		
		return respuesta;
	}
	public DataView getPrincipalConsultaSearch(String sessionId, List<Search> search) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		//Siempre se manda 1
		Search busqueda =search.get(0);
		if (busqueda.getName().startsWith("Situar")){
			modelView = interprete.getInterpreteView().getListadoConsultaPrincipal(result);

		}else if(busqueda.getName().startsWith("Consultar")) { //Consultar legajo - Liquidaciones Consultar
			modelView = interprete.getInterpreteView().getListadoConsultaSeleccionar(result);
			
		}else{
			modelView = interprete.getInterpreteView().getListadoConsultaPrincipal(result);

		}

		return modelView;
	}
	public String doEnterSeleccionLookupPrincipal (String sessionId) throws ConnectorException{
		String enter =interprete.getInterpreteCom().getEnterSeleccionLookupPrincipal(sessionId);
		return doEnviar(enter);
	}
	public DataView getAltaLookupSeleccion(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getAltaLookupSeleccion(sessionId, row);
		try {
			screen = doEnviar(call);
			JSONObject jsonObject = (JSONObject) JSONValue.parse(screen);
			JSONArray fieldsTest = (JSONArray) jsonObject.get("fields");
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);

		return respuesta;
	}

	public DataView backToList(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);
		
		if(respuesta.getResponse().get("values") != null) {
			JSONArray liquidaciones = (JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list");
			for(int i=0; i< liquidaciones.size(); i++) {
				JSONObject liquidacionCurrent = (JSONObject) liquidaciones.get(i);
				String codLiquidacion = (String) ((JSONObject) liquidacionCurrent.get(7)).get("text");
				LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
				//Integer porcentaje = (result != null) ? result.getPorcAvance() : null;
				liquidacionCurrent.put("estado", result);
				
				List<LiquidacionWorkflow> tareas = liquidacionWorflowDao.getAll(codLiquidacion);
				Boolean permiteCerrar = true;
				if(tareas.size() > 0) {
					for(LiquidacionWorkflow tarea : tareas) {
						if(tarea.getEstado() == null) {
							permiteCerrar = false;
							break;
						}
					}
				} else {
					permiteCerrar = false;
				}
				
				liquidacionCurrent.put("permiteCerrar", permiteCerrar);
			}
		}

		return respuesta;
	}

	public DataView cancelLookup(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		return respuesta;
	}

	public DataView cambiarTipo(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doF1(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);
		
		if(respuesta.getResponse().get("values") != null) {
			JSONArray liquidaciones = (JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list");
			for(int i=0; i< liquidaciones.size(); i++) {
				JSONObject liquidacionCurrent = (JSONObject) liquidaciones.get(i);
				String codLiquidacion = (String) ((JSONObject) liquidacionCurrent.get(7)).get("text");
				LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
				//Integer porcentaje = (result != null) ? result.getPorcAvance() : null;
				liquidacionCurrent.put("estado", result);
				
				List<LiquidacionWorkflow> tareas = liquidacionWorflowDao.getAll(codLiquidacion);
				Boolean permiteCerrar = true;
				if(tareas.size() > 0) {
					for(LiquidacionWorkflow tarea : tareas) {
						if(tarea.getEstado() == null) {
							permiteCerrar = false;
							break;
						}
					}
				} else {
					permiteCerrar = false;
				}
				
				liquidacionCurrent.put("permiteCerrar", permiteCerrar);
			}
		}

		return respuesta;
	}

	public DataView cambiarEstado(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doF2(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);
		
		if(respuesta.getResponse().get("values") != null) {
			JSONArray liquidaciones = (JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list");
			for(int i=0; i< liquidaciones.size(); i++) {
				JSONObject liquidacionCurrent = (JSONObject) liquidaciones.get(i);
				String codLiquidacion = (String) ((JSONObject) liquidacionCurrent.get(7)).get("text");
				LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
				//Integer porcentaje = (result != null) ? result.getPorcAvance() : null;
				liquidacionCurrent.put("estado", result);
				
				List<LiquidacionWorkflow> tareas = liquidacionWorflowDao.getAll(codLiquidacion);
				Boolean permiteCerrar = true;
				if(tareas.size() > 0) {
					for(LiquidacionWorkflow tarea : tareas) {
						if(tarea.getEstado() == null) {
							permiteCerrar = false;
							break;
						}
					}
				} else {
					permiteCerrar = false;
				}
				
				liquidacionCurrent.put("permiteCerrar", permiteCerrar);
			}
		}

		return respuesta;
	}

	public DataView getLiquidacionAlta(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doF10(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsParsed(screen);

		return respuesta;
	}

	public DataView getLiquidacionesPaginate(String sessionId, String paginateType) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalPaginateNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalPaginatePrev(sessionId);
			}
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
 
		respuesta = interprete.getInterpreteView().getListadoPaginate(screen);
			
		if(respuesta.getResponse().get("values") != null) {
			JSONArray liquidaciones = (JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list");
			for(int i=0; i< liquidaciones.size(); i++) {
				JSONObject liquidacionCurrent = (JSONObject) liquidaciones.get(i);
				String codLiquidacion = (String) ((JSONObject) liquidacionCurrent.get(7)).get("text");
				LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
				//Integer porcentaje = (result != null) ? result.getPorcAvance() : null;
				liquidacionCurrent.put("estado", result);
				
				List<LiquidacionWorkflow> tareas = liquidacionWorflowDao.getAll(codLiquidacion);
				Boolean permiteCerrar = true;
				if(tareas.size() > 0) {
					for(LiquidacionWorkflow tarea : tareas) {
						if(tarea.getEstado() == null) {
							permiteCerrar = false;
							break;
						}
					}
				} else {
					permiteCerrar = false;
				}
				
				liquidacionCurrent.put("permiteCerrar", permiteCerrar);
			}
		}
		
		return respuesta;
	}
	
	public DataView getConsultaSeleccionarPaginate(String sessionId, String paginateType) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalPaginateNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalPaginatePrev(sessionId);
			}
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConsultaSeleccionarPaginate(screen);
		return respuesta;
	}
	public DataView getLiquidacionesConsultaPaginate(String sessionId, String paginateType) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalPaginateNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalPaginatePrev(sessionId);
			}
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
 
		respuesta = interprete.getInterpreteView().getListadoConsultaPrincipal(screen);
		return respuesta;
	}
	
	public DataView backToListConsulta(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConsultaPrincipal(screen);

		return respuesta;
	}

	public DataView verInfoAdicional(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookUp(sessionId, row);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);

		return respuesta;
	}

	public DataView chequearValorizar() {
		LiquidacionProcesosActivos result = liquidacionEstadosDao.chequearValorizar();
		DataView dataForView = new DataView();
		JSONObject dataFinal = new JSONObject();
		dataFinal.put("valorizacionEnCurso", result);
		dataForView.setResponse(new JSONObject());
		dataForView.addResponse(dataFinal);
		return dataForView;
	}

	public DataView getBotoneraLiquidaciones() {
		List<MenuBotoneraLiquidaciones> result = liquidacionEstadosDao.getBotoneraLiquidaciones();
		DataView dataForView = new DataView();
		JSONObject dataFinal = new JSONObject();
		dataFinal.put("valores", result);
		dataForView.setResponse(new JSONObject());
		dataForView.addResponse(dataFinal);
		return dataForView;
	}

	public DataView getLookupValorizar(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		JSONArray listTotalElements = new JSONArray();

		String call = interprete.getInterpreteCom().getValorizarLookUp(sessionId, row);
		try {
			screen = doEnviar(call);
			respuesta = interprete.getInterpreteView().getListadoValorizarLookup(screen);
			listTotalElements.addAll(respuesta.getList());

			while (interprete.getInterpreteView().isFinLookup(screen) == false) {

				call = interprete.getInterpreteCom().getPrincipalPaginateNext(sessionId);
				screen = doEnviar(call);
				if (interprete.getInterpreteView().isFinLookup(screen) == false) {
					respuesta = interprete.getInterpreteView().getListadoValorizarLookup(screen);
					listTotalElements.addAll(respuesta.getList());
				}

			}
			// Se Parsea Lo Ultimo
			// respuesta =
			// interprete.getInterpreteView().getListadoValorizarLookup(screen);
			// listTotalElements.addAll(respuesta.getList());

			doBackF12(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		JSONObject dataFinal = new JSONObject();
		dataFinal.put("list", listTotalElements);
		respuesta.setResponse(new JSONObject());
		respuesta.addResponse(dataFinal);
		return respuesta;
	}

	public DataView getListadoLiquidacionesCierre(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String respuestaCall1 = "";
		String respuestaCall = "";
		String enter = "";
		try {
			String seleccionar = interprete.getInterpreteCom().getLiquidacionSeleccionar(sessionId, row);
			respuestaCall1 = doEnviar(seleccionar);

			enter = doEnter(sessionId);

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionesCierreListado(sessionId);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);

		return respuesta;
	}

	public DataView getListadoValorizar(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String respuestaCall1 = "";
		String respuestaCall = "";
		String enter = "";
		String enterCall = "";
		try {
			String seleccionar = interprete.getInterpreteCom().getLiquidacionSeleccionar(sessionId, row);
			respuestaCall1 = doEnviar(seleccionar);

			enter = doEnter(sessionId);

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionesValorizar(sessionId);
			respuestaCall = doEnviar(jsonAEnviar);

			enterCall = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		
		respuesta = interprete.getInterpreteView().getListadoValorizar(enterCall);
		
		return respuesta;
	}
	
	public DataView reValorizar(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		DataView respuesta = new DataView();

		String respuestaCall1 = "";
		String respuestaCall = "";
		String enter = "";
		String enterCall = "";
		String respuestaConector = "";
		
		try {
			String seleccionar = interprete.getInterpreteCom().getLiquidacionSeleccionar(sessionId, row);
			respuestaCall1 = doEnviar(seleccionar);

			enter = doEnter(sessionId);

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionesValorizar(sessionId);
			respuestaCall = doEnviar(jsonAEnviar);

			enterCall = doEnter(sessionId);
			
			//vuelvo al listado de liquidaciones
			String jsonAEnviar2 = interprete.getInterpreteCom().getLiquidacionesListado(sessionId);
			respuestaCall = doEnviar(jsonAEnviar2);
			respuestaConector = doF4(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta = interprete.getInterpreteView().getListado(respuestaConector);
		
		return respuesta;
	}

	public DataView saveValorizar(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		DataView respuesta = new DataView();
		String respuestaCall;
		Boolean confirmSave = true;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getSaveValorizar(sessionId, fields);
			respuestaCall = doEnviar(jsonAEnviar);
			//DataView responseWithError=interprete.getInterpreteView().hasAnyErrorWithMessage(respuestaCall);
//			if (responseWithError!=null ){
//				return responseWithError;
//			}else{
//				respuestaCall = doF1(sessionId);
//
//			}

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);
		return respuesta;

	}

	public DataView getListadoConsultaLegajos(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionSeleccionar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);
			respuestaCall = doEnter(sessionId);
			respuestaCall = doEnvioDataMenu(sessionId, "07");

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConsultaPrincipal(respuestaCall);
		return respuesta;
	}

	public DataView getListadoSeleccionarConsulta(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionSeleccionar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConsultaSeleccionar(respuestaCall);
		return respuesta;
	}
	public DataView getLookupConsultaPrinciapl(String sessionId, RowSelected row) {
		DataView respuesta=new DataView();
		String screen ="";
		String call = interprete.getInterpreteCom().getPrincipalLookUp(sessionId,row);
		try {
		screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta=interprete.getInterpreteView().getListadoConsultaLookup(screen);
		return respuesta;
	}
	public DataView getLookupConsultaPrincipalPaginate(String sessionId ,String paginateType) {
		DataView respuesta=new DataView();
		String screen ="";
		String call="";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalConsultaLookUpNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalConsultaLookUpPrev(sessionId);
			}
		screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta=interprete.getInterpreteView().getListadoConsultaLookup(screen);
		return respuesta;
	}

	public DataView getListadoOtrosConceptos(String sessionId) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			respuestaCall = doF2(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConsultaSeleccionar(respuestaCall);
		return respuesta;
	}

	public DataView gotToFirstScreen(String sessionId) {
		DataView respuesta = new DataView();
		respuesta.setTypeResponse("");
		String screen;
		try {

			while (respuesta.getTypeResponse()!=TipoRespuestaEnum.GapPrincipal.getMessage()) {

			    screen = doBackF12(sessionId);
			    respuesta=interprete.getInterpreteView().getFieldsStructure(screen);

			}


		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		return respuesta;
	}

	public DataView getPorcentaje(String sessionId, String codLiquidacion) {
		LiquidacionEstados result = liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);
		DataView dataForView = new DataView();
		dataForView.setResponseInteger(result.getPorcAvance());
		return dataForView;
	}

	public LiquidacionEstadosDao getLiquidacionEstadosDao() {
		return liquidacionEstadosDao;
	}

	public void setLiquidacionEstadosDao(LiquidacionEstadosDao liquidacionEstadosDao) {
		this.liquidacionEstadosDao = liquidacionEstadosDao;
	}

	public LiquidacionWorkflowDao getLiquidacionWorflowDao() {
		return liquidacionWorflowDao;
	}

	public void setLiquidacionWorflowDao(LiquidacionWorkflowDao liquidacionWorflowDao) {
		this.liquidacionWorflowDao = liquidacionWorflowDao;
	}

	
}
